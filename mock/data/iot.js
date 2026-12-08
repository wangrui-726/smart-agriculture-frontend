import { alertList } from '../../src/mock/alerts'

const FARMS = {
  tenant001: { name: '智慧农业示范园', prefix: 'A 区' },
  tenant002: { name: '绿野生态农场', prefix: '绿野' },
  tenant003: { name: '云岭果蔬基地', prefix: '云岭' },
  tenant004: { name: '沃野家庭农场', prefix: '沃野' },
  tenant005: { name: '青禾蔬菜合作社', prefix: '青禾' },
  tenant006: { name: '丰泽农业园区', prefix: '丰泽' }
}

export const IOT_METRICS = [
  { key: 'temperature', name: '空气温度', unit: '℃', color: '#e5484d', min: 18, max: 34, amplitude: 3.2 },
  { key: 'humidity', name: '空气湿度', unit: '%', color: '#1f6feb', min: 45, max: 78, amplitude: 8 },
  { key: 'soil', name: '土壤湿度', unit: '%', color: '#16a75c', min: 28, max: 52, amplitude: 6 },
  { key: 'light', name: '光照强度', unit: 'klx', color: '#f59e0b', min: 8, max: 32, amplitude: 7 },
  { key: 'co2', name: 'CO₂ 浓度', unit: 'ppm', color: '#8a6cf5', min: 380, max: 620, amplitude: 55 }
]

const PLOT_TEMPLATES = [
  { suffix: '1 号棚', crop: '番茄' },
  { suffix: '2 号棚', crop: '黄瓜' },
  { suffix: '育苗棚', crop: '生菜' },
  { suffix: '试验田', crop: '水稻' }
]

const CAMERA_TEMPLATES = [
  { suffix: '1 号棚-东', scene: 'greenhouse', status: 'online', resolution: '1920×1080', fps: 25 },
  { suffix: '1 号棚-西', scene: 'greenhouse', status: 'online', resolution: '1920×1080', fps: 25 },
  { suffix: '育苗棚', scene: 'seedling', status: 'online', resolution: '2560×1440', fps: 30 },
  { suffix: '水稻田', scene: 'field', status: 'online', resolution: '1920×1080', fps: 25 },
  { suffix: '仓储区', scene: 'storage', status: 'offline', resolution: '1280×720', fps: 20 },
  { suffix: '园区大门', scene: 'gate', status: 'online', resolution: '1920×1080', fps: 25 }
]

// 告警数据与 PC 工作台 / 移动端共用同一份（src/mock/alerts.js），避免多端数据互相矛盾
const ALARM_LEVEL_MAP = { 严重: 'critical', 警告: 'warning', 提示: 'info' }
const ALARM_STATUS_MAP = { 未处理: 'pending', 处理中: 'processing', 已处理: 'handled' }

const HANDLERS = ['张大山', '李秀兰', '赵铁柱', '刘小梅']

function formatTime(date) {
  const pad = (value) => String(value).padStart(2, '0')
  return `${pad(date.getHours())}:${pad(date.getMinutes())}`
}

function round(value, digits = 1) {
  return Number(value.toFixed(digits))
}

function buildSeries(base, metric, plotIndex) {
  const times = []
  const values = []
  const start = new Date('2026-11-05T09:00:00')
  for (let index = 0; index < 24; index += 1) {
    const date = new Date(start.getTime() + index * 60 * 1000)
    times.push(formatTime(date))
    const wave = Math.sin((index + plotIndex * 3) * 0.55) * metric.amplitude
    const jitter = ((index * 7 + plotIndex * 5) % 7 - 3) * (metric.amplitude / 12)
    values.push(round(base + wave + jitter, metric.key === 'co2' ? 0 : 1))
  }
  return { times, values }
}

function buildIot(tenantId) {
  const farm = FARMS[tenantId]
  const plots = PLOT_TEMPLATES.map((template, index) => ({
    id: `P-${tenantId}-${index + 1}`,
    name: `${farm.prefix}${template.suffix}`,
    crop: template.crop
  }))

  const sensors = []
  const series = {}
  IOT_METRICS.forEach((metric) => {
    series[metric.key] = {
      name: metric.name,
      unit: metric.unit,
      color: metric.color,
      times: [],
      series: []
    }
  })

  plots.forEach((plot, plotIndex) => {
    IOT_METRICS.forEach((metric, metricIndex) => {
      const base = round((metric.min + metric.max) / 2, metric.key === 'co2' ? 0 : 1)
      const generated = buildSeries(base, metric, plotIndex)
      if (!series[metric.key].times.length) series[metric.key].times = generated.times
      series[metric.key].series.push({
        plotId: plot.id,
        plotName: plot.name,
        data: generated.values
      })
      sensors.push({
        id: `S-${tenantId}-${plotIndex + 1}-${metricIndex + 1}`,
        tenantId,
        plotId: plot.id,
        plotName: plot.name,
        metric: metric.key,
        metricName: metric.name,
        unit: metric.unit,
        value: generated.values[generated.values.length - 1],
        status: plotIndex === 3 && metric.key === 'co2' ? 'offline' : 'online',
        updatedAt: '2026-11-05 09:23'
      })
    })
  })

  const videos = CAMERA_TEMPLATES.map((camera, index) => {
    const plot = plots[index % plots.length]
    return {
      id: `V-${tenantId}-${index + 1}`,
      tenantId,
      name: `${farm.prefix}${camera.suffix}`,
      scene: camera.scene,
      plotName: plot.name,
      status: camera.status,
      resolution: camera.resolution,
      fps: camera.fps,
      onlineAt: camera.status === 'online' ? '2026-11-05 08:40' : '2026-11-04 17:20',
      storageDays: camera.status === 'online' ? 30 : 0
    }
  })

  const alarms = alertList.map((alert, index) => {
    const status = ALARM_STATUS_MAP[alert.status] || 'pending'
    const handled = status === 'handled'
    const processing = status === 'processing'
    const createdAt = alert.time
    const handledAt = handled
      ? (() => {
          const date = new Date(String(alert.time).replace(' ', 'T'))
          date.setMinutes(date.getMinutes() + 20)
          const pad = (value) => String(value).padStart(2, '0')
          return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
        })()
      : ''
    return {
      id: `A-${tenantId}-${String(index + 1).padStart(2, '0')}`,
      tenantId,
      title: `${farm.prefix}${alert.plot} · ${alert.content}`,
      type: alert.type,
      level: ALARM_LEVEL_MAP[alert.level] || 'info',
      device: alert.device,
      plot: `${farm.prefix}${alert.plot}`,
      status,
      description: '系统按预设阈值自动触发，请结合现场情况核实并处理。',
      createdAt,
      handler: handled ? HANDLERS[index % HANDLERS.length] : processing ? HANDLERS[(index + 1) % HANDLERS.length] : '',
      handledAt,
      duration: handled ? round(0.8 + (index % 4) * 0.5, 1) : 0,
      note: handled ? '已现场核查并调整阈值，设备恢复正常。' : ''
    }
  })

  return { tenantId, farmName: farm.name, plots, sensors, series, videos, alarms }
}

const TENANT_IDS = Object.keys(FARMS)
export const iotByTenant = TENANT_IDS.reduce((acc, tenantId) => {
  acc[tenantId] = buildIot(tenantId)
  return acc
}, {})
