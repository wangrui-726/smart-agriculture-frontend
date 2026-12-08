const MAP_SIZE = 200
const MU_PER_SQUARE_METER = 1 / 666.67

const CROP_COLORS = {
  番茄: '#e5484d',
  黄瓜: '#16a75c',
  草莓: '#f06292',
  生菜: '#84cc16',
  辣椒: '#f59e0b',
  水稻: '#17b8c9',
  小麦: '#ca8a04',
  菠菜: '#0f8a4c'
}

const FARMS = {
  tenant001: { name: '智慧农业示范园', prefix: 'A 区', offset: 0 },
  tenant002: { name: '绿野生态农场', prefix: '绿野', offset: 2 },
  tenant003: { name: '云岭果蔬基地', prefix: '云岭', offset: 3 },
  tenant004: { name: '沃野家庭农场', prefix: '沃野', offset: 1 },
  tenant005: { name: '青禾蔬菜合作社', prefix: '青禾', offset: 4 },
  tenant006: { name: '丰泽农业园区', prefix: '丰泽', offset: 5 }
}

const CROPS = ['番茄', '黄瓜', '草莓', '生菜', '辣椒', '水稻', '小麦', '菠菜']

const PLOT_TEMPLATES = [
  {
    suffix: '1 号棚',
    cropIndex: 0,
    status: 'normal',
    soil: '壤土',
    owner: '张大山',
    plantedAt: '2026-08-12',
    yield: 3.2,
    points: [[12, 15], [30, 12], [34, 26], [15, 30]]
  },
  {
    suffix: '2 号棚',
    cropIndex: 1,
    status: 'normal',
    soil: '沙壤土',
    owner: '李秀兰',
    plantedAt: '2026-08-20',
    yield: 4.1,
    points: [[36, 12], [56, 15], [52, 29], [34, 26]]
  },
  {
    suffix: '3 号棚',
    cropIndex: 2,
    status: 'warning',
    soil: '壤土',
    owner: '赵铁柱',
    plantedAt: '2026-09-02',
    yield: 2.6,
    points: [[58, 13], [78, 16], [74, 30], [56, 28]]
  },
  {
    suffix: '4 号棚',
    cropIndex: 3,
    status: 'normal',
    soil: '黏壤土',
    owner: '刘小梅',
    plantedAt: '2026-09-10',
    yield: 2.2,
    points: [[14, 38], [32, 34], [36, 48], [18, 52]]
  },
  {
    suffix: '5 号棚',
    cropIndex: 4,
    status: 'normal',
    soil: '壤土',
    owner: '陈建国',
    plantedAt: '2026-09-18',
    yield: 3.8,
    points: [[40, 34], [58, 37], [54, 51], [38, 49]]
  },
  {
    suffix: '试验棚',
    cropIndex: 0,
    status: 'warning',
    soil: '沙壤土',
    owner: '周春梅',
    plantedAt: '2026-09-25',
    yield: 2.9,
    points: [[62, 35], [80, 38], [76, 52], [60, 49]]
  },
  {
    suffix: '水稻田',
    cropIndex: 5,
    status: 'normal',
    soil: '水稻土',
    owner: '孙志强',
    plantedAt: '2026-06-15',
    yield: 6.4,
    points: [[18, 60], [40, 56], [44, 76], [22, 80]]
  },
  {
    suffix: '育苗区',
    cropIndex: 3,
    status: 'fallow',
    soil: '基质土',
    owner: '吴桂芳',
    plantedAt: '2026-10-02',
    yield: 0,
    points: [[50, 60], [70, 57], [74, 75], [54, 78]]
  }
]

const POIS = [
  { id: 'poi-pump', name: '水泵房', type: 'facility', x: 7, y: 7, icon: '水' },
  { id: 'poi-gate', name: '园区大门', type: 'gate', x: 90, y: 8, icon: '门' },
  { id: 'poi-cold', name: '冷库', type: 'facility', x: 88, y: 90, icon: '冷' },
  { id: 'poi-machine', name: '农机站', type: 'facility', x: 7, y: 88, icon: '机' },
  { id: 'poi-seed', name: '育苗中心', type: 'facility', x: 48, y: 90, icon: '苗' }
]

