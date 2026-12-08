import { ok, fail, paginate } from './_utils'
import { resolveUser, currentTenantId } from './_guard'
import { traceBatches, traceReports } from './data/trace'

function toItems(body) {
  const project = body?.project || '毒死蜱'
  return [
    {
      name: project,
      result: body?.result || '0.010',
      limit: body?.limit || '≤ 0.05',
      unit: body?.unit || 'mg/kg'
    },
    { name: '克百威', result: '0.008', limit: '≤ 0.02', unit: 'mg/kg' },
    { name: '铅（Pb）', result: '0.021', limit: '≤ 0.1', unit: 'mg/kg' }
  ]
}

export default [
  {
    url: '/api/trace/batch/list',
    method: 'get',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const keyword = (query.keyword || '').trim()
      const crop = query.crop || ''
      const status = query.status || ''
      const startDate = query.startDate || ''
      const endDate = query.endDate || ''
      const list = traceBatches.filter((item) => {
        const tenantMatched = item.tenantId === tenantId
        const keywordMatched = !keyword || item.batchNo.includes(keyword) || item.crop.includes(keyword)
        const cropMatched = !crop || item.crop === crop
        const statusMatched = !status || item.status === status
        const dateMatched =
          (!startDate || item.harvestDate >= startDate) && (!endDate || item.harvestDate <= endDate)
        return tenantMatched && keywordMatched && cropMatched && statusMatched && dateMatched
      })
      return ok(paginate(list, query))
    }
  },
  {
    url: '/api/trace/batch',
    method: 'post',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      if (!body?.batchNo || !body?.crop) return fail('批次号与作物不能为空')
      if (traceBatches.some((item) => item.tenantId === tenantId && item.batchNo === body.batchNo)) {
        return fail('该批次号已存在')
      }
      const record = {
        id: `B-${Date.now()}`,
        tenantId,
        batchNo: body.batchNo,
        crop: body.crop,
        plotName: body.plotName || '',
        harvestDate: body.harvestDate || new Date().toISOString().slice(0, 10),
        quantity: Number(body.quantity) || 0,
        unit: body.unit || 'kg',
        traceCodeCount: Number(body.traceCodeCount) || 0,
        status: body.status || 'pending',
        operator: user.realName,
        createdAt: new Date().toISOString().slice(0, 16).replace('T', ' ')
      }
      traceBatches.unshift(record)
      return ok(record, '批次创建成功')
    }
  },
  {
    url: '/api/trace/batch',
    method: 'put',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const record = traceBatches.find((item) => item.id === body?.id && item.tenantId === tenantId)
      if (!record) return fail('批次不存在', 404)
      const allowed = ['batchNo', 'crop', 'plotName', 'harvestDate', 'quantity', 'unit', 'traceCodeCount', 'status']
      allowed.forEach((key) => {
        if (body[key] !== undefined) {
          record[key] = ['quantity', 'traceCodeCount'].includes(key) ? Number(body[key]) : body[key]
        }
      })
      if (record.status === 'active' && record.traceCodeCount === 0) {
        record.traceCodeCount = Math.round(record.quantity / 5)
      }
      return ok(record, '批次更新成功')
    }
  },
  {
    url: '/api/trace/batch',
    method: 'delete',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const index = traceBatches.findIndex((item) => item.id === query.id && item.tenantId === tenantId)
      if (index === -1) return fail('批次不存在', 404)
      traceBatches.splice(index, 1)
      return ok(null, '批次已删除')
    }
  },
  {
    url: '/api/trace/report/list',
    method: 'get',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const keyword = (query.keyword || '').trim()
      const conclusion = query.conclusion || ''
      const list = traceReports.filter((item) => {
        const tenantMatched = item.tenantId === tenantId
        const keywordMatched =
          !keyword ||
          item.reportNo.includes(keyword) ||
          item.batchNo.includes(keyword) ||
          item.crop.includes(keyword)
        const conclusionMatched = !conclusion || item.conclusion === conclusion
        return tenantMatched && keywordMatched && conclusionMatched
      })
      return ok(paginate(list, query))
    }
  },
  {
    // 同时匹配 /api/trace/report/detail/123（前端路径变量）与 ?id=123（查询参数）
    url: /\/api\/trace\/report\/detail(?:\/(.+))?/,
    method: 'get',
    response: ({ headers, query, url }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const pathId = url?.match(/\/api\/trace\/report\/detail\/(.+?)(?:\?|$)/)?.[1]
      const id = pathId || query.id
      const record = traceReports.find((item) => String(item.id) === String(id) && item.tenantId === tenantId)
      if (!record) return fail('检测报告不存在', 404)
      return ok(record)
    }
  },
  {
    url: '/api/trace/report',
    method: 'post',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      if (!body?.batchNo || !body?.institution) return fail('批次号与检测机构不能为空')
      const batch = traceBatches.find((item) => item.tenantId === tenantId && item.batchNo === body.batchNo)
      const reportDate = body.reportDate || new Date().toISOString().slice(0, 10)
      const record = {
        id: `R-${Date.now()}`,
        tenantId,
        reportNo: `R-${reportDate.replace(/-/g, '')}-${String(traceReports.length + 1).padStart(3, '0')}`,
        batchNo: body.batchNo,
        crop: batch?.crop || body.crop || '—',
        institution: body.institution,
        inspector: body.inspector || user.realName,
        conclusion: body.conclusion || 'pending',
        reportDate,
        items: toItems(body)
      }
      traceReports.unshift(record)
      return ok(record, '检测报告创建成功')
    }
  },
  {
    url: '/api/trace/report',
    method: 'delete',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const index = traceReports.findIndex((item) => item.id === query.id && item.tenantId === tenantId)
      if (index === -1) return fail('检测报告不存在', 404)
      traceReports.splice(index, 1)
      return ok(null, '检测报告已删除')
    }
  }
]
