import request from '../utils/request'

// Auth APIs
export const authApi = {
  login: (username: string, password: string) =>
    request.post('/api/auth/login', { username, password }),
  register: (data: {
    username: string
    password: string
    nickname: string
    phone?: string
    email?: string
    gender?: number
  }) => request.post('/api/auth/register', data),
}

// Activity APIs
export const activityApi = {
  getPublicList: (params?: {
    page?: number
    size?: number
    categoryId?: number
    keyword?: string
  }) => request.get('/api/activities/public/list', { params }),
  getPublicDetail: (id: number) =>
    request.get(`/api/activities/public/${id}`),
}

// Category APIs
export const categoryApi = {
  getPublicAll: () => request.get('/api/categories/public/all'),
}

// Announcement APIs
export const announcementApi = {
  getPublicList: (params?: {
    page?: number
    size?: number
  }) => request.get('/api/announcements/public/list', { params }),
  getPublicDetail: (id: number) =>
    request.get(`/api/announcements/public/${id}`),
}

// Registration APIs
export const registrationApi = {
  register: (data: {
    activityId: number
    remark?: string
  }) => request.post('/api/registrations', data),
  cancel: (id: number) => request.put(`/api/registrations/${id}/cancel`),
  getMyList: (params?: {
    page?: number
    size?: number
    status?: number
  }) => request.get('/api/registrations/my', { params }),
}

// Checkin APIs
export const checkinApi = {
  checkin: (activityId: number) =>
    request.post(`/api/checkins/${activityId}`),
  checkout: (activityId: number) =>
    request.put(`/api/checkins/${activityId}/checkout`),
  getMyList: (params?: {
    page?: number
    size?: number
  }) => request.get('/api/checkins/my', { params }),
}

// Feedback APIs
export const feedbackApi = {
  create: (data: {
    activityId: number
    content: string
    rating: number
  }) => request.post('/api/feedbacks', data),
  getByActivity: (
    activityId: number,
    params?: {
      page?: number
      size?: number
    }
  ) => request.get(`/api/feedbacks/activity/${activityId}`, { params }),
}

// Certificate APIs
export const certificateApi = {
  getMyList: (params?: {
    page?: number
    size?: number
  }) => request.get('/api/certificates/my', { params }),
}

// Dashboard APIs
export const dashboardApi = {
  getPublicStats: () => request.get('/api/dashboard/public/stats'),
}

// User APIs
export const userApi = {
  getProfile: () => request.get('/api/users/profile'),
  updateProfile: (data: {
    nickname?: string
    email?: string
    phone?: string
    avatar?: string
    gender?: number
    introduction?: string
  }) => request.put('/api/users/profile', data),
  updatePassword: (data: {
    oldPassword: string
    newPassword: string
  }) => request.put('/api/users/password', data),
}

// File APIs
export const fileApi = {
  upload: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/api/file/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    })
  },
}
