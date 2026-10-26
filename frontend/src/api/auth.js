import { apiRequest } from './apiClient.js';

export const register = (username, password) =>
  apiRequest('/auth/register', {
    method: 'POST',
    body: { username, password }
  });

export const login = (username, password) =>
  apiRequest('/auth/login', {
    method: 'POST',
    body: { username, password }
  });