import { request } from '../request';

/**
 * Get certificate list
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchCertificateList(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Certificate.CertificateInfo>>({
    url: '/api/certificates',
    method: 'get',
    params
  });
}

/**
 * Create certificate
 *
 * @param data Certificate data
 */
export function fetchCreateCertificate(data: Partial<Api.Certificate.CertificateInfo>) {
  return request<Api.Certificate.CertificateInfo>({
    url: '/api/certificates',
    method: 'post',
    data
  });
}

/**
 * Delete certificate
 *
 * @param id Certificate ID
 */
export function fetchDeleteCertificate(id: number) {
  return request({
    url: `/api/certificates/${id}`,
    method: 'delete'
  });
}

/**
 * Get my certificates
 *
 * @param params Query parameters (page, size, keyword, etc.)
 */
export function fetchMyCertificates(params?: Api.Common.PaginationParams) {
  return request<Api.Common.PaginatedResponse<Api.Certificate.CertificateInfo>>({
    url: '/api/certificates/my',
    method: 'get',
    params
  });
}
