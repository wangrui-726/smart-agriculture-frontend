import { buildOverview } from './board'
import { iotByTenant, IOT_METRICS } from './iot'
import { gisByTenant } from './gis'

const MONTHS = ['6 月', '7 月', '8 月', '9 月', '10 月', '11 月']
const WEEK_DAYS = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

const TENANT_SCALE = {
  tenant001: 1,
  tenant002: 0.82,
  tenant003: 0.65,
  tenant004: 0.72,
  tenant005: 0.58,
  tenant006: 0.9
}

const LABOR_NAMES = ['张大山', '李秀兰', '赵铁柱', '刘小梅', '王芳', '陈强']

function round(value, digits = 1) {
  return Number(value.toFixed(digits))
}

function waveSeries(base, amplitude, length = 12, phase = 0, digits = 1) {
  return Array.from({ length }, (_, index) =>
    round(base + Math.sin((index + phase) / 1.6) * amplitude, digits)
  )
}

function scaleOf(tenantId) {
  return TENANT_SCALE[tenantId] || 0.75
}

function buildOverviewScreen(tenantId) {
  const overview = buildOverview(tenantId)
  const gis = gisByTenant[tenantId]
  const iot = iotByTenant[tenantId]
  const scale = scaleOf(tenantId)
  const area = overview.kpis.find((item) => item.key === 'area')?.value || 1000
  const pending = iot.alarms.filter((item) => item.status === 'pending').length
  const cropGroups = gis.plots.reduce((result, plot) => {
    result[plot.crop] = (result[plot.crop] || 0) + 1
    return result
  }, {})

  return {
    tenantId,
    farmName: gis.farmName,
    updatedAt: '2026-11-05 09:32',
    kpis: [
      {
        label: '园区总面积',
        value: area,
        unit: '亩',
        trend: 4.2,
        color: 'cyan',
        icon: 'MapLocation'
      },
      {
        label: '在线设备',
        value: overview.kpis.find((item) => item.key === 'device')?.value || 0,
        unit: '台',
        trend: 2.8,
        color: 'blue',
        icon: 'Cpu'
      },
      {
        label: '今日产量',
        value: round(6.2 * scale, 1),
        unit: '吨',
        trend: 6.8,
        color: 'green',
        icon: 'Goods'
      },
      {
        label: '待处理告警',
        value: pending,
        unit: '条',
        trend: -8.4,
        color: 'orange',
        icon: 'Bell'
      },
      {
        label: '溯源批次',
        value: overview.kpis.find((item) => item.key === 'trace')?.value || 0,
        unit: '批',
        trend: 12.5,
        color: 'purple',
        icon: 'Postcard'
      }
    ],
    weather: {
      ...overview.weather,
      wind: '东南风 2 级',
      sunrise: '06:24',
      sunset: '17:16',
      rainfall: '0 mm',
      forecast: '未来 3 天以晴为主，适宜田间作业'
    },
    envTrend: {
      ...overview.envTrend,
      units: { temperature: '℃', humidity: '%', soil: '%' }
    },
    yieldTrend: {
      months: MONTHS,
      series: [
        { name: '番茄', data: [92, 105, 118, 124, 110, 98].map((item) => round(item * scale, 0)) },
        { name: '黄瓜', data: [76, 84, 96, 102, 108, 94].map((item) => round(item * scale, 0)) },
        { name: '叶菜', data: [54, 62, 68, 74, 71, 66].map((item) => round(item * scale, 0)) }
      ]
    },
    cropDistribution: Object.entries(cropGroups).map(([name, count]) => ({
      name,
      value: round((area * count) / gis.plots.length, 1)
    })),
    devicePie: overview.devicePie,
    alarmFeed: iot.alarms.slice(0, 8).map((item) => ({
      id: item.id,
      title: item.title,
      level: item.level,
      status: item.status,
      plot: item.plot,
      time: item.createdAt.slice(11, 16)
    })),
    pendingAlarms: pending
  }
}

