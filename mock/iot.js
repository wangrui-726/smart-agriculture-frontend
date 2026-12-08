import { ok, fail, paginate } from './_utils'
import { resolveUser, currentTenantId } from './_guard'
import { iotByTenant, IOT_METRICS } from './data/iot'

const SCENE_LABELS = {
  greenhouse: '温室大棚',
  seedling: '育苗棚',
  field: '大田',
  storage: '仓储区',
  gate: '园区大门'
}

const ALARM_STATUS = ['pending', 'processing', 'handled']

function formatNow() {
  const date = new Date()
  const pad = (value) => String(value).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

function calcDuration(createdAt) {
  const started = Date.parse(String(createdAt || '').replace(' ', 'T'))
  const elapsed = Number.isNaN(started) ? 0 : (Date.now() - started) / 3600000
  if (!Number.isFinite(elapsed) || elapsed <= 0) return 1.2
  return Number(elapsed.toFixed(1))
}

function tenantData(headers) {
  const user = resolveUser({ headers })
  if (!user) return null
  return { user, tenantId: currentTenantId({ headers }, user) }
}

function alarmStats(list) {
  const countBy = (predicate) => list.filter(predicate).length
  const handled = countBy((item) => item.status === 'handled')
  return {
    total: list.length,
    pending: countBy((item) => item.status === 'pending'),
    processing: countBy((item) => item.status === 'processing'),
    handled,
    critical: countBy((item) => item.level === 'critical'),
    handledRate: list.length ? Math.round((handled / list.length) * 100) : 0
  }
}

export default [
  {
    url: '/api/iot/sensors',
    method: 'get',
    response: ({ headers }) => {
      const context = tenantData(headers)
      if (!context) return fail('登录状态已失效，请重新登录', 401)
      const data = iotByTenant[context.tenantId]
      const online = data.sensors.filter((item) => item.status === 'online').length
      return ok({
        tenantId: context.tenantId,
        farmName: data.farmName,
        plots: data.plots,
        metrics: IOT_METRICS,
        sensors: data.sensors,
        series: data.series,
        stats: {
          total: data.sensors.length,
          online,
          offline: data.sensors.length - online,
          plotCount: data.plots.length,
          updatedAt: '2026-11-05 09:23'
        }
      })
    }
  },
  {
    url: '/api/iot/videos',
    method: 'get',
    response: ({ headers, query }) => {
      const context = tenantData(headers)
      if (!context) return fail('登录状态已失效，请重新登录', 401)
      const cameras = iotByTenant[context.tenantId].videos
      const keyword = (query.keyword || '').trim()
      const status = query.status || ''
      const scene = query.scene || ''
      const list = cameras.filter((item) => {
        const keywordMatched = !keyword || item.name.includes(keyword) || item.plotName.includes(keyword)
        return keywordMatched && (!status || item.status === status) && (!scene || item.scene === scene)
      })
      const online = cameras.filter((item) => item.status === 'online').length
      return ok({
        list,
        stats: {
          total: cameras.length,
          online,
          offline: cameras.length - online,
          storageDays: Math.max(...cameras.map((item) => item.storageDays), 0)
        },
        scenes: Object.entries(SCENE_LABELS).map(([value, label]) => ({ value, label }))
      })
    }
  },
  {
    url: '/api/iot/alarms',
    method: 'get',
    response: ({ headers, query }) => {
      const context = tenantData(headers)
      if (!context) return fail('登录状态已失效，请重新登录', 401)
      const alarms = iotByTenant[context.tenantId].alarms
      const keyword = (query.keyword || '').trim()
      const level = query.level || ''
      const status = query.status || ''
      const type = query.type || ''
      const filtered = alarms
        .filter((item) => {
          const keywordMatched =
            !keyword ||
            item.title.includes(keyword) ||
            item.device.includes(keyword) ||
            item.plot.includes(keyword)
          return (
            keywordMatched &&
            (!level || item.level === level) &&
            (!status || item.status === status) &&
            (!type || item.type === type)
          )
        })
        .slice()
        .sort((a, b) => (a.createdAt < b.createdAt ? 1 : -1))
      return ok({
        stats: alarmStats(alarms),
        types: Array.from(new Set(alarms.map((item) => item.type))),
        ...paginate(filtered, query)
      })
    }
  },
  {
    url: '/api/iot/alarms/status',
    method: 'put',
    response: ({ headers, body }) => {
      const context = tenantData(headers)
      if (!context) return fail('登录状态已失效，请重新登录', 401)
      const record = iotByTenant[context.tenantId].alarms.find((item) => item.id === body?.id)
      if (!record) return fail('告警记录不存在', 404)

      const target = String(body?.status || '')
      if (!ALARM_STATUS.includes(target)) return fail('目标状态不合法')
      if (target === record.status) return fail('当前告警已处于该状态')

      // 状态机严格按 待处理 → 处理中 → 已处理 顺序流转，禁止跳级
      const allowed = { pending: ['processing'], processing: ['handled'], handled: [] }
      if (!allowed[record.status].includes(target)) {
        return fail(`不允许从「${record.status}」流转到「${target}」`)
      }

      const note = String(body?.note || '').trim()
      if (target === 'handled') {
        if (!note) return fail('标记已处理时必须填写处理说明')
        if (note.length > 80) return fail('处理说明不能超过 80 个字符')
        record.status = 'handled'
        record.handler = context.user.realName
        record.handledAt = formatNow()
        record.note = note
        record.duration = calcDuration(record.createdAt)
        return ok(record, '告警已标记为已处理')
      }

      record.status = 'processing'
      record.handler = context.user.realName
      record.handledAt = ''
      return ok(record, '告警已开始处理')
    }
  }
]
