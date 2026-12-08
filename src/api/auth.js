import request from './request'

export function login(data) {
  return request.post('/auth/login', data)
}

export function loginBySms(data) {
  return request.post('/auth/sms-login', data)
}

export function logout() {
  return request.post('/auth/logout')
}

export function getMenus() {
  return request.get('/auth/menus')
}

export function getTenants() {
  return request.get('/auth/tenants')
}

export function getProfile() {
  return request.get('/auth/profile')
}

export function updateProfile(data) {
  return request.put('/auth/profile', data)
}

export function changePassword(data) {
  return request.put('/auth/password', data)
}
