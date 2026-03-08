import { request } from '../request';

/**
 * Get user list
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchUserList(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.User.UserInfo>>({
    url: '/api/users',
    method: 'get',
    params
  });
}

/**
 * Get user by ID
 *
 * @param id User ID
 */
export function fetchUserById(id: number) {
  return request<Api.User.UserInfo>({
    url: `/api/users/${id}`,
    method: 'get'
  });
}

/**
 * Update user
 *
 * @param id User ID
 * @param data User data
 */
export function fetchUpdateUser(id: number, data: Partial<Api.User.UserInfo>) {
  return request<Api.User.UserInfo>({
    url: `/api/users/${id}`,
    method: 'put',
    data
  });
}

/**
 * Update user status
 *
 * @param id User ID
 * @param status Status (active/inactive)
 */
export function fetchUpdateUserStatus(id: number, status: number) {
  return request({
    url: `/api/users/${id}/status`,
    method: 'put',
    params: { status }
  });
}

/**
 * Get current user profile
 */
export function fetchUserProfile() {
  return request<Api.User.UserInfo>({
    url: '/api/users/profile',
    method: 'get'
  });
}

/**
 * Update current user profile
 *
 * @param data Profile data
 */
export function fetchUpdateProfile(data: Partial<Api.User.UserInfo>) {
  return request<Api.User.UserInfo>({
    url: '/api/users/profile',
    method: 'put',
    data
  });
}

/**
 * Update password
 *
 * @param data Password data (oldPassword, newPassword)
 */
export function fetchUpdatePassword(data: { oldPassword: string; newPassword: string }) {
  return request({
    url: '/api/users/password',
    method: 'put',
    data
  });
}
