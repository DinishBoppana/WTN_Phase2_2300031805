import axios, { AxiosError } from 'axios';
import type { ApiResponse } from '../types';

const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api/v1';

export const api = axios.create({
  baseURL: API_BASE,
  timeout: 20000,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('upms_access_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError<ApiResponse<unknown>>) => {
    const original = error.config as (typeof error.config & { _retry?: boolean });
    if (error.response?.status === 401 && original && !original._retry && !original.url?.includes('/auth/login')) {
      const refreshToken = localStorage.getItem('upms_refresh_token');
      if (refreshToken) {
        original._retry = true;
        try {
          const res = await axios.post(`${API_BASE}/auth/refresh`, { refreshToken });
          const { accessToken, refreshToken: newRefresh } = res.data.data;
          localStorage.setItem('upms_access_token', accessToken);
          localStorage.setItem('upms_refresh_token', newRefresh);
          original.headers.Authorization = `Bearer ${accessToken}`;
          return api(original);
        } catch {
          localStorage.removeItem('upms_access_token');
          localStorage.removeItem('upms_refresh_token');
          localStorage.removeItem('upms_user');
          window.location.href = '/login';
        }
      }
    }
    return Promise.reject(error);
  }
);

export function extractError(err: unknown, fallback = 'Operation failed'): string {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data as ApiResponse<unknown> | undefined;
    if (data?.errors?.length) return data.errors.join(', ');
    if (data?.message) return data.message;
    if (err.message) return err.message;
  }
  if (err instanceof Error) return err.message;
  return fallback;
}
