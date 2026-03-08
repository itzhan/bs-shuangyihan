import { request } from '../request';

/**
 * Get checkin list
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchCheckinList(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Checkin.CheckinInfo>>({
    url: '/api/checkins',
    method: 'get',
    params
  });
}

/**
 * Check in for activity
 *
 * @param activityId Activity ID
 */
export function fetchCheckin(activityId: number) {
  return request<Api.Checkin.CheckinInfo>({
    url: `/api/checkins/${activityId}`,
    method: 'post'
  });
}

/**
 * Check out from activity
 *
 * @param activityId Activity ID
 */
export function fetchCheckout(activityId: number) {
  return request({
    url: `/api/checkins/${activityId}/checkout`,
    method: 'put'
  });
}

/**
 * Get my checkins
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchMyCheckins(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Checkin.CheckinInfo>>({
    url: '/api/checkins/my',
    method: 'get',
    params
  });
}
