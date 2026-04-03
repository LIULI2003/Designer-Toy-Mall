import { post, get, put, del } from '@/utils/request'

export const createAfterSales = (data) => {
  return post('/after-sales', data)
}

export const getAfterSalesList = (params) => {
  return get('/after-sales', params)
}

export const cancelAfterSales = (id) => {
  return put(`/after-sales/cancel/${id}`)
}

export const getAdminAfterSalesList = (params) => {
  return get('/admin/after-sales', params)
}

export const handleAfterSales = (data) => {
  return put('/admin/after-sales/handle', data)
}

export const deleteAfterSales = (id) => {
  return del(`/admin/after-sales/${id}`)
}
