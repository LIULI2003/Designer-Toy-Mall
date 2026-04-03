import request from '@/utils/request'

export const submitSellerApplication = (data) => {
  return request({
    url: '/seller-applications',
    method: 'post',
    data
  })
}

export const getMySellerApplication = () => {
  return request({
    url: '/seller-applications/my',
    method: 'get'
  })
}

export const getAdminSellerApplications = (params) => {
  return request({
    url: '/admin/seller-applications',
    method: 'get',
    params
  })
}

export const approveSellerApplication = (id) => {
  return request({
    url: `/admin/seller-applications/${id}/approve`,
    method: 'put'
  })
}

export const rejectSellerApplication = (id, reason) => {
  return request({
    url: `/admin/seller-applications/${id}/reject`,
    method: 'put',
    data: { reason }
  })
}

export const getAdminSellerApplicationCounts = () => {
  return request({
    url: '/admin/seller-applications/counts',
    method: 'get'
  })
}
