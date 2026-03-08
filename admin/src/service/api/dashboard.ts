import { request } from '../request';

/**
 * Get dashboard statistics
 */
export function fetchDashboardStats() {
  return request<Api.Dashboard.Stats>({
    url: '/api/dashboard/stats',
    method: 'get'
  });
}
