import request from './request'

export function getOverview() {
  return request.get('/board/overview')
}

export function getHomeOverview() {
  return request.get('/board/home')
}
