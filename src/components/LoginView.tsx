import { FormEvent, useState } from 'react';
import {
  ArrowLeft,
  CheckCircle2,
  Eye,
  EyeOff,
  Globe,
  Lock,
  ShieldCheck,
  UserCheck,
} from 'lucide-react';
import {
  DEFAULT_BACKEND_BASE_URL,
  ultraLoaderApi,
  UserRole,
} from '../api/ultraLoaderApi';

interface LoginViewProps {
  baseUrl: string;
  onBaseUrlChange: (url: string) => void;
  onAuthenticated: (token: string, role: UserRole) => void;
}

type LoginMode = 'select' | 'admin' | 'subadmin';

export function LoginView({
  baseUrl,
  onBaseUrlChange,
  onAuthenticated,
}: LoginViewProps) {
  const [mode, setMode] = useState<LoginMode>('select');
  const [adminPassword, setAdminPassword] = useState('');
  const [subUsername, setSubUsername] = useState('');
  const [subPassword, setSubPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [panelCheck, setPanelCheck] = useState<{
    ok: boolean;
    message: string;
  } | null>(null);
  const [checkingPanel, setCheckingPanel] = useState(false);

  const handleCheckPanel = async () => {
    const clean = baseUrl.trim().replace(/\/+$/, '');
    if (!clean) {
      setPanelCheck({ ok: false, message: 'Enter a valid panel URL.' });
      return;
    }
    setCheckingPanel(true);
    setPanelCheck(null);
    try {
      const res = await fetch(clean, { method: 'GET' });
      setPanelCheck({
        ok: res.ok,
        message: res.ok
          ? `Connected to Ultra Loader Panel (HTTP ${res.status})`
          : `Panel responded with HTTP ${res.status}`,
      });
    } catch (err) {
      setPanelCheck({
        ok: false,
        message:
          err instanceof Error ? err.message : 'Unable to reach panel URL',
      });
    } finally {
      setCheckingPanel(false);
    }
  };

  const handleAdminSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!adminPassword.trim()) {
      setError('Enter your admin password.');
      return;
    }
    setLoading(true);
    setError(null);
    try {
      const res = await ultraLoaderApi.adminLogin(baseUrl, adminPassword);
      onAuthenticated(res.token, 'admin');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Admin login failed');
    } finally {
      setLoading(false);
    }
  };

  const handleSubadminSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!subUsername.trim()) {
      setError('Enter your subadmin username.');
      return;
    }
    if (!subPassword) {
      setError('Enter your subadmin password.');
      return;
    }
    setLoading(true);
    setError(null);
    try {
      const res = await ultraLoaderApi.subadminLogin(
        baseUrl,
        subUsername.trim(),
        subPassword
      );
      onAuthenticated(res.token, 'subadmin');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Subadmin login failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-[#080E19] px-4 py-10 text-slate-100">
      <div className="w-full max-w-md space-y-6">
        <div className="text-center space-y-2">
          <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-gradient-to-br from-cyan-500 to-indigo-600 text-white shadow-lg shadow-cyan-950/50">
            <ShieldCheck className="h-7 w-7" />
          </div>
          <h1 className="text-2xl font-bold tracking-tight text-white">
            ULTRA LOADER ADMIN
          </h1>
          <p className="text-sm text-slate-400">
            Online License, Dynamic Pricing &amp; Update Control Center
          </p>
        </div>

        <div className="rounded-2xl border border-slate-800 bg-[#10192B] p-6 shadow-xl space-y-5">
          {mode === 'select' && (
            <div className="space-y-4">
              <div className="space-y-1">
                <h2 className="text-base font-semibold text-white">
                  Select Login Role
                </h2>
                <p className="text-xs text-slate-400">
                  Authenticates directly against your Ultra Loader backend.
                </p>
              </div>

              <div className="grid gap-3">
                <button
                  type="button"
                  onClick={() => {
                    setError(null);
                    setShowPassword(false);
                    setMode('admin');
                  }}
                  className="flex items-center gap-3.5 rounded-xl border border-cyan-500/30 bg-[#0B1424] p-4 text-left transition hover:border-cyan-400/60 hover:bg-[#0E1A2E]"
                >
                  <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-cyan-500/15 text-cyan-400">
                    <Lock className="h-5 w-5" />
                  </div>
                  <div>
                    <div className="text-sm font-semibold text-white">
                      Admin Login
                    </div>
                    <div className="text-xs text-slate-400">
                      Full control over keys, devices, pricing, subadmins &amp;
                      updates
                    </div>
                  </div>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setError(null);
                    setShowPassword(false);
                    setMode('subadmin');
                  }}
                  className="flex items-center gap-3.5 rounded-xl border border-indigo-500/30 bg-[#0B1424] p-4 text-left transition hover:border-indigo-400/60 hover:bg-[#0E1A2E]"
                >
                  <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-indigo-500/15 text-indigo-400">
                    <UserCheck className="h-5 w-5" />
                  </div>
                  <div>
                    <div className="text-sm font-semibold text-white">
                      Subadmin Login
                    </div>
                    <div className="text-xs text-slate-400">
                      Wallet-scoped key generation, upgrades, resets &amp;
                      ledger
                    </div>
                  </div>
                </button>
              </div>
            </div>
          )}

          {mode === 'admin' && (
            <form onSubmit={handleAdminSubmit} className="space-y-4">
              <button
                type="button"
                onClick={() => {
                  setError(null);
                  setMode('select');
                }}
                className="inline-flex items-center gap-1.5 text-xs font-medium text-slate-400 hover:text-white"
              >
                <ArrowLeft className="h-3.5 w-3.5" />
                <span>Back to role selection</span>
              </button>

              <div>
                <h2 className="text-base font-semibold text-white">
                  Admin Sign In
                </h2>
                <p className="text-xs text-slate-400">
                  Validated via <span className="font-mono">/api/admin/login</span>
                </p>
              </div>

              <label className="block space-y-1.5">
                <span className="text-xs font-medium text-slate-300">
                  Admin Password
                </span>
                <div className="relative">
                  <input
                    type={showPassword ? 'text' : 'password'}
                    value={adminPassword}
                    onChange={(e) => setAdminPassword(e.target.value)}
                    placeholder="Enter admin password"
                    autoComplete="current-password"
                    className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3.5 py-2.5 pr-10 text-sm text-white placeholder:text-slate-500 focus:border-cyan-500 focus:outline-none"
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword((v) => !v)}
                    aria-label={showPassword ? 'Hide password' : 'Show password'}
                    className="absolute right-2.5 top-1/2 -translate-y-1/2 p-1 text-slate-400 hover:text-white"
                  >
                    {showPassword ? (
                      <EyeOff className="h-4 w-4" />
                    ) : (
                      <Eye className="h-4 w-4" />
                    )}
                  </button>
                </div>
              </label>

              {error && (
                <p
                  role="alert"
                  className="rounded-lg border border-rose-500/30 bg-rose-950/40 px-3 py-2 text-xs text-rose-300"
                >
                  {error}
                </p>
              )}

              <button
                type="submit"
                disabled={loading}
                className="w-full rounded-lg bg-cyan-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-cyan-500 disabled:opacity-50"
              >
                {loading ? 'Signing in...' : 'Sign in as Admin'}
              </button>
            </form>
          )}

          {mode === 'subadmin' && (
            <form onSubmit={handleSubadminSubmit} className="space-y-4">
              <button
                type="button"
                onClick={() => {
                  setError(null);
                  setMode('select');
                }}
                className="inline-flex items-center gap-1.5 text-xs font-medium text-slate-400 hover:text-white"
              >
                <ArrowLeft className="h-3.5 w-3.5" />
                <span>Back to role selection</span>
              </button>

              <div>
                <h2 className="text-base font-semibold text-white">
                  Subadmin Sign In
                </h2>
                <p className="text-xs text-slate-400">
                  Validated via{' '}
                  <span className="font-mono">/api/subadmin/login</span>
                </p>
              </div>

              <label className="block space-y-1.5">
                <span className="text-xs font-medium text-slate-300">
                  Username
                </span>
                <input
                  type="text"
                  value={subUsername}
                  onChange={(e) => setSubUsername(e.target.value)}
                  placeholder="Enter subadmin username"
                  autoComplete="username"
                  className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3.5 py-2.5 text-sm text-white placeholder:text-slate-500 focus:border-indigo-500 focus:outline-none"
                />
              </label>

              <label className="block space-y-1.5">
                <span className="text-xs font-medium text-slate-300">
                  Password
                </span>
                <div className="relative">
                  <input
                    type={showPassword ? 'text' : 'password'}
                    value={subPassword}
                    onChange={(e) => setSubPassword(e.target.value)}
                    placeholder="Enter subadmin password"
                    autoComplete="current-password"
                    className="w-full rounded-lg border border-slate-700 bg-[#080E19] px-3.5 py-2.5 pr-10 text-sm text-white placeholder:text-slate-500 focus:border-indigo-500 focus:outline-none"
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword((v) => !v)}
                    aria-label={showPassword ? 'Hide password' : 'Show password'}
                    className="absolute right-2.5 top-1/2 -translate-y-1/2 p-1 text-slate-400 hover:text-white"
                  >
                    {showPassword ? (
                      <EyeOff className="h-4 w-4" />
                    ) : (
                      <Eye className="h-4 w-4" />
                    )}
                  </button>
                </div>
              </label>

              {error && (
                <p
                  role="alert"
                  className="rounded-lg border border-rose-500/30 bg-rose-950/40 px-3 py-2 text-xs text-rose-300"
                >
                  {error}
                </p>
              )}

              <button
                type="submit"
                disabled={loading}
                className="w-full rounded-lg bg-indigo-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-indigo-500 disabled:opacity-50"
              >
                {loading ? 'Signing in...' : 'Sign in as Subadmin'}
              </button>
            </form>
          )}

          <div className="border-t border-slate-800 pt-4 space-y-2">
            <label className="block space-y-1">
              <span className="text-xs text-slate-400">Backend Panel URL</span>
              <input
                type="url"
                value={baseUrl}
                onChange={(e) => {
                  setPanelCheck(null);
                  onBaseUrlChange(e.target.value);
                }}
                placeholder={DEFAULT_BACKEND_BASE_URL}
                className="w-full rounded-lg border border-slate-800 bg-[#080E19] px-3 py-1.5 text-xs font-mono text-slate-300 focus:border-cyan-500 focus:outline-none"
              />
            </label>
            <div className="flex flex-wrap items-center gap-2">
              <button
                type="button"
                onClick={() => void handleCheckPanel()}
                disabled={checkingPanel}
                className="inline-flex items-center gap-1.5 rounded-lg border border-slate-700 bg-[#080E19] px-3 py-1.5 text-xs font-medium text-slate-200 hover:bg-slate-800 disabled:opacity-50"
              >
                <Globe className="h-3.5 w-3.5 text-cyan-400" />
                <span>
                  {checkingPanel ? 'Checking...' : 'Verify Panel Link'}
                </span>
              </button>
              {baseUrl.trim().replace(/\/+$/, '') !==
                DEFAULT_BACKEND_BASE_URL && (
                <button
                  type="button"
                  onClick={() => {
                    setPanelCheck(null);
                    onBaseUrlChange(DEFAULT_BACKEND_BASE_URL);
                  }}
                  className="text-xs text-cyan-400 hover:underline"
                >
                  Reset to Default Panel
                </button>
              )}
            </div>
            {panelCheck && (
              <div
                className={`flex items-center gap-1.5 text-xs ${
                  panelCheck.ok ? 'text-emerald-400' : 'text-rose-400'
                }`}
              >
                <CheckCircle2 className="h-3.5 w-3.5 shrink-0" />
                <span>{panelCheck.message}</span>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
