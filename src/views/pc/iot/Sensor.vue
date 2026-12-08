<template>
  <PageWrapper
    title="传感器数据监测"
    :subtitle="`${tenantStore.tenantName} · ${farmName || '园区环境'} · 每 3 秒模拟采集一次`"
  >
    <template #extra>
      <div class="live-chip" :class="{ 'is-paused': !running }">
        <span class="live-chip__dot"></span>
        <span>{{ running ? '实时采集中' : '采样已暂停' }}</span>
        <em>{{ lastUpdated || '—' }}</em>
      </div>
      <el-button :icon="running ? VideoPause : VideoPlay" @click="toggleRunning">
        {{ running ? '暂停采样' : '继续采样' }}
      </el-button>
      <el-button :icon="Refresh" :loading="loading" @click="load">刷新</el-button>
    </template>

    <EmptyState
      v-if="error"
      type="error"
      description="传感器数据加载失败，请重试"
      @retry="load"
    />

    <template v-else>
      <div class="filter-bar app-card">
        <div class="filter-bar__group">
          <span class="filter-bar__label">监测指标</span>
          <el-radio-group v-model="activeMetric" size="default">
            <el-radio-button v-for="metric in metrics" :key="metric.key" :value="metric.key">
              {{ metric.name }}
            </el-radio-button>
          </el-radio-group>
        </div>
        <div class="filter-bar__group">
          <span class="filter-bar__label">地块范围</span>
          <el-select
            v-model="selectedPlots"
            multiple
            collapse-tags
            collapse-tags-tooltip
            placeholder="全部地块"
            style="width: 280px"
          >
            <el-option
              v-for="plot in plots"
              :key="plot.id"
              :label="`${plot.name} · ${plot.crop}`"
              :value="plot.id"
            />
          </el-select>
        </div>
        <div class="filter-bar__stats">
          <span>传感器 {{ stats.total }} 台</span>
          <span class="is-online">在线 {{ stats.online }}</span>
          <span class="is-offline">离线 {{ stats.offline }}</span>
        </div>
      </div>

      <div class="metric-grid mt16">
        <MetricCard
          v-for="item in metricItems"
          :key="item.key"
          :label="item.label"
          :value="item.value"
          :unit="item.unit"
          :icon="item.icon"
          :color="item.color"
        />
      </div>

      <el-row :gutter="16" class="mt16">
        <el-col :xs="24" :lg="16">
          <ChartCard
            title="多地块实时曲线"
            :desc="`${activeMetricInfo.name} · 最近 24 个采样点`"
            :loading="loading"
            :empty="!loading && !visibleSeries.length"
            min-height="420px"
          >
            <EChart :option="chartOption" height="410px" />
          </ChartCard>
        </el-col>

        <el-col :xs="24" :lg="8">
          <div class="app-card sensor-panel">
            <div class="sensor-panel__head">
              <div class="sensor-panel__title">
                <span>传感器状态</span>
                <small>{{ activeMetricInfo.name }} · {{ filteredSensors.length }} 台</small>
              </div>
              <span class="sensor-panel__unit">单位：{{ activeMetricInfo.unit }}</span>
            </div>

            <div
              v-for="sensor in filteredSensors"
              :key="sensor.id"
              class="sensor-item"
              :class="{ 'is-offline': sensor.status === 'offline' }"
            >
              <div class="sensor-item__main">
                <div class="sensor-item__name">{{ sensor.plotName }}</div>
                <div class="sensor-item__meta">
                  <span>{{ sensor.id }}</span>
                  <span>{{ sensor.updatedAt }}</span>
                </div>
              </div>
              <div class="sensor-item__value">
                <span>{{ sensor.value }}</span>
                <small>{{ sensor.unit }}</small>
              </div>
              <StatusTag :status="sensor.status" />
            </div>

            <EmptyState
              v-if="!filteredSensors.length && !loading"
              description="当前筛选条件下暂无传感器"
            />
          </div>
        </el-col>
      </el-row>
    </template>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { VideoPause, VideoPlay, Refresh } from '@element-plus/icons-vue'
import { getSensorData } from '@/api/iot'
import { useTenantStore } from '@/stores/tenant'
import { usePolling } from '@/composables/usePolling'
import { formatNumber } from '@/utils/format'
import PageWrapper from '@/components/PageWrapper.vue'
import MetricCard from '@/components/MetricCard.vue'
import ChartCard from '@/components/ChartCard.vue'
import EChart from '@/components/EChart.vue'
import StatusTag from '@/components/StatusTag.vue'
import EmptyState from '@/components/EmptyState.vue'

const tenantStore = useTenantStore()
// 页面隐藏时自动暂停采样，可见后恢复；卸载统一清理
const poller = usePolling(tick, 3000)

const loading = ref(false)
const error = ref(false)
const running = ref(true)
const lastUpdated = ref('')
const activeMetric = ref('temperature')
const selectedPlots = ref([])

