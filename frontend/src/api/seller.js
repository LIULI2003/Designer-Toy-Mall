import request from '@/utils/request'

export const getSellers = (params) => {
  return request({
    url: '/sellers',
    method: 'get',
    params
  })
}

export const getSellerById = (id) => {
  return request({
    url: `/sellers/${id}`,
    method: 'get'
  })
}

export const getSellerProducts = (sellerId, params) => {
  return request({
    url: `/sellers/${sellerId}/products`,
    method: 'get',
    params
  })
}

export const getSellerMessages = (params) => {
  return request({
    url: '/sellers/messages',
    method: 'get',
    params
  })
}

export const sendSellerMessage = (data) => {
  return request({
    url: '/sellers/messages',
    method: 'post',
    data
  })
}

export const getUnreadMessageCount = () => {
  return request({
    url: '/sellers/messages/unread',
    method: 'get'
  })
}

export const getSellerAfterSalesList = (params) => {
  return request({
    url: '/sellers/after-sales',
    method: 'get',
    params
  })
}

export const getSellerAfterSalesCounts = () => {
  return request({
    url: '/sellers/after-sales/counts',
    method: 'get'
  })
}

export const handleSellerAfterSales = (id, data) => {
  return request({
    url: `/sellers/after-sales/${id}/handle`,
    method: 'put',
    data
  })
}