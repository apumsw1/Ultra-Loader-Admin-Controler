import { FormEvent, useCallback, useEffect, useMemo, useState } from 'react';
import {
  BellRing,
  Check,
  Copy,
  CreditCard,
  Download,
  History,
  KeyRound,
  LayoutDashboard,
  LogOut,
  Menu,
  RefreshCw,
  Search,
  Smartphone,
  Trash2,
  Upload,
  Users,
  X,
} from 'lucide-react';
import {
  ActivationKey,
  AppUpdateConfig,
  ConnectedDevice,
  FlashConfig,
  KeyTransaction,
  PricingPlan,
  SubadminItem,
  SubadminRate,
  ultraLoaderApi,
  WalletTransaction,
} from '../api/ultraLoaderApi';
import { ConfirmDialog } from './ConfirmDialog';

interface AdminConsoleProps {
  baseUrl: string;
  token: string;
  onLogout: () => void;
}

type AdminSection =
  | 'overview'
  | 'keys'
  | 'devices'
  | 'subadmins'
  | 'pricing'
  | 'history'
  | 'updates'
  | 'flash'
  | 'android';

type ValidityMode = 'plan' | 'duration' | 'expiry';

export function AdminConsole({ baseUrl, token, onLogout }: AdminConsoleProps) {
  const [section, setSection] = useState<AdminSection>('overview');
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const [keys, setKeys] = useState<ActivationKey[]>([]);
  const [devices, setDevices] = useState<ConnectedDevice[]>([]);
  const [subadmins, setSubadmins] = useState<SubadminItem[]>([]);
  const [plans, setPlans] = useState<PricingPlan[]>([]);
  const [subadminRates, setSubadminRates] = useState<SubadminRate[]>([]);
  const [walletTx, setWalletTx] = useState<WalletTransaction[]>([]);
  const [keyTx, setKeyTx] = useState<KeyTransaction[]>([]);
  const [historyTab, setHistoryTab] = useState<'wallet' | 'keys'>('keys');

  const [updateConfig, setUpdateConfig] = useState<AppUpdateConfig>({
    versionCode: 1,
    versionName: '',
    downloadUrl: '',
    message: '',
    forceUpdate: false,
  });
  const [flashConfig, setFlashConfig] = useState<FlashConfig>({
    active: false,
    title: '',
    message: '',
    fileUrl: '',
    fileName: '',
  });

  const [loadingData, setLoadingData] = useState(true);
  const [statusNotice, setStatusNotice] = useState<{
    type: 'success' | 'error';
    text: string;
  } | null>(null);

  // Key creation form
  const [validityMode, setValidityMode] = useState<ValidityMode>('plan');
  const [selectedPlanId, setSelectedPlanId] = useState('');
  const [days, setDays] = useState(30);
  const [hours, setHours] = useState(0);
  const [minutes, setMinutes] = useState(0);
  const [expiryInput, setExpiryInput] = useState('');
  const [maxDevices, setMaxDevices] = useState(1);
  const [customSuffix, setCustomSuffix] = useState('');
  const [generatedKeyBanner, setGeneratedKeyBanner] = useState<string | null>(
    null
  );
  const [copiedKey, setCopiedKey] = useState<string | null>(null);

  // Search / filters
  const [keySearch, setKeySearch] = useState('');
  const [keyStatusFilter, setKeyStatusFilter] = useState('ALL');
  const [deviceSearch, setDeviceSearch] = useState('');
  const [historySearch, setHistorySearch] = useState('');

  // Subadmin create form
  const [newSubUser, setNewSubUser] = useState('');
  const [newSubPass, setNewSubPass] = useState('');

  // Pricing forms
  const [planEdits, setPlanEdits] = useState<
    Record<string, { name: string; durationDays: number; price: number }>
  >({});
  const [newPlanName, setNewPlanName] = useState('');
  const [newPlanDays, setNewPlanDays] = useState('');
  const [newPlanPrice, setNewPlanPrice] = useState('');
  const [rateSubadminId, setRateSubadminId] = useState('');
  const [ratePlanId, setRatePlanId] = useState('');
  const [ratePrice, setRatePrice] = useState('');
  const [rateActive, setRateActive] = useState(true);

  // Flash upload
  const [flashFile, setFlashFile] = useState<File | null>(null);
  const [uploadingFlash, setUploadingFlash] = useState(false);

  // Modals
  const [confirmState, setConfirmState] = useState<{
    title: string;
    message: string;
    confirmLabel: string;
    danger?: boolean;
    onConfirm: () => Promise<void>;
  } | null>(null);
  const [confirmLoading, setConfirmLoading] = useState(false);

  const [keyActionModal, setKeyActionModal] = useState<{
    keyHint: string;
    action: 'UPGRADE' | 'RESET';
    days: number;
  } | null>(null);

  const [walletModal, setWalletModal] = useState<{
    subadminId: string;
    username: string;
    type: 'add' | 'deduct' | 'reset';
    amount: string;
    note: string;
  } | null>(null);

  const [passwordModal, setPasswordModal] = useState<{
    subadminId: string;
    username: string;
    password: string;
  } | null>(null);

  const notify = (type: 'success' | 'error', text: string) => {
    setStatusNotice({ type, text });
  };

  const loadAll = useCallback(async () => {
    setLoadingData(true);
    try {
      const [
        pricingRes,
        keysRes,
        devicesRes,
        subsRes,
        updateRes,
        flashRes,
        walletTxRes,
        keyTxRes,
      ] = await Promise.all([
        ultraLoaderApi.getAdminPricing(baseUrl, token),
        ultraLoaderApi.getAdminKeys(baseUrl, token),
        ultraLoaderApi.getDevices(baseUrl, token),
        ultraLoaderApi.getSubadmins(baseUrl, token),
        ultraLoaderApi.getAdminUpdate(baseUrl, token),
        ultraLoaderApi.getAdminFlash(baseUrl, token),
        ultraLoaderApi.getAdminWalletTransactions(baseUrl, token),
        ultraLoaderApi.getAdminKeyTransactions(baseUrl, token),
      ]);

      const fetchedPlans = pricingRes.plans ?? [];
      setPlans(fetchedPlans);
      setSubadminRates(pricingRes.subadminRates ?? []);
      setPlanEdits(
        Object.fromEntries(
          fetchedPlans.map((p) => [
            p.id,
            { name: p.name, durationDays: p.durationDays, price: p.price },
          ])
        )
      );

      const firstActivePlan = fetchedPlans.find((p) => p.active);
      setSelectedPlanId((prev) =>
        prev && fetchedPlans.some((p) => p.id === prev)
          ? prev
          : firstActivePlan?.id ?? ''
      );
      setRatePlanId((prev) =>
        prev && fetchedPlans.some((p) => p.id === prev)
          ? prev
          : fetchedPlans[0]?.id ?? ''
      );

      const fetchedSubs = subsRes.subadmins ?? [];
      setSubadmins(fetchedSubs);
      setRateSubadminId((prev) =>
        prev && fetchedSubs.some((s) => s.id === prev)
          ? prev
          : fetchedSubs[0]?.id ?? ''
      );

      setKeys(keysRes.keys ?? []);
      setDevices(devicesRes.devices ?? []);
      setUpdateConfig({
        versionCode: Number(updateRes.versionCode || 0),
        versionName: updateRes.versionName ?? '',
        downloadUrl: updateRes.downloadUrl ?? '',
        message: updateRes.message ?? '',
        forceUpdate: Boolean(updateRes.forceUpdate),
      });
      setFlashConfig({
        active: Boolean(flashRes.active),
        title: flashRes.title ?? '',
        message: flashRes.message ?? '',
        fileUrl: flashRes.fileUrl ?? '',
        fileName: flashRes.fileName ?? '',
      });
      setWalletTx(walletTxRes.transactions ?? []);
      setKeyTx(keyTxRes.transactions ?? []);
    } catch (err) {
      const msg = err instanceof Error ? err.message : 'Failed to load data';
      notify('error', msg);
    } finally {
      setLoadingData(false);
    }
  }, [baseUrl, token]);

  useEffect(() => {
    void loadAll();
  }, [loadAll]);

  // Real statistics computed directly from loaded backend data
  const stats = useMemo(() => {
    const normalize = (s: string) => s.trim().toLowerCase();
    const activeKeys = keys.filter(
      (k) => normalize(k.status) === 'active'
    ).length;
    const revokedKeys = keys.filter((k) =>
      ['revoked', 'disabled'].includes(normalize(k.status))
    ).length;
    const expiredKeys = keys.filter(
      (k) => normalize(k.status) === 'expired'
    ).length;
    return {
      totalKeys: keys.length,
      activeKeys,
      revokedKeys,
      expiredKeys,
      totalSubadmins: subadmins.length,
      totalDevices: devices.length,
    };
  }, [devices.length, keys, subadmins.length]);

  const filteredKeys = useMemo(() => {
    const q = keySearch.trim().toLowerCase();
    return keys.filter((k) => {
      const matchesStatus =
        keyStatusFilter === 'ALL' ||
        k.status.trim().toUpperCase() === keyStatusFilter;
      const matchesQuery =
        !q ||
        k.key_hint.toLowerCase().includes(q) ||
        (k.creator_username ?? '').toLowerCase().includes(q) ||
        (k.owner_id ?? '').toLowerCase().includes(q);
      return matchesStatus && matchesQuery;
    });
  }, [keySearch, keyStatusFilter, keys]);

  const filteredDevices = useMemo(() => {
    const q = deviceSearch.trim().toLowerCase();
    if (!q) return devices;
    return devices.filter(
      (d) =>
        d.device_id.toLowerCase().includes(q) ||
        (d.device_name ?? '').toLowerCase().includes(q) ||
        (d.device_model ?? '').toLowerCase().includes(q) ||
        (d.key_hint ?? '').toLowerCase().includes(q) ||
        (d.creator_username ?? '').toLowerCase().includes(q)
    );
  }, [deviceSearch, devices]);

  const handleCopyKey = async (text: string) => {
    try {
      await navigator.clipboard.writeText(text);
      setCopiedKey(text);
      setTimeout(() => setCopiedKey(null), 1800);
    } catch {
      notify('error', 'Clipboard copy failed; please copy manually.');
    }
  };

  const handleGenerateKey = async (e: FormEvent) => {
    e.preventDefault();
    try {
      let payloadValidity: {
        planId?: string;
        durationMinutes?: number;
        expiresAt?: string;
      };
      if (validityMode === 'plan') {
        if (!selectedPlanId) {
          notify('error', 'Select an active pricing plan.');
          return;
        }
        payloadValidity = { planId: selectedPlanId };
      } else if (validityMode === 'expiry') {
        const dt = new Date(expiryInput);
        if (!expiryInput || Number.isNaN(dt.getTime()) || dt <= new Date()) {
          notify('error', 'Choose a valid future expiry date and time.');
          return;
        }
        payloadValidity = { expiresAt: dt.toISOString() };
      } else {
        const totalMins = days * 1440 + hours * 60 + minutes;
        if (
          !Number.isSafeInteger(totalMins) ||
          totalMins < 1 ||
          totalMins > 3650 * 1440
        ) {
          notify('error', 'Validity must be between 1 minute and 3650 days.');
          return;
        }
        payloadValidity = { durationMinutes: totalMins };
      }

      const res = await ultraLoaderApi.generateAdminKey(baseUrl, token, {
        ...payloadValidity,
        maxDevices,
        customSuffix: customSuffix.trim() || undefined,
        requestId: crypto.randomUUID(),
      });
      setGeneratedKeyBanner(
        `${res.key}\nExpires: ${res.expiresAt}\nPlan: ${res.planName} ($${res.planPrice})`
      );
      setCustomSuffix('');
      notify('success', 'Activation key generated.');
      await loadAll();
    } catch (err) {
      notify(
        'error',
        err instanceof Error ? err.message : 'Failed to generate key'
      );
    }
  };

  const handleConfirmKeyAction = async (e: FormEvent) => {
    e.preventDefault();
    if (!keyActionModal) return;
    const { keyHint, action, days: actionDays } = keyActionModal;
    if (!Number.isSafeInteger(actionDays) || actionDays < 1 || actionDays > 3650) {
      notify('error', 'Enter a whole number between 1 and 3650 days.');
      return;
    }
    const activePlans = plans.filter((p) => p.active);
    const matchedPlan = activePlans.find((p) => p.durationDays === actionDays);
    try {
      const res = await ultraLoaderApi.upgradeOrResetAdminKey(
        baseUrl,
        token,
        action,
        {
          key: keyHint,
          requestId: crypto.randomUUID(),
          ...(matchedPlan
            ? { planId: matchedPlan.id }
            : { durationMinutes: actionDays * 1440 }),
        }
      );
      setKeyActionModal(null);
      notify(
        'success',
        `${action === 'UPGRADE' ? 'Key upgraded' : 'Key reset'} — Charged: $${res.charged}, New Expiry: ${res.expiresAt}`
      );
      await loadAll();
    } catch (err) {
      notify(
        'error',
        err instanceof Error ? err.message : 'Key update failed'
      );
    }
  };

  const handleCreateSubadmin = async (e: FormEvent) => {
    e.preventDefault();
    if (!newSubUser.trim() || newSubPass.length < 8) {
      notify('error', 'Enter username and password (8+ characters).');
      return;
    }
    try {
      await ultraLoaderApi.createSubadmin(
        baseUrl,
        token,
        newSubUser.trim(),
        newSubPass
      );
      setNewSubUser('');
      setNewSubPass('');
      notify('success', 'Subadmin created.');
      await loadAll();
    } catch (err) {
      notify(
        'error',
        err instanceof Error ? err.message : 'Failed to create subadmin'
      );
    }
  };

  const handleWalletSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!walletModal) return;
    const amountNum =
      walletModal.type === 'reset' ? 1 : Number(walletModal.amount);
    if (!Number.isInteger(amountNum) || amountNum < 1) {
      notify('error', 'Enter a whole USD amount of at least 1.');
      return;
    }
    try {
      await ultraLoaderApi.updateSubadminBalance(baseUrl, token, {
        subadminId: walletModal.subadminId,
        type: walletModal.type,
        amount: amountNum,
        note: walletModal.note.trim(),
        requestId: crypto.randomUUID(),
      });
      setWalletModal(null);
      notify('success', 'Subadmin wallet updated.');
      await loadAll();
    } catch (err) {
      notify(
        'error',
        err instanceof Error ? err.message : 'Wallet update failed'
      );
    }
  };

  const handleResetPasswordSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!passwordModal || passwordModal.password.length < 8) {
      notify('error', 'Password must be at least 8 characters.');
      return;
    }
    try {
      await ultraLoaderApi.resetSubadminPassword(
        baseUrl,
        token,
        passwordModal.subadminId,
        passwordModal.password
      );
      setPasswordModal(null);
      notify('success', 'Subadmin password reset.');
    } catch (err) {
      notify(
        'error',
        err instanceof Error ? err.message : 'Password reset failed'
      );
    }
  };

  const handleAddCustomPlan = async (e: FormEvent) => {
    e.preventDefault();
    const durationDaysNum = Number(newPlanDays);
    const priceNum = Number(newPlanPrice);
    if (
      !newPlanName.trim() ||
      !Number.isFinite(durationDaysNum) ||
      durationDaysNum < 1 ||
      !Number.isFinite(priceNum) ||
      priceNum < 0
    ) {
      notify('error', 'Provide valid plan name, duration days, and price.');
      return;
    }
    try {
      await ultraLoaderApi.savePlan(baseUrl, token, {
        name: newPlanName.trim(),
        durationDays: durationDaysNum,
        price: priceNum,
        active: true,
      });
      setNewPlanName('');
      setNewPlanDays('');
      setNewPlanPrice('');
      notify('success', 'Custom plan added.');
      await loadAll();
    } catch (err) {
      notify(
        'error',
        err instanceof Error ? err.message : 'Failed to add plan'
      );
    }
  };

  const handleSaveSubadminRate = async (e: FormEvent) => {
    e.preventDefault();
    if (!rateSubadminId || !ratePlanId) {
      notify('error', 'Select both a subadmin and a plan.');
      return;
    }
    const priceNum = Number(ratePrice);
    if (!Number.isFinite(priceNum) || priceNum < 0) {
      notify('error', 'Enter a valid price.');
      return;
    }
    try {
      await ultraLoaderApi.saveSubadminRate(baseUrl, token, {
        subadminId: rateSubadminId,
        planId: ratePlanId,
        price: priceNum,
        active: rateActive,
      });
      notify('success', 'Subadmin custom rate saved.');
      await loadAll();
    } catch (err) {
      notify(
        'error',
        err instanceof Error ? err.message : 'Failed to save subadmin rate'
      );
    }
  };

  const handleSaveUpdate = async (e: FormEvent) => {
    e.preventDefault();
    try {
      await ultraLoaderApi.saveAdminUpdate(baseUrl, token, updateConfig);
      notify('success', 'App update settings saved.');
    } catch (err) {
      notify(
        'error',
        err instanceof Error ? err.message : 'Failed to save update settings'
      );
    }
  };

  const handleSaveFlash = async (e: FormEvent) => {
    e.preventDefault();
    try {
      const saved = await ultraLoaderApi.saveAdminFlash(
        baseUrl,
        token,
        flashConfig
      );
      setFlashConfig({
        active: Boolean(saved.active),
        title: saved.title ?? '',
        message: saved.message ?? '',
        fileUrl: saved.fileUrl ?? '',
        fileName: saved.fileName ?? '',
      });
      notify(
        'success',
        saved.active
          ? saved.fileUrl
            ? 'Flash Pop-up enabled with file download.'
            : 'Flash Pop-up enabled (message only).'
          : 'Flash Pop-up saved (disabled).'
      );
    } catch (err) {
      notify(
        'error',
        err instanceof Error ? err.message : 'Failed to save flash pop-up'
      );
    }
  };

  const handleUploadFlashFile = async () => {
    if (!flashFile) {
      notify('error', 'Select an .apk or .zip file first.');
      return;
    }
    setUploadingFlash(true);
    try {
      const uploaded = await ultraLoaderApi.uploadFlashFile(
        baseUrl,
        token,
        flashFile
      );
      setFlashConfig((prev) => ({
        ...prev,
        fileUrl: uploaded.fileUrl,
        fileName: uploaded.fileName,
      }));
      notify(
        'success',
        'Uploaded to GitHub Releases. Save Flash Pop-up to publish.'
      );
    } catch (err) {
      notify(
        'error',
        err instanceof Error ? err.message : 'Upload failed'
      );
    } finally {
      setUploadingFlash(false);
    }
  };

  const navItems: {
    id: AdminSection;
    label: string;
    icon: typeof LayoutDashboard;
  }[] = [
    { id: 'overview', label: 'Dashboard', icon: LayoutDashboard },
    { id: 'keys', label: 'Activation Keys', icon: KeyRound },
    { id: 'devices', label: 'Connected Devices', icon: Smartphone },
    { id: 'subadmins', label: 'Subadmins', icon: Users },
    { id: 'pricing', label: 'Pricing & Rates', icon: CreditCard },
    { id: 'history', label: 'History & Ledger', icon: History },
    { id: 'updates', label: 'App Update', icon: Download },
    { id: 'flash', label: 'Flash Pop-up', icon: BellRing },
    { id: 'android', label: 'Android Project', icon: Smartphone },
  ];

  const runConfirm = async () => {
    if (!confirmState) return;
    setConfirmLoading(true);
    try {
      await confirmState.onConfirm();
      setConfirmState(null);
    } finally {
      setConfirmLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#080E19] text-slate-100 flex flex-col lg:flex-row">
      {/* Sidebar */}
      <aside
        className={`fixed inset-y-0 left-0 z-40 w-64 border-r border-slate-800 bg-[#0D1526] flex flex-col transition-transform lg:static lg:translate-x-0 ${
          mobileMenuOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex items-center justify-between border-b border-slate-800 px-5 py-4">
          <div>
            <div className="text-sm font-bold tracking-wide text-cyan-400">
              ULTRA LOADER
            </div>
            <div className="text-xs text-slate-400">Admin Control Center</div>
          </div>
          <button
            type="button"
            onClick={() => setMobileMenuOpen(false)}
            aria-label="Close navigation menu"
            className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-800 lg:hidden"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        <nav className="flex-1 overflow-y-auto p-3 space-y-1">
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = section === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => {
                  setSection(item.id);
                  setMobileMenuOpen(false);
                }}
                className={`flex w-full items-center gap-3 rounded-lg px-3.5 py-2.5 text-sm font-medium transition-colors ${
                  active
                    ? 'bg-cyan-600/20 text-cyan-300 border border-cyan-500/30'
                    : 'text-slate-300 hover:bg-slate-800/60 hover:text-white'
                }`}
              >
                <Icon className="h-4 w-4 shrink-0" />
                <span>{item.label}</span>
              </button>
            );
          })}
        </nav>

        <div className="border-t border-slate-800 p-3 space-y-2">
          <button
            type="button"
            onClick={() => void loadAll()}
            disabled={loadingData}
            className="flex w-full items-center justify-center gap-2 rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-xs font-medium text-slate-200 hover:bg-slate-800 disabled:opacity-50"
          >
            <RefreshCw
              className={`h-3.5 w-3.5 ${loadingData ? 'animate-spin' : ''}`}
            />
            <span>Refresh Backend Data</span>
          </button>
          <button
            type="button"
            onClick={onLogout}
            className="flex w-full items-center justify-center gap-2 rounded-lg bg-rose-600/20 border border-rose-500/30 px-3 py-2 text-xs font-medium text-rose-300 hover:bg-rose-600/30"
          >
            <LogOut className="h-3.5 w-3.5" />
            <span>Logout</span>
          </button>
        </div>
      </aside>

      {/* Main content */}
      <div className="flex-1 flex flex-col min-w-0">
        <header className="flex items-center justify-between border-b border-slate-800 bg-[#0D1526]/80 px-5 py-4 backdrop-blur">
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={() => setMobileMenuOpen(true)}
              aria-label="Open navigation menu"
              className="rounded-lg border border-slate-700 p-2 text-slate-300 lg:hidden"
            >
              <Menu className="h-4 w-4" />
            </button>
            <div>
              <h1 className="text-base font-semibold text-white">
                {navItems.find((i) => i.id === section)?.label}
              </h1>
              <p className="text-xs text-slate-400 font-mono truncate max-w-xs sm:max-w-md">
                {baseUrl}
              </p>
            </div>
          </div>
          <span className="text-xs font-medium text-cyan-400">
            Admin Session
          </span>
        </header>

        <main className="flex-1 p-5 sm:p-6 space-y-6 max-w-6xl w-full mx-auto">
          {statusNotice && (
            <div
              role="status"
              className={`flex items-center justify-between gap-3 rounded-xl border px-4 py-3 text-sm ${
                statusNotice.type === 'success'
                  ? 'border-emerald-500/40 bg-emerald-950/30 text-emerald-200'
                  : 'border-rose-500/40 bg-rose-950/30 text-rose-200'
              }`}
            >
              <span>{statusNotice.text}</span>
              <button
                type="button"
                onClick={() => setStatusNotice(null)}
                aria-label="Dismiss notification"
                className="text-slate-400 hover:text-white"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
          )}

          {section === 'overview' && (
            <div className="space-y-6">
              <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5">
                  <div className="text-xs text-slate-400">
                    Total Activation Keys
                  </div>
                  <div className="mt-1 text-2xl font-bold text-white">
                    {stats.totalKeys}
                  </div>
                </div>
                <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5">
                  <div className="text-xs text-slate-400">Active Keys</div>
                  <div className="mt-1 text-2xl font-bold text-emerald-400">
                    {stats.activeKeys}
                  </div>
                </div>
                <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5">
                  <div className="text-xs text-slate-400">
                    Disabled / Revoked Keys
                  </div>
                  <div className="mt-1 text-2xl font-bold text-rose-400">
                    {stats.revokedKeys}
                  </div>
                </div>
                <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5">
                  <div className="text-xs text-slate-400">Expired Keys</div>
                  <div className="mt-1 text-2xl font-bold text-amber-400">
                    {stats.expiredKeys}
                  </div>
                </div>
                <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5">
                  <div className="text-xs text-slate-400">Total Subadmins</div>
                  <div className="mt-1 text-2xl font-bold text-indigo-400">
                    {stats.totalSubadmins}
                  </div>
                </div>
                <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5">
                  <div className="text-xs text-slate-400">
                    Connected Devices
                  </div>
                  <div className="mt-1 text-2xl font-bold text-cyan-400">
                    {stats.totalDevices}
                  </div>
                </div>
              </div>

              <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-3">
                <h2 className="text-sm font-semibold text-white">
                  Control Center Modules
                </h2>
                <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
                  {navItems
                    .filter((item) => item.id !== 'overview')
                    .map((item) => {
                      const Icon = item.icon;
                      return (
                        <button
                          key={item.id}
                          type="button"
                          onClick={() => setSection(item.id)}
                          className="flex items-center gap-3 rounded-xl border border-slate-800 bg-[#0B1424] p-4 text-left transition hover:border-cyan-500/40 hover:bg-[#0E1A2E]"
                        >
                          <Icon className="h-5 w-5 text-cyan-400 shrink-0" />
                          <span className="text-sm font-medium text-slate-100">
                            {item.label}
                          </span>
                        </button>
                      );
                    })}
                </div>
              </div>
            </div>
          )}

          {section === 'keys' && (
            <div className="space-y-6">
              <form
                onSubmit={handleGenerateKey}
                className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-4"
              >
                <h2 className="text-base font-semibold text-white">
                  Generate Activation Key
                </h2>

                <div className="grid gap-4 md:grid-cols-2">
                  <div className="space-y-3">
                    <label className="block space-y-1">
                      <span className="text-xs text-slate-300">
                        Validity Mode
                      </span>
                      <select
                        value={validityMode}
                        onChange={(e) =>
                          setValidityMode(e.target.value as ValidityMode)
                        }
                        className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                      >
                        <option value="plan">Dynamic Plan</option>
                        <option value="duration">Custom Duration</option>
                        <option value="expiry">Exact Expiry</option>
                      </select>
                    </label>

                    {validityMode === 'plan' && (
                      <label className="block space-y-1">
                        <span className="text-xs text-slate-300">
                          Pricing Plan
                        </span>
                        <select
                          value={selectedPlanId}
                          onChange={(e) => setSelectedPlanId(e.target.value)}
                          className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                        >
                          {plans.filter((p) => p.active).length === 0 ? (
                            <option value="">No active plans</option>
                          ) : (
                            plans
                              .filter((p) => p.active)
                              .map((p) => (
                                <option key={p.id} value={p.id}>
                                  {p.name} — ${p.price}
                                </option>
                              ))
                          )}
                        </select>
                      </label>
                    )}

                    {validityMode === 'duration' && (
                      <div className="grid grid-cols-3 gap-2">
                        <label className="block space-y-1">
                          <span className="text-xs text-slate-400">Days</span>
                          <input
                            type="number"
                            min={0}
                            value={days}
                            onChange={(e) => setDays(Number(e.target.value))}
                            className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                          />
                        </label>
                        <label className="block space-y-1">
                          <span className="text-xs text-slate-400">Hours</span>
                          <input
                            type="number"
                            min={0}
                            max={23}
                            value={hours}
                            onChange={(e) => setHours(Number(e.target.value))}
                            className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                          />
                        </label>
                        <label className="block space-y-1">
                          <span className="text-xs text-slate-400">
                            Minutes
                          </span>
                          <input
                            type="number"
                            min={0}
                            max={59}
                            value={minutes}
                            onChange={(e) => setMinutes(Number(e.target.value))}
                            className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                          />
                        </label>
                      </div>
                    )}

                    {validityMode === 'expiry' && (
                      <label className="block space-y-1">
                        <span className="text-xs text-slate-300">
                          Exact Expiration Date &amp; Time
                        </span>
                        <input
                          type="datetime-local"
                          value={expiryInput}
                          onChange={(e) => setExpiryInput(e.target.value)}
                          className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                        />
                      </label>
                    )}
                  </div>

                  <div className="space-y-3">
                    <label className="block space-y-1">
                      <span className="text-xs text-slate-300">
                        Device Limit (1–99999)
                      </span>
                      <input
                        type="number"
                        min={1}
                        max={99999}
                        value={maxDevices}
                        onChange={(e) => setMaxDevices(Number(e.target.value))}
                        className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                      />
                    </label>

                    <label className="block space-y-1">
                      <span className="text-xs text-slate-300">
                        Custom Key Suffix (optional; UL- added automatically)
                      </span>
                      <input
                        type="text"
                        maxLength={80}
                        value={customSuffix}
                        onChange={(e) => setCustomSuffix(e.target.value)}
                        placeholder="e.g. PREMIUM2026"
                        className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white placeholder:text-slate-500"
                      />
                    </label>

                    <button
                      type="submit"
                      className="rounded-lg bg-cyan-600 px-4 py-2 text-sm font-semibold text-white hover:bg-cyan-500"
                    >
                      Generate Key
                    </button>
                  </div>
                </div>

                {generatedKeyBanner && (
                  <pre className="rounded-lg border border-cyan-500/30 bg-[#080E19] p-3 text-xs font-mono text-cyan-300 whitespace-pre-wrap">
                    {generatedKeyBanner}
                  </pre>
                )}
              </form>

              <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-4">
                <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                  <h2 className="text-base font-semibold text-white">
                    Activation Keys ({filteredKeys.length})
                  </h2>
                  <div className="flex flex-wrap gap-2">
                    <div className="relative">
                      <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />
                      <input
                        type="text"
                        value={keySearch}
                        onChange={(e) => setKeySearch(e.target.value)}
                        placeholder="Search key or creator..."
                        className="rounded-lg border border-slate-700 bg-[#080E19] py-1.5 pl-9 pr-3 text-sm text-white placeholder:text-slate-500"
                      />
                    </div>
                    <select
                      aria-label="Filter keys by status"
                      value={keyStatusFilter}
                      onChange={(e) => setKeyStatusFilter(e.target.value)}
                      className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-1.5 text-sm text-white"
                    >
                      <option value="ALL">All Statuses</option>
                      <option value="ACTIVE">Active</option>
                      <option value="UNUSED">Unused</option>
                      <option value="EXPIRED">Expired</option>
                      <option value="REVOKED">Revoked</option>
                      <option value="DISABLED">Disabled</option>
                    </select>
                  </div>
                </div>

                <div className="space-y-3">
                  {filteredKeys.length === 0 ? (
                    <p className="text-sm text-slate-400">
                      No activation keys match the current filter.
                    </p>
                  ) : (
                    filteredKeys.map((k) => (
                      <div
                        key={k.key_hint}
                        className="rounded-xl border border-slate-800 bg-[#0B1424] p-4 space-y-2.5"
                      >
                        <div className="flex flex-wrap items-center justify-between gap-2">
                          <span className="font-mono text-sm font-semibold text-white">
                            {k.key_hint}
                          </span>
                          <span className="text-xs font-medium text-cyan-300">
                            {k.status}
                          </span>
                        </div>

                        <div className="text-xs text-slate-300 space-y-1">
                          <div>
                            Devices: {k.device_count}/{k.max_devices} · Paid: $
                            {k.paid_amount || 0} ({k.duration_days || 0}d)
                          </div>
                          <div>
                            Created by: {k.creator_type ?? 'ADMIN'}
                            {k.creator_username
                              ? ` — ${k.creator_username} (ID: ${k.owner_id ?? ''})`
                              : k.owner_id && k.owner_id !== 'MAIN'
                                ? ` — ID: ${k.owner_id}`
                                : ''}
                          </div>
                          <div className="text-slate-400">
                            Activated: {k.activated_at || 'Not yet'} · Expiry:{' '}
                            {k.expires_at}
                          </div>
                        </div>

                        <div className="flex flex-wrap gap-2 pt-1">
                          <button
                            type="button"
                            onClick={() => void handleCopyKey(k.key_hint)}
                            className="inline-flex items-center gap-1.5 rounded-lg bg-slate-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-slate-600"
                          >
                            {copiedKey === k.key_hint ? (
                              <Check className="h-3.5 w-3.5" />
                            ) : (
                              <Copy className="h-3.5 w-3.5" />
                            )}
                            <span>
                              {copiedKey === k.key_hint ? 'Copied' : 'Copy Key'}
                            </span>
                          </button>

                          <button
                            type="button"
                            onClick={() =>
                              setKeyActionModal({
                                keyHint: k.key_hint,
                                action: 'UPGRADE',
                                days: 30,
                              })
                            }
                            className="rounded-lg bg-cyan-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-cyan-600"
                          >
                            Upgrade Key
                          </button>

                          <button
                            type="button"
                            onClick={() =>
                              setKeyActionModal({
                                keyHint: k.key_hint,
                                action: 'RESET',
                                days: 30,
                              })
                            }
                            className="rounded-lg bg-amber-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-amber-600"
                          >
                            Reset Key
                          </button>

                          <button
                            type="button"
                            onClick={() =>
                              setConfirmState({
                                title: 'Disable Key',
                                message: `Disable activation key ${k.key_hint}?`,
                                confirmLabel: 'Disable',
                                danger: true,
                                onConfirm: async () => {
                                  await ultraLoaderApi.setAdminKeyStatus(
                                    baseUrl,
                                    token,
                                    k.key_hint,
                                    true
                                  );
                                  notify('success', 'Key disabled.');
                                  await loadAll();
                                },
                              })
                            }
                            className="rounded-lg bg-rose-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-rose-600"
                          >
                            Disable
                          </button>

                          <button
                            type="button"
                            onClick={async () => {
                              try {
                                await ultraLoaderApi.setAdminKeyStatus(
                                  baseUrl,
                                  token,
                                  k.key_hint,
                                  false
                                );
                                notify('success', 'Key enabled.');
                                await loadAll();
                              } catch (err) {
                                notify(
                                  'error',
                                  err instanceof Error
                                    ? err.message
                                    : 'Failed to enable key'
                                );
                              }
                            }}
                            className="rounded-lg bg-emerald-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-emerald-600"
                          >
                            Enable
                          </button>

                          <button
                            type="button"
                            onClick={() =>
                              setConfirmState({
                                title: 'Permanently Delete Key',
                                message: `Permanently delete ${k.key_hint} and its linked device records? Financial history is preserved.`,
                                confirmLabel: 'Delete Key',
                                danger: true,
                                onConfirm: async () => {
                                  await ultraLoaderApi.deleteAdminKey(
                                    baseUrl,
                                    token,
                                    k.key_hint
                                  );
                                  notify('success', 'Key deleted.');
                                  await loadAll();
                                },
                              })
                            }
                            className="inline-flex items-center gap-1 rounded-lg bg-rose-900 px-3 py-1.5 text-xs font-semibold text-rose-100 hover:bg-rose-800"
                          >
                            <Trash2 className="h-3.5 w-3.5" />
                            <span>Delete</span>
                          </button>
                        </div>
                      </div>
                    ))
                  )}
                </div>
              </div>
            </div>
          )}

          {section === 'devices' && (
            <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-4">
              <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                <div>
                  <h2 className="text-base font-semibold text-white">
                    Connected Device Information ({filteredDevices.length})
                  </h2>
                  <p className="text-xs text-slate-400">
                    Multiple keys supported per device. Expired keys have only
                    their own binding removed.
                  </p>
                </div>
                <div className="relative">
                  <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />
                  <input
                    type="text"
                    value={deviceSearch}
                    onChange={(e) => setDeviceSearch(e.target.value)}
                    placeholder="Search device ID or key..."
                    className="rounded-lg border border-slate-700 bg-[#080E19] py-1.5 pl-9 pr-3 text-sm text-white placeholder:text-slate-500"
                  />
                </div>
              </div>

              <div className="space-y-3">
                {filteredDevices.length === 0 ? (
                  <p className="text-sm text-slate-400">
                    No connected devices found.
                  </p>
                ) : (
                  filteredDevices.map((d, idx) => (
                    <div
                      key={`${d.device_id}-${d.key_hint ?? idx}`}
                      className="rounded-xl border border-slate-800 bg-[#0B1424] p-4 text-xs text-slate-300 space-y-1"
                    >
                      <div className="text-sm font-semibold text-white font-mono">
                        Device ID: {d.device_id}
                      </div>
                      <div>
                        Device: {d.device_name || 'Not supplied'}{' '}
                        {d.device_model || ''}
                      </div>
                      <div>
                        OS / App: {d.os_version || 'Not supplied'} /{' '}
                        {d.app_version || 'Not supplied'}
                      </div>
                      <div>
                        Activation Key: {d.key_hint || 'Unknown / Master key'}
                      </div>
                      <div>
                        Created by: {d.creator_type ?? 'ADMIN'}
                        {d.creator_username
                          ? ` — ${d.creator_username} (ID: ${d.owner_id ?? ''})`
                          : d.owner_id && d.owner_id !== 'MAIN'
                            ? ` — ID: ${d.owner_id}`
                            : ''}
                      </div>
                      <div className="text-slate-400">
                        First connected: {d.created_at || '-'} · Last seen:{' '}
                        {d.last_seen || '-'}
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>
          )}

          {section === 'subadmins' && (
            <div className="space-y-6">
              <form
                onSubmit={handleCreateSubadmin}
                className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-4"
              >
                <h2 className="text-base font-semibold text-white">
                  Create Subadmin
                </h2>
                <div className="grid gap-3 sm:grid-cols-3">
                  <input
                    type="text"
                    value={newSubUser}
                    onChange={(e) => setNewSubUser(e.target.value)}
                    placeholder="New username"
                    className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white placeholder:text-slate-500"
                  />
                  <input
                    type="password"
                    value={newSubPass}
                    onChange={(e) => setNewSubPass(e.target.value)}
                    placeholder="Password (8+ chars)"
                    className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white placeholder:text-slate-500"
                  />
                  <button
                    type="submit"
                    className="rounded-lg bg-cyan-600 px-4 py-2 text-sm font-semibold text-white hover:bg-cyan-500"
                  >
                    Create Subadmin
                  </button>
                </div>
              </form>

              <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-3">
                <h2 className="text-base font-semibold text-white">
                  Subadmins ({subadmins.length})
                </h2>
                {subadmins.length === 0 ? (
                  <p className="text-sm text-slate-400">No subadmins found.</p>
                ) : (
                  subadmins.map((s) => (
                    <div
                      key={s.id}
                      className="rounded-xl border border-slate-800 bg-[#0B1424] p-4 space-y-3"
                    >
                      <div className="flex flex-wrap items-center justify-between gap-2">
                        <div>
                          <span className="text-sm font-semibold text-white">
                            {s.username}
                          </span>
                          <span className="ml-2 text-xs text-slate-400">
                            Balance: ${s.balance} · Keys: {s.total_keys}
                          </span>
                        </div>
                        <span
                          className={`text-xs font-medium ${
                            s.active ? 'text-emerald-400' : 'text-rose-400'
                          }`}
                        >
                          {s.active ? 'Active' : 'Disabled'}
                        </span>
                      </div>

                      <div className="flex flex-wrap gap-2">
                        <button
                          type="button"
                          onClick={() =>
                            setWalletModal({
                              subadminId: s.id,
                              username: s.username,
                              type: 'add',
                              amount: '10',
                              note: '',
                            })
                          }
                          className="rounded-lg bg-emerald-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-emerald-600"
                        >
                          Add Balance
                        </button>
                        <button
                          type="button"
                          onClick={() =>
                            setWalletModal({
                              subadminId: s.id,
                              username: s.username,
                              type: 'deduct',
                              amount: '5',
                              note: '',
                            })
                          }
                          className="rounded-lg bg-amber-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-amber-600"
                        >
                          Deduct
                        </button>
                        <button
                          type="button"
                          onClick={() =>
                            setWalletModal({
                              subadminId: s.id,
                              username: s.username,
                              type: 'reset',
                              amount: '1',
                              note: '',
                            })
                          }
                          className="rounded-lg bg-slate-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-slate-600"
                        >
                          Reset Balance
                        </button>
                        <button
                          type="button"
                          onClick={() =>
                            setPasswordModal({
                              subadminId: s.id,
                              username: s.username,
                              password: '',
                            })
                          }
                          className="rounded-lg bg-indigo-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-indigo-600"
                        >
                          Reset Password
                        </button>
                        <button
                          type="button"
                          onClick={async () => {
                            try {
                              await ultraLoaderApi.setSubadminStatus(
                                baseUrl,
                                token,
                                s.id,
                                !s.active
                              );
                              notify(
                                'success',
                                `Subadmin ${!s.active ? 'enabled' : 'disabled'}.`
                              );
                              await loadAll();
                            } catch (err) {
                              notify(
                                'error',
                                err instanceof Error
                                  ? err.message
                                  : 'Status update failed'
                              );
                            }
                          }}
                          className="rounded-lg bg-slate-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-slate-600"
                        >
                          {s.active ? 'Disable' : 'Enable'}
                        </button>
                        <button
                          type="button"
                          onClick={async () => {
                            try {
                              const res =
                                await ultraLoaderApi.getAdminWalletTransactions(
                                  baseUrl,
                                  token,
                                  s.id
                                );
                              setWalletTx(res.transactions ?? []);
                              setHistoryTab('wallet');
                              setSection('history');
                            } catch (err) {
                              notify(
                                'error',
                                err instanceof Error
                                  ? err.message
                                  : 'Failed to load subadmin transactions'
                              );
                            }
                          }}
                          className="rounded-lg bg-cyan-800 px-3 py-1.5 text-xs font-semibold text-white hover:bg-cyan-700"
                        >
                          Wallet Tx
                        </button>
                        <button
                          type="button"
                          onClick={() =>
                            setConfirmState({
                              title: 'Delete Subadmin',
                              message: `Delete Subadmin ${s.username}? Their keys will be revoked; financial and key history retained.`,
                              confirmLabel: 'Delete Subadmin',
                              danger: true,
                              onConfirm: async () => {
                                await ultraLoaderApi.deleteSubadmin(
                                  baseUrl,
                                  token,
                                  s.id
                                );
                                notify('success', 'Subadmin deleted.');
                                await loadAll();
                              },
                            })
                          }
                          className="rounded-lg bg-rose-800 px-3 py-1.5 text-xs font-semibold text-white hover:bg-rose-700"
                        >
                          Delete
                        </button>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>
          )}

          {section === 'pricing' && (
            <div className="space-y-6">
              <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-4">
                <h2 className="text-base font-semibold text-white">
                  Global Pricing Plans
                </h2>
                <div className="space-y-3">
                  {plans.map((p) => {
                    const edit = planEdits[p.id] ?? {
                      name: p.name,
                      durationDays: p.durationDays,
                      price: p.price,
                    };
                    return (
                      <div
                        key={p.id}
                        className="grid gap-2 sm:grid-cols-[1.4fr_110px_110px_auto_auto] items-center rounded-xl border border-slate-800 bg-[#0B1424] p-3"
                      >
                        <input
                          type="text"
                          value={edit.name}
                          onChange={(e) =>
                            setPlanEdits((prev) => ({
                              ...prev,
                              [p.id]: { ...edit, name: e.target.value },
                            }))
                          }
                          className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-1.5 text-sm text-white"
                        />
                        <input
                          type="number"
                          min={1}
                          value={edit.durationDays}
                          onChange={(e) =>
                            setPlanEdits((prev) => ({
                              ...prev,
                              [p.id]: {
                                ...edit,
                                durationDays: Number(e.target.value),
                              },
                            }))
                          }
                          className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-1.5 text-sm text-white"
                        />
                        <input
                          type="number"
                          min={0}
                          value={edit.price}
                          onChange={(e) =>
                            setPlanEdits((prev) => ({
                              ...prev,
                              [p.id]: {
                                ...edit,
                                price: Number(e.target.value),
                              },
                            }))
                          }
                          className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-1.5 text-sm text-white"
                        />
                        <button
                          type="button"
                          onClick={async () => {
                            try {
                              await ultraLoaderApi.savePlan(baseUrl, token, {
                                id: p.id,
                                name: edit.name.trim(),
                                durationDays: edit.durationDays,
                                price: edit.price,
                                active: p.active,
                              });
                              notify('success', `Saved plan: ${edit.name}`);
                              await loadAll();
                            } catch (err) {
                              notify(
                                'error',
                                err instanceof Error
                                  ? err.message
                                  : 'Save plan failed'
                              );
                            }
                          }}
                          className="rounded-lg bg-cyan-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-cyan-500"
                        >
                          Save
                        </button>
                        <button
                          type="button"
                          onClick={async () => {
                            try {
                              await ultraLoaderApi.setPlanStatus(
                                baseUrl,
                                token,
                                p.id,
                                !p.active
                              );
                              notify(
                                'success',
                                `Plan ${!p.active ? 'enabled' : 'disabled'}.`
                              );
                              await loadAll();
                            } catch (err) {
                              notify(
                                'error',
                                err instanceof Error
                                  ? err.message
                                  : 'Toggle plan failed'
                              );
                            }
                          }}
                          className={`rounded-lg px-3 py-1.5 text-xs font-semibold text-white ${
                            p.active
                              ? 'bg-rose-700 hover:bg-rose-600'
                              : 'bg-emerald-700 hover:bg-emerald-600'
                          }`}
                        >
                          {p.active ? 'Disable' : 'Enable'}
                        </button>
                      </div>
                    );
                  })}
                </div>

                <form
                  onSubmit={handleAddCustomPlan}
                  className="border-t border-slate-800 pt-4 space-y-3"
                >
                  <h3 className="text-sm font-semibold text-white">
                    Add Custom Duration Plan
                  </h3>
                  <div className="grid gap-3 sm:grid-cols-4">
                    <input
                      type="text"
                      value={newPlanName}
                      onChange={(e) => setNewPlanName(e.target.value)}
                      placeholder="Plan Name"
                      className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white placeholder:text-slate-500"
                    />
                    <input
                      type="number"
                      min={1}
                      value={newPlanDays}
                      onChange={(e) => setNewPlanDays(e.target.value)}
                      placeholder="Duration (Days)"
                      className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white placeholder:text-slate-500"
                    />
                    <input
                      type="number"
                      min={0}
                      value={newPlanPrice}
                      onChange={(e) => setNewPlanPrice(e.target.value)}
                      placeholder="Price ($)"
                      className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white placeholder:text-slate-500"
                    />
                    <button
                      type="submit"
                      className="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-semibold text-white hover:bg-emerald-500"
                    >
                      Add Plan
                    </button>
                  </div>
                </form>
              </div>

              <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-4">
                <h2 className="text-base font-semibold text-white">
                  Subadmin Custom Pricing Rates
                </h2>
                <form
                  onSubmit={handleSaveSubadminRate}
                  className="grid gap-3 sm:grid-cols-4 items-center"
                >
                  <select
                    value={rateSubadminId}
                    onChange={(e) => setRateSubadminId(e.target.value)}
                    className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                  >
                    {subadmins.map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.username} (${s.balance})
                      </option>
                    ))}
                  </select>
                  <select
                    value={ratePlanId}
                    onChange={(e) => setRatePlanId(e.target.value)}
                    className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                  >
                    {plans.map((p) => (
                      <option key={p.id} value={p.id}>
                        {p.name} (${p.price})
                      </option>
                    ))}
                  </select>
                  <input
                    type="number"
                    min={0}
                    value={ratePrice}
                    onChange={(e) => setRatePrice(e.target.value)}
                    placeholder="Custom Price ($)"
                    className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white placeholder:text-slate-500"
                  />
                  <button
                    type="submit"
                    className="rounded-lg bg-cyan-600 px-4 py-2 text-sm font-semibold text-white hover:bg-cyan-500"
                  >
                    Save Custom Rate
                  </button>
                </form>

                <label className="inline-flex items-center gap-2 text-xs text-slate-300">
                  <input
                    type="checkbox"
                    checked={rateActive}
                    onChange={(e) => setRateActive(e.target.checked)}
                  />
                  <span>Plan Enabled for Selected Subadmin</span>
                </label>

                <div className="space-y-2 pt-2">
                  {subadminRates.length === 0 ? (
                    <p className="text-xs text-slate-400">
                      No Subadmin custom overrides set.
                    </p>
                  ) : (
                    subadminRates.map((r) => (
                      <div
                        key={`${r.subadmin_id}-${r.plan_id}`}
                        className="flex flex-wrap items-center justify-between gap-2 rounded-lg border border-slate-800 bg-[#0B1424] px-4 py-3 text-xs text-slate-200"
                      >
                        <div>
                          Subadmin:{' '}
                          <span className="font-semibold">
                            {r.subadmin_username || r.subadmin_id}
                          </span>{' '}
                          · Plan:{' '}
                          <span className="font-semibold">
                            {r.plan_name || r.plan_id}
                          </span>{' '}
                          · Custom Price:{' '}
                          <span className="font-semibold text-cyan-300">
                            ${r.price}
                          </span>{' '}
                          · {r.active ? 'Enabled' : 'Disabled'}
                        </div>
                        <button
                          type="button"
                          onClick={async () => {
                            try {
                              await ultraLoaderApi.saveSubadminRate(
                                baseUrl,
                                token,
                                {
                                  subadminId: r.subadmin_id,
                                  planId: r.plan_id,
                                  remove: true,
                                }
                              );
                              notify(
                                'success',
                                'Reset subadmin rate to global price.'
                              );
                              await loadAll();
                            } catch (err) {
                              notify(
                                'error',
                                err instanceof Error
                                  ? err.message
                                  : 'Failed to reset rate'
                              );
                            }
                          }}
                          className="rounded-lg bg-rose-700 px-3 py-1 text-xs font-semibold text-white hover:bg-rose-600"
                        >
                          Reset to Global
                        </button>
                      </div>
                    ))
                  )}
                </div>
              </div>
            </div>
          )}

          {section === 'history' && (
            <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-4">
              <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => setHistoryTab('keys')}
                    className={`rounded-lg px-3.5 py-2 text-xs font-semibold ${
                      historyTab === 'keys'
                        ? 'bg-cyan-600 text-white'
                        : 'bg-slate-800 text-slate-300'
                    }`}
                  >
                    Key Purchase &amp; Upgrade History ({keyTx.length})
                  </button>
                  <button
                    type="button"
                    onClick={() => setHistoryTab('wallet')}
                    className={`rounded-lg px-3.5 py-2 text-xs font-semibold ${
                      historyTab === 'wallet'
                        ? 'bg-cyan-600 text-white'
                        : 'bg-slate-800 text-slate-300'
                    }`}
                  >
                    Wallet Ledger ({walletTx.length})
                  </button>
                </div>
                <input
                  type="text"
                  value={historySearch}
                  onChange={(e) => setHistorySearch(e.target.value)}
                  placeholder="Filter history..."
                  className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-1.5 text-sm text-white placeholder:text-slate-500"
                />
              </div>

              {historyTab === 'keys' ? (
                <div className="space-y-2.5">
                  {keyTx
                    .filter((t) => {
                      const q = historySearch.trim().toLowerCase();
                      if (!q) return true;
                      return (
                        t.key_hint.toLowerCase().includes(q) ||
                        t.action_type.toLowerCase().includes(q) ||
                        (t.owner_name ?? '').toLowerCase().includes(q) ||
                        (t.note ?? '').toLowerCase().includes(q)
                      );
                    })
                    .map((t, idx) => (
                      <div
                        key={`${t.key_hint}-${t.created_at}-${idx}`}
                        className="rounded-xl border border-slate-800 bg-[#0B1424] p-4 text-xs text-slate-300 space-y-1"
                      >
                        <div className="text-sm font-semibold text-white">
                          {t.action_type} · Key: {t.key_hint} · Owner:{' '}
                          {t.owner_name || t.owner_id}
                        </div>
                        <div>
                          Plan: {t.plan_name} (${t.plan_price}) · Prev Paid: $
                          {t.previous_paid_amount} · Charged: $
                          {t.charged_amount} · Total Paid: ${t.new_total_paid}
                        </div>
                        <div className="text-slate-400">
                          Expiry: {t.previous_expires_at || '-'} →{' '}
                          {t.new_expires_at} · {t.created_at}
                        </div>
                        {t.note && (
                          <div className="text-slate-400">{t.note}</div>
                        )}
                      </div>
                    ))}
                </div>
              ) : (
                <div className="space-y-2.5">
                  {walletTx
                    .filter((t) => {
                      const q = historySearch.trim().toLowerCase();
                      if (!q) return true;
                      return (
                        (t.username ?? '').toLowerCase().includes(q) ||
                        t.type.toLowerCase().includes(q) ||
                        (t.key_hint ?? '').toLowerCase().includes(q) ||
                        (t.note ?? '').toLowerCase().includes(q)
                      );
                    })
                    .map((t, idx) => (
                      <div
                        key={`${t.created_at}-${idx}`}
                        className="rounded-xl border border-slate-800 bg-[#0B1424] p-4 text-xs text-slate-300 space-y-1"
                      >
                        <div className="text-sm font-semibold text-white">
                          {t.username || t.subadmin_id} · {t.type} · ${t.amount}
                        </div>
                        <div>
                          Balance: ${t.balance_before || 0} → $
                          {t.balance_after || 0} · {t.created_at}
                        </div>
                        {(t.key_hint || t.note) && (
                          <div className="text-slate-400">
                            {t.key_hint ? `Key: ${t.key_hint} · ` : ''}
                            {t.note}
                          </div>
                        )}
                      </div>
                    ))}
                </div>
              )}
            </div>
          )}

          {section === 'updates' && (
            <form
              onSubmit={handleSaveUpdate}
              className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-4"
            >
              <h2 className="text-base font-semibold text-white">
                App Update Management
              </h2>
              <div className="grid gap-4 sm:grid-cols-2">
                <label className="block space-y-1">
                  <span className="text-xs text-slate-300">Version Code</span>
                  <input
                    type="number"
                    value={updateConfig.versionCode}
                    onChange={(e) =>
                      setUpdateConfig((p) => ({
                        ...p,
                        versionCode: Number(e.target.value),
                      }))
                    }
                    className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                  />
                </label>
                <label className="block space-y-1">
                  <span className="text-xs text-slate-300">Version Name</span>
                  <input
                    type="text"
                    value={updateConfig.versionName}
                    onChange={(e) =>
                      setUpdateConfig((p) => ({
                        ...p,
                        versionName: e.target.value,
                      }))
                    }
                    placeholder="e.g. 2.4.0"
                    className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                  />
                </label>
              </div>
              <label className="block space-y-1">
                <span className="text-xs text-slate-300">
                  GitHub Release APK URL
                </span>
                <input
                  type="url"
                  value={updateConfig.downloadUrl}
                  onChange={(e) =>
                    setUpdateConfig((p) => ({
                      ...p,
                      downloadUrl: e.target.value,
                    }))
                  }
                  className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                />
              </label>
              <label className="block space-y-1">
                <span className="text-xs text-slate-300">Update Message</span>
                <textarea
                  rows={4}
                  value={updateConfig.message}
                  onChange={(e) =>
                    setUpdateConfig((p) => ({ ...p, message: e.target.value }))
                  }
                  className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                />
              </label>
              <label className="inline-flex items-center gap-2 text-sm text-slate-200">
                <input
                  type="checkbox"
                  checked={updateConfig.forceUpdate}
                  onChange={(e) =>
                    setUpdateConfig((p) => ({
                      ...p,
                      forceUpdate: e.target.checked,
                    }))
                  }
                />
                <span>Force Update</span>
              </label>
              <div>
                <button
                  type="submit"
                  className="rounded-lg bg-cyan-600 px-5 py-2 text-sm font-semibold text-white hover:bg-cyan-500"
                >
                  Save Update
                </button>
              </div>
            </form>
          )}

          {section === 'flash' && (
            <form
              onSubmit={handleSaveFlash}
              className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-4"
            >
              <h2 className="text-base font-semibold text-white">
                Flash Pop-up Management
              </h2>
              <label className="inline-flex items-center gap-2 text-sm text-slate-200">
                <input
                  type="checkbox"
                  checked={flashConfig.active}
                  onChange={(e) =>
                    setFlashConfig((p) => ({ ...p, active: e.target.checked }))
                  }
                />
                <span>Enable Flash Pop-up</span>
              </label>
              <label className="block space-y-1">
                <span className="text-xs text-slate-300">
                  Flash Pop-up Title
                </span>
                <input
                  type="text"
                  value={flashConfig.title}
                  onChange={(e) =>
                    setFlashConfig((p) => ({ ...p, title: e.target.value }))
                  }
                  className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                />
              </label>
              <label className="block space-y-1">
                <span className="text-xs text-slate-300">
                  Flash Pop-up Message
                </span>
                <textarea
                  rows={4}
                  value={flashConfig.message}
                  onChange={(e) =>
                    setFlashConfig((p) => ({ ...p, message: e.target.value }))
                  }
                  className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                />
              </label>

              <div className="rounded-lg border border-slate-800 bg-[#0B1424] p-4 space-y-3">
                <div className="text-xs font-medium text-slate-300">
                  Optional File Upload (APK or ZIP → GitHub Releases)
                </div>
                <div className="flex flex-wrap items-center gap-3">
                  <input
                    type="file"
                    accept=".apk,.zip"
                    onChange={(e) => setFlashFile(e.target.files?.[0] ?? null)}
                    className="text-xs text-slate-300"
                  />
                  <button
                    type="button"
                    onClick={() => void handleUploadFlashFile()}
                    disabled={uploadingFlash}
                    className="inline-flex items-center gap-1.5 rounded-lg bg-slate-700 px-3.5 py-2 text-xs font-semibold text-white hover:bg-slate-600 disabled:opacity-50"
                  >
                    <Upload className="h-3.5 w-3.5" />
                    <span>
                      {uploadingFlash
                        ? 'Uploading...'
                        : 'Upload to GitHub Releases'}
                    </span>
                  </button>
                </div>
                <input
                  type="url"
                  value={flashConfig.fileUrl}
                  onChange={(e) =>
                    setFlashConfig((p) => ({ ...p, fileUrl: e.target.value }))
                  }
                  placeholder="Optional GitHub Releases APK/ZIP URL"
                  className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                />
                <input
                  type="text"
                  value={flashConfig.fileName}
                  onChange={(e) =>
                    setFlashConfig((p) => ({ ...p, fileName: e.target.value }))
                  }
                  placeholder="Optional File Name"
                  className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                />
              </div>

              <div className="flex flex-wrap gap-3">
                <button
                  type="submit"
                  className="rounded-lg bg-cyan-600 px-5 py-2 text-sm font-semibold text-white hover:bg-cyan-500"
                >
                  Save Flash Pop-up
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setFlashFile(null);
                    setFlashConfig((p) => ({
                      ...p,
                      fileUrl: '',
                      fileName: '',
                    }));
                    notify(
                      'success',
                      'File cleared. Click Save Flash Pop-up to apply.'
                    );
                  }}
                  className="rounded-lg bg-rose-700 px-4 py-2 text-sm font-semibold text-white hover:bg-rose-600"
                >
                  Remove File
                </button>
              </div>
            </form>
          )}

          {section === 'android' && (
            <div className="rounded-xl border border-slate-800 bg-[#10192B] p-6 space-y-4">
              <h2 className="text-base font-semibold text-white">
                Native Android Kotlin + Jetpack Compose Project
              </h2>
              <p className="text-sm text-slate-300 leading-relaxed">
                The complete Android Studio project is generated in{' '}
                <span className="font-mono text-cyan-300">android-app/</span>{' '}
                and wired to every real endpoint of{' '}
                <span className="font-mono text-cyan-300">{baseUrl}/api</span>.
                Because this AI Studio container runs Node.js 22 without JDK or
                the Android SDK, open{' '}
                <span className="font-mono text-cyan-300">android-app/</span> in
                Android Studio to build{' '}
                <span className="font-mono">assembleDebug</span> and signed
                release APKs.
              </p>
              <div className="rounded-lg border border-slate-800 bg-[#080E19] p-4 font-mono text-xs text-slate-300 space-y-1">
                <div>cd android-app</div>
                <div>./gradlew assembleDebug</div>
                <div>
                  # Output: app/build/outputs/apk/debug/app-debug.apk
                </div>
              </div>
            </div>
          )}
        </main>
      </div>

      {/* Confirmation dialog */}
      <ConfirmDialog
        open={Boolean(confirmState)}
        title={confirmState?.title ?? ''}
        message={confirmState?.message ?? ''}
        confirmLabel={confirmState?.confirmLabel ?? 'Confirm'}
        danger={confirmState?.danger}
        loading={confirmLoading}
        onConfirm={() => void runConfirm()}
        onCancel={() => setConfirmState(null)}
      />

      {/* Upgrade / Reset Key Modal */}
      {keyActionModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4">
          <form
            onSubmit={handleConfirmKeyAction}
            className="w-full max-w-md rounded-xl border border-slate-700 bg-[#11182B] p-6 space-y-4"
          >
            <h3 className="text-base font-semibold text-white">
              {keyActionModal.action === 'UPGRADE'
                ? 'Upgrade Key Plan'
                : 'Reset Key (Clears Device Bindings)'}
            </h3>
            <p className="text-xs font-mono text-cyan-300">
              {keyActionModal.keyHint}
            </p>
            <label className="block space-y-1">
              <span className="text-xs text-slate-300">
                Duration in Days (1–3650)
              </span>
              <input
                type="number"
                min={1}
                max={3650}
                value={keyActionModal.days}
                onChange={(e) =>
                  setKeyActionModal((prev) =>
                    prev ? { ...prev, days: Number(e.target.value) } : null
                  )
                }
                className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
              />
            </label>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setKeyActionModal(null)}
                className="rounded-lg border border-slate-700 px-4 py-2 text-sm text-slate-300"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="rounded-lg bg-cyan-600 px-4 py-2 text-sm font-semibold text-white hover:bg-cyan-500"
              >
                Confirm {keyActionModal.action === 'UPGRADE' ? 'Upgrade' : 'Reset'}
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Wallet Operation Modal */}
      {walletModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4">
          <form
            onSubmit={handleWalletSubmit}
            className="w-full max-w-md rounded-xl border border-slate-700 bg-[#11182B] p-6 space-y-4"
          >
            <h3 className="text-base font-semibold text-white">
              {walletModal.type === 'add'
                ? 'Add Balance'
                : walletModal.type === 'deduct'
                  ? 'Deduct Balance'
                  : 'Reset Balance'}{' '}
              — {walletModal.username}
            </h3>
            {walletModal.type !== 'reset' && (
              <label className="block space-y-1">
                <span className="text-xs text-slate-300">Amount (USD)</span>
                <input
                  type="number"
                  min={1}
                  step={1}
                  value={walletModal.amount}
                  onChange={(e) =>
                    setWalletModal((p) =>
                      p ? { ...p, amount: e.target.value } : null
                    )
                  }
                  className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                />
              </label>
            )}
            <label className="block space-y-1">
              <span className="text-xs text-slate-300">Note (optional)</span>
              <input
                type="text"
                value={walletModal.note}
                onChange={(e) =>
                  setWalletModal((p) =>
                    p ? { ...p, note: e.target.value } : null
                  )
                }
                className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
              />
            </label>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setWalletModal(null)}
                className="rounded-lg border border-slate-700 px-4 py-2 text-sm text-slate-300"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="rounded-lg bg-cyan-600 px-4 py-2 text-sm font-semibold text-white hover:bg-cyan-500"
              >
                Apply
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Subadmin Password Reset Modal */}
      {passwordModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4">
          <form
            onSubmit={handleResetPasswordSubmit}
            className="w-full max-w-md rounded-xl border border-slate-700 bg-[#11182B] p-6 space-y-4"
          >
            <h3 className="text-base font-semibold text-white">
              Reset Password — {passwordModal.username}
            </h3>
            <label className="block space-y-1">
              <span className="text-xs text-slate-300">
                New Password (8+ characters)
              </span>
              <input
                type="password"
                value={passwordModal.password}
                onChange={(e) =>
                  setPasswordModal((p) =>
                    p ? { ...p, password: e.target.value } : null
                  )
                }
                className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
              />
            </label>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setPasswordModal(null)}
                className="rounded-lg border border-slate-700 px-4 py-2 text-sm text-slate-300"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-500"
              >
                Update Password
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
