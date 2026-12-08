import { ok, fail } from './_utils'
import {
  mobileStats,
  mobileTodos,
  mobileEnvMetrics,
  mobileCameras,
  mobileTask,
  mobileTaskSteps,
  mobileWorkLogs,
  mobileParcels,
  mobileParcelEnv,
  mobileControlDevices,
  mobileProfileSummary,
  alertList
} from './data/mobile'

const pad = (value) => String(value).padStart(2, '0')

function formatNow() {
  const date = new Date()
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

export default [
  {
    url: '/api/mobile/dashboard',
    method: 'get',
    response: () => {
      const today = formatNow().slice(0, 10)
      return ok({
        stats: mobileStats,
        todos: mobileTodos,
        alerts: alertList.slice(0, 5),
        todayAlertCount: alertList.filter((item) => item.time.slice(0, 10) === today).length
      })
    }
  },
  {
    url: '/api/mobile/env',
    method: 'get',
    response: () => ok({ updateTime: '2026-11-03 10:30', metrics: mobileEnvMetrics })
  },
  {
    url: '/api/mobile/env/refresh',
    method: 'post',
    response: () => {
      mobileEnvMetrics.forEach((item) => {
        const amplitude = Math.max(item.value * 0.02, 0.1)
        const next = item.value + (Math.random() * 2 - 1) * amplitude
        item.value = Math.max(
          Number((10 ** -item.precision).toFixed(item.precision)),
          Number(next.toFixed(item.precision))
        )
      })
      return ok({ updateTime: formatNow(), metrics: mobileEnvMetrics })
    }
  },
  {
    url: '/api/mobile/videos',
    method: 'get',
    response: () => ok({ cameras: mobileCameras, snapshotImage: '/images/mobile/greenhouse-cam.jpg' })
  },
  {
    url: '/api/mobile/task',
    method: 'get',
    response: () => ok({ task: mobileTask, steps: mobileTaskSteps, workLogs: mobileWorkLogs })
  },
  {
    url: '/api/mobile/task/worklog',
    method: 'post',
    response: ({ body }) => {
      const start = String(body?.start || '')
      const end = String(body?.end || '')
      const hours = Number(body?.hours)
      if (!/^\d{2}:\d{2}$/.test(start) || !/^\d{2}:\d{2}$/.test(end)) return fail('请输入 HH:mm 格式的时间')
      if (!Number.isFinite(hours) || hours <= 0) return fail('结束时间需晚于开始时间')

      const date = new Date()
      const record = {
        id: Date.now(),
        date: `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`,
        start,
        end,
        hours
      }
      mobileWorkLogs.unshift(record)
      return ok(record, `已记录工时 ${hours} 小时`)
    }
  },
  {
    url: '/api/mobile/task/punch',
    method: 'post',
    response: ({ body }) => {
      const photos = Array.isArray(body?.photos) ? body.photos : []
      if (!photos.length) return fail('请先拍照上传执行照片')
      return ok({ punchTime: formatNow() }, '打卡成功，照片已上传')
    }
  },
  {
    url: '/api/mobile/parcels',
    method: 'get',
    response: () => ok({ list: mobileParcels, envByParcel: mobileParcelEnv })
  },
  {
    url: '/api/mobile/control/devices',
    method: 'get',
    response: () => ok({ list: mobileControlDevices })
  },
  {
    url: '/api/mobile/control/switch',
    method: 'put',
    response: ({ body }) => {
      const device = mobileControlDevices.find((item) => item.id === body?.id)
      if (!device) return fail('设备不存在', 404)
      if (device.status !== 'online') return fail(`${device.name} 已离线`)
      device.running = Boolean(body?.running)
      return ok(device, `${device.name} 已${device.running ? '开启' : '停止'}`)
    }
  },
  {
    url: '/api/mobile/control/batch',
    method: 'put',
    response: ({ body }) => {
      const running = Boolean(body?.running)
      const targets = mobileControlDevices.filter((item) => item.status === 'online')
      if (!targets.length) return fail('当前没有在线设备')
      targets.forEach((item) => {
        item.running = running
      })
      return ok({ count: targets.length }, running ? '已批量开启' : '已批量停止')
    }
  },
  {
    url: '/api/mobile/harvests',
    method: 'post',
    response: ({ body }) => {
      const crop = String(body?.crop || '').trim()
      const parcel = String(body?.parcel || '').trim()
      const date = String(body?.date || '').trim()
      const yieldValue = Number(body?.yield)
      if (!crop || !parcel || !date) return fail('采收登记信息不完整')
      if (!Number.isFinite(yieldValue) || yieldValue <= 0) return fail('请输入正确的产量')
      if (!['A', 'B', 'C'].includes(body?.grade)) return fail('品级不合法')

      const record = {
        id: Date.now(),
        crop,
        parcel,
        date,
        yield: yieldValue,
        grade: body.grade,
        remark: body?.remark || '',
        photos: Array.isArray(body?.photos) ? body.photos : [],
        createdAt: formatNow()
      }
      return ok(record, '采收登记已提交')
    }
  },
  {
    url: '/api/mobile/alerts',
    method: 'get',
    response: () => ok({ list: alertList })
  },
  {
    url: '/api/mobile/alerts/handle',
    method: 'put',
    response: ({ body }) => {
      const record = alertList.find((item) => item.id === body?.id)
      if (!record) return fail('告警不存在', 404)
      record.status = '已处理'
      return ok(record, '告警已标记为已处理')
    }
  },
  {
    url: '/api/mobile/profile/summary',
    method: 'get',
    response: () => ok(mobileProfileSummary)
  }
]