function buildEnvironmentScreen(tenantId) {
  const iot = iotByTenant[tenantId]
  const overview = buildOverview(tenantId)
  const scale = scaleOf(tenantId)
  const sensors = iot.sensors

  const metrics = IOT_METRICS.map((metric) => {
    const rows = sensors.filter((item) => item.metric === metric.key && item.status === 'online')
    const average = rows.length
      ? rows.reduce((total, item) => total + item.value, 0) / rows.length
      : (metric.min + metric.max) / 2
    const warning = average > metric.max - metric.amplitude || average < metric.min + metric.amplitude
    return {
      key: metric.key,
      name: metric.name,
      unit: metric.unit,
      color: metric.color,
      value: round(average, metric.key === 'co2' ? 0 : 1),
      min: metric.min,
      max: metric.max,
      status: warning ? 'warning' : 'normal',
      trend: round((average - (metric.min + metric.max) / 2) / 2, 1)
    }
  })

  const plotBars = iot.plots.map((plot) => {
    const sensor = sensors.find(
      (item) => item.plotId === plot.id && item.metric === 'temperature'
    )
    return { name: plot.name, value: sensor?.value ?? 0, crop: plot.crop }
  })

  return {
    tenantId,
    farmName: iot.farmName,
    updatedAt: '2026-11-05 09:32',
    weather: {
      ...overview.weather,
      wind: '东南风 2 级',
      rainfall: '0 mm',
      forecast: '昼夜温差较大，建议夜间开启保温措施'
    },
    metrics,
    temperatureTrend: {
      times: iot.series.temperature.times,
      series: iot.series.temperature.series
    },
    humidityTrend: {
      times: iot.series.humidity.times,
      series: iot.series.humidity.series
    },
    lightTrend: {
      times: iot.series.light.times,
      series: iot.series.light.series.slice(0, 2)
    },
    plotBars,
    sensorStats: {
      total: sensors.length,
      online: sensors.filter((item) => item.status === 'online').length,
      offline: sensors.filter((item) => item.status === 'offline').length
    },
    offlineSensors: sensors
      .filter((item) => item.status === 'offline')
      .map((item) => ({
        id: item.id,
        plotName: item.plotName,
        metricName: item.metricName,
        updatedAt: item.updatedAt
      })),
    forecast: WEEK_DAYS.slice(0, 5).map((day, index) => ({
      day,
      weather: index === 2 ? '多云' : '晴',
      high: round(24 + index * 0.8 + scale, 0),
      low: round(14 + index * 0.4 + scale, 0),
      humidity: round(58 + (index % 3) * 4 + scale * 5, 0)
    })),
    alarms: iot.alarms
      .filter((item) => ['温度异常', '湿度异常', '土壤缺水', '环境异常', '光照不足'].includes(item.type))
      .slice(0, 6)
      .map((item) => ({
        id: item.id,
        title: item.title,
        level: item.level,
        status: item.status,
        plot: item.plot,
        time: item.createdAt.slice(11, 16)
      }))
  }
}

function buildFarmScreen(tenantId) {
  const iot = iotByTenant[tenantId]
  const gis = gisByTenant[tenantId]
  const overview = buildOverview(tenantId)
  const scale = scaleOf(tenantId)
  const area = overview.kpis.find((item) => item.key === 'area')?.value || 1000

  const harvestRecords = gis.plots.slice(0, 6).map((plot, index) => ({
    batch: `H-20261105-${String(index + 1).padStart(2, '0')}`,
    crop: plot.crop,
    plot: plot.name,
    weight: round(1.2 * scale + index * 0.35, 1),
    time: `11-05 ${String(8 + index).padStart(2, '0')}:20`,
    status: index < 4 ? 'qualified' : 'pending'
  }))

  return {
    tenantId,
    farmName: gis.farmName,
    updatedAt: '2026-11-05 09:32',
    kpis: [
      { label: '种植面积', value: area, unit: '亩', trend: 4.2, color: 'cyan', icon: 'MapLocation' },
      { label: '采收完成率', value: 86, unit: '%', trend: 5.6, color: 'green', icon: 'Goods' },
      {
        label: '今日农事任务',
        value: 12 + Math.round(scale * 3),
        unit: '项',
        trend: -3.1,
        color: 'blue',
        icon: 'Tickets'
      },
      {
        label: '本月用工',
        value: round(486 * scale, 0),
        unit: '工时',
        trend: 2.4,
        color: 'orange',
        icon: 'Clock'
      }
    ],
    harvestTrend: {
      months: MONTHS,
      series: [
        { name: '采收量', data: [62, 74, 86, 94, 102, 96].map((item) => round(item * scale, 0)) },
        { name: '目标量', data: [70, 80, 90, 100, 110, 104].map((item) => round(item * scale, 0)) }
      ]
    },
    cropProgress: gis.plots.map((plot, index) => ({
      name: plot.name,
      crop: plot.crop,
      value: Math.min(100, 72 + index * 6),
      area: plot.area,
      status: plot.status
    })),
    cropDistribution: (() => {
      const groups = gis.plots.reduce((result, plot) => {
        result[plot.crop] = (result[plot.crop] || 0) + 1
        return result
      }, {})
      return Object.entries(groups).map(([name, count]) => ({
        name,
        value: round((area * count) / gis.plots.length, 1)
      }))
    })(),
    operationTypes: [
      { name: '灌溉', value: round(28 * scale, 0) },
      { name: '施肥', value: round(22 * scale, 0) },
      { name: '植保', value: round(16 * scale, 0) },
      { name: '整枝', value: round(14 * scale, 0) },
      { name: '采收', value: round(32 * scale, 0) }
    ],
    harvestRecords,
    tasks: [
      {
        id: 'T1',
        title: '1 号棚番茄整枝与绑蔓',
        plot: gis.plots[0]?.name,
        owner: LABOR_NAMES[0],
        status: 'processing',
        deadline: '今日 16:00'
      },
      {
        id: 'T2',
        title: '2 号棚黄瓜水肥一体化',
        plot: gis.plots[1]?.name,
        owner: LABOR_NAMES[1],
        status: 'pending',
        deadline: '今日 18:00'
      },
      {
        id: 'T3',
        title: '育苗棚生菜间苗',
        plot: gis.plots[2]?.name,
        owner: LABOR_NAMES[2],
        status: 'processing',
        deadline: '明日 10:00'
      },
      {
        id: 'T4',
        title: '试验田水稻虫情巡查',
        plot: gis.plots[3]?.name,
        owner: LABOR_NAMES[3],
        status: 'pending',
        deadline: '明日 14:00'
      },
      {
        id: 'T5',
        title: '仓储区采收筐消毒',
        plot: '仓储区',
        owner: LABOR_NAMES[4],
        status: 'handled',
        deadline: '已完成'
      }
    ],
    laborRanking: LABOR_NAMES.map((name, index) => ({
      name,
      hours: round((82 - index * 7.5) * scale, 1),
      tasks: 24 - index * 3,
      efficiency: 96 - index * 4
    })),
    recentAlarms: iot.alarms.slice(0, 4).map((item) => ({
      id: item.id,
      title: item.title,
      level: item.level,
      time: item.createdAt.slice(11, 16)
    }))
  }
}

