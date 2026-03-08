import { request } from '../request';

/**
 * Get activity list
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchActivityList(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Activity.ActivityInfo>>({
    url: '/api/activities',
    method: 'get',
    params
  });
}

/**
 * Get activity by ID
 *
 * @param id Activity ID
 */
export function fetchActivityById(id: number) {
  return request<Api.Activity.ActivityInfo>({
    url: `/api/activities/${id}`,
    method: 'get'
  });
}

/**
 * Create activity
 *
 * @param data Activity data
 */
export function fetchCreateActivity(data: Partial<Api.Activity.ActivityInfo>) {
  return request<Api.Activity.ActivityInfo>({
    url: '/api/activities',
    method: 'post',
    data
  });
}

/**
 * Update activity
 *
 * @param id Activity ID
 * @param data Activity data
 */
export function fetchUpdateActivity(id: number, data: Partial<Api.Activity.ActivityInfo>) {
  return request<Api.Activity.ActivityInfo>({
    url: `/api/activities/${id}`,
    method: 'put',
    data
  });
}

/**
 * Delete activity
 *
 * @param id Activity ID
 */
export function fetchDeleteActivity(id: number) {
  return request({
    url: `/api/activities/${id}`,
    method: 'delete'
  });
}

/**
 * Update activity status
 *
 * @param id Activity ID
 * @param status Status
 */
export function fetchUpdateActivityStatus(id: number, status: number) {
  return request({
    url: `/api/activities/${id}/status`,
    method: 'put',
    params: { status }
  });
}

/**
 * Get public activity list
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchPublicActivityList(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Activity.ActivityInfo>>({
    url: '/api/activities/public/list',
    method: 'get',
    params
  });
}
