import request from './request'

export function getGisOverview() {
  return request.get('/gis/overview')
}

export function getPlotList(params = {}) {
  return request.get('/gis/plots', { params })
}

export function createPlot(data) {
  return request.post('/gis/plots', data)
}

export function updatePlot(data) {
  return request.put('/gis/plots', data)
}

export function deletePlot(id) {
  return request.delete('/gis/plots', { params: { id } })
}

export function getLayers() {
  return request.get('/gis/layers')
}

export function updateLayers(layers) {
  return request.put('/gis/layers', { layers })
}
