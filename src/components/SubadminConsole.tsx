import { FormEvent, useCallback, useEffect, useState } from 'react';
import {
  Check,
  Copy,
  History,
  KeyRound,
  LogOut,
  RefreshCw,
  Trash2,
  Wallet,
  X,
} from 'lucide-react';
import {
  ActivationKey,
  KeyTransaction,
  PricingPlan,
  PricingPreviewResponse,
  ultraLoaderApi,
  WalletTransaction,
} from '../api/ultraLoaderApi';
import { ConfirmDialog } from './ConfirmDialog';

interface SubadminConsoleProps {
  baseUrl: string;
  token: string;
  onLogout: () => void;
}

type SubTab = 'keys' | 'generate' | 'history';
type ValidityMode = 'plan' | 'duration' | 'expiry';

export function SubadminConsole({
  baseUrl,
  token,
  onLogout,
}: SubadminConsoleProps) {
  const [tab, setTab] = useState<SubTab>('keys');
  const [username, setUsername] = useState('');
  const [balance, setBalance] = useState(0);
  const [plans, setPlans] = useState<PricingPlan[]>([]);
  const [keys, setKeys] = useState<ActivationKey[]>([]);
  const [walletTx, setWalletTx] = useState<WalletTransaction[]>([]);
  const [keyTx, setKeyTx] = useState<KeyTransaction[]>([]);
  const [historyMode, setHistoryMode] = useState<'wallet' | 'keys'>('wallet');
  const [loading, setLoading] = useState(true);
  const [notice, setNotice] = useState<{
    type: 'success' | 'error';
    text: string;
  } | null>(null);

  // Generate form
  const [mode, setMode] = useState<ValidityMode>('plan');
  const [planId, setPlanId] = useState('');
  const [days, setDays] = useState(30);
  const [hours, setHours] = useState(0);
  const [minutes, setMinutes] = useState(0);
  const [expiryInput, setExpiryInput] = useState('');
  const [customSuffix, setCustomSuffix] = useState('');
  const [generatedOutput, setGeneratedOutput] = useState<string | null>(null);
  const [copiedKey, setCopiedKey] = useState<string | null>(null);

  // Upgrade / Reset Preview flow
  const [actionModal, setActionModal] = useState<{
    keyHint: string;
    action: 'UPGRADE' | 'RESET';
    days: number;
    preview: PricingPreviewResponse | null;
    previewError: string | null;
    loadingPreview: boolean;
  } | null>(null);

  const [deleteTarget, setDeleteTarget] = useState<string | null>(null);
  const [deleting, setDeleting] = useState(false);

  const loadAll = useCallback(async () => {
    setLoading(true);
    try {
      const [meRes, keysRes, wTxRes, kTxRes] = await Promise.all([
        ultraLoaderApi.getSubadminMe(baseUrl, token),
        ultraLoaderApi.getSubadminKeys(baseUrl, token),
        ultraLoaderApi.getSubadminWalletTransactions(baseUrl, token),
        ultraLoaderApi.getSubadminKeyTransactions(baseUrl, token),
      ]);
      setUsername(meRes.username);
      setBalance(meRes.balance);
      const fetchedPlans = meRes.plans ?? [];
      setPlans(fetchedPlans);
      setPlanId((prev) =>
        prev && fetchedPlans.some((p) => p.id === prev)
          ? prev
          : fetchedPlans[0]?.id ?? ''
      );
      setKeys(keysRes.keys ?? []);
      setWalletTx(wTxRes.transactions ?? []);
      setKeyTx(kTxRes.transactions ?? []);
    } catch (err) {
      setNotice({
        type: 'error',
        text: err instanceof Error ? err.message : 'Failed to load subadmin data',
      });
    } finally {
      setLoading(false);
    }
  }, [baseUrl, token]);

  useEffect(() => {
    void loadAll();
  }, [loadAll]);

  const handleCopy = async (key: string) => {
    try {
      await navigator.clipboard.writeText(key);
      setCopiedKey(key);
      setTimeout(() => setCopiedKey(null), 1800);
    } catch {
      setNotice({ type: 'error', text: 'Clipboard copy failed.' });
    }
  };

  const handleGenerate = async (e: FormEvent) => {
    e.preventDefault();
    try {
      let validityPayload: {
        planId?: string;
        durationMinutes?: number;
        expiresAt?: string;
      };
      if (mode === 'plan') {
        if (!planId) {
          setNotice({ type: 'error', text: 'Select a pricing plan.' });
          return;
        }
        validityPayload = { planId };
      } else if (mode === 'expiry') {
        const dt = new Date(expiryInput);
        if (!expiryInput || Number.isNaN(dt.getTime()) || dt <= new Date()) {
          setNotice({ type: 'error', text: 'Choose a valid future expiry.' });
          return;
        }
        validityPayload = { expiresAt: dt.toISOString() };
      } else {
        const total = days * 1440 + hours * 60 + minutes;
        if (
          !Number.isSafeInteger(total) ||
          total < 1 ||
          total > 3650 * 1440
        ) {
          setNotice({
            type: 'error',
            text: 'Validity must be 1 minute–3650 days.',
          });
          return;
        }
        validityPayload = { durationMinutes: total };
      }

      const res = await ultraLoaderApi.generateSubadminKey(baseUrl, token, {
        ...validityPayload,
        requestId: crypto.randomUUID(),
        customSuffix: customSuffix.trim() || undefined,
      });
      setGeneratedOutput(
        `${res.key}\nPlan: ${res.planName}\nExpires: ${res.expiresAt}\nCharged: $${res.charged}\nBalance Left: $${res.balanceAfter}`
      );
      setCustomSuffix('');
      setNotice({ type: 'success', text: 'Activation key purchased.' });
      await loadAll();
    } catch (err) {
      setNotice({
        type: 'error',
        text: err instanceof Error ? err.message : 'Key generation failed',
      });
    }
  };

  const handlePreviewPricing = async () => {
    if (!actionModal) return;
    if (
      !Number.isSafeInteger(actionModal.days) ||
      actionModal.days < 1 ||
      actionModal.days > 3650
    ) {
      setActionModal((p) =>
        p
          ? {
              ...p,
              preview: null,
              previewError: 'Enter whole days from 1 to 3650.',
            }
          : null
      );
      return;
    }
    const activePlans = plans.filter((p) => p.active);
    const matchedPlan = activePlans.find(
      (p) => p.durationDays === actionModal.days
    );
    setActionModal((p) =>
      p ? { ...p, loadingPreview: true, previewError: null } : null
    );
    try {
      const preview = await ultraLoaderApi.previewSubadminPricing(
        baseUrl,
        token,
        {
          key: actionModal.keyHint,
          action: actionModal.action,
          ...(matchedPlan
            ? { planId: matchedPlan.id }
            : { durationMinutes: actionModal.days * 1440 }),
        }
      );
      setActionModal((p) =>
        p ? { ...p, preview, loadingPreview: false } : null
      );
    } catch (err) {
      setActionModal((p) =>
        p
          ? {
              ...p,
              preview: null,
              loadingPreview: false,
              previewError:
                err instanceof Error ? err.message : 'Preview failed',
            }
          : null
      );
    }
  };

  const handleExecuteKeyAction = async () => {
    if (!actionModal) return;
    const activePlans = plans.filter((p) => p.active);
    const matchedPlan = activePlans.find(
      (p) => p.durationDays === actionModal.days
    );
    try {
      const res = await ultraLoaderApi.upgradeOrResetSubadminKey(
        baseUrl,
        token,
        actionModal.action,
        {
          key: actionModal.keyHint,
          requestId: crypto.randomUUID(),
          ...(matchedPlan
            ? { planId: matchedPlan.id }
            : { durationMinutes: actionModal.days * 1440 }),
        }
      );
      setActionModal(null);
      setNotice({
        type: 'success',
        text: `${actionModal.action === 'UPGRADE' ? 'Key upgraded' : 'Key reset'} — Charged: $${res.charged}, New Expiry: ${res.expiresAt}`,
      });
      await loadAll();
    } catch (err) {
      setNotice({
        type: 'error',
        text: err instanceof Error ? err.message : 'Operation failed',
      });
    }
  };

  return (
    <div className="min-h-screen bg-[#080E19] text-slate-100">
      <header className="border-b border-slate-800 bg-[#0D1526] px-6 py-4">
        <div className="mx-auto flex max-w-5xl flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-lg font-bold text-white">
              Subadmin Dashboard
            </h1>
            <p className="text-xs text-cyan-300">
              User: {username || '...'} · Available Balance: ${balance}
            </p>
          </div>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => void loadAll()}
              disabled={loading}
              className="inline-flex items-center gap-1.5 rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-xs font-medium text-slate-200 hover:bg-slate-800"
            >
              <RefreshCw
                className={`h-3.5 w-3.5 ${loading ? 'animate-spin' : ''}`}
              />
              <span>Refresh</span>
            </button>
            <button
              type="button"
              onClick={onLogout}
              className="inline-flex items-center gap-1.5 rounded-lg bg-rose-600/20 border border-rose-500/30 px-3 py-2 text-xs font-medium text-rose-300 hover:bg-rose-600/30"
            >
              <LogOut className="h-3.5 w-3.5" />
              <span>Logout</span>
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-5xl px-6 py-6 space-y-6">
        <div className="rounded-xl border border-slate-800 bg-[#10192B] p-4 text-xs text-slate-300">
          Server Pricing:{' '}
          {plans.length > 0
            ? plans.map((p) => `${p.name} $${p.price}`).join(' · ')
            : 'No plans'}
        </div>

        {notice && (
          <div
            role="status"
            className={`flex items-center justify-between rounded-xl border px-4 py-3 text-sm ${
              notice.type === 'success'
                ? 'border-emerald-500/40 bg-emerald-950/30 text-emerald-200'
                : 'border-rose-500/40 bg-rose-950/30 text-rose-200'
            }`}
          >
            <span>{notice.text}</span>
            <button
              type="button"
              onClick={() => setNotice(null)}
              aria-label="Dismiss"
            >
              <X className="h-4 w-4" />
            </button>
          </div>
        )}

        <nav className="flex flex-wrap gap-2">
          <button
            type="button"
            onClick={() => setTab('keys')}
            className={`inline-flex items-center gap-2 rounded-lg px-4 py-2 text-sm font-medium ${
              tab === 'keys'
                ? 'bg-indigo-600 text-white'
                : 'bg-[#10192B] text-slate-300 border border-slate-800'
            }`}
          >
            <KeyRound className="h-4 w-4" />
            <span>My Activation Keys ({keys.length})</span>
          </button>
          <button
            type="button"
            onClick={() => setTab('generate')}
            className={`inline-flex items-center gap-2 rounded-lg px-4 py-2 text-sm font-medium ${
              tab === 'generate'
                ? 'bg-indigo-600 text-white'
                : 'bg-[#10192B] text-slate-300 border border-slate-800'
            }`}
          >
            <Wallet className="h-4 w-4" />
            <span>Purchase &amp; Generate Key</span>
          </button>
          <button
            type="button"
            onClick={() => setTab('history')}
            className={`inline-flex items-center gap-2 rounded-lg px-4 py-2 text-sm font-medium ${
              tab === 'history'
                ? 'bg-indigo-600 text-white'
                : 'bg-[#10192B] text-slate-300 border border-slate-800'
            }`}
          >
            <History className="h-4 w-4" />
            <span>Financial &amp; Key History</span>
          </button>
        </nav>

        {tab === 'keys' && (
          <div className="space-y-3">
            {keys.length === 0 ? (
              <div className="rounded-xl border border-slate-800 bg-[#10192B] p-6 text-sm text-slate-400">
                No activation keys found.
              </div>
            ) : (
              keys.map((k) => (
                <div
                  key={k.key_hint}
                  className="rounded-xl border border-slate-800 bg-[#10192B] p-4 space-y-2.5"
                >
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <span className="font-mono text-sm font-semibold text-white">
                      {k.key_hint}
                    </span>
                    <span className="text-xs font-medium text-indigo-300">
                      {k.status}
                    </span>
                  </div>
                  <div className="text-xs text-slate-300">
                    Devices: {k.device_count}/{k.max_devices} · Paid: $
                    {k.paid_amount || 0} ({k.duration_days || 0}d)
                  </div>
                  <div className="text-xs text-slate-400">
                    Activated: {k.activated_at || 'Not yet'} · Expiry:{' '}
                    {k.expires_at}
                  </div>
                  <div className="flex flex-wrap gap-2 pt-1">
                    <button
                      type="button"
                      onClick={() => void handleCopy(k.key_hint)}
                      className="inline-flex items-center gap-1 rounded-lg bg-slate-700 px-3 py-1.5 text-xs font-semibold text-white"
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
                        setActionModal({
                          keyHint: k.key_hint,
                          action: 'UPGRADE',
                          days: 30,
                          preview: null,
                          previewError: null,
                          loadingPreview: false,
                        })
                      }
                      className="rounded-lg bg-indigo-600 px-3 py-1.5 text-xs font-semibold text-white"
                    >
                      Upgrade Plan
                    </button>
                    <button
                      type="button"
                      onClick={() =>
                        setActionModal({
                          keyHint: k.key_hint,
                          action: 'RESET',
                          days: 30,
                          preview: null,
                          previewError: null,
                          loadingPreview: false,
                        })
                      }
                      className="rounded-lg bg-amber-700 px-3 py-1.5 text-xs font-semibold text-white"
                    >
                      Paid Reset
                    </button>
                    <button
                      type="button"
                      onClick={async () => {
                        try {
                          await ultraLoaderApi.setSubadminKeyStatus(
                            baseUrl,
                            token,
                            k.key_hint,
                            true
                          );
                          await loadAll();
                        } catch (err) {
                          setNotice({
                            type: 'error',
                            text:
                              err instanceof Error
                                ? err.message
                                : 'Failed to disable key',
                          });
                        }
                      }}
                      className="rounded-lg bg-rose-700 px-3 py-1.5 text-xs font-semibold text-white"
                    >
                      Disable
                    </button>
                    <button
                      type="button"
                      onClick={async () => {
                        try {
                          await ultraLoaderApi.setSubadminKeyStatus(
                            baseUrl,
                            token,
                            k.key_hint,
                            false
                          );
                          await loadAll();
                        } catch (err) {
                          setNotice({
                            type: 'error',
                            text:
                              err instanceof Error
                                ? err.message
                                : 'Failed to enable key',
                          });
                        }
                      }}
                      className="rounded-lg bg-emerald-700 px-3 py-1.5 text-xs font-semibold text-white"
                    >
                      Enable
                    </button>
                    <button
                      type="button"
                      onClick={() => setDeleteTarget(k.key_hint)}
                      className="inline-flex items-center gap-1 rounded-lg bg-rose-900 px-3 py-1.5 text-xs font-semibold text-rose-100"
                    >
                      <Trash2 className="h-3.5 w-3.5" />
                      <span>Delete</span>
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        )}

        {tab === 'generate' && (
          <form
            onSubmit={handleGenerate}
            className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-4"
          >
            <h2 className="text-base font-semibold text-white">
              Generate New Activation Key
            </h2>
            <label className="block space-y-1">
              <span className="text-xs text-slate-300">Validity Mode</span>
              <select
                value={mode}
                onChange={(e) => setMode(e.target.value as ValidityMode)}
                className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
              >
                <option value="plan">Select Plan</option>
                <option value="duration">Custom Duration</option>
                <option value="expiry">Exact Expiry</option>
              </select>
            </label>

            {mode === 'plan' && (
              <label className="block space-y-1">
                <span className="text-xs text-slate-300">Plan</span>
                <select
                  value={planId}
                  onChange={(e) => setPlanId(e.target.value)}
                  className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                >
                  {plans.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.name} — ${p.price}
                    </option>
                  ))}
                </select>
              </label>
            )}

            {mode === 'duration' && (
              <div className="grid grid-cols-3 gap-2">
                <input
                  type="number"
                  min={0}
                  value={days}
                  onChange={(e) => setDays(Number(e.target.value))}
                  placeholder="Days"
                  className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                />
                <input
                  type="number"
                  min={0}
                  max={23}
                  value={hours}
                  onChange={(e) => setHours(Number(e.target.value))}
                  placeholder="Hours"
                  className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                />
                <input
                  type="number"
                  min={0}
                  max={59}
                  value={minutes}
                  onChange={(e) => setMinutes(Number(e.target.value))}
                  placeholder="Minutes"
                  className="rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
                />
              </div>
            )}

            {mode === 'expiry' && (
              <input
                type="datetime-local"
                value={expiryInput}
                onChange={(e) => setExpiryInput(e.target.value)}
                className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
              />
            )}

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
                className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
              />
            </label>

            <button
              type="submit"
              className="rounded-lg bg-indigo-600 px-5 py-2 text-sm font-semibold text-white hover:bg-indigo-500"
            >
              Purchase &amp; Generate Key
            </button>

            {generatedOutput && (
              <pre className="rounded-lg border border-indigo-500/30 bg-[#080E19] p-3 text-xs font-mono text-indigo-300 whitespace-pre-wrap">
                {generatedOutput}
              </pre>
            )}
          </form>
        )}

        {tab === 'history' && (
          <div className="rounded-xl border border-slate-800 bg-[#10192B] p-5 space-y-4">
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                onClick={() => setHistoryMode('wallet')}
                className={`rounded-lg px-3.5 py-2 text-xs font-semibold ${
                  historyMode === 'wallet'
                    ? 'bg-indigo-600 text-white'
                    : 'bg-slate-800 text-slate-300'
                }`}
              >
                Wallet History ({walletTx.length})
              </button>
              <button
                type="button"
                onClick={() => setHistoryMode('keys')}
                className={`rounded-lg px-3.5 py-2 text-xs font-semibold ${
                  historyMode === 'keys'
                    ? 'bg-indigo-600 text-white'
                    : 'bg-slate-800 text-slate-300'
                }`}
              >
                Key Purchase / Upgrade History ({keyTx.length})
              </button>
            </div>

            {historyMode === 'wallet' ? (
              <div className="space-y-2.5">
                {walletTx.length === 0 ? (
                  <p className="text-sm text-slate-400">No transactions.</p>
                ) : (
                  walletTx.map((t, idx) => (
                    <div
                      key={`${t.created_at}-${idx}`}
                      className="rounded-xl border border-slate-800 bg-[#0B1424] p-4 text-xs text-slate-300 space-y-1"
                    >
                      <div className="text-sm font-semibold text-white">
                        {t.type} · ${t.amount}
                      </div>
                      <div>
                        Bal: ${t.balance_before || 0} → $
                        {t.balance_after || 0} · {t.created_at}
                      </div>
                      {(t.key_hint || t.note) && (
                        <div className="text-slate-400">
                          {t.key_hint ? `Key: ${t.key_hint} · ` : ''}
                          {t.note}
                        </div>
                      )}
                    </div>
                  ))
                )}
              </div>
            ) : (
              <div className="space-y-2.5">
                {keyTx.length === 0 ? (
                  <p className="text-sm text-slate-400">No key transactions.</p>
                ) : (
                  keyTx.map((t, idx) => (
                    <div
                      key={`${t.key_hint}-${t.created_at}-${idx}`}
                      className="rounded-xl border border-slate-800 bg-[#0B1424] p-4 text-xs text-slate-300 space-y-1"
                    >
                      <div className="text-sm font-semibold text-white">
                        {t.action_type} · Key: {t.key_hint}
                      </div>
                      <div>
                        Plan: {t.plan_name} (${t.plan_price}) · Prev Paid: $
                        {t.previous_paid_amount} · Charged: ${t.charged_amount}{' '}
                        · Total Paid: ${t.new_total_paid}
                      </div>
                      <div className="text-slate-400">
                        {t.created_at} {t.note ? `— ${t.note}` : ''}
                      </div>
                    </div>
                  ))
                )}
              </div>
            )}
          </div>
        )}
      </main>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete Key"
        message={`Delete ${deleteTarget ?? ''} and its device records? Financial history is preserved.`}
        confirmLabel="Delete Key"
        danger
        loading={deleting}
        onCancel={() => setDeleteTarget(null)}
        onConfirm={async () => {
          if (!deleteTarget) return;
          setDeleting(true);
          try {
            await ultraLoaderApi.deleteSubadminKey(
              baseUrl,
              token,
              deleteTarget
            );
            setDeleteTarget(null);
            setNotice({ type: 'success', text: 'Key deleted.' });
            await loadAll();
          } catch (err) {
            setNotice({
              type: 'error',
              text: err instanceof Error ? err.message : 'Delete failed',
            });
          } finally {
            setDeleting(false);
          }
        }}
      />

      {actionModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4">
          <div className="w-full max-w-md rounded-xl border border-slate-700 bg-[#11182B] p-6 space-y-4">
            <h3 className="text-base font-semibold text-white">
              {actionModal.action === 'UPGRADE' ? 'Upgrade Key' : 'Paid Reset'}{' '}
              — {actionModal.keyHint}
            </h3>
            <label className="block space-y-1">
              <span className="text-xs text-slate-300">
                Duration Days (1–3650)
              </span>
              <input
                type="number"
                min={1}
                max={3650}
                value={actionModal.days}
                onChange={(e) =>
                  setActionModal((p) =>
                    p
                      ? {
                          ...p,
                          days: Number(e.target.value),
                          preview: null,
                          previewError: null,
                        }
                      : null
                  )
                }
                className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3 py-2 text-sm text-white"
              />
            </label>

            <button
              type="button"
              onClick={() => void handlePreviewPricing()}
              disabled={actionModal.loadingPreview}
              className="rounded-lg bg-slate-700 px-3.5 py-2 text-xs font-semibold text-white hover:bg-slate-600"
            >
              {actionModal.loadingPreview
                ? 'Checking Pricing...'
                : 'Preview Charge'}
            </button>

            {actionModal.previewError && (
              <p className="text-xs text-rose-300">
                {actionModal.previewError}
              </p>
            )}

            {actionModal.preview && (
              <div className="rounded-lg border border-slate-700 bg-[#080E19] p-3 text-xs text-slate-200 space-y-1">
                <div>Plan: {actionModal.preview.planName}</div>
                <div>Previously Paid: ${actionModal.preview.previouslyPaid}</div>
                <div>New Plan Price: ${actionModal.preview.planPrice}</div>
                <div>
                  Additional Charge: ${actionModal.preview.additionalCharge}
                </div>
                <div>
                  Available Balance: ${actionModal.preview.availableBalance}
                </div>
                {!actionModal.preview.sufficientBalance && (
                  <div className="text-rose-400 font-semibold">
                    Insufficient balance for this operation.
                  </div>
                )}
              </div>
            )}

            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setActionModal(null)}
                className="rounded-lg border border-slate-700 px-4 py-2 text-sm text-slate-300"
              >
                Cancel
              </button>
              <button
                type="button"
                disabled={
                  !actionModal.preview || !actionModal.preview.sufficientBalance
                }
                onClick={() => void handleExecuteKeyAction()}
                className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white disabled:opacity-40"
              >
                Confirm {actionModal.action === 'UPGRADE' ? 'Upgrade' : 'Reset'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
