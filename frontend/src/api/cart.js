import { get, post, put, del } from '@/utils/request'

export function getCartList() {
  return get('/cart')
}

export function addToCart(data) {
  return post('/cart', data)
}

export function updateQuantity(data) {
  return put('/cart/quantity', data)
}

export function updateChecked(data) {
  return put('/cart/checked', data)
}

export function deleteCartItem(id) {
  return del(`/cart/${id}`)
}

export function clearCart() {
  return del('/cart')
}

export function batchDeleteCartItems(ids) {
  return post('/cart/batch', { ids })
}

export function calculateTotal() {
  return get('/cart/total')
}
