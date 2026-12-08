const BASE_DATE = new Date(2026, 10, 5)

const FARMS = {
  tenant001: {
    name: '智慧农业示范园',
    prefix: 'A 区',
    plots: ['A 区 1 号棚', 'A 区 2 号棚', 'B 区 3 号棚', 'C 区 1 号棚'],
    crops: ['番茄', '黄瓜', '草莓', '生菜'],
    factor: 1
  },
  tenant002: {
    name: '绿野生态农场',
    prefix: '绿野',
    plots: ['1 号棚', '2 号棚', '3 号棚', '4 号棚'],
    crops: ['黄瓜', '番茄', '辣椒'],
    factor: 0.92
  },
  tenant003: {
    name: '云岭果蔬基地',
    prefix: '云岭',
    plots: ['东区 1 号田', '东区 2 号田', '西区 3 号田'],
    crops: ['生菜', '草莓', '水稻'],
    factor: 0.86
  },
  tenant004: {
    name: '沃野家庭农场',
    prefix: '沃野',
    plots: ['北片 1 号棚', '北片 2 号棚', '南片 3 号棚'],
    crops: ['番茄', '黄瓜', '辣椒'],
    factor: 0.78
  },
  tenant005: {
    name: '青禾蔬菜合作社',
    prefix: '青禾',
    plots: ['东片 1 号棚', '东片 2 号棚'],
    crops: ['生菜', '菠菜', '番茄'],
    factor: 0.72
  },
  tenant006: {
    name: '丰泽农业园区',
    prefix: '丰泽',
    plots: ['一号园区', '二号园区', '三号园区', '四号园区'],
    crops: ['水稻', '小麦', '草莓'],
    factor: 1.12
  }
}

function pad(value, length = 2) {
  return String(value).padStart(length, '0')
}

