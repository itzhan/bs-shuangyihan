import { request } from '../request';

/**
 * Get feedback list
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchFeedbackList(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Feedback.FeedbackInfo>>({
    url: '/api/feedbacks',
    method: 'get',
    params
  });
}

/**
 * Create feedback
 *
 * @param data Feedback data
 */
export function fetchCreateFeedback(data: Partial<Api.Feedback.FeedbackInfo>) {
  return request<Api.Feedback.FeedbackInfo>({
    url: '/api/feedbacks',
    method: 'post',
    data
  });
}

/**
 * Delete feedback
 *
 * @param id Feedback ID
 */
export function fetchDeleteFeedback(id: number) {
  return request({
    url: `/api/feedbacks/${id}`,
    method: 'delete'
  });
}

/**
 * Get feedbacks by activity ID
 *
 * @param activityId Activity ID
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchFeedbackByActivity(activityId: number, params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Feedback.FeedbackInfo>>({
    url: `/api/feedbacks/activity/${activityId}`,
    method: 'get',
    params
  });
}
