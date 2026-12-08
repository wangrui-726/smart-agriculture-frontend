import request from './request'

export function getScreenOverview() {
  return request.get('/screen/overview')
}

export function getScreenEnvironment() {
  return request.get('/screen/environment')
}

export function getScreenFarm() {
  return request.get('/screen/farm')
}

export function getScreenDevice() {
  return request.get('/screen/device')
}
