<template>
  <PageWrapper title="GIS 园区地图总览" :subtitle="`${data.farmName || tenantStore.tenantName} · SVG 自绘地图，不依赖外部地图服务`">
    <template #extra>
      <el-button :icon="Refresh" @click="loadData">刷新</el-button>
      <el-button type="primary" :icon="Position" @click="goPlotManage">地块档案</el-button>
    </template>

    <el-row :gutter="16" class="metric-row">
      <el-col v-for="item in metricItems" :key="item.label" :xs="12" :sm="12" :lg="6">
        <MetricCard
          :label="item.label"
          :value="item.value"
          :unit="item.unit"
          :icon="item.icon"
          :color="item.color"
        />
      </el-col>
    </el-row>

    <div class="app-card map-panel mt16">
      <div class="map-panel__head">
        <div class="map-panel__title">
          <span>园区地块分布</span>
          <small>点击地块查看档案，工具栏可放大、缩小与复位</small>
        </div>
        <div class="map-panel__tools">
          <div class="crop-legend">
            <span v-for="crop in data.crops" :key="crop.name" class="crop-legend__item">
              <i :style="{ background: crop.color }"></i>{{ crop.name }}
            </span>
          </div>
          <el-button-group>
            <el-button :icon="ZoomIn" size="small" @click="zoomIn" />
            <el-button size="small" @click="resetZoom">{{ Math.round(scale * 100) }}%</el-button>
            <el-button :icon="ZoomOut" size="small" @click="zoomOut" />
          </el-button-group>
        </div>
      </div>

      <div v-loading="loading" class="map-layout">
        <EmptyState
          v-if="error || (!loading && !data.plots.length)"
          :type="error ? 'error' : 'empty'"
          :description="error ? '地图数据加载失败，请重试' : '暂无地块数据'"
          @retry="loadData"
        />

        <template v-else>
          <div class="gis-map__wrap">
            <svg class="gis-map" :viewBox="viewBox" preserveAspectRatio="xMidYMid meet">
              <defs>
                <pattern id="gis-grid" width="5" height="5" patternUnits="userSpaceOnUse">
                  <path d="M 5 0 L 0 0 0 5" fill="none" stroke="#dfe8f2" stroke-width="0.4" />
                </pattern>
              </defs>
              <rect x="0" y="0" width="100" height="100" fill="url(#gis-grid)" />

              <g
                v-if="isVisible('layer-irrigation')"
                :opacity="layerOpacity('layer-irrigation')"
              >
                <rect
                  v-for="zone in data.irrigationZones"
                  :key="zone.id"
                  :x="zone.x"
                  :y="zone.y"
                  :width="zone.width"
                  :height="zone.height"
                  :fill="layerColor('layer-irrigation')"
                />
              </g>

              <g v-if="isVisible('layer-path')" :opacity="layerOpacity('layer-path')">
                <line
                  v-for="road in data.roads"
                  :key="road.id"
                  :x1="road.x1"
                  :y1="road.y1"
                  :x2="road.x2"
                  :y2="road.y2"
                  :stroke="layerColor('layer-path')"
                  stroke-width="2"
                  stroke-dasharray="4 2"
                />
              </g>

              <g v-for="plot in data.plots" :key="plot.id">
                <polygon
                  :points="toPointsAttr(plot.points)"
                  :fill="isVisible('layer-crop') ? plot.cropColor : 'transparent'"
                  :fill-opacity="isVisible('layer-crop') ? layerOpacity('layer-crop') : 0"
                  :stroke="isVisible('layer-boundary') ? layerColor('layer-boundary') : 'transparent'"
                  :stroke-width="selectedId === plot.id ? 2.4 : 0.9"
                  class="plot-shape"
                  :class="{ 'is-muted': !isVisible('layer-crop') }"
                  @click.stop="selectPlot(plot)"
                >
                  <title>{{ plot.name }} · {{ plot.crop }} · {{ plot.area }} 亩</title>
                </polygon>
                <text
                  v-if="isVisible('layer-crop')"
                  :x="centroid(plot.points)[0]"
                  :y="centroid(plot.points)[1] - 3.4"
                  text-anchor="middle"
                  class="plot-label"
                  :opacity="layerOpacity('layer-crop')"
                >
                  {{ plot.crop }}
                </text>
              </g>

              <g v-if="isVisible('layer-sensor')" :opacity="layerOpacity('layer-sensor')">
                <g
                  v-for="sensor in data.sensors"
                  :key="sensor.id"
                  :transform="`translate(${sensor.x},${sensor.y})`"
                >
                  <circle
                    r="2.4"
                    fill="none"
                    :stroke="layerColor('layer-sensor')"
                    stroke-width="0.5"
                    :opacity="sensor.online ? 0.7 : 0"
                  />
                  <circle
                    r="1.5"
                    :fill="sensor.online ? layerColor('layer-sensor') : '#8a99ad'"
                  >
                    <title>{{ sensor.name }} · {{ sensor.online ? '在线' : '离线' }}</title>
                  </circle>
                </g>
              </g>

              <g v-if="isVisible('layer-poi')" :opacity="layerOpacity('layer-poi')">
                <g
                  v-for="poi in data.pois"
                  :key="poi.id"
                  :transform="`translate(${poi.x},${poi.y})`"
                >
                  <rect
                    x="-2.8"
                    y="-2.8"
                    width="5.6"
                    height="5.6"
                    rx="1.2"
                    :fill="layerColor('layer-poi')"
                  />
                  <text y="0.8" text-anchor="middle" class="poi-label">{{ poi.icon }}</text>
                  <text y="7.8" text-anchor="middle" class="poi-name">{{ poi.name }}</text>
                </g>
              </g>
            </svg>
          </div>

          <aside class="map-side">
            <div class="map-side__block">
              <div class="map-side__title">图层控制</div>
              <div v-for="layer in data.layers" :key="layer.id" class="layer-row">
                <span class="layer-row__dot" :style="{ background: layer.color }"></span>
                <span class="layer-row__name">{{ layer.name }}</span>
                <el-switch
                  v-model="layer.visible"
                  @change="persistLayer(layer)"
                />
              </div>
            </div>

            <div class="map-side__block">
              <div class="map-side__title">地块详情</div>
              <template v-if="selectedPlot">
                <div class="plot-detail__name">{{ selectedPlot.name }}</div>
                <div class="plot-detail__row">
                  <span>作物</span>
                  <el-tag effect="plain">{{ selectedPlot.crop }}</el-tag>
                </div>
                <div class="plot-detail__row"><span>面积</span><b>{{ selectedPlot.area }} 亩</b></div>
                <div class="plot-detail__row"><span>状态</span>
                  <StatusTag
                    :status="statusTag[selectedPlot.status]"
                    :text="statusText[selectedPlot.status]"
                  />
                </div>
                <div class="plot-detail__row"><span>负责人</span><b>{{ selectedPlot.owner }}</b></div>
                <div class="plot-detail__row"><span>土壤</span><b>{{ selectedPlot.soil }}</b></div>
                <div class="plot-detail__row"><span>定植</span><b>{{ selectedPlot.plantedAt || '—' }}</b></div>
              </template>
              <template v-else>
                <p class="plot-detail__tip">
                  当前园区共 {{ data.stats.plotCount }} 个地块、{{ data.crops.length }} 种作物，
                  {{ data.stats.sensorOnline }} 台传感器在线。
                </p>
                <p class="plot-detail__tip">在地图中点击任意地块可查看面积、作物与负责人。</p>
              </template>
            </div>
          </aside>
        </template>
      </div>
    </div>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh, Position, ZoomIn, ZoomOut } from '@element-plus/icons-vue'
