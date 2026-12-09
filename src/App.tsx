import { useState } from 'react';
import { DEFAULT_BACKEND_BASE_URL, UserRole } from './api/ultraLoaderApi';
import { AdminConsole } from './components/AdminConsole';
import { LoginView } from './components/LoginView';
import { SubadminConsole } from './components/SubadminConsole';

const SESSION_TOKEN_KEY = 'ul_token';
const SESSION_ROLE_KEY = 'ul_role';
const SESSION_URL_KEY = 'ul_base_url';

export function App() {
  const [baseUrl, setBaseUrl] = useState<string>(() => {
    return sessionStorage.getItem(SESSION_URL_KEY) || DEFAULT_BACKEND_BASE_URL;
  });

  const [token, setToken] = useState<string>(() => {
    return sessionStorage.getItem(SESSION_TOKEN_KEY) || '';
  });

  const [role, setRole] = useState<UserRole | ''>(() => {
    const saved = sessionStorage.getItem(SESSION_ROLE_KEY);
    return saved === 'admin' || saved === 'subadmin' ? saved : '';
  });

  const handleBaseUrlChange = (nextUrl: string) => {
    setBaseUrl(nextUrl);
    sessionStorage.setItem(SESSION_URL_KEY, nextUrl);
  };

  const handleAuthenticated = (nextToken: string, nextRole: UserRole) => {
    sessionStorage.setItem(SESSION_TOKEN_KEY, nextToken);
    sessionStorage.setItem(SESSION_ROLE_KEY, nextRole);
    sessionStorage.setItem(SESSION_URL_KEY, baseUrl);
    setToken(nextToken);
    setRole(nextRole);
  };

  const handleLogout = () => {
    sessionStorage.removeItem(SESSION_TOKEN_KEY);
    sessionStorage.removeItem(SESSION_ROLE_KEY);
    setToken('');
    setRole('');
  };

  if (!token || !role) {
    return (
      <LoginView
        baseUrl={baseUrl}
        onBaseUrlChange={handleBaseUrlChange}
        onAuthenticated={handleAuthenticated}
      />
    );
  }

  if (role === 'admin') {
    return (
      <AdminConsole baseUrl={baseUrl} token={token} onLogout={handleLogout} />
    );
  }

  return (
    <SubadminConsole baseUrl={baseUrl} token={token} onLogout={handleLogout} />
  );
}

export default App;
