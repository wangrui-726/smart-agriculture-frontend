import request from './request'

function normalizeParams(params = {}) {
  const { dateRange, ...rest } = params
  const query = { ...rest }
  if (Array.isArray(dateRange) && dateRange.length === 2) {
    query.startDate = dateRange[0]
    query.endDate = dateRange[1]
  }
  return query
}

export function getGrowthData(params) {
  return request.get('/board/growth', { params })
}

export function getPestData(params = {}) {
  return request.get('/board/pest', { params })
}

export function handlePest(id) {
  return request.put('/board/pest/handle', { id })
}

export function getReportCenter(params = {}) {
  return request.get('/report/center', { params })
}

export function generateReport(data) {
  return request.post('/report/center/generate', data)
}

export function exportReport(params = {}) {
  return request.get('/report/export', {
    params: normalizeParams(params),
    responseType: 'blob'
  })
}

export function getAlarmStats(params = {}) {
  return request.get('/report/alarm', { params: normalizeParams(params) })
}

export function getTraceStats(params = {}) {
  return request.get('/report/trace', { params: normalizeParams(params) })
}
