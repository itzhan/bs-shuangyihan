import { request } from '../request';

/**
 * Get category list
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchCategoryList(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Category.CategoryInfo>>({
    url: '/api/categories',
    method: 'get',
    params
  });
}

/**
 * Get all public categories
 */
export function fetchPublicCategories() {
  return request<Api.Category.CategoryInfo[]>({
    url: '/api/categories/public/all',
    method: 'get'
  });
}

/**
 * Create category
 *
 * @param data Category data
 */
export function fetchCreateCategory(data: Partial<Api.Category.CategoryInfo>) {
  return request<Api.Category.CategoryInfo>({
    url: '/api/categories',
    method: 'post',
    data
  });
}

/**
 * Update category
 *
 * @param id Category ID
 * @param data Category data
 */
export function fetchUpdateCategory(id: number, data: Partial<Api.Category.CategoryInfo>) {
  return request<Api.Category.CategoryInfo>({
    url: `/api/categories/${id}`,
    method: 'put',
    data
  });
}

/**
 * Delete category
 *
 * @param id Category ID
 */
export function fetchDeleteCategory(id: number) {
  return request({
    url: `/api/categories/${id}`,
    method: 'delete'
  });
}