const SENSORS = [
  { id: 'sensor-01', name: '温湿度 01', x: 22, y: 20, online: true },
  { id: 'sensor-02', name: '温湿度 02', x: 46, y: 21, online: true },
  { id: 'sensor-03', name: '光照 03', x: 66, y: 21, online: true },
  { id: 'sensor-04', name: '土壤墒情 04', x: 26, y: 43, online: true },
  { id: 'sensor-05', name: '土壤墒情 05', x: 46, y: 42, online: false },
  { id: 'sensor-06', name: 'CO₂ 06', x: 68, y: 44, online: true },
  { id: 'sensor-07', name: '水位 07', x: 32, y: 68, online: true },
  { id: 'sensor-08', name: '水位 08', x: 62, y: 68, online: true }
]

const LAYER_TEMPLATES = [
  { id: 'layer-boundary', name: '地块边界', type: '边界', color: '#1f6feb', opacity: 1, visible: true, sort: 1 },
  { id: 'layer-crop', name: '作物分布', type: '业务', color: '#16a75c', opacity: 0.45, visible: true, sort: 2 },
  { id: 'layer-irrigation', name: '灌溉分区', type: '设施', color: '#17b8c9', opacity: 0.25, visible: true, sort: 3 },
  { id: 'layer-sensor', name: '传感器点位', type: '物联', color: '#f59e0b', opacity: 1, visible: true, sort: 4 },
  { id: 'layer-poi', name: '设施 POI', type: '设施', color: '#8a6cf5', opacity: 1, visible: true, sort: 5 },
  { id: 'layer-path', name: '道路网络', type: '底图', color: '#8a99ad', opacity: 0.7, visible: false, sort: 6 },
  { id: 'layer-ndvi', name: 'NDVI 长势指数', type: '遥感', color: '#4ade80', opacity: 0.6, visible: false, sort: 7 },
  { id: 'layer-rs', name: '遥感影像', type: '遥感', color: '#64748b', opacity: 0.85, visible: false, sort: 8 }
]

function pad(value, length = 2) {
  return String(value).padStart(length, '0')
}

function polygonArea(points) {
  if (points.length < 3) return 0
  let total = 0
  for (let index = 0; index < points.length; index += 1) {
    const current = points[index]
    const next = points[(index + 1) % points.length]
    total += current[0] * next[1] - next[0] * current[1]
  }
  return Math.abs(total) / 2
}

function areaInMu(points) {
  return Number(
    ((polygonArea(points) * (MAP_SIZE * MAP_SIZE)) / 10000 / 666.67).toFixed(1)
  )
}

function buildPlots(tenantId) {
  const farm = FARMS[tenantId]
  return PLOT_TEMPLATES.map((template, index) => {
    const crop = CROPS[(template.cropIndex + farm.offset) % CROPS.length]
    return {
      id: `G-${tenantId}-${pad(index + 1)}`,
      tenantId,
      name: `${farm.prefix}${template.suffix}`,
      crop,
      cropColor: CROP_COLORS[crop],
      status: template.status,
      soil: template.soil,
      owner: template.owner,
      plantedAt: template.plantedAt,
      yield: template.yield,
      points: template.points.map((point) => [...point]),
      area: areaInMu(template.points),
      updatedAt: '2026-11-05 09:30'
    }
  })
}

function buildLayers(tenantId) {
  return LAYER_TEMPLATES.map((layer) => ({ ...layer, tenantId }))
}

function buildGis(tenantId) {
  const farm = FARMS[tenantId]
  const plots = buildPlots(tenantId)
  return {
    tenantId,
    farmName: farm.name,
    mapSize: MAP_SIZE,
    plots,
    pois: POIS.map((poi) => ({ ...poi })),
    sensors: SENSORS.map((sensor) => ({ ...sensor })),
    layers: buildLayers(tenantId),
    irrigationZones: [
      { id: 'zone-east', name: '东区灌溉', x: 36, y: 8, width: 60, height: 48 },
      { id: 'zone-west', name: '西区灌溉', x: 8, y: 32, width: 28, height: 50 }
    ],
    roads: [
      { id: 'road-h', x1: 0, y1: 82, x2: 100, y2: 82 },
      { id: 'road-v', x1: 48, y1: 0, x2: 48, y2: 100 }
    ]
  }
}

const TENANT_IDS = Object.keys(FARMS)
const mapByTenant = (builder) =>
  TENANT_IDS.reduce((acc, tenantId) => {
    acc[tenantId] = builder(tenantId)
    return acc
  }, {})

export const gisByTenant = mapByTenant(buildGis)
export { CROP_COLORS, CROPS, areaInMu, polygonArea }
