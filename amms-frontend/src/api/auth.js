import request from './request'

export function login(data) {
  return request.post('/auth/login', data)
}

export function register(data) {
  return request.post('/auth/register', data)
}

export function getUserInfo() {
  return request.get('/system/users/info')
}

export function uploadAvatar(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/system/users/avatar', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function uploadAvatarForUser(userId, file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post(`/system/users/${userId}/avatar`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function uploadAvatarImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/system/users/avatar/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
