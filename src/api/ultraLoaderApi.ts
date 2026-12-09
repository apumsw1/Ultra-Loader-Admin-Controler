export const DEFAULT_BACKEND_BASE_URL =
  'https://ultra-loader.ultraloader.workers.dev';

export type UserRole = 'admin' | 'subadmin';

export interface LoginResponse {
  ok: boolean;
  token: string;
  error?: string;
  detail?: string;
}

export interface ActivationKey {
  key_hint: string;
  status: string;
  device_count: number;
  max_devices: number;
  paid_amount: number;
  duration_days: number;
  creator_type?: string;
  creator_username?: string | null;
  owner_id?: string;
  activated_at: string | null;
  expires_at: string;
}

export interface GenerateAdminKeyRequest {
  planId?: string;
  durationMinutes?: number;
  expiresAt?: string;
  maxDevices: number;
  customSuffix?: string;
  requestId: string;
}

export interface GenerateAdminKeyResponse {
  key: string;
  expiresAt: string;
  planName: string;
  planPrice: number;
}

export interface GenerateSubKeyRequest {
  planId?: string;
  durationMinutes?: number;
  expiresAt?: string;
  customSuffix?: string;
  requestId: string;
}

export interface GenerateSubKeyResponse {
  key: string;
  planName: string;
  expiresAt: string;
  charged: number;
  balanceAfter: number;
}

export interface ConnectedDevice {
  device_id: string;
  device_name?: string | null;
  device_model?: string | null;
  os_version?: string | null;
  app_version?: string | null;
  key_hint?: string | null;
  creator_type?: string;
  creator_username?: string | null;
  owner_id?: string;
  created_at?: string;
  last_seen?: string;
}

export interface SubadminItem {
  id: string;
  username: string;
  balance: number;
  total_keys: number;
  active: boolean;
}

export interface PricingPlan {
  id: string;
  name: string;
  durationDays: number;
  price: number;
  active: boolean;
}

export interface SubadminRate {
  subadmin_id: string;
  subadmin_username?: string | null;
  plan_id: string;
  plan_name?: string | null;
  price: number;
  active: boolean;
}

export interface PricingResponse {
  plans: PricingPlan[];
  subadminRates: SubadminRate[];
}

export interface WalletTransaction {
  username?: string | null;
  subadmin_id?: string;
  type: string;
  amount: number;
  balance_before?: number;
  balance_after?: number;
  created_at: string;
  key_hint?: string | null;
  note?: string;
}

export interface KeyTransaction {
  action_type: string;
  key_hint: string;
  owner_name?: string | null;
  owner_id?: string;
  plan_name: string;
  plan_price: number;
  previous_paid_amount: number;
  charged_amount: number;
  new_total_paid: number;
  previous_expires_at?: string | null;
  new_expires_at: string;
  created_at: string;
  note?: string;
}

export interface AppUpdateConfig {
  versionCode: number;
  versionName: string;
  downloadUrl: string;
  message: string;
  forceUpdate: boolean;
}

export interface FlashConfig {
  active: boolean;
  title: string;
  message: string;
  fileUrl: string;
  fileName: string;
}

export interface SubadminProfileResponse {
  username: string;
  balance: number;
  plans: PricingPlan[];
}

export interface PricingPreviewResponse {
  sufficientBalance: boolean;
  additionalCharge: number;
  planName: string;
  planPrice: number;
  previouslyPaid: number;
  availableBalance: number;
}

export interface KeyMutationResponse {
  charged: number;
  expiresAt: string;
}

function buildApiUrl(baseUrl: string, path: string): string {
  const cleanBase = baseUrl.trim().replace(/\/+$/, '');
  const cleanPath = path.startsWith('/') ? path : `/${path}`;
  return `${cleanBase}/api${cleanPath}`;
}

