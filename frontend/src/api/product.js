import { get } from '@/utils/request'

export function getProductList(params) {
  return get('/products', params)
}

export function getProductDetail(id) {
  return get(`/products/${id}`)
}

export function getHotProducts(params) {
  return get('/products/hot', params)
}

export function getNewProducts(params) {
  return get('/products/new', params)
}

export function getRecommendProducts(params) {
  return get('/products/recommend', params)
}

export function getRelatedProducts(id) {
  return get(`/products/${id}/related`)
}
