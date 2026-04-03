import request from '@/utils/request'

export const getAdminSellers = (params) => {
  return request({
    url: '/admin/sellers',
    method: 'get',
    params
  })
}

export const getAdminSellerById = (id) => {
  return request({
    url: `/admin/sellers/${id}`,
    method: 'get'
  })
}

export const createAdminSeller = (data) => {
  return request({
    url: '/admin/sellers',
    method: 'post',
    data
  })
}

export const updateAdminSeller = (data) => {
  return request({
    url: '/admin/sellers',
    method: 'put',
    data
  })
}

export const deleteAdminSeller = (id) => {
  return request({
    url: `/admin/sellers/${id}`,
    method: 'delete'
  })
}

export const updateAdminSellerStatus = (id, status) => {
  return request({
    url: '/admin/sellers/status',
    method: 'put',
    data: { id, status }
  })
}

export const getAdminSellerStats = () => {
  return request({
    url: '/admin/sellers/stats',
    method: 'get'
  })
}
