import { get, post, del } from '@/utils/request'

export function getFavoriteList() {
  return get('/favorite')
}

export function addFavorite(data) {
  return post('/favorite', data)
}

export function deleteFavorite(data) {
  return del('/favorite', data)
}

export function checkFavorite(productId) {
  return get(`/favorite/check?productId=${productId}`)
}

export function batchAddToFavorite(productIds) {
  return post('/favorite/batch', { productIds })
}