function formatDate(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

function shiftDate(offset) {
  const date = new Date(BASE_DATE)
  date.setDate(date.getDate() - offset)
  return date
}

const GROWTH_STAGES = [
  {
    stage: '幼苗期',
    date: '2026-10-15',
    desc: '定植后 10 天，株型紧凑，叶片浓绿',
    url: '/images/growth/seedling.jpg'
  },
  {
    stage: '生长期',
    date: '2026-10-25',
    desc: '植株快速拔高，叶面积显著增加',
    url: '/images/growth/growing.jpg'
  },
  {
    stage: '成熟期',
    date: '2026-11-04',
    desc: '果穗饱满，长势指数达到本周期峰值',
    url: '/images/growth/mature.jpg'
  }
]

function buildGrowth(tenantId) {
  const farm = FARMS[tenantId]
  const factor = farm.factor
  const weeks = ['第1周', '第2周', '第3周', '第4周', '第5周', '第6周', '第7周', '第8周']
  // 以基准日为最后一周末日，向前回推 7 天，得到每周日期区间
  const weekDates = weeks.map((_, index) => {
    const end = shiftDate((weeks.length - 1 - index) * 7)
    const start = new Date(end)
    start.setDate(start.getDate() - 6)
    const label = (date) => `${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
    return `${label(start)} ~ ${label(end)}`
  })
  const height = [12, 19, 27, 38, 49, 62, 74, 85].map((item) => Number((item * factor).toFixed(1)))
  const chlorophyll = [31, 34, 37, 39, 41, 43, 44, 45].map((item) => Number((item * (0.9 + factor * 0.1)).toFixed(1)))
  const vigor = [62, 66, 70, 74, 79, 83, 86, 89].map((item) => Number((item * factor).toFixed(1)))
  const yieldPerMu = Math.round(3850 * factor)
  return {
    farmName: farm.name,
    plots: farm.plots,
    crops: farm.crops,
    metrics: [
      { label: '平均株高', value: height[height.length - 1], unit: 'cm', trend: 6.8, icon: 'TrendCharts', color: '#1f6feb' },
      { label: '叶绿素均值', value: chlorophyll[chlorophyll.length - 1], unit: 'SPAD', trend: 3.1, icon: 'Sunny', color: '#16a75c' },
      { label: '长势指数', value: vigor[vigor.length - 1], unit: '', trend: 4.2, icon: 'DataLine', color: '#17b8c9' },
      { label: '覆盖地块', value: farm.plots.length, unit: '个', trend: 0, icon: 'MapLocation', color: '#f59e0b' }
    ],
    trend: {
      weeks,
      weekDates,
      series: [
        { name: '株高 (cm)', data: height },
        { name: '叶绿素 (SPAD)', data: chlorophyll },
        { name: '长势指数', data: vigor }
      ]
    },
    forecast: {
      maturityDate: '2026-11-18',
      daysLeft: 13,
      stage: '膨果期',
      yieldPerMu,
      totalYield: Math.round(yieldPerMu * farm.plots.length * 1.6),
      confidence: 87,
      advices: [
        '未来一周昼夜温差加大，建议夜间保温并控制氮肥用量',
        '膨果期需水量上升，建议将灌溉频次调整为每日 2 次',
        '预计 11 月中旬进入采收窗口，请提前安排采收与分拣人力'
      ]
    },
    images: GROWTH_STAGES
  }
}

const PEST_NAMES = [
  { name: '蚜虫', type: '虫害' },
  { name: '白粉病', type: '病害' },
  { name: '红蜘蛛', type: '虫害' },
  { name: '灰霉病', type: '病害' },
  { name: '蓟马', type: '虫害' },
  { name: '霜霉病', type: '病害' }
]

function buildPest(tenantId) {
  const farm = FARMS[tenantId]
  const levels = ['high', 'mid', 'low']
  const statuses = ['pending', 'handled', 'handled', 'pending']
  const list = Array.from({ length: 12 }, (_, index) => {
    const pest = PEST_NAMES[index % PEST_NAMES.length]
    const level = levels[index % levels.length]
    return {
      id: `P-${tenantId}-${pad(index + 1)}`,
      tenantId,
      pestName: pest.name,
      type: pest.type,
      level,
      crop: farm.crops[index % farm.crops.length],
      plotName: `${farm.prefix} ${(index % 4) + 1} 号棚`,
      status: statuses[index % statuses.length],
      handler: index % statuses.length === 1 ? ['张大山', '李秀兰'][index % 2] : '—',
      time: `${formatDate(shiftDate(index * 2))} 08:${pad((index * 11) % 60)}`,
      advice: level === 'high' ? '立即隔离并施药，24 小时内复查' : '加密监测，按绿色防控方案处理'
    }
  })
  const trendDates = Array.from({ length: 7 }, (_, index) => formatDate(shiftDate(6 - index)))
  const trend = trendDates.map((_, index) => 3 + ((index * 5 + FARMS[tenantId].factor * 10) % 9))
  const distribution = PEST_NAMES.reduce((acc, item) => {
    const value = list.filter((row) => row.pestName === item.name).length
    const existed = acc.find((row) => row.name === item.name)
    if (existed) existed.value += value
    else acc.push({ name: item.name, value })
    return acc
  }, [])
  return {
    stats: {
      total: list.length,
      high: list.filter((item) => item.level === 'high').length,
      pending: list.filter((item) => item.status === 'pending').length,
      handledRate: Math.round(
        (list.filter((item) => item.status === 'handled').length / list.length) * 100
      )
    },
    trend: { dates: trendDates, data: trend },
    distribution,
    list
  }
}

const REPORT_TYPES = [
  { key: 'env', name: '环境监测日报', desc: '温湿度、光照、土壤墒情按日汇总', icon: 'DataLine', color: '#1f6feb' },
  { key: 'growth', name: '作物长势周报', desc: '株高、叶绿素与长势指数周度对比', icon: 'TrendCharts', color: '#16a75c' },
  { key: 'pest', name: '病虫害预警月报', desc: '预警等级、处置率与高发区域', icon: 'WarningFilled', color: '#f59e0b' },
  { key: 'trace', name: '农残检测汇总', desc: '检测批次、合格率与不合格明细', icon: 'DocumentChecked', color: '#17b8c9' },
  { key: 'device', name: '设备运行报表', desc: '在线率、离线时长与故障分布', icon: 'Monitor', color: '#8a6cf5' },
  { key: 'query', name: '溯源查询分析', desc: '扫码量、地区分布与查询渠道', icon: 'Share', color: '#e5484d' },
  { key: 'water-fert', name: '水肥利用报表', desc: '灌溉用水、用肥量与水肥利用效率', icon: 'Pouring', color: '#0ea5b7' },
  { key: 'farm', name: '农事作业报表', desc: '工单完成量、工时投入与作业类型分布', icon: 'Tools', color: '#b7791f' },
  { key: 'harvest', name: '采收统计报表', desc: '采收批次、产量与商品果率趋势', icon: 'Grape', color: '#7cb305' }
]

function buildReportCenter(tenantId) {
  const catalog = REPORT_TYPES.map((item, index) => ({
    ...item,
    tenantId,
    lastGenerated: formatDate(shiftDate(index % 4)),
    total: 6 + ((index * 3 + Math.round(FARMS[tenantId].factor * 10)) % 18)
  }))
  const records = Array.from({ length: 14 }, (_, index) => {
    const type = REPORT_TYPES[index % REPORT_TYPES.length]
    const end = shiftDate(index)
    const start = shiftDate(index + 6)
    return {
      id: `RC-${tenantId}-${pad(index + 1)}`,
      tenantId,
      name: `${type.name}（${formatDate(start).slice(5)} 至 ${formatDate(end).slice(5)}）`,
      type: type.name,
      typeKey: type.key,
      range: `${formatDate(start)} ~ ${formatDate(end)}`,
      format: index % 3 === 0 ? 'PDF' : 'XLSX',
      creator: ['王芮', '徐紫怡', '李明'][index % 3],
      status: index === 0 ? 'generating' : 'done',
      generatedAt: `${formatDate(end)} 10:${pad((index * 7) % 60)}`
    }
  })
  return { catalog, records }
}

const ALARM_TYPES = ['温度异常', '湿度异常', '土壤缺水', '设备离线', '虫害预警']
const ALARM_LEVELS = ['critical', 'warning', 'info']

function buildAlarm(tenantId) {
  const farm = FARMS[tenantId]
  const list = Array.from({ length: 15 }, (_, index) => ({
    id: `A-${tenantId}-${pad(index + 1)}`,
    tenantId,
    level: ALARM_LEVELS[index % ALARM_LEVELS.length],
    type: ALARM_TYPES[index % ALARM_TYPES.length],
    title: `${farm.plots[index % farm.plots.length]} ${ALARM_TYPES[index % ALARM_TYPES.length]}`,
    plotName: farm.plots[index % farm.plots.length],
    status: index % 3 === 0 ? 'pending' : index % 3 === 1 ? 'processing' : 'handled',
    duration: 0.5 + ((index * 3) % 9) * 0.5,
    handler: index % 3 === 2 ? '张大山' : '—',
    time: `${formatDate(shiftDate(index))} ${pad(8 + (index % 10))}:${pad((index * 13) % 60)}`
  }))
  const trendDates = Array.from({ length: 7 }, (_, index) => formatDate(shiftDate(6 - index)))
  return {
    kpis: {
      total: list.length * 8,
      critical: list.filter((item) => item.level === 'critical').length * 5,
      handledRate: 91.6,
      avgDuration: 3.4
    },
    trend: {
      dates: trendDates,
      total: trendDates.map((_, index) => 18 + ((index * 7 + 5) % 14)),
      critical: trendDates.map((_, index) => 3 + ((index * 3) % 6))
    },
    types: ALARM_TYPES.map((name, index) => ({
      name,
      value: 12 + index * 5 + Math.round(farm.factor * 4)
    })),
    duration: [
      { name: '0-1 小时', value: 32 },
      { name: '1-2 小时', value: 26 },
      { name: '2-4 小时', value: 18 },
      { name: '4-8 小时', value: 9 },
      { name: '>8 小时', value: 4 }
    ],
    list
  }
}

const REGIONS = ['杭州', '上海', '南京', '苏州', '北京', '其他']
const CHANNELS = ['微信扫码', '小程序', '网页查询', '监管抽查']

function buildTrace(tenantId) {
  const farm = FARMS[tenantId]
  const list = Array.from({ length: 16 }, (_, index) => ({
    id: `T-${tenantId}-${pad(index + 1)}`,
    tenantId,
    code: `SX${20261100 + index + 1}${pad(index + 1)}`,
    product: farm.crops[index % farm.crops.length],
    batchNo: `H-${20261100 + (index % 5)}-${pad((index % 9) + 1)}`,
    region: REGIONS[index % REGIONS.length],
    channel: CHANNELS[index % CHANNELS.length],
    result: index % 9 === 8 ? 'invalid' : 'valid',
    time: `${formatDate(shiftDate(index))} ${pad(9 + (index % 8))}:${pad((index * 17) % 60)}`
  }))
  const trendDates = Array.from({ length: 14 }, (_, index) => formatDate(shiftDate(13 - index)))
  return {
    kpis: {
      scans: Math.round(12860 * farm.factor),
      validRate: 98.2,
      invalid: 26 + Math.round(farm.factor * 8),
      coverage: 92.5
    },
    trend: {
      dates: trendDates,
      scans: trendDates.map((_, index) => Math.round((640 + ((index * 73) % 260)) * farm.factor)),
      valid: trendDates.map((_, index) => Math.round((620 + ((index * 71) % 250)) * farm.factor))
    },
    regions: REGIONS.map((name, index) => ({
      name,
      value: Math.round((2800 - index * 380) * farm.factor)
    })),
    channels: CHANNELS.map((name, index) => ({
      name,
      value: Math.round((4200 - index * 760) * farm.factor)
    })),
    list
  }
}

const TENANT_IDS = Object.keys(FARMS)
const mapByTenant = (builder) =>
  TENANT_IDS.reduce((acc, tenantId) => {
    acc[tenantId] = builder(tenantId)
    return acc
  }, {})

export const growthByTenant = mapByTenant(buildGrowth)
export const pestByTenant = mapByTenant(buildPest)
export const reportCenterByTenant = mapByTenant(buildReportCenter)
export const alarmByTenant = mapByTenant(buildAlarm)
export const traceStatsByTenant = mapByTenant(buildTrace)

export { REPORT_TYPES, ALARM_TYPES }
