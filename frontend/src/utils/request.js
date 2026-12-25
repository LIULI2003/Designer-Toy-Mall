import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '@/router'
import { isSilentRequest } from './auth'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(
  config => {
    const isAdminRequest = config.url && config.url.startsWith('/admin')
    const isSellerRequest = config.url && config.url.startsWith('/seller')

    if (isAdminRequest) {
      const adminToken = localStorage.getItem('adminToken')
      if (adminToken) {
        config.headers.Authorization = 'Bearer ' + adminToken
      }
    } else if (isSellerRequest) {
      const sellerToken = localStorage.getItem('sellerToken')
      if (sellerToken) {
        config.headers.Authorization = 'Bearer ' + sellerToken
      }
    } else {
      const token = localStorage.getItem('token')
      if (token) {
        config.headers.Authorization = 'Bearer ' + token
      }
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

let loginDialogVisible = false // 防重复弹窗标记

const isPublicEndpoint = (url) => {
  if (!url) return false
  const publicPatterns = [
    '/products',
    '/categories',
    '/banners',
    '/sellers',
    '/favorite/check',
    '/warehouses'
  ]
  return publicPatterns.some(pattern => url.includes(pattern))
}

const handleUnauthorized = (isAdminRequest, isSellerRequest, url) => {
  if (isPublicEndpoint(url) || isSilentRequest(url)) {
    return
  }
  if (isAdminRequest) {
    localStorage.removeItem('adminToken')
    localStorage.removeItem('adminInfo')
    router.push('/admin/login')
  } else if (isSellerRequest) {
    localStorage.removeItem('sellerToken')
    localStorage.removeItem('sellerInfo')
    router.push('/seller/login')
  } else {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    const currentPath = window.location.hash.replace('#', '')
    if (currentPath !== '#/login' && currentPath !== '#/register' && !loginDialogVisible) {
      loginDialogVisible = true
      ElMessageBox.confirm('您需要登录才能继续操作', '登录提示', {
        confirmButtonText: '去登录',
        cancelButtonText: '返回首页',
        type: 'warning'
      }).then(() => {
        loginDialogVisible = false
        router.push({ path: '/login', query: { redirect: currentPath } })
      }).catch(() => {
        loginDialogVisible = false
        router.push('/')
      })
    }
  }
}

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      if (res.code === 401) {
        const isAdminRequest = response.config.url && response.config.url.startsWith('/admin')
        const isSellerRequest = response.config.url && response.config.url.startsWith('/seller')
        handleUnauthorized(isAdminRequest, isSellerRequest, response.config.url)
      }
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    if (error.response) {
      const status = error.response.status
      const isAdminRequest = error.config.url && error.config.url.startsWith('/admin')
      const isSellerRequest = error.config.url && error.config.url.startsWith('/seller')

      if (status === 401) {
        handleUnauthorized(isAdminRequest, isSellerRequest, error.config.url)
      } else if (status === 403) {
        ElMessage.error('没有权限执行此操作')
      } else if (status === 404) {
        ElMessage.error('请求的资源不存在')
      } else if (status >= 500) {
        ElMessage.error('服务器错误，请稍后重试')
      }
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请稍后重试')
    } else if (error.message && !error.message.includes('timeout') && !error.message.includes('Request failed')) {
      ElMessage.error(error.message)
    }
    return Promise.reject(error)
  }
)

export const get = (url, params) => request({
  url,
  method: 'get',
  params
})

export const post = (url, data) => request({
  url,
  method: 'post',
  data
})

export const put = (url, data) => request({
  url,
  method: 'put',
  data
})

export const del = (url, data) => request({
  url,
  method: 'delete',
  data
})

export default request