import { getGisOverview } from '@/api/gis'
import { updateLayers } from '@/api/gis'
import { useTenantStore } from '@/stores/tenant'
import { toPointsAttr, centroid } from '@/utils/gis'
import PageWrapper from '@/components/PageWrapper.vue'
import MetricCard from '@/components/MetricCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import StatusTag from '@/components/StatusTag.vue'

const router = useRouter()
const tenantStore = useTenantStore()

const loading = ref(false)
const error = ref(false)
const scale = ref(1)
const selectedId = ref('')

const data = reactive({
  farmName: '',
  plots: [],
  pois: [],
  sensors: [],
  layers: [],
  crops: [],
  irrigationZones: [],
  roads: [],
  stats: { area: 0, plotCount: 0, cropCount: 0, sensorOnline: 0 }
})

const statusText = { normal: '正常', warning: '预警', fallow: '休耕' }
const statusTag = { normal: 'normal', warning: 'warning', fallow: 'low' }

const metricItems = computed(() => [
  {
    label: '园区总面积',
    value: data.stats.area,
    unit: '亩',
    icon: 'MapLocation',
    color: '#1f6feb'
  },
  {
    label: '地块数量',
    value: data.stats.plotCount,
    unit: '个',
    icon: 'Grid',
    color: '#16a75c'
  },
  {
    label: '作物种类',
    value: data.stats.cropCount,
    unit: '种',
    icon: 'Grape',
    color: '#17b8c9'
  },
  {
    label: '传感器在线',
    value: `${data.stats.sensorOnline}/${data.sensors.length || 0}`,
    unit: '台',
    icon: 'Cpu',
    color: '#f59e0b'
  }
])

const viewBox = computed(() => {
  const size = 100 / scale.value
  const offset = (100 - size) / 2
  return `${offset} ${offset} ${size} ${size}`
})

const selectedPlot = computed(
  () => data.plots.find((item) => item.id === selectedId.value) || null
)