const farmName = ref('')
const metrics = ref([])
const plots = ref([])
const stats = reactive({ total: 0, online: 0, offline: 0 })
const liveSensors = ref([])
const liveTimes = ref([])
const liveSeries = ref([])

const sourceSeries = ref({})

const PLOT_COLORS = ['#1f6feb', '#16a75c', '#f59e0b', '#8a6cf5', '#e5484d', '#17b8c9']

const METRIC_ICONS = {
  temperature: 'Sunny',
  humidity: 'Drizzling',
  soil: 'Pouring',
  light: 'Sunrise',
  co2: 'WindPower'
}

const pad = (value) => String(value).padStart(2, '0')

function clockText(date = new Date()) {
  return `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

function dateTimeText(date = new Date()) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

function roundValue(metric, value) {
  const clamped = Math.min(metric.max, Math.max(metric.min, value))
  return metric.key === 'co2' ? Math.round(clamped) : Number(clamped.toFixed(1))
}

const activeMetricInfo = computed(
  () => metrics.value.find((item) => item.key === activeMetric.value) || metrics.value[0] || {
    key: '',
    name: '监测指标',
    unit: '',
    min: 0,
    max: 100,
    amplitude: 1,
    color: '#1f6feb'
  }
)

const visibleSeries = computed(() => {
  if (!selectedPlots.value.length) return liveSeries.value
  return liveSeries.value.filter((item) => selectedPlots.value.includes(item.plotId))
})

const filteredSensors = computed(() =>
  liveSensors.value.filter((sensor) => {
    const plotMatched = !selectedPlots.value.length || selectedPlots.value.includes(sensor.plotId)
    return sensor.metric === activeMetric.value && plotMatched
  })
)

const metricItems = computed(() =>
  metrics.value.map((metric) => {
    const rows = liveSensors.value.filter(
      (sensor) => sensor.metric === metric.key && sensor.status === 'online'
    )
    const average = rows.length
      ? rows.reduce((total, item) => total + item.value, 0) / rows.length
      : 0
    return {
      key: metric.key,
      label: `${metric.name}均值`,
      value: rows.length
        ? formatNumber(average, metric.key === 'co2' ? 0 : 1)
        : '—',
      unit: metric.unit,
      icon: METRIC_ICONS[metric.key] || 'Odometer',
      color: metric.color
    }
  })
)

const chartOption = computed(() => {
  const metric = activeMetricInfo.value
  if (!visibleSeries.value.length) return {}
  return {
    color: PLOT_COLORS,
    animationDurationUpdate: 300,
    tooltip: {
      trigger: 'axis',
      valueFormatter: (value) => `${value} ${metric.unit}`
    },
    legend: {
      top: 0,
      right: 0,
      icon: 'roundRect',
      itemWidth: 12,
      itemHeight: 6,
      textStyle: { color: '#5a6b85', fontSize: 14 }
    },
    grid: { left: 16, right: 24, top: 46, bottom: 12, containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: liveTimes.value,
      axisLine: { lineStyle: { color: '#e4ecf5' } },
      axisLabel: { color: '#8a99ad', fontSize: 13, interval: 3 }
    },
    yAxis: {
      type: 'value',
      min: metric.min,
      max: metric.max,
      splitLine: { lineStyle: { color: '#eef3f9' } },
      axisLabel: { color: '#8a99ad', fontSize: 13 }
    },
    series: visibleSeries.value.map((row) => ({
      name: row.plotName,
      type: 'line',
      smooth: true,
      symbol: 'none',
      lineStyle: { width: 2 },
      data: row.data
    }))
  }
})

function resetLiveData(metricKey) {
  const metric = metrics.value.find((item) => item.key === metricKey)
  const source = sourceSeries.value[metricKey]
  if (!metric || !source) {
    liveTimes.value = []
    liveSeries.value = []
    return
  }
  const now = Date.now()
  liveTimes.value = Array.from({ length: 24 }, (_, index) =>
    clockText(new Date(now - (23 - index) * 3000))
  )
  liveSeries.value = source.series.map((row) => ({
    plotId: row.plotId,
    plotName: row.plotName,
    data: row.data.slice(-24)
  }))
}

function syncSensors(metricKey) {
  liveSensors.value.forEach((sensor) => {
    if (sensor.metric !== metricKey) return
    // 离线传感器不参与实时波动，避免展示“假在线”数据
    if (sensor.status !== 'online') return
    const row = liveSeries.value.find((item) => item.plotId === sensor.plotId)
    if (!row || !row.data.length) return
    sensor.value = row.data[row.data.length - 1]
    sensor.updatedAt = dateTimeText()
  })
}

function tick() {
  if (!running.value) return
  const metric = activeMetricInfo.value
  if (!metric.key || !liveSeries.value.length) return

  const label = clockText()
  liveTimes.value.shift()
  liveTimes.value.push(label)

  liveSeries.value.forEach((row) => {
    const last = row.data[row.data.length - 1] ?? (metric.min + metric.max) / 2
    const delta = (Math.random() - 0.5) * metric.amplitude * 1.2
    row.data.shift()
    row.data.push(roundValue(metric, last + delta))
  })

  syncSensors(metric.key)
  lastUpdated.value = new Date().toLocaleTimeString('zh-CN', { hour12: false })
}

function toggleRunning() {
  running.value = !running.value
  if (running.value) {
    poller.start()
  } else {
    poller.stop()
  }
}

async function load() {
  loading.value = true
  error.value = false
  try {
    const res = await getSensorData()
    farmName.value = res.farmName || ''
    metrics.value = res.metrics || []
    plots.value = res.plots || []
    sourceSeries.value = res.series || {}
    liveSensors.value = (res.sensors || []).map((item) => ({ ...item }))
    Object.assign(stats, res.stats || { total: 0, online: 0, offline: 0 })
    if (!metrics.value.some((item) => item.key === activeMetric.value)) {
      activeMetric.value = metrics.value[0]?.key || ''
    }
    const available = plots.value.map((item) => item.id)
    selectedPlots.value = selectedPlots.value.filter((id) => available.includes(id))
    resetLiveData(activeMetric.value)
    lastUpdated.value = new Date().toLocaleTimeString('zh-CN', { hour12: false })
  } catch {
    error.value = true
    liveSensors.value = []
    liveSeries.value = []
    liveTimes.value = []
  } finally {
    loading.value = false
  }
}

watch(activeMetric, (value) => {
  resetLiveData(value)
})

onMounted(async () => {
  await load()
  poller.start()
})

watch(
  () => tenantStore.tenantId,
  () => load()
)
</script>

<style scoped>
.live-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 5px 12px;
  font-size: 16px;
  color: #0f8a4c;
  background: #e8f8ef;
  border: 1px solid #c4ecd7;
  border-radius: 20px;
}

.live-chip__dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #16a75c;
  box-shadow: 0 0 0 3px rgba(22, 167, 92, 0.18);
  animation: live-pulse 1.6s infinite;
}

.live-chip.is-paused {
  color: #5a6b85;
  background: #f1f5fa;
  border-color: #dde6f0;
}

.live-chip.is-paused .live-chip__dot {
  background: #8a99ad;
  box-shadow: none;
  animation: none;
}

.live-chip em {
  font-style: normal;
  color: var(--text-muted);
}

@keyframes live-pulse {
  0% {
    opacity: 1;
  }
  50% {
    opacity: 0.35;
  }
  100% {
    opacity: 1;
  }
}

.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 18px;
  flex-wrap: wrap;
}

.filter-bar__group {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-bar__label {
  font-size: 17px;
  color: var(--text-secondary);
  white-space: nowrap;
}

.filter-bar__stats {
  display: flex;
  align-items: center;
  gap: 14px;
  font-size: 16px;
  color: var(--text-muted);
}

.filter-bar__stats .is-online {
  color: #0f8a4c;
}

.filter-bar__stats .is-offline {
  color: #c0353a;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
  gap: 16px;
}

.sensor-panel {
  height: 100%;
  padding: 16px 18px 12px;
}

.sensor-panel__head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--border-light);
}

.sensor-panel__title {
  display: flex;
  align-items: baseline;
  gap: 8px;
  font-size: 19px;
  font-weight: 600;
  color: var(--text-primary);
}

.sensor-panel__title::before {
  content: '';
  width: 4px;
  height: 14px;
  border-radius: 3px;
  background: linear-gradient(180deg, var(--brand-primary), var(--brand-green));
}

.sensor-panel__title small,
.sensor-panel__unit {
  font-size: 16px;
  font-weight: 400;
  color: var(--text-muted);
}

.sensor-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 0;
  border-bottom: 1px dashed var(--border-light);
}

.sensor-item:last-child {
  border-bottom: none;
}

.sensor-item.is-offline {
  opacity: 0.62;
}

.sensor-item__main {
  flex: 1;
  min-width: 0;
}

.sensor-item__name {
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.sensor-item__meta {
  display: flex;
  gap: 10px;
  margin-top: 4px;
  font-size: 15px;
  color: var(--text-muted);
}

.sensor-item__value {
  min-width: 84px;
  text-align: right;
}

.sensor-item__value span {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
}

.sensor-item__value small {
  margin-left: 3px;
  font-size: 15px;
  color: var(--text-muted);
}

@media (max-width: 768px) {
  .filter-bar__group {
    width: 100%;
  }

  .filter-bar__group :deep(.el-radio-group) {
    flex-wrap: wrap;
  }

  .filter-bar__stats {
    width: 100%;
    justify-content: space-between;
  }

  .metric-grid {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  }
}
</style>
