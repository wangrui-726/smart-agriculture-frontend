import request from './request'

export function getSensorData() {
  return request.get('/iot/sensors')
}

export function getVideoList(params = {}) {
  return request.get('/iot/videos', { params })
}

export function getIotAlarms(params = {}) {
  return request.get('/iot/alarms', { params })
}

export function getAlarmDetail(id) {
  return request.get(`/iot/alarms/detail/${id}`)
}

export function deleteAlarm(id) {
  return request.delete('/iot/alarms', { params: { id } })
}

export function updateAlarmStatus(data) {
  return request.put('/iot/alarms/status', data)
}

export function getDeviceList(params = {}) {
  return request.get('/iot/devices', { params })
}

export function getDeviceDetail(id) {
  return request.get(`/iot/devices/detail/${id}`)
}

export function createDevice(data) {
  return request.post('/iot/devices', data)
}

export function updateDevice(data) {
  return request.put('/iot/devices', data)
}

export function deleteDevice(id) {
  return request.delete('/iot/devices', { params: { id } })
}

export function getStrategyList() {
  return request.get('/iot/strategies')
}

export function createStrategy(data) {
  return request.post('/iot/strategies', data)
}

export function getStrategyDetail(id) {
  return request.get(`/iot/strategies/detail/${id}`)
}

export function updateStrategy(data) {
  return request.put('/iot/strategies', data)
}

export function deleteStrategy(id) {
  return request.delete('/iot/strategies', { params: { id } })
}

export function updateStrategyStatus(data) {
  return request.put('/iot/strategies/status', data)
}

export function getControlDevices() {
  return request.get('/iot/control/devices')
}

export function switchDevice(data) {
  return request.put('/iot/control/switch', data)
}

export function batchControl(data) {
  return request.put('/iot/control/batch', data)
}
