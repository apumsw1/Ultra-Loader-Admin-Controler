import { useState } from 'react';
import { DEFAULT_BACKEND_BASE_URL, UserRole } from './api/ultraLoaderApi';
import { AdminConsole } from './components/AdminConsole';
import { LoginView } from './components/LoginView';
import { SubadminConsole } from './components/SubadminConsole';

const SESSION_TOKEN_KEY = 'ul_token';
const SESSION_ROLE_KEY = 'ul_role';
export function App() {
  const baseUrl = DEFAULT_BACKEND_BASE_URL;

  const [token, setToken] = useState<string>(() => {
    return sessionStorage.getItem(SESSION_TOKEN_KEY) || '';
  });

  const [role, setRole] = useState<UserRole | ''>(() => {
    const saved = sessionStorage.getItem(SESSION_ROLE_KEY);
    return saved === 'admin' || saved === 'subadmin' ? saved : '';
  });

  const handleAuthenticated = (nextToken: string, nextRole: UserRole) => {
    sessionStorage.setItem(SESSION_TOKEN_KEY, nextToken);
    sessionStorage.setItem(SESSION_ROLE_KEY, nextRole);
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
