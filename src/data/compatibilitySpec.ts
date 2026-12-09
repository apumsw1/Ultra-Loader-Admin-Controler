export type HttpMethod = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';

export interface ModuleSpec {
  id: string;
  title: string;
  section: string;
  requiredCapabilities: string[];
  roleScope: 'Admin & Sub Admin' | 'Admin Only' | 'Permission-Gated';
  endpointPath: string;
  httpMethod: HttpMethod;
  backendSupported: 'unknown' | 'supported' | 'unsupported';
  notes: string;
}

export const INITIAL_MODULE_SPECS: ModuleSpec[] = [
  {
    id: 'auth',
    title: 'Authentication & Session Verification',
    section: 'Screens 3 & 4',
    requiredCapabilities: [
      'Admin login (username/email + password)',
      'Sub Admin login with role & permission claims',
      'Token refresh / session verification & logout',
      'Forgot password (if supported by backend)',
    ],
    roleScope: 'Admin & Sub Admin',
    endpointPath: '',
    httpMethod: 'POST',
    backendSupported: 'unknown',
    notes: '',
  },
  {
    id: 'dashboard',
    title: 'Dashboard Statistics',
    section: 'Section 5',
    requiredCapabilities: [
      'Total, Active, Revoked, Expired activation keys',
      'Total Sub Admins & Active Users counts',
    ],
    roleScope: 'Permission-Gated',
    endpointPath: '',
    httpMethod: 'GET',
    backendSupported: 'unknown',
    notes: '',
  },
  {
    id: 'activation-keys',
    title: 'Activation Key Management',
    section: 'Section 6',
    requiredCapabilities: [
      'Generate key, set expiration & validity duration',
      'Assign user & device limit (if supported)',
      'Activate, revoke, delete, search, filter keys',
    ],
    roleScope: 'Permission-Gated',
    endpointPath: '',
    httpMethod: 'GET',
    backendSupported: 'unknown',
    notes: '',
  },
  {
    id: 'key-history',
    title: 'Activation Key History',
    section: 'Section 7',
    requiredCapabilities: [
      'Creation/expiration dates, creator, assigned user',
      'Activation & revocation status with pagination',
    ],
    roleScope: 'Permission-Gated',
    endpointPath: '',
    httpMethod: 'GET',
    backendSupported: 'unknown',
    notes: '',
  },
  {
    id: 'sub-admins',
    title: 'Sub Admin Management',
    section: 'Section 8',
    requiredCapabilities: [
      'Create, edit, activate, disable, delete Sub Admins',
      'Assign server-enforced permissions & reset password',
    ],
    roleScope: 'Admin Only',
    endpointPath: '',
    httpMethod: 'GET',
    backendSupported: 'unknown',
    notes: '',
  },
  {
    id: 'sub-admin-history',
    title: 'Sub Admin History',
    section: 'Section 9',
    requiredCapabilities: [
      'Sub Admin actions, keys created/revoked/deleted',
      'Timestamps, status, search & pagination',
    ],
    roleScope: 'Permission-Gated',
    endpointPath: '',
    httpMethod: 'GET',
    backendSupported: 'unknown',
    notes: '',
  },
  {
    id: 'app-updates',
    title: 'App Update Management',
    section: 'Section 10',
    requiredCapabilities: [
      'Current/latest version name & code, release notes',
      'Upload or publish URL, force/optional flag, disable, history',
    ],
    roleScope: 'Admin Only',
    endpointPath: '',
    httpMethod: 'GET',
    backendSupported: 'unknown',
    notes: '',
  },
  {
    id: 'flash-messages',
    title: 'Flash Message Management',
    section: 'Section 11',
    requiredCapabilities: [
      'Create, edit, delete, publish, disable messages',
      'Types (Information, Announcement, Warning, Important Notice)',
    ],
    roleScope: 'Admin Only',
    endpointPath: '',
    httpMethod: 'GET',
    backendSupported: 'unknown',
    notes: '',
  },
  {
    id: 'users',
    title: 'User Management',
    section: 'Section 12',
    requiredCapabilities: [
      'User list, search, details, account & activation status',
      'Suspend & reactivate accounts without exposing secrets',
    ],
    roleScope: 'Permission-Gated',
    endpointPath: '',
    httpMethod: 'GET',
    backendSupported: 'unknown',
    notes: '',
  },
  {
    id: 'devices',
    title: 'Device Management',
    section: 'Section 13',
    requiredCapabilities: [
      'Registered devices, identifier, user, activation status',
      'Device limit, revocation & device history',
    ],
    roleScope: 'Permission-Gated',
    endpointPath: '',
    httpMethod: 'GET',
    backendSupported: 'unknown',
    notes: '',
  },
  {
    id: 'licenses',
    title: 'License Management',
    section: 'Section 14',
    requiredCapabilities: [
      'License list, status, activation/expiration dates',
      'Revocation, renewal (if supported) & license history',
    ],
    roleScope: 'Permission-Gated',
    endpointPath: '',
    httpMethod: 'GET',
    backendSupported: 'unknown',
    notes: '',
  },
  {
    id: 'notifications',
    title: 'Notifications & Activity Logs',
    section: 'Sections 5 & 15',
    requiredCapabilities: [
      'Admin/Sub Admin notifications feed',
      'System activity logs & session audit trail',
    ],
    roleScope: 'Admin & Sub Admin',
    endpointPath: '',
    httpMethod: 'GET',
    backendSupported: 'unknown',
    notes: '',
  },
];
