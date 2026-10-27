import { apiRequest } from './apiClient.js';

export function createCrud(path) {
  return {
    list: () => apiRequest(path),
    create: (body) => apiRequest(path, { method: 'POST', body }),
    update: (id, body) => apiRequest(`${path}/${id}`, { method: 'PUT', body }),
    remove: (id) => apiRequest(`${path}/${id}`, { method: 'DELETE' }),
  };
}