async function apiRequest<T>(
  baseUrl: string,
  path: string,
  options: {
    method?: 'GET' | 'POST';
    token?: string;
    body?: unknown;
  } = {}
): Promise<T> {
  const { method = 'GET', token, body } = options;
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
  };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(buildApiUrl(baseUrl, path), {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  const raw = await response.text();
  let parsed: Record<string, unknown> | null = null;
  try {
    parsed = raw ? (JSON.parse(raw) as Record<string, unknown>) : {};
  } catch {
    throw new Error(`Invalid server response (HTTP ${response.status})`);
  }

  if (!response.ok) {
    const errText =
      typeof parsed?.detail === 'string' && typeof parsed?.error === 'string'
        ? `${parsed.error}: ${parsed.detail}`
        : typeof parsed?.error === 'string'
          ? parsed.error
          : typeof parsed?.detail === 'string'
            ? parsed.detail
            : `Request failed (HTTP ${response.status})`;
    throw new Error(errText);
  }

  return parsed as T;
}

export const ultraLoaderApi = {
  async adminLogin(baseUrl: string, password: string): Promise<LoginResponse> {
    const res = await apiRequest<LoginResponse>(baseUrl, '/admin/login', {
      method: 'POST',
      body: { password },
    });
    if (!res.ok || !res.token) {
      throw new Error(res.error || res.detail || 'Admin login failed');
    }
    return res;
  },

  async subadminLogin(
    baseUrl: string,
    username: string,
    password: string
  ): Promise<LoginResponse> {
    const res = await apiRequest<LoginResponse>(baseUrl, '/subadmin/login', {
      method: 'POST',
      body: { username, password },
    });
    if (!res.ok || !res.token) {
      throw new Error(res.error || res.detail || 'Subadmin login failed');
    }
    return res;
  },

  // Admin keys
  getAdminKeys: (baseUrl: string, token: string) =>
    apiRequest<{ keys: ActivationKey[] }>(baseUrl, '/admin/keys', { token }),

  generateAdminKey: (
    baseUrl: string,
    token: string,
    body: GenerateAdminKeyRequest
  ) =>
    apiRequest<GenerateAdminKeyResponse>(baseUrl, '/admin/keys/generate', {
      method: 'POST',
      token,
      body,
    }),

  setAdminKeyStatus: (
    baseUrl: string,
    token: string,
    key: string,
    revoked: boolean
  ) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/admin/keys/status', {
      method: 'POST',
      token,
      body: { key, revoked },
    }),

  upgradeOrResetAdminKey: (
    baseUrl: string,
    token: string,
    action: 'UPGRADE' | 'RESET',
    body: { key: string; requestId: string; planId?: string; durationMinutes?: number }
  ) =>
    apiRequest<KeyMutationResponse>(
      baseUrl,
      action === 'UPGRADE' ? '/admin/keys/upgrade' : '/admin/keys/reset',
      { method: 'POST', token, body }
    ),

  deleteAdminKey: (baseUrl: string, token: string, key: string) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/admin/keys/delete', {
      method: 'POST',
      token,
      body: { key },
    }),

  // Devices
  getDevices: (baseUrl: string, token: string) =>
    apiRequest<{ devices: ConnectedDevice[] }>(baseUrl, '/admin/devices', {
      token,
    }),

  // Subadmins
  getSubadmins: (baseUrl: string, token: string) =>
    apiRequest<{ subadmins: SubadminItem[] }>(baseUrl, '/admin/subadmins', {
      token,
    }),

  createSubadmin: (
    baseUrl: string,
    token: string,
    username: string,
    password: string
  ) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/admin/subadmins', {
      method: 'POST',
      token,
      body: { username, password },
    }),

  updateSubadminBalance: (
    baseUrl: string,
    token: string,
    body: {
      subadminId: string;
      type: 'add' | 'deduct' | 'reset';
      amount: number;
      note: string;
      requestId: string;
    }
  ) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/admin/subadmins/balance', {
      method: 'POST',
      token,
      body,
    }),

  resetSubadminPassword: (
    baseUrl: string,
    token: string,
    subadminId: string,
    password: string
  ) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/admin/subadmins/password', {
      method: 'POST',
      token,
      body: { subadminId, password },
    }),

  setSubadminStatus: (
    baseUrl: string,
    token: string,
    subadminId: string,
    active: boolean
  ) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/admin/subadmins/status', {
      method: 'POST',
      token,
      body: { subadminId, active },
    }),

  deleteSubadmin: (baseUrl: string, token: string, subadminId: string) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/admin/subadmins/delete', {
      method: 'POST',
      token,
      body: { subadminId },
    }),

  // Pricing
  getAdminPricing: (baseUrl: string, token: string) =>
    apiRequest<PricingResponse>(baseUrl, '/admin/pricing', { token }),

  savePlan: (
    baseUrl: string,
    token: string,
    body: {
      id?: string;
      name: string;
      durationDays: number;
      price: number;
      active: boolean;
    }
  ) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/admin/pricing/plan', {
      method: 'POST',
      token,
      body,
    }),

  setPlanStatus: (
    baseUrl: string,
    token: string,
    id: string,
    active: boolean
  ) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/admin/pricing/plan/status', {
      method: 'POST',
      token,
      body: { id, active },
    }),

  saveSubadminRate: (
    baseUrl: string,
    token: string,
    body: {
      subadminId: string;
      planId: string;
      price?: number;
      active?: boolean;
      remove?: boolean;
    }
  ) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/admin/pricing/subadmin', {
      method: 'POST',
      token,
      body,
    }),

  // Admin History
  getAdminWalletTransactions: (
    baseUrl: string,
    token: string,
    subadminId?: string
  ) =>
    apiRequest<{ transactions: WalletTransaction[] }>(
      baseUrl,
      subadminId
        ? `/admin/wallet/transactions?subadminId=${encodeURIComponent(subadminId)}`
        : '/admin/wallet/transactions',
      { token }
    ),

  getAdminKeyTransactions: (baseUrl: string, token: string) =>
    apiRequest<{ transactions: KeyTransaction[] }>(
      baseUrl,
      '/admin/key-transactions',
      { token }
    ),

  // App Update
  getAdminUpdate: (baseUrl: string, token: string) =>
    apiRequest<AppUpdateConfig>(baseUrl, '/admin/update', { token }),

  saveAdminUpdate: (
    baseUrl: string,
    token: string,
    body: AppUpdateConfig
  ) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/admin/update', {
      method: 'POST',
      token,
      body,
    }),

  // Flash Pop-up
  getAdminFlash: (baseUrl: string, token: string) =>
    apiRequest<FlashConfig>(baseUrl, '/admin/flash', { token }),

  saveAdminFlash: (baseUrl: string, token: string, body: FlashConfig) =>
    apiRequest<FlashConfig>(baseUrl, '/admin/flash', {
      method: 'POST',
      token,
      body,
    }),

  async uploadFlashFile(
    baseUrl: string,
    token: string,
    file: File
  ): Promise<{ fileUrl: string; fileName: string }> {
    const form = new FormData();
    form.append('file', file);
    const response = await fetch(buildApiUrl(baseUrl, '/admin/flash/upload'), {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${token}`,
      },
      body: form,
    });
    const data = (await response.json()) as {
      fileUrl?: string;
      fileName?: string;
      error?: string;
      detail?: string;
    };
    if (!response.ok) {
      throw new Error(
        data.detail ? `${data.error}: ${data.detail}` : data.error || 'Upload failed'
      );
    }
    return {
      fileUrl: data.fileUrl ?? '',
      fileName: data.fileName ?? '',
    };
  },

  // Subadmin endpoints
  getSubadminMe: (baseUrl: string, token: string) =>
    apiRequest<SubadminProfileResponse>(baseUrl, '/subadmin/me', { token }),

  getSubadminKeys: (baseUrl: string, token: string) =>
    apiRequest<{ keys: ActivationKey[] }>(baseUrl, '/subadmin/keys', { token }),

  generateSubadminKey: (
    baseUrl: string,
    token: string,
    body: GenerateSubKeyRequest
  ) =>
    apiRequest<GenerateSubKeyResponse>(baseUrl, '/subadmin/keys/generate', {
      method: 'POST',
      token,
      body,
    }),

  previewSubadminPricing: (
    baseUrl: string,
    token: string,
    params: {
      key: string;
      action: 'UPGRADE' | 'RESET';
      planId?: string;
      durationMinutes?: number;
    }
  ) => {
    const query = new URLSearchParams({
      key: params.key,
      action: params.action,
    });
    if (params.planId) {
      query.set('planId', params.planId);
    } else if (params.durationMinutes !== undefined) {
      query.set('durationMinutes', String(params.durationMinutes));
    }
    return apiRequest<PricingPreviewResponse>(
      baseUrl,
      `/subadmin/pricing/preview?${query.toString()}`,
      { token }
    );
  },

  upgradeOrResetSubadminKey: (
    baseUrl: string,
    token: string,
    action: 'UPGRADE' | 'RESET',
    body: { key: string; requestId: string; planId?: string; durationMinutes?: number }
  ) =>
    apiRequest<KeyMutationResponse>(
      baseUrl,
      action === 'UPGRADE' ? '/subadmin/keys/upgrade' : '/subadmin/keys/reset',
      { method: 'POST', token, body }
    ),

  setSubadminKeyStatus: (
    baseUrl: string,
    token: string,
    key: string,
    revoked: boolean
  ) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/subadmin/keys/status', {
      method: 'POST',
      token,
      body: { key, revoked },
    }),

  deleteSubadminKey: (baseUrl: string, token: string, key: string) =>
    apiRequest<{ ok?: boolean }>(baseUrl, '/subadmin/keys/delete', {
      method: 'POST',
      token,
      body: { key },
    }),

  getSubadminWalletTransactions: (baseUrl: string, token: string) =>
    apiRequest<{ transactions: WalletTransaction[] }>(
      baseUrl,
      '/subadmin/wallet/transactions',
      { token }
    ),

  getSubadminKeyTransactions: (baseUrl: string, token: string) =>
    apiRequest<{ transactions: KeyTransaction[] }>(
      baseUrl,
      '/subadmin/key-transactions',
      { token }
    ),
};
