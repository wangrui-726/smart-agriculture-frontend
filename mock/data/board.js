const HOURS = [
  '00:00', '02:00', '04:00', '06:00', '08:00', '10:00',
  '12:00', '14:00', '16:00', '18:00', '20:00', '22:00'
]

const TENANT_BOARD = {
  tenant001: {
    area: 1260,
    deviceTotal: 128,
    deviceOnline: 119,
    workorderPending: 12,
    traceBatches: 36,
    temp: 23.6,
    humidity: 68,
    soil: 32.4,
    scale: 1
  },
  tenant002: {
    area: 860,
    deviceTotal: 78,
    deviceOnline: 68,
    workorderPending: 8,
    traceBatches: 21,
    temp: 22.1,
    humidity: 71,
    soil: 35.2,
    scale: 0.82
  },
  tenant003: {
    area: 430,
    deviceTotal: 52,
    deviceOnline: 47,
    workorderPending: 5,
    traceBatches: 14,
    temp: 24.2,
    humidity: 64,
    soil: 29.8,
    scale: 0.65
  }
}

function wave(base, amplitude, phase = 0) {
  return HOURS.map((_, index) =>
    Number((base + Math.sin((index + phase) / 1.7) * amplitude).toFixed(1))
  )
}

function buildTodos(tenantId) {
  if (tenantId === 'tenant002') {
    return [
      { id: 'T1', title: 'B 区 2 号棚湿度偏低，请核查灌溉策略', tag: '告警', level: 'warning', time: '12 分钟前' },
      { id: 'T2', title: '工单 WO-20261105-08 待派发', tag: '工单', level: 'warning', time: '36 分钟前' },
      { id: 'T3', title: '采收批次 H-20261105-02 待溯源赋码', tag: '溯源', level: 'info', time: '1 小时前' }
    ]
  }
  if (tenantId === 'tenant003') {
    return [
      { id: 'T1', title: '3 号棚卷膜器离线，请安排检修', tag: '设备', level: 'danger', time: '8 分钟前' },
      { id: 'T2', title: '农资仓库有机肥库存低于安全值', tag: '库存', level: 'warning', time: '52 分钟前' }
    ]
  }
  return [
    { id: 'T1', title: '3 号大棚温度超阈值，请及时处置', tag: '告警', level: 'danger', time: '10 分钟前' },
    { id: 'T2', title: 'B 区 12 号工单待派发至农户', tag: '工单', level: 'warning', time: '28 分钟前' },
    { id: 'T3', title: '采收批次 H-20261105-01 待溯源赋码', tag: '溯源', level: 'info', time: '1 小时前' },
    { id: 'T4', title: '农资仓库复合肥库存不足 20%', tag: '库存', level: 'warning', time: '2 小时前' }
  ]
}

function buildAlarms(tenantId) {
  if (tenantId === 'tenant002') {
    return [
      { id: 'A1', level: 'medium', title: '2 号棚空气湿度低于 55%', device: 'SN-TH-021', time: '12 分钟前' },
      { id: 'A2', level: 'low', title: '灌溉泵电流轻微波动', device: 'SN-PUMP-004', time: '45 分钟前' }
    ]
  }
  return [
    { id: 'A1', level: 'high', title: '3 号棚温度超过 35℃ 阈值', device: 'SN-TH-003', time: '10 分钟前' },
    { id: 'A2', level: 'medium', title: 'B 区土壤含水率低于 18%', device: 'SN-SO-012', time: '38 分钟前' },
    { id: 'A3', level: 'low', title: '5 号摄像头画面抖动', device: 'SN-CAM-005', time: '2 小时前' }
  ]
}

function buildDevices(tenantId) {
  const base = [
    { id: 'D1', name: '1 号棚温湿度传感器', code: 'SN-TH-001', plotName: 'A 区 1 号棚', status: 'online', value: '23.6℃ / 68%', lastReportTime: '刚刚' },
    { id: 'D2', name: '智能灌溉主阀', code: 'SN-VV-002', plotName: 'B 区灌溉站', status: 'online', value: '运行中', lastReportTime: '1 分钟前' },
    { id: 'D3', name: '2 号棚土壤墒情仪', code: 'SN-SO-003', plotName: 'A 区 2 号棚', status: 'online', value: '32.4%', lastReportTime: '2 分钟前' },
    { id: 'D4', name: '3 号棚卷膜控制柜', code: 'SN-RL-004', plotName: 'A 区 3 号棚', status: 'offline', value: '离线待检修', lastReportTime: '3 小时前' },
    { id: 'D5', name: '南侧高清摄像头', code: 'SN-CAM-005', plotName: '园区南门', status: 'online', value: '画面正常', lastReportTime: '刚刚' }
  ]
  if (tenantId === 'tenant002') {
    return base.slice(0, 4).map((item, index) => ({ ...item, plotName: `绿野 ${index + 1} 号地块` }))
  }
  return base
}

export function buildOverview(tenantId) {
  const preset = TENANT_BOARD[tenantId] || TENANT_BOARD.tenant001
  const scale = preset.scale
  return {
    kpis: [
      {
        key: 'area',
        label: '园区总面积',
        value: preset.area,
        unit: '亩',
        icon: 'MapLocation',
        trend: 4.2,
        color: 'blue'
      },
      {
        key: 'device',
        label: '在线设备',
        value: preset.deviceOnline,
        unit: '台',
        icon: 'Cpu',
        trend: 2.8,
        color: 'green'
      },
      {
        key: 'workorder',
        label: '待办工单',
        value: preset.workorderPending,
        unit: '单',
        icon: 'Tickets',
        trend: -6.5,
        color: 'orange'
      },
      {
        key: 'trace',
        label: '溯源批次',
        value: preset.traceBatches,
        unit: '批',
        icon: 'Postcard',
        trend: 12.5,
        color: 'purple'
      }
    ],
    envTrend: {
      times: HOURS,
      temperature: wave(preset.temp, 3.2, 1),
      humidity: wave(preset.humidity, 6.5, 3),
      soil: wave(preset.soil, 2.4, 5)
    },
    devicePie: [
      { name: '环境监测', value: Math.round(46 * scale) },
      { name: '智能灌溉', value: Math.round(32 * scale) },
      { name: '卷膜控制', value: Math.round(24 * scale) },
      { name: '视频监控', value: Math.round(18 * scale) },
      { name: '其他设备', value: Math.round(8 * scale) }
    ],
    resourceUse: {
      dates: ['11-04', '11-05', '11-06', '11-07', '11-08', '11-09', '11-10'],
      water: [126, 134, 121, 139, 130, 118, 132].map((value) => Math.round(value * scale)),
      fertilizer: [42, 48, 39, 51, 46, 38, 45].map((value) => Math.round(value * scale)),
      todayWater: Math.round(132 * scale),
      todayFertilizer: Math.round(45 * scale),
      waterTrend: -3.6,
      fertilizerTrend: 4.8
    },
    weather: {
      text: tenantId === 'tenant002' ? '晴' : '多云转晴',
      temp: preset.temp,
      humidity: preset.humidity,
      wind: '东南风 2 级',
      quality: '优'
    },
    todos: buildTodos(tenantId),
    alarms: buildAlarms(tenantId),
    devices: buildDevices(tenantId)
  }
}
