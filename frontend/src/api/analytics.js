import { apiRequest } from './apiClient.js';

export const getDailySummary = (date) =>
  apiRequest(`/analytics/summary/daily?date=${date}`);

export const getWeeklySummary = (date) =>
  apiRequest(`/analytics/summary/weekly?date=${date}`);

export const getRecommendations = () =>
  apiRequest('/analytics/recommendations');