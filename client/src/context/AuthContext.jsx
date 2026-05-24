import { createContext, useCallback, useContext, useMemo, useState } from 'react';
import { authApi, parseJwt } from '../api/client';

const TOKEN_KEY = 'otp_token';
const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setTokenState] = useState(() => localStorage.getItem(TOKEN_KEY));

  const setToken = useCallback((value) => {
    if (value) {
      localStorage.setItem(TOKEN_KEY, value);
    } else {
      localStorage.removeItem(TOKEN_KEY);
    }
    setTokenState(value);
  }, []);

  const claims = useMemo(() => {
    if (!token) return null;
    const parsed = parseJwt(token);
    if (!parsed) return null;
    if (parsed.exp && parsed.exp * 1000 < Date.now()) return null;
    return parsed;
  }, [token]);

  const user = claims
    ? { login: claims.sub, role: claims.role }
    : null;

  const login = async (loginValue, password) => {
    const data = await authApi.login({ login: loginValue, password });
    setToken(data.token);
    return data;
  };

  const register = async (loginValue, password, role) => {
    const data = await authApi.register({ login: loginValue, password, role });
    setToken(data.token);
    return data;
  };

  const logout = () => setToken(null);

  const value = {
    token: claims ? token : null,
    user,
    isAdmin: user?.role === 'ADMIN',
    login,
    register,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
