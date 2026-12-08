import { ok, fail } from './_utils'
import {
  iotDeviceCatalog,
  iotDeviceDetails,
  iotDeviceHours,
  iotTemperatureSeries,
  iotCommLogs,
  iotStrategies,
  iotControlDevices,
  iotCommandLogs
} from './data/iotManage'

const pad = (value) => String(value).padStart(2, '0')

function formatNow() {
  const date = new Date()
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

function pushCommandLog(device, action) {
  iotCommandLogs.unshift({
    id: Date.now() + Math.random(),
    time: formatNow(),
    device: device.name,
    action
  })
  if (iotCommandLogs.length > 30) iotCommandLogs.length = 30
}

function applyRunning(device, running) {
  device.running = running
  device.lastCommand = `${formatNow()} ${running ? '开启' : '停止'}`
  pushCommandLog(device, running ? '开启' : '停止')
}

export default [
  {
    url: '/api/iot/devices',
    method: 'get',
    response: ({ query }) => {
      const keyword = String(query.keyword || '').trim()
      const type = query.type || ''
      const status = query.status || ''
      const list = iotDeviceCatalog.filter((item) => {
        const matchKeyword = !keyword || item.name.includes(keyword) || item.location.includes(keyword)
        return matchKeyword && (!type || item.type === type) && (!status || item.status === status)
      })
      return ok({ list })
    }
  },
  {
    // 同时匹配 /api/iot/devices/detail/123（前端路径变量）与 ?id=123（查询参数）
    url: /\/api\/iot\/devices\/detail(?:\/(\d+))?/,
    method: 'get',
    response: ({ query, url }) => {
      const pathId = url?.match(/\/api\/iot\/devices\/detail\/(\d+)/)?.[1]
      const id = Number(pathId || query.id)
      const device = iotDeviceDetails.find((item) => item.id === id) || iotDeviceDetails[0]
      return ok({
        device,
        hours: iotDeviceHours,
        temperature: iotTemperatureSeries,
        commLogs: iotCommLogs
      })
    }
  },
  {
    url: '/api/iot/strategies',
    method: 'get',
    response: () => ok({ list: iotStrategies })
  },
  {
    url: '/api/iot/strategies',
    method: 'post',
    response: ({ body }) => {
      const name = String(body?.name || '').trim()
      if (!name) return fail('请输入策略名称')
      if (body?.triggerType === 'env' && (!body?.sensor || !body?.operator || body?.threshold === '' || body?.threshold === undefined)) {
        return fail('环境触发策略需完整填写传感器、比较方式与阈值')
      }
      if (body?.triggerType === 'timer' && !body?.scheduleTime) {
        return fail('定时触发策略需选择触发时间')
      }
      if (!body?.targetDevice || !body?.action) return fail('请选择执行设备与执行动作')

      const record = {
        id: Date.now(),
        name,
        triggerType: body.triggerType || 'env',
        sensor: body.sensor || 'temperature',
        operator: body.operator || 'gt',
        threshold: Number(body.threshold) || 0,
        scheduleTime: body.scheduleTime || '',
        targetDevice: body.targetDevice,
        action: body.action,
        enabled: true
      }
      iotStrategies.unshift(record)
      return ok(record, '策略保存成功')
    }
  },
  {
    url: '/api/iot/strategies',
    method: 'delete',
    response: ({ query }) => {
      const id = Number(query.id)
      const index = iotStrategies.findIndex((item) => item.id === id)
      if (index === -1) return fail('策略不存在', 404)
      iotStrategies.splice(index, 1)
      return ok(null, '策略已删除')
    }
  },
  {
    url: '/api/iot/strategies/status',
    method: 'put',
    response: ({ body }) => {
      const record = iotStrategies.find((item) => item.id === body?.id)
      if (!record) return fail('策略不存在', 404)
      record.enabled = Boolean(body?.enabled)
      return ok(record, record.enabled ? '策略已启用' : '策略已停用')
    }
  },
  {
    url: '/api/iot/control/devices',
    method: 'get',
    response: () => ok({ list: iotControlDevices, logs: iotCommandLogs })
  },
  {
    url: '/api/iot/control/switch',
    method: 'put',
    response: ({ body }) => {
      const device = iotControlDevices.find((item) => item.id === body?.id)
      if (!device) return fail('设备不存在', 404)
      if (device.status !== 'online') return fail('设备离线，无法下发控制指令')
      const running = Boolean(body?.running)
      applyRunning(device, running)
      return ok(device, `指令下发成功：${device.name} 已${running ? '开启' : '停止'}`)
    }
  },
  {
    url: '/api/iot/control/batch',
    method: 'put',
    response: ({ body }) => {
      const running = Boolean(body?.running)
      const ids = Array.isArray(body?.ids) ? body.ids : null
      const targets = iotControlDevices.filter((item) => {
        if (item.status !== 'online') return false
        return ids ? ids.includes(item.id) : true
      })
      if (!targets.length) return fail('当前没有可控制的在线设备')
      targets.forEach((item) => applyRunning(item, running))
      return ok({ count: targets.length }, `已向 ${targets.length} 台在线设备下发指令`)
    }
  }
]
