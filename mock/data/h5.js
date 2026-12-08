import { traceBatches, traceReports } from './trace'
import { iotByTenant } from './iot'
import { CROP_COLORS } from './gis'

const TENANT_ID = 'tenant001'

const FARM_PROFILE = {
  tenantId: TENANT_ID,
  farmName: '智慧农业示范园',
  company: '示范园农业发展有限公司',
  creditCode: '91330100MA2F3K7X21',
  contact: '王芮',
  phone: '0571-8866 2188',
  address: '浙江省杭州市临安区智慧农业示范园 A 区',
  certifications: ['绿色食品认证', 'GAP 良好农业规范', '省级农产品质量安全追溯示范点']
}

const CROP_INFO = {
  番茄: { variety: '粉果 8 号', grade: '一级', spec: '5 kg/箱', package: '食品级纸箱 + 保鲜膜', storage: '0~4℃ 冷藏', shelfLife: '7 天' },
  黄瓜: { variety: '津优 35 号', grade: '一级', spec: '4 kg/箱', package: '食品级纸箱 + 保鲜袋', storage: '4~8℃ 冷藏', shelfLife: '5 天' },
  草莓: { variety: '红颜', grade: '特级', spec: '2 kg/盒', package: '食品级吸塑盒 + 保温袋', storage: '0~4℃ 冷藏', shelfLife: '3 天' },
  生菜: { variety: '奶油生菜', grade: '一级', spec: '3 kg/袋', package: '打孔保鲜袋', storage: '2~6℃ 冷藏', shelfLife: '4 天' },
  辣椒: { variety: '螺丝椒', grade: '一级', spec: '3 kg/箱', package: '食品级纸箱', storage: '8~12℃ 阴凉', shelfLife: '6 天' },
  水稻: { variety: '甬优 1540', grade: '一级', spec: '25 kg/袋', package: '编织袋 + 内衬膜', storage: '阴凉干燥', shelfLife: '12 个月' },
  小麦: { variety: '扬麦 25', grade: '一级', spec: '25 kg/袋', package: '编织袋 + 内衬膜', storage: '阴凉干燥', shelfLife: '10 个月' },
  菠菜: { variety: '尖叶菠菜', grade: '一级', spec: '2 kg/袋', package: '打孔保鲜袋', storage: '2~6℃ 冷藏', shelfLife: '3 天' }
}

const ENV_META = [
  { key: 'temperature', name: '空气温度', unit: '℃', min: 18, max: 32, color: '#e5484d' },
  { key: 'humidity', name: '空气湿度', unit: '%', min: 45, max: 80, color: '#1f6feb' },
  { key: 'soil', name: '土壤湿度', unit: '%', min: 30, max: 55, color: '#16a75c' },
  { key: 'light', name: '光照强度', unit: 'klx', min: 10, max: 35, color: '#f59e0b' }
]

const DEFAULT_ITEMS = [
  { name: '毒死蜱', result: '0.012', limit: '≤ 0.05', unit: 'mg/kg' },
  { name: '克百威', result: '0.008', limit: '≤ 0.02', unit: 'mg/kg' },
  { name: '铅（Pb）', result: '0.021', limit: '≤ 0.1', unit: 'mg/kg' }
]

const EXTRA_ITEMS = [
  { name: '敌敌畏', result: '未检出', limit: '≤ 0.2', unit: 'mg/kg' },
  { name: '镉（Cd）', result: '0.032', limit: '≤ 0.2', unit: 'mg/kg' }
]

const VERIFY_CHARS = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
const SCAN_CITIES = ['浙江杭州', '江苏苏州', '上海徐汇', '安徽合肥', '浙江宁波']
const SCAN_CHANNELS = ['微信扫码', '支付宝扫码', '包装喷码查询', '小程序扫码']

function pad(value, length = 2) {
  return String(value).padStart(length, '0')
}

function parseDate(value) {
  const [year, month, day] = String(value).split('-').map(Number)
  return new Date(year, month - 1, day)
}

