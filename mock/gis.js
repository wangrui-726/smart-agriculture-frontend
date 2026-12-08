import { ok, fail, paginate } from './_utils'
import { resolveUser, currentTenantId } from './_guard'
import { gisByTenant, CROP_COLORS, CROPS, areaInMu } from './data/gis'

const PLOT_STATUS = ['normal', 'warning', 'fallow']

function formatNow() {
  const date = new Date()
  const pad = (value) => String(value).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

function normalizePoints(points) {
  if (!Array.isArray(points) || points.length < 3) return null
  const normalized = points.map((point) => [
    Number(Number(point?.[0]).toFixed(1)),
    Number(Number(point?.[1]).toFixed(1))
  ])
  return normalized.every(([x, y]) => x >= 0 && x <= 100 && y >= 0 && y <= 100)
    ? normalized
    : null
}

function validatePlot(tenantId, body, excludeId) {
  if (!body || typeof body !== 'object') return '缺少地块参数'
  const name = String(body.name || '').trim()
  if (!name) return '请输入地块名称'
  if (name.length > 30) return '地块名称不能超过 30 个字符'
  if (body.crop && !CROPS.includes(body.crop)) return '作物类型不合法'
  if (body.status && !PLOT_STATUS.includes(body.status)) return '地块状态不合法'
  const points = normalizePoints(body.points)
  if (!points) return '请至少绘制 3 个边界顶点，且坐标需在园区范围内'
  const duplicated = gisByTenant[tenantId].plots.find(
    (item) => item.name === name && item.id !== excludeId
  )
  if (duplicated) return '当前租户下已存在同名地块'
  return { name, points }
}

function buildOverview(tenantId) {
  const data = gisByTenant[tenantId]
  const crops = Array.from(new Set(data.plots.map((item) => item.crop))).map((name) => ({
    name,
    color: CROP_COLORS[name],
    value: data.plots.filter((item) => item.crop === name).length
  }))
  return {
    tenantId,
    farmName: data.farmName,
    mapSize: data.mapSize,
    plots: data.plots,
    pois: data.pois,
    sensors: data.sensors,
    layers: [...data.layers].sort((a, b) => a.sort - b.sort),
    irrigationZones: data.irrigationZones,
    roads: data.roads,
    crops,
    stats: {
      area: Number(data.plots.reduce((total, item) => total + item.area, 0).toFixed(1)),
      plotCount: data.plots.length,
      cropCount: crops.length,
      sensorOnline: data.sensors.filter((item) => item.online).length
    }
  }
}

export default [
  {
    url: '/api/gis/overview',
    method: 'get',
    response: ({ headers }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      return ok(buildOverview(currentTenantId({ headers }, user)))
    }
  },
  {
    url: '/api/gis/plots',
    method: 'get',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const data = gisByTenant[tenantId]
      const keyword = (query.keyword || '').trim()
      const crop = query.crop || ''
      const status = query.status || ''
      const filtered = data.plots.filter((item) => {
        const keywordMatched =
          !keyword || item.name.includes(keyword) || item.owner.includes(keyword)
        return keywordMatched && (!crop || item.crop === crop) && (!status || item.status === status)
      })
      return ok(paginate(filtered, query))
    }
  },
  {
    url: '/api/gis/plots',
    method: 'post',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const checked = validatePlot(tenantId, body)
      if (typeof checked === 'string') return fail(checked)
      const record = {
        id: `G-${tenantId}-${String(Date.now()).slice(-6)}`,
        tenantId,
        name: checked.name,
        crop: body.crop || '番茄',
        cropColor: CROP_COLORS[body.crop || '番茄'],
        status: body.status || 'normal',
        soil: body.soil || '壤土',
        owner: body.owner || user.realName,
        plantedAt: body.plantedAt || '',
        yield: Number(body.yield) || 0,
        points: checked.points,
        area: areaInMu(checked.points),
        updatedAt: formatNow()
      }
      gisByTenant[tenantId].plots.unshift(record)
      return ok(record, '地块档案创建成功')
    }
  },
  {
    url: '/api/gis/plots',
    method: 'put',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const record = gisByTenant[tenantId].plots.find((item) => item.id === body?.id)
      if (!record) return fail('地块档案不存在', 404)
      const checked = validatePlot(tenantId, body, record.id)
      if (typeof checked === 'string') return fail(checked)
      Object.assign(record, {
        name: checked.name,
        crop: body.crop || record.crop,
        cropColor: CROP_COLORS[body.crop || record.crop],
        status: body.status || record.status,
        soil: body.soil || record.soil,
        owner: body.owner || record.owner,
        plantedAt: body.plantedAt || record.plantedAt,
        yield: Number(body.yield) || 0,
        points: checked.points,
        area: areaInMu(checked.points),
        updatedAt: formatNow()
      })
      return ok(record, '地块档案更新成功')
    }
  },
  {
    url: '/api/gis/plots',
    method: 'delete',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const plots = gisByTenant[tenantId].plots
      const index = plots.findIndex((item) => item.id === query.id)
      if (index === -1) return fail('地块档案不存在', 404)
      plots.splice(index, 1)
      return ok(null, '地块档案已删除')
    }
  },
  {
    url: '/api/gis/layers',
    method: 'get',
    response: ({ headers }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      return ok([...gisByTenant[tenantId].layers].sort((a, b) => a.sort - b.sort))
    }
  },
  {
    url: '/api/gis/layers',
    method: 'put',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const layers = gisByTenant[tenantId].layers
      const payload = Array.isArray(body?.layers) ? body.layers : []
      if (!payload.length) return fail('缺少图层配置')
      payload.forEach((item) => {
        const layer = layers.find((row) => row.id === item.id)
        if (!layer) return
        if (typeof item.visible === 'boolean') layer.visible = item.visible
        if (typeof item.color === 'string' && /^#[0-9a-fA-F]{6}$/.test(item.color)) {
          layer.color = item.color
        }
        if (item.opacity !== undefined) {
          layer.opacity = Math.min(Math.max(Number(item.opacity) || 0, 0), 1)
        }
        if (item.sort !== undefined) layer.sort = Number(item.sort) || layer.sort
      })
      return ok([...layers].sort((a, b) => a.sort - b.sort), '图层配置已保存')
    }
  }
]
