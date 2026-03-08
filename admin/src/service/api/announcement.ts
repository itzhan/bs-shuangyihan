import { request } from '../request';

/**
 * Get announcement list
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchAnnouncementList(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Announcement.AnnouncementInfo>>({
    url: '/api/announcements',
    method: 'get',
    params
  });
}

/**
 * Get announcement by ID
 *
 * @param id Announcement ID
 */
export function fetchAnnouncementById(id: number) {
  return request<Api.Announcement.AnnouncementInfo>({
    url: `/api/announcements/${id}`,
    method: 'get'
  });
}

/**
 * Create announcement
 *
 * @param data Announcement data
 */
export function fetchCreateAnnouncement(data: Partial<Api.Announcement.AnnouncementInfo>) {
  return request<Api.Announcement.AnnouncementInfo>({
    url: '/api/announcements',
    method: 'post',
    data
  });
}

/**
 * Update announcement
 *
 * @param id Announcement ID
 * @param data Announcement data
 */
export function fetchUpdateAnnouncement(id: number, data: Partial<Api.Announcement.AnnouncementInfo>) {
  return request<Api.Announcement.AnnouncementInfo>({
    url: `/api/announcements/${id}`,
    method: 'put',
    data
  });
}

/**
 * Delete announcement
 *
 * @param id Announcement ID
 */
export function fetchDeleteAnnouncement(id: number) {
  return request({
    url: `/api/announcements/${id}`,
    method: 'delete'
  });
}

/**
 * Get public announcement list
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchPublicAnnouncementList(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Announcement.AnnouncementInfo>>({
    url: '/api/announcements/public/list',
    method: 'get',
    params
  });
}
