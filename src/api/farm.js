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

export function getPlanList(params = {}) {
  return request.get('/farm/plans', { params })
}

export function createPlan(data) {
  return request.post('/farm/plans', data)
}

export function dispatchPlan(data) {
  return request.put('/farm/plans/dispatch', data)
}

export function getPlanDetail(id) {
  return request.get(`/farm/plans/detail/${id}`)
}

export function updatePlan(data) {
  return request.put('/farm/plans', data)
}

export function deletePlan(id) {
  return request.delete('/farm/plans', { params: { id } })
}

export function getPlanCheckins(id) {
  return request.get('/farm/plans/checkins', { params: { id } })
}

export function getLedgerList(params = {}) {
  return request.get('/farm/ledgers', { params: normalizeParams(params) })
}

export function getInputList() {
  return request.get('/farm/inputs')
}

export function getInputDetail(id) {
  return request.get(`/farm/inputs/detail/${id}`)
}

export function createInput(data) {
  return request.post('/farm/inputs', data)
}

export function updateInput(data) {
  return request.put('/farm/inputs', data)
}

export function deleteInput(id) {
  return request.delete('/farm/inputs', { params: { id } })
}

export function inputInbound(data) {
  return request.post('/farm/inputs/inbound', data)
}

export function inputOutbound(data) {
  return request.post('/farm/inputs/outbound', data)
}

export function inputStocktake(rows) {
  return request.post('/farm/inputs/stocktake', { rows })
}

export function getHarvestList(params = {}) {
  return request.get('/farm/harvests', { params: normalizeParams(params) })
}

export function createHarvest(data) {
  return request.post('/farm/harvests', data)
}

export function getHarvestDetail(id) {
  return request.get(`/farm/harvests/detail/${id}`)
}

export function updateHarvest(data) {
  return request.put('/farm/harvests', data)
}

export function deleteHarvest(id) {
  return request.delete('/farm/harvests', { params: { id } })
}
