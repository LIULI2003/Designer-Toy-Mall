import { get, post, put, del } from '@/utils/request'

export function getAddressList() {
  return get('/address')
}

export function getDefaultAddress() {
  return get('/address/default')
}

export function addAddress(data) {
  return post('/address', data)
}

export function updateAddress(data) {
  return put('/address', data)
}

export function deleteAddress(id) {
  return del(`/address/${id}`)
}
