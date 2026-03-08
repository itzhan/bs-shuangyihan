import { request } from '../request';

/**
 * Get registration list
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchRegistrationList(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Registration.RegistrationInfo>>({
    url: '/api/registrations',
    method: 'get',
    params
  });
}

/**
 * Create registration
 *
 * @param data Registration data
 */
export function fetchCreateRegistration(data: Partial<Api.Registration.RegistrationInfo>) {
  return request<Api.Registration.RegistrationInfo>({
    url: '/api/registrations',
    method: 'post',
    data
  });
}

/**
 * Review registration
 *
 * @param id Registration ID
 * @param data Review data (status, reviewComment, etc.)
 */
export function fetchReviewRegistration(id: number, data: { status: number; reviewRemark?: string }) {
  return request({
    url: `/api/registrations/${id}/review`,
    method: 'put',
    data
  });
}

/**
 * Cancel registration
 *
 * @param id Registration ID
 */
export function fetchCancelRegistration(id: number) {
  return request({
    url: `/api/registrations/${id}/cancel`,
    method: 'put'
  });
}

/**
 * Get my registrations
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchMyRegistrations(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Registration.RegistrationInfo>>({
    url: '/api/registrations/my',
    method: 'get',
    params
  });
}
