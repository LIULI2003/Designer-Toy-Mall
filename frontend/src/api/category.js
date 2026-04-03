import { get } from '@/utils/request'

export function getCategories() {
  return get('/categories')
}

export function getTreeCategories() {
  return get('/categories/tree')
}

export function getChildrenCategories(parentId) {
  return get(`/categories/children/${parentId}`)
}
