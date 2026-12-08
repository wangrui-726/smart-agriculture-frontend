import { ok, fail, paginate } from './_utils'
import { resolveUser, currentTenantId } from './_guard'
import {
  growthByTenant,
  pestByTenant,
  reportCenterByTenant,
  alarmByTenant,
  traceStatsByTenant,
  REPORT_TYPES
} from './data/report'

function getGrowth(req) {
  const user = resolveUser(req)
  if (!user) return null
  return growthByTenant[currentTenantId(req, user)]
}

function hashIndex(text, length) {
  let hash = 0
  for (let index = 0; index < text.length; index += 1) {
    hash = (hash * 31 + text.charCodeAt(index)) % 9973
  }
  return length ? hash % length : hash
}

/**
 * 按地块/作物生成长势差异系数（0.90 - 1.06），模拟不同地块的长势水平
 * 同一地块重复查询结果稳定，避免筛选后数值随机跳动
 */
function scaleGrowth(data, plot, crop) {
  if (!plot && !crop) return data
  const factor = 0.9 + hashIndex(`${plot}|${crop}`, 17) / 100
  const round = (value) => Number((value * factor).toFixed(1))
  return {
    ...data,
    metrics: data.metrics.map((item) =>
      item.unit === '个' ? item : { ...item, value: round(item.value) }
    ),
    trend: {
      ...data.trend,
      series: data.trend.series.map((item) => ({ ...item, data: item.data.map(round) }))
    }
  }
}

export default [
  {
    url: '/api/board/growth',
    method: 'get',
    response: ({ headers, query }) => {
      const data = getGrowth({ headers })
      if (!data) return fail('登录状态已失效，请重新登录', 401)
      return ok(scaleGrowth(data, query.plot || '', query.crop || ''))
    }
  },
  {
    url: '/api/board/pest',
    method: 'get',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const data = pestByTenant[tenantId]
      const keyword = (query.keyword || '').trim()
      const type = query.type || ''
      const level = query.level || ''
      const filtered = data.list.filter((item) => {
        const keywordMatched = !keyword || item.pestName.includes(keyword) || item.plotName.includes(keyword)
        return keywordMatched && (!type || item.type === type) && (!level || item.level === level)
      })
      // 指标与类型分布基于筛选结果计算，保证列表、指标、图表口径一致
      const distribution = data.distribution
        .map((item) => ({
          ...item,
          value: filtered.filter((row) => row.pestName === item.name).length
        }))
        .filter((item) => item.value > 0)
      return ok({
        stats: {
          total: filtered.length,
          high: filtered.filter((item) => item.level === 'high').length,
          pending: filtered.filter((item) => item.status === 'pending').length,
          handledRate: filtered.length
            ? Math.round(
                (filtered.filter((item) => item.status === 'handled').length / filtered.length) * 100
              )
            : 0
        },
        trend: data.trend,
        distribution,
        ...paginate(filtered, query)
      })
    }
  },
  {
    url: '/api/board/pest/handle',
    method: 'put',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const record = pestByTenant[tenantId].list.find((item) => item.id === body?.id)
      if (!record) return fail('预警记录不存在', 404)
      record.status = 'handled'
      record.handler = user.realName
      return ok(record, '预警已标记为已处置')
    }
  },
  {
    url: '/api/report/center',
    method: 'get',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const data = reportCenterByTenant[tenantId]
      const keyword = (query.keyword || '').trim()
      const typeKey = query.typeKey || ''
      const records = data.records.filter((item) => {
        const keywordMatched = !keyword || item.name.includes(keyword) || item.creator.includes(keyword)
        return keywordMatched && (!typeKey || item.typeKey === typeKey)
      })
      return ok({
        catalog: data.catalog,
        types: REPORT_TYPES.map((item) => ({ label: item.name, value: item.key })),
        ...paginate(records, query)
      })
    }
  },
  {
    url: '/api/report/center/generate',
    method: 'post',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const type = REPORT_TYPES.find((item) => item.key === body?.typeKey)
      if (!type) return fail('报表类型不存在')
      const startDate = body?.startDate || '2026-10-30'
      const endDate = body?.endDate || '2026-11-05'
      const record = {
        id: `RC-${Date.now()}`,
        tenantId,
        name: `${type.name}（${startDate.slice(5)} 至 ${endDate.slice(5)}）`,
        type: type.name,
        typeKey: type.key,
        range: `${startDate} ~ ${endDate}`,
        format: body?.format || 'PDF',
        creator: user.realName,
        status: 'done',
        generatedAt: new Date().toISOString().slice(0, 16).replace('T', ' ')
      }
      reportCenterByTenant[tenantId].records.unshift(record)
      const catalog = reportCenterByTenant[tenantId].catalog.find((item) => item.key === type.key)
      if (catalog) {
        catalog.lastGenerated = endDate
        catalog.total += 1
      }
      return ok(record, '报表生成成功')
    }
  },
  {
    url: '/api/report/alarm',
    method: 'get',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const data = alarmByTenant[tenantId]
      const level = query.level || ''
      const status = query.status || ''
      const type = query.type || ''
      const filtered = data.list.filter(
        (item) =>
          (!level || item.level === level) &&
          (!status || item.status === status) &&
          (!type || item.type === type)
      )
      return ok({
        kpis: data.kpis,
        trend: data.trend,
        types: data.types,
        duration: data.duration,
        ...paginate(filtered, query)
      })
    }
  },
  {
    url: '/api/report/trace',
    method: 'get',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const data = traceStatsByTenant[tenantId]
      const keyword = (query.keyword || '').trim()
      const channel = query.channel || ''
      const result = query.result || ''
      const filtered = data.list.filter((item) => {
        const keywordMatched =
          !keyword || item.code.includes(keyword) || item.product.includes(keyword) || item.batchNo.includes(keyword)
        return keywordMatched && (!channel || item.channel === channel) && (!result || item.result === result)
      })
      return ok({
        kpis: data.kpis,
        trend: data.trend,
        regions: data.regions,
        channels: data.channels,
        ...paginate(filtered, query)
      })
    }
  }
]
