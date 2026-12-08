import request from './request'

export function getMenuTree(params = {}) {
  return request.get('/system/menu/tree', { params })
}

export function createMenu(data) {
  return request.post('/system/menu', data)
}

export function updateMenu(data) {
  return request.put('/system/menu', data)
}

export function deleteMenu(id) {
  return request.delete('/system/menu', { params: { id } })
}

export function getTenantList(params = {}) {
  return request.get('/system/tenant/list', { params })
}

export function createTenant(data) {
  return request.post('/system/tenant', data)
}

export function updateTenant(data) {
  return request.put('/system/tenant', data)
}

export function toggleTenantStatus(id, status) {
  return request.put('/system/tenant/status', { id, status })
}

export function getStaffList(params = {}) {
  return request.get('/system/staff/list', { params })
}

export function createStaff(data) {
  return request.post('/system/staff', data)
}

export function updateStaff(data) {
  return request.put('/system/staff', data)
}

export function getStaffWorktime() {
  return request.get('/system/staff/worktime')
}

export function getUserList(params = {}) {
  return request.get('/system/users', { params })
}

export function createUser(data) {
  return request.post('/system/users', data)
}

export function updateUser(data) {
  return request.put('/system/users', data)
}

export function deleteUser(id) {
  return request.delete('/system/users', { params: { id } })
}

export function assignUserRole(data) {
  return request.put('/system/users/role', data)
}

export function getRoleList() {
  return request.get('/system/roles')
}

export function createRole(data) {
  return request.post('/system/roles', data)
}

export function saveRolePermissions(data) {
  return request.put('/system/roles/permissions', data)
}

export function getAuditLogs(params = {}) {
  return request.get('/system/logs', { params })
}

export function getUserDetail(id) {
  return request.get(`/system/users/detail/${id}`)
}

export function getRoleDetail(key) {
  return request.get(`/system/roles/detail/${key}`)
}

export function updateRole(data) {
  return request.put('/system/roles', data)
}

export function deleteRole(key) {
  return request.delete('/system/roles', { params: { key } })
}

export function getMenuDetail(id) {
  return request.get(`/system/menu/detail/${id}`)
}

export function getTenantDetail(id) {
  return request.get(`/system/tenant/detail/${id}`)
}

export function deleteTenant(id) {
  return request.delete('/system/tenant', { params: { id } })
}
