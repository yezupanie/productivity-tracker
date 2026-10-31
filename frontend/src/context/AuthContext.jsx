import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { setUnauthorizedHandler, tokenStorage } from '../api/apiClient.js';
import * as authApi from '../api/auth.js';

const AuthContext = createContext(null);

function isExpired(token) {
  try {
    const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
    return payload.exp ? payload.exp * 1000 < Date.now() : false;
  } catch {
    return true;
  }
}

function readInitialToken() {
  const token = tokenStorage.get();
  if (token && isExpired(token)) {
    tokenStorage.clear();
    return null;
  }
  return token;
}

export function AuthProvider({ children }) {
  const [token, setToken] = useState(readInitialToken);

  const logout = useCallback(() => {
    tokenStorage.clear();
    setToken(null);
  }, []);

  const login = useCallback(async (username, password) => {
    const data = await authApi.login(username, password);
    tokenStorage.set(data.token);
    setToken(data.token);
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      try {
        sessionStorage.setItem('pt_session_expired', '1');
      } catch {
        // brak dostępu do sessionStorage: komunikat zostanie pominięty
      }
      logout();
    });
  }, [logout]);

  const value = useMemo(
    () => ({ token, isAuthenticated: !!token, login, logout, register: authApi.register }),
    [token, login, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}