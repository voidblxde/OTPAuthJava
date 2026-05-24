const API_BASE = import.meta.env.VITE_API_URL || '/api';

export function parseJwt(token) {
  try {
    const payload = token.split('.')[1];
    return JSON.parse(atob(payload.replace(/-/g, '+').replace(/_/g, '/')));
  } catch {
    return null;
  }
}

export async function api(path, { token, ...options } = {}) {
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { error: text };
    }
  }

  if (!response.ok) {
    throw new Error(data?.error || `HTTP ${response.status}`);
  }
  return data;
}

export const authApi = {
  login: (body) => api('/auth/login', { method: 'POST', body: JSON.stringify(body) }),
  register: (body) => api('/auth/register', { method: 'POST', body: JSON.stringify(body) }),
};

export const otpApi = {
  generate: (token, body) => api('/otp/generate', { method: 'POST', token, body: JSON.stringify(body) }),
  validate: (token, body) => api('/otp/validate', { method: 'POST', token, body: JSON.stringify(body) }),
};

export const adminApi = {
  updateConfig: (token, body) => api('/admin/config', { method: 'PUT', token, body: JSON.stringify(body) }),
  listUsers: (token) => api('/admin/users', { token }),
  deleteUser: (token, id) => api(`/admin/users/${id}`, { method: 'DELETE', token }),
};
