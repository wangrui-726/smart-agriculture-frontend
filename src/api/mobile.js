import request from './request'

export function getMobileDashboard() {
  return request.get('/mobile/dashboard')
}

export function getMobileEnv() {
  return request.get('/mobile/env')
}

export function refreshMobileEnv() {
  return request.post('/mobile/env/refresh')
}

export function getMobileVideos() {
  return request.get('/mobile/videos')
}

export function getMobileTask() {
  return request.get('/mobile/task')
}

export function getMobileTasks() {
  return request.get('/mobile/tasks')
}

export function getMobileTaskDetail(id) {
  return request.get(`/mobile/tasks/detail/${id}`)
}

export function getMobileWorkLogs(params = {}) {
  return request.get('/mobile/task/worklogs', { params })
}

export function updateMobileWorkLog(data) {
  return request.put('/mobile/task/worklogs', data)
}

export function deleteMobileWorkLog(id) {
  return request.delete('/mobile/task/worklogs', { params: { id } })
}

export function uploadMobilePhoto(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/mobile/upload', formData)
}

export function addWorkLog(data) {
  return request.post('/mobile/task/worklog', data)
}

export function punchTask(data) {
  return request.post('/mobile/task/punch', data)
}

export function getMobileParcels() {
  return request.get('/mobile/parcels')
}

export function getMobileControlDevices() {
  return request.get('/mobile/control/devices')
}

export function switchMobileDevice(data) {
  return request.put('/mobile/control/switch', data)
}

export function batchMobileControl(data) {
  return request.put('/mobile/control/batch', data)
}

export function createMobileHarvest(data) {
  return request.post('/mobile/harvests', data)
}

export function getMobileHarvests(params = {}) {
  return request.get('/mobile/harvests', { params })
}

export function getMobileHarvestDetail(id) {
  return request.get(`/mobile/harvests/detail/${id}`)
}

export function updateMobileHarvest(data) {
  return request.put('/mobile/harvests', data)
}

export function deleteMobileHarvest(id) {
  return request.delete('/mobile/harvests', { params: { id } })
}

export function getMobileAlerts() {
  return request.get('/mobile/alerts')
}

export function handleMobileAlert(data) {
  return request.put('/mobile/alerts/handle', data)
}

export function getMobileProfileSummary() {
  return request.get('/mobile/profile/summary')
}
