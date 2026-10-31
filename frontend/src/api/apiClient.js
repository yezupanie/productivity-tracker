const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';
const TOKEN_KEY = 'pt_token';

export const tokenStorage = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token) => localStorage.setItem(TOKEN_KEY, token),
  clear: () => localStorage.removeItem(TOKEN_KEY),
};

function extractMessage(status, body) {
  if (body && typeof body === 'object') {
    if (typeof body.message === 'string') return body.message;
    if (typeof body.error === 'string') return body.error;
    const values = Object.values(body);
    if (values.length > 0 && values.every((v) => typeof v === 'string')) {
      return values.join('; ');
    }
  }
  return `Błąd żądania (${status})`;
}

export class ApiError extends Error {
  constructor(status, body) {
    super(extractMessage(status, body));
    this.status = status;
    this.body = body;
  }
}

let onUnauthorized = () => {};
export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler;
}

export async function apiRequest(path, { method = 'GET', body } = {}) {
  const headers = {};
  const isPublic = path.startsWith('/auth/') || path.startsWith('/actuator/');
  const token = tokenStorage.get();

  if (token && !isPublic) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  const response = await fetch(`${API_URL}${path}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  const text = await response.text();
  let data = null;
  if (text) {
    try { data = JSON.parse(text); } catch { data = null; }
  }

  if (!response.ok) {
    if ((response.status === 401 || response.status === 403) && token && !isPublic) {
      onUnauthorized();
    }
    throw new ApiError(response.status, data);
  }
  return data;
}