function buildDeviceScreen(tenantId) {
  const iot = iotByTenant[tenantId]
  const overview = buildOverview(tenantId)
  const scale = scaleOf(tenantId)
  const sensors = iot.sensors
  const videos = iot.videos
  const total = sensors.length + videos.length
  const online =
    sensors.filter((item) => item.status === 'online').length +
    videos.filter((item) => item.status === 'online').length
  const faultAlarms = iot.alarms.filter((item) =>
    ['设备离线', '设备异常'].includes(item.type)
  )

  const deviceList = [
    ...sensors.slice(0, 6).map((item) => ({
      id: item.id,
      name: `${item.metricName}传感器`,
      type: '环境监测',
      plot: item.plotName,
      status: item.status,
      lastReport: item.updatedAt.slice(11, 16),
      uptime: 99.2
    })),
    ...videos.slice(0, 4).map((item) => ({
      id: item.id.replace(/V-/, 'CAM-'),
      name: item.name,
      type: '视频监控',
      plot: item.plotName,
      status: item.status,
      lastReport: item.onlineAt.slice(11, 16),
      uptime: item.status === 'online' ? 98.6 : 76.4
    }))
  ]

  const typeGroups = sensors.reduce((result, item) => {
    result[item.metricName] = (result[item.metricName] || 0) + 1
    return result
  }, {})
  typeGroups['视频监控'] = videos.length

  return {
    tenantId,
    farmName: iot.farmName,
    updatedAt: '2026-11-05 09:32',
    kpis: [
      { label: '接入设备', value: total, unit: '台', trend: 3.2, color: 'cyan', icon: 'Cpu' },
      {
        label: '设备在线率',
        value: round((online / total) * 100, 1),
        unit: '%',
        trend: 1.6,
        color: 'green',
        icon: 'Connection'
      },
      {
        label: '异常告警',
        value: faultAlarms.length,
        unit: '条',
        trend: -6.4,
        color: 'orange',
        icon: 'Warning'
      },
      {
        label: '平均无故障',
        value: 168,
        unit: '小时',
        trend: 8.5,
        color: 'purple',
        icon: 'Timer'
      }
    ],
    onlineTrend: {
      days: WEEK_DAYS,
      data: [96.2, 97.5, 95.8, 98.1, 97.2, 98.6, round((online / total) * 100, 1)]
    },
    typeDistribution: Object.entries(typeGroups).map(([name, value]) => ({ name, value })),
    faultTypes: (() => {
      const groups = faultAlarms.reduce((result, item) => {
        result[item.type] = (result[item.type] || 0) + 1
        return result
      }, {})
      return Object.entries(groups).map(([name, value]) => ({ name, value }))
    })(),
    deviceList,
    maintenance: [
      { device: '1 号棚温湿度传感器', planDate: '2026-11-08', owner: '李秀兰', status: 'pending' },
      { device: '智能灌溉主阀', planDate: '2026-11-12', owner: '张大山', status: 'pending' },
      { device: '育苗棚摄像头', planDate: '2026-11-15', owner: '赵铁柱', status: 'pending' },
      { device: '3 号棚卷膜控制柜', planDate: '2026-11-06', owner: '刘小梅', status: 'warning' },
      { device: '仓储区采集终端', planDate: '2026-11-20', owner: '王芳', status: 'done' }
    ],
    deviceAlarms: faultAlarms.slice(0, 6).map((item) => ({
      id: item.id,
      title: item.title,
      level: item.level,
      status: item.status,
      device: item.device,
      time: item.createdAt.slice(11, 16)
    })),
    overviewDevices: overview.devices.slice(0, 4),
    maintenanceRate: round(92 * scale, 0)
  }
}

export const screenByTenant = {
  overview: {},
  environment: {},
  farm: {},
  device: {}
}

Object.keys(iotByTenant).forEach((tenantId) => {
  screenByTenant.overview[tenantId] = buildOverviewScreen(tenantId)
  screenByTenant.environment[tenantId] = buildEnvironmentScreen(tenantId)
  screenByTenant.farm[tenantId] = buildFarmScreen(tenantId)
  screenByTenant.device[tenantId] = buildDeviceScreen(tenantId)
})