function formatDate(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

function compactDate(date) {
  return `${date.getFullYear()}${pad(date.getMonth() + 1)}${pad(date.getDate())}`
}

function shiftDate(baseDate, offset) {
  const date = new Date(baseDate)
  date.setDate(date.getDate() + offset)
  return formatDate(date)
}

function traceCodeOf(batch) {
  return `TRC-${batch.batchNo.replace(/^H-/, '')}`
}

function round(value, digits = 1) {
  return Number(Number(value).toFixed(digits))
}

function buildEnvironment(batch) {
  const series = iotByTenant[TENANT_ID].series
  const metrics = ENV_META.map((meta) => {
    const rows = series[meta.key]?.series || []
    const values = rows
      .map((row) => row.data[row.data.length - 1])
      .filter((value) => typeof value === 'number')
    const value = values.length
      ? round(values.reduce((total, current) => total + current, 0) / values.length, 1)
      : 0
    const abnormal = value < meta.min || value > meta.max
    return {
      key: meta.key,
      name: meta.name,
      unit: meta.unit,
      color: meta.color,
      value,
      status: abnormal ? 'warning' : 'normal',
      range: `${meta.min}~${meta.max}${meta.unit}`
    }
  })
  return {
    plotName: batch.plotName,
    updatedAt: '2026-11-05 09:30',
    metrics
  }
}

function buildTimeline(batch) {
  const base = parseDate(batch.harvestDate)
  const steps = [
    {
      title: '播种育苗',
      offset: -96,
      operator: '吴桂芳',
      desc: `在 ${FARM_PROFILE.farmName} 育苗中心完成播种，种子批次与基质来源同步留档。`
    },
    {
      title: '移栽定植',
      offset: -70,
      operator: '张大山',
      desc: `移栽至 ${batch.plotName}，记录定植密度、滴灌管网与底肥方案。`
    },
    {
      title: '田间管理',
      offset: -40,
      operator: '李秀兰',
      desc: '按绿色种植规程进行水肥一体化管理，采用黄板与生物防治控制虫害。'
    },
    {
      title: '采收分拣',
      offset: 0,
      operator: batch.operator,
      desc: `完成采收 ${batch.quantity}${batch.unit}，现场分拣、称重并生成批次溯源码。`
    },
    {
      title: '农残检测',
      offset: 1,
      operator: '陈建国',
      desc: '质检室按批次抽样送检，检测结论与项目明细同步公示到溯源平台。'
    },
    {
      title: '包装出库',
      offset: 2,
      operator: '孙志强',
      desc: '按订单完成包装贴码，冷链发往商超与社区门店，扫码即可查询全程记录。'
    }
  ]
  return steps.map((step) => ({
    title: step.title,
    date: shiftDate(base, step.offset),
    operator: step.operator,
    desc: step.desc
  }))
}

function judgeItem(item) {
  if (String(item.result) === '未检出') return { ...item, judge: 'qualified' }
  const limitValue = Number(String(item.limit).replace(/[^\d.]/g, ''))
  const resultValue = Number(item.result)
  const judge =
    Number.isFinite(resultValue) && Number.isFinite(limitValue) && resultValue > limitValue
      ? 'unqualified'
      : 'qualified'
  return { ...item, judge }
}

function buildReport(batch, index) {
  const seeded = traceReports.find(
    (item) => item.tenantId === TENANT_ID && item.batchNo === batch.batchNo
  )
  const harvest = parseDate(batch.harvestDate)
  const reportDate = seeded?.reportDate || shiftDate(harvest, 1)
  const conclusion = seeded?.conclusion || 'qualified'
  const conclusionText =
    conclusion === 'qualified' ? '合格' : conclusion === 'unqualified' ? '不合格' : '检测中'
  const items = [...(seeded?.items || DEFAULT_ITEMS), ...EXTRA_ITEMS].map(judgeItem)
  const qualifiedCount = items.filter((item) => item.judge === 'qualified').length

  return {
    code: traceCodeOf(batch),
    reportNo: seeded?.reportNo || `R-${compactDate(parseDate(reportDate))}-${pad(index + 1, 3)}`,
    batchNo: batch.batchNo,
    crop: batch.crop,
    institution: seeded?.institution || '市农产品质量检测站',
    inspector: seeded?.inspector || '陈建国',
    reportDate,
    conclusion,
    conclusionText,
    standard: 'GB 2763-2021',
    sampleName: `${batch.crop}（${batch.plotName}）`,
    sampleNo: batch.batchNo,
    origin: FARM_PROFILE.address,
    items,
    qualifiedCount,
    totalCount: items.length,
    conclusionNote:
      conclusion === 'qualified'
        ? '样品所检项目均符合 GB 2763-2021 限量要求，判定为合格。'
        : conclusion === 'unqualified'
          ? '样品存在检测项目超出限量要求，判定为不合格，已停止该批次出库。'
          : '样品检测仍在进行中，结论将在检测完成后同步公示。',
    notes: [
      '本报告仅对本次送检样品负责。',
      '检测依据 GB 2763-2021《食品安全国家标准 食品中农药最大残留限量》。',
      '消费者可通过溯源码在线查询本报告，如需纸质盖章件请联系生产企业。'
    ]
  }
}

function buildVerify(batch, index) {
  const harvest = parseDate(batch.harvestDate)
  const firstScanAt = `${shiftDate(harvest, 0)} 08:20`
  const lastScanAt = '2026-11-05 09:38'
  const suffix = Array.from({ length: 6 }, (_, position) =>
    VERIFY_CHARS[(index * 7 + position * 5 + 3) % VERIFY_CHARS.length]
  ).join('')
  const verifyCode = `VF-${suffix.slice(0, 3)}-${suffix.slice(3)}`
  const scanCount = 8 + ((index * 3) % 40)
  const records = [
    {
      time: lastScanAt,
      city: SCAN_CITIES[index % SCAN_CITIES.length],
      channel: SCAN_CHANNELS[index % SCAN_CHANNELS.length],
      result: 'valid'
    },
    {
      time: `${shiftDate(harvest, 0)} 08:50`,
      city: SCAN_CITIES[(index + 1) % SCAN_CITIES.length],
      channel: SCAN_CHANNELS[(index + 2) % SCAN_CHANNELS.length],
      result: 'valid'
    },
    {
      time: firstScanAt,
      city: SCAN_CITIES[(index + 2) % SCAN_CITIES.length],
      channel: SCAN_CHANNELS[(index + 3) % SCAN_CHANNELS.length],
      result: 'valid'
    }
  ]

  return {
    verifyCode,
    scanCount,
    firstScanAt,
    lastScanAt,
    records
  }
}

function buildRecord(batch, index) {
  const code = traceCodeOf(batch)
  const info = CROP_INFO[batch.crop] || CROP_INFO['番茄']
  const report = buildReport(batch, index)
  return {
    code,
    tenantId: TENANT_ID,
    farmName: FARM_PROFILE.farmName,
    batchNo: batch.batchNo,
    crop: batch.crop,
    cropColor: CROP_COLORS[batch.crop] || '#16a75c',
    plotName: batch.plotName,
    harvestDate: batch.harvestDate,
    quantity: batch.quantity,
    unit: batch.unit,
    traceCodeCount: batch.traceCodeCount || 0,
    status: batch.status,
    product: {
      crop: batch.crop,
      variety: info.variety,
      origin: `${FARM_PROFILE.farmName} ${batch.plotName}`,
      grade: info.grade,
      spec: info.spec,
      package: info.package,
      storage: info.storage,
      shelfLife: info.shelfLife,
      harvestDate: batch.harvestDate,
      quantity: `${batch.quantity} ${batch.unit}`
    },
    timeline: buildTimeline(batch),
    environment: buildEnvironment(batch),
    report,
    company: {
      name: FARM_PROFILE.company,
      farmName: FARM_PROFILE.farmName,
      creditCode: FARM_PROFILE.creditCode,
      contact: FARM_PROFILE.contact,
      phone: FARM_PROFILE.phone,
      address: FARM_PROFILE.address,
      certifications: [...FARM_PROFILE.certifications]
    },
    verify: buildVerify(batch, index),
    updatedAt: '2026-11-05 09:30'
  }
}

const tenantBatches = traceBatches
  .filter((batch) => batch.tenantId === TENANT_ID)
  .slice()
  .sort((a, b) => b.harvestDate.localeCompare(a.harvestDate))

export const h5TraceRecords = tenantBatches.map((batch, index) => buildRecord(batch, index))

export const h5TraceByCode = h5TraceRecords.reduce((acc, record) => {
  acc[record.code] = record
  return acc
}, {})

// 演示过程中新增的批次不在静态 map 中，这里按溯源码动态补建档案，保证扫码可查
export function ensureTraceRecord(code) {
  const normalized = String(code || '').trim().toUpperCase()
  if (!normalized) return null
  if (h5TraceByCode[normalized]) return h5TraceByCode[normalized]
  const batch = traceBatches.find((item) => item.tenantId === TENANT_ID && traceCodeOf(item) === normalized)
  if (!batch) return null
  const record = buildRecord(batch, h5TraceRecords.length)
  h5TraceRecords.push(record)
  h5TraceByCode[normalized] = record
  return record
}

const defaultRecord = h5TraceRecords[0]
const totalScans = h5TraceRecords.reduce((total, record) => total + record.verify.scanCount, 0)
const qualifiedCount = h5TraceRecords.filter(
  (record) => record.report.conclusion === 'qualified'
).length
const qualifiedRate = h5TraceRecords.length
  ? Number(((qualifiedCount / h5TraceRecords.length) * 100).toFixed(1))
  : 0
const cropCount = new Set(h5TraceRecords.map((record) => record.crop)).size

export const h5StartData = {
  defaultCode: defaultRecord?.code || '',
  samples: h5TraceRecords.slice(0, 4).map((record) => ({
    code: record.code,
    batchNo: record.batchNo,
    crop: record.crop,
    cropColor: record.cropColor,
    plotName: record.plotName,
    harvestDate: record.harvestDate,
    quantity: `${record.quantity} ${record.unit}`,
    conclusion: record.report.conclusion,
    conclusionText: record.report.conclusionText,
    scanCount: record.verify.scanCount
  })),
  stats: {
    totalScans,
    todayScans: 326,
    qualifiedRate,
    batchCount: h5TraceRecords.length,
    cropCount
  },
  guide: [
    { title: '扫描包装码', desc: '使用微信或相机扫描包装上的溯源二维码' },
    { title: '查看生产档案', desc: '了解产地、批次与田间管理全过程' },
    { title: '核对检测报告', desc: '查看农残检测结论与限量指标明细' },
    { title: '验证防伪码', desc: '输入包装防伪码，确认产品为正品' }
  ]
}
