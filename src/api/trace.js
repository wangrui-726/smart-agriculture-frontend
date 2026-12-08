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

export function getBatchList(params = {}) {
  return request.get('/trace/batch/list', { params: normalizeParams(params) })
}

export function createBatch(data) {
  return request.post('/trace/batch', data)
}

export function updateBatch(data) {
  return request.put('/trace/batch', data)
}

export function deleteBatch(id) {
  return request.delete('/trace/batch', { params: { id } })
}

export function getReportList(params = {}) {
  return request.get('/trace/report/list', { params })
}

export function getReportDetail(id) {
  return request.get(`/trace/report/detail/${id}`)
}

export function createReport(data) {
  return request.post('/trace/report', data)
}

export function deleteReport(id) {
  return request.delete('/trace/report', { params: { id } })
}