function layerOf(id) {
  return data.layers.find((item) => item.id === id)
}

function isVisible(id) {
  return layerOf(id)?.visible ?? false
}

function layerColor(id) {
  return layerOf(id)?.color || '#1f6feb'
}

function layerOpacity(id) {
  return layerOf(id)?.opacity ?? 1
}

function selectPlot(plot) {
  selectedId.value = plot.id
}

function zoomIn() {
  scale.value = Math.min(scale.value + 0.25, 3)
}

function zoomOut() {
  scale.value = Math.max(scale.value - 0.25, 0.5)
}

function resetZoom() {
  scale.value = 1
}

function goPlotManage() {
  router.push('/gis/plot')
}

async function persistLayer(layer) {
  try {
    await updateLayers([{ id: layer.id, visible: layer.visible }])
    ElMessage.success(`图层「${layer.name}」已${layer.visible ? '显示' : '隐藏'}`)
  } catch {
    layer.visible = !layer.visible
  }
}

async function loadData() {
  loading.value = true
  error.value = false
  try {
    const res = await getGisOverview()
    Object.assign(data, {
      farmName: res.farmName || '',
      plots: res.plots || [],
      pois: res.pois || [],
      sensors: res.sensors || [],
      layers: res.layers || [],
      crops: res.crops || [],
      irrigationZones: res.irrigationZones || [],
      roads: res.roads || [],
      stats: res.stats || data.stats
    })
    if (!data.plots.some((item) => item.id === selectedId.value)) {
      selectedId.value = data.plots[0]?.id || ''
    }
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

onMounted(loadData)

watch(
  () => tenantStore.tenantId,
  () => {
    selectedId.value = ''
    loadData()
  }
)
</script>

<style scoped>
.metric-row {
  row-gap: 16px;
}

.map-panel {
  padding: 16px 18px 18px;
}

.map-panel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-light);
  flex-wrap: wrap;
}

.map-panel__title {
  display: flex;
  align-items: baseline;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.map-panel__title::before {
  content: '';
  width: 4px;
  height: 14px;
  border-radius: 3px;
  background: linear-gradient(180deg, var(--brand-primary), var(--brand-green));
}

.map-panel__title small {
  font-size: 15px;
  font-weight: 400;
  color: var(--text-muted);
}

.map-panel__tools {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}

.crop-legend {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  font-size: 15px;
  color: var(--text-muted);
}

.crop-legend__item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.crop-legend__item i {
  width: 9px;
  height: 9px;
  border-radius: 3px;
}

.map-layout {
  display: flex;
  gap: 16px;
  padding-top: 14px;
}

.gis-map__wrap {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  background: #f8fbf6;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
}

.gis-map {
  display: block;
  width: 100%;
  height: 520px;
  cursor: crosshair;
}

.plot-shape {
  cursor: pointer;
  transition: fill-opacity 0.2s ease, stroke-width 0.2s ease;
}

.plot-shape:hover {
  stroke-width: 2;
}

/* 关闭“作物分布”图层后，悬停不再把地块填充色透出来 */
.plot-shape:not(.is-muted):hover {
  fill-opacity: 0.72;
}

.plot-label {
  font-size: 5.8px;
  fill: #1f2d3d;
  font-weight: 600;
  pointer-events: none;
  paint-order: stroke;
  stroke: #ffffff;
  stroke-width: 0.7px;
  stroke-linejoin: round;
}

.poi-label {
  font-size: 4.2px;
  fill: #ffffff;
  font-weight: 600;
}

.poi-name {
  font-size: 5.4px;
  fill: #5a6b85;
  paint-order: stroke;
  stroke: #f8fbf6;
  stroke-width: 1px;
  stroke-linejoin: round;
}

.map-side {
  width: 300px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.map-side__block {
  padding: 16px 18px;
  background: var(--bg-soft);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
}

.map-side__title {
  margin-bottom: 10px;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.layer-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  font-size: 17px;
  color: var(--text-secondary);
}

.layer-row__dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.layer-row__name {
  flex: 1;
}

.plot-detail__name {
  margin-bottom: 12px;
  font-size: 19px;
  font-weight: 600;
  color: var(--text-primary);
}

.plot-detail__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 7px 0;
  font-size: 17px;
  color: var(--text-muted);
}

.plot-detail__row b {
  font-weight: 600;
  color: var(--text-primary);
}

.plot-detail__tip {
  margin: 0 0 8px;
  font-size: 17px;
  line-height: 1.7;
  color: var(--text-muted);
}

@media (max-width: 992px) {
  .map-layout {
    flex-direction: column;
  }

  .map-side {
    width: 100%;
    flex-direction: row;
  }

  .map-side__block {
    flex: 1;
  }
}

@media (max-width: 768px) {
  .gis-map {
    height: 360px;
  }

  .map-side {
    flex-direction: column;
  }
}
</style>
