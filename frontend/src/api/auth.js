import request, { post, get, put } from '@/utils/request'

export function login(data) {
  if (data.username === 'admin') {
    return post('/admin/auth/login', data)
  }
  return post('/auth/login', data)
}

export function register(data) {
  return post('/auth/register', data)
}

export function getUserInfo() {
  return get('/auth/info')
}

export function updateUserInfo(data) {
  return put('/auth/info', data)
}

export function updateAvatar(formData) {
  return request({
    url: '/auth/info/avatar',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function changePassword(data) {
  return post('/auth/changePassword', data)
}

export function sendVerifyCode(data) {
  return post('/auth/sendVerifyCode', data)
}
