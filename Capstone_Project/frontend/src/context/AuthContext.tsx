import React, { createContext, useContext, useEffect, useState } from 'react';
import { api } from '../lib/api';
import type { ApiResponse, AuthTokenResponse, AuthUser, Role } from '../types';

interface AuthContextValue {
  user: AuthUser | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<AuthUser>;
  register: (payload: {
    fullName: string; email: string; password: string; role: Role; department?: string; phone?: string;
  }) => Promise<AuthUser>;
  logout: () => Promise<void>;
  hasRole: (...roles: Role[]) => boolean;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('upms_access_token');
    const cached = localStorage.getItem('upms_user');
    if (token && cached) {
      try {
        setUser(JSON.parse(cached));
      } catch {
        localStorage.removeItem('upms_user');
      }
      api.get<ApiResponse<AuthUser>>('/auth/me')
        .then((res) => {
          setUser(res.data.data);
          localStorage.setItem('upms_user', JSON.stringify(res.data.data));
        })
        .catch(() => {
          localStorage.removeItem('upms_access_token');
          localStorage.removeItem('upms_refresh_token');
          localStorage.removeItem('upms_user');
          setUser(null);
        })
        .finally(() => setLoading(false));
    } else {
      setLoading(false);
    }
  }, []);

  const persist = (data: AuthTokenResponse) => {
    localStorage.setItem('upms_access_token', data.accessToken);
    localStorage.setItem('upms_refresh_token', data.refreshToken);
    localStorage.setItem('upms_user', JSON.stringify(data.user));
    setUser(data.user);
    return data.user;
  };

  const login = async (email: string, password: string) => {
    const res = await api.post<ApiResponse<AuthTokenResponse>>('/auth/login', { email, password });
    return persist(res.data.data);
  };

  const register = async (payload: {
    fullName: string; email: string; password: string; role: Role; department?: string; phone?: string;
  }) => {
    const res = await api.post<ApiResponse<AuthTokenResponse>>('/auth/register', payload);
    return persist(res.data.data);
  };

  const logout = async () => {
    try {
      const refreshToken = localStorage.getItem('upms_refresh_token');
      await api.post('/auth/logout', { refreshToken });
    } catch { /* ignore */ }
    localStorage.removeItem('upms_access_token');
    localStorage.removeItem('upms_refresh_token');
    localStorage.removeItem('upms_user');
    setUser(null);
  };

  const hasRole = (...roles: Role[]) => !!user && roles.includes(user.role);

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout, hasRole }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
