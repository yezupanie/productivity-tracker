import { apiRequest } from './apiClient.js';

export const getDailySummary = (date) =>
  apiRequest(`/analytics/summary/daily?date=${date}`);

export const getWeeklySummary = (date) =>
  apiRequest(`/analytics/summary/weekly?date=${date}`);

export const getRecommendations = () =>
  apiRequest('/analytics/recommendations');

export const getDailyComparison = (date) =>
  apiRequest(`/analytics/comparison/daily?date=${date}`);

export const getWeeklyComparison = (date) =>
  apiRequest(`/analytics/comparison/weekly?date=${date}`);

export const getGoalProgress = () => apiRequest('/analytics/goal-progress');