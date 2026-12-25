import request from '@/utils/request'

export const getTrackingByOrderId = (orderId) => {
  return request({
    url: `/tracking/order/${orderId}`,
    method: 'get'
  })
}

export const getTrackingByOrderNo = (orderNo) => {
  return request({
    url: `/tracking/orderNo/${orderNo}`,
    method: 'get'
  })
}

export const getLatestTracking = (orderId) => {
  return request({
    url: `/tracking/latest/${orderId}`,
    method: 'get'
  })
}

export const addTracking = (data) => {
  return request({
    url: '/tracking/add',
    method: 'post',
    data
  })
}

export const addTrackingByOrderNo = (orderNo, data) => {
  return request({
    url: `/tracking/addByOrderNo/${orderNo}`,
    method: 'post',
    data
  })
}

export const updateTracking = (data) => {
  return request({
    url: '/tracking/update',
    method: 'put',
    data
  })
}

export const deleteTracking = (id) => {
  return request({
    url: `/tracking/delete/${id}`,
    method: 'delete'
  })
}
