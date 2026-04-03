import { get, post } from '@/utils/request'

export function createOrder(data) {
  return post('/order', data)
}

export function getOrderList(params) {
  return get('/order', params)
}

export function getOrderCount() {
  return get('/order/count')
}

export function getOrderDetail(id) {
  return get(`/order/${id}`)
}

export function cancelOrder(id, data) {
  return post(`/order/${id}/cancel`, data)
}

export function payOrder(id, data) {
  return post(`/order/${id}/pay`, data)
}

export function confirmReceive(id) {
  return post(`/order/${id}/confirm`)
}
