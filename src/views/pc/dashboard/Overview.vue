<template>
  <PageWrapper title="数据分析总览" :subtitle="`${tenantStore.tenantName} · 园区运营数据一屏总览`">
    <template #extra>
      <span class="clock">{{ clock }}</span>
      <el-button :icon="Refresh" :loading="loading" @click="loadData">刷新数据</el-button>
    </template>

    <EmptyState
      v-if="error"
      type="error"
      description="看板数据加载失败，请检查 Mock 服务后重试"
      @retry="loadData"
    />

    <template v-else>
      <div class="kpi-grid">
        <div
          v-for="kpi in data?.kpis || []"
          :key="kpi.key"
          class="kpi-card"
          :class="`kpi-card--${kpi.color}`"
        >
          <div class="kpi-card__icon">
            <el-icon><component :is="kpi.icon" /></el-icon>
          </div>
          <div class="kpi-card__main">
            <span class="kpi-card__label">{{ kpi.label }}</span>
            <div class="kpi-card__value">
              {{ formatNumber(kpi.value) }}<em>{{ kpi.unit }}</em>
            </div>
          </div>
          <div class="kpi-card__trend" :class="kpi.trend >= 0 ? 'is-up' : 'is-down'">
            <el-icon>
              <CaretTop v-if="kpi.trend >= 0" />
              <CaretBottom v-else />
            </el-icon>
            {{ Math.abs(kpi.trend) }}%
          </div>
        </div>
      </div>

      <el-row :gutter="16" class="mt16">
        <el-col :xs="24" :lg="16">
          <ChartCard
            title="24 小时园区环境趋势"
            desc="温度 / 空气湿度 / 土壤墒情"
            :loading="loading"
            :empty="!data"
            min-height="350px"
          >
            <EChart :option="envOption" height="340px" />
          </ChartCard>
        </el-col>
        <el-col :xs="24" :lg="8">
          <ChartCard
            title="设备类型分布"
            desc="按设备品类统计"
            :loading="loading"
            :empty="!data"
            min-height="350px"
          >
            <template #extra>
              <span class="table-hint">共 {{ pieTable.total }} 台</span>
            </template>
            <el-table :data="pieTable.rows" class="summary-table" size="small">
              <el-table-column prop="name" label="设备类型" min-width="96" />
              <el-table-column prop="value" label="数量" width="90" align="right">
                <template #default="{ row }"><span class="quantity-value">{{ row.value }} 台</span></template>
              </el-table-column>
              <el-table-column label="占比" min-width="130">
                <template #default="{ row }">
                  <div class="share">
                    <el-progress
                      :percentage="row.ratio"
                      :stroke-width="6"
                      :show-text="false"
                      :color="row.color"
                    />
                    <span class="share__text">{{ row.ratio }}%</span>
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </ChartCard>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="mt16">
        <el-col :xs="24" :lg="16">
          <ChartCard
            title="近 7 日水肥消耗"
            desc="灌溉用水量与施肥量统计"
            :loading="loading"
            :empty="!data"
            min-height="330px"
          >
            <template #extra>
              <span class="table-hint">日均用水 {{ resourceTable.avgWater }} m³</span>
            </template>
            <el-table
              :data="resourceTable.rows"
              class="summary-table"
              size="small"
              show-summary
              :summary-method="resourceSummary"
            >
              <el-table-column prop="date" label="日期" min-width="100" />
              <el-table-column prop="water" label="用水量（m³）" min-width="110" align="right" />
              <el-table-column prop="fertilizer" label="用肥量（kg）" min-width="110" align="right" />
              <el-table-column prop="delta" label="较前日" min-width="100" align="right">
                <template #default="{ row }">
                  <span v-if="row.delta === null" class="delta is-flat">—</span>
                  <span v-else class="delta" :class="row.delta >= 0 ? 'is-up' : 'is-down'">
                    <el-icon>
                      <CaretTop v-if="row.delta >= 0" />
                      <CaretBottom v-else />
                    </el-icon>
                    {{ Math.abs(row.delta) }}%
                  </span>
                </template>
              </el-table-column>
            </el-table>
          </ChartCard>
        </el-col>
        <el-col :xs="24" :lg="8">
          <div class="info-card">
            <div class="info-card__head">
              <h3>今日水肥消耗</h3>
              <span class="info-card__sub">环比昨日</span>
            </div>
            <div class="resource-list">
              <div class="resource-item">
                <div class="resource-item__icon is-water">
                  <el-icon><Pouring /></el-icon>
                </div>
                <div class="resource-item__main">
                  <span class="resource-item__label">今日用水量</span>
                  <div class="resource-item__value">
                    {{ formatNumber(data?.resourceUse?.todayWater ?? 0) }}<em>m³</em>
                  </div>
                </div>
                <div
                  class="kpi-card__trend"
                  :class="(data?.resourceUse?.waterTrend ?? 0) >= 0 ? 'is-up' : 'is-down'"
                >
                  <el-icon>
                    <CaretTop v-if="(data?.resourceUse?.waterTrend ?? 0) >= 0" />
                    <CaretBottom v-else />
                  </el-icon>
                  {{ Math.abs(data?.resourceUse?.waterTrend ?? 0) }}%
                </div>
              </div>
              <div class="resource-item">
                <div class="resource-item__icon is-fertilizer">
                  <el-icon><Box /></el-icon>
                </div>
                <div class="resource-item__main">
                  <span class="resource-item__label">今日用肥量</span>
                  <div class="resource-item__value">
                    {{ formatNumber(data?.resourceUse?.todayFertilizer ?? 0) }}<em>kg</em>
                  </div>
                </div>
                <div
                  class="kpi-card__trend"
                  :class="(data?.resourceUse?.fertilizerTrend ?? 0) >= 0 ? 'is-up' : 'is-down'"
                >
                  <el-icon>
                    <CaretTop v-if="(data?.resourceUse?.fertilizerTrend ?? 0) >= 0" />
                    <CaretBottom v-else />
                  </el-icon>
                  {{ Math.abs(data?.resourceUse?.fertilizerTrend ?? 0) }}%
                </div>
              </div>
            </div>
            <div class="resource-tip">
              依据土壤墒情与作物生育期自动核算，水肥一体化设备按需供给。
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="mt16">
        <el-col :xs="24" :lg="8">
          <div class="info-card">
            <div class="info-card__head">
              <h3>今日待办</h3>
              <el-tag size="small" type="warning" effect="light">
                {{ (data?.todos || []).length }} 项
              </el-tag>
            </div>
            <ul class="todo-list">
              <li v-for="todo in data?.todos || []" :key="todo.id" class="todo-item">
                <span class="todo-item__dot" :class="`is-${todo.level}`"></span>
                <div class="todo-item__main">
                  <div class="todo-item__title">{{ todo.title }}</div>
                  <div class="todo-item__meta">
                    <el-tag size="small" effect="plain">{{ todo.tag }}</el-tag>
                    <span>{{ todo.time }}</span>
                  </div>
                </div>
              </li>
              <EmptyState v-if="!data?.todos?.length" description="今日暂无待办事项" />
            </ul>
          </div>
        </el-col>

        <el-col :xs="24" :lg="8">
          <div class="info-card">
            <div class="info-card__head">
              <h3>实时告警</h3>
              <el-tag size="small" type="danger" effect="light">
                {{ (data?.alarms || []).length }} 条
              </el-tag>
            </div>
            <ul class="alarm-list">
              <li v-for="alarm in data?.alarms || []" :key="alarm.id" class="alarm-item">
                <div class="alarm-item__title">
                  <StatusTag :status="alarm.level" />
                  <span>{{ alarm.title }}</span>
                </div>
                <div class="alarm-item__meta">{{ alarm.device }} · {{ alarm.time }}</div>
              </li>
              <EmptyState v-if="!data?.alarms?.length" description="暂无告警，园区运行正常" />
            </ul>
          </div>
        </el-col>

        <el-col :xs="24" :lg="8">
          <div class="info-card">
            <div class="info-card__head">
              <h3>园区实况</h3>
              <span class="info-card__sub">{{ data?.weather?.text || '—' }}</span>
            </div>

            <div class="weather">
              <div class="weather__temp">
                <span class="weather__value">{{ data?.weather?.temp ?? '—' }}</span>
                <span class="weather__unit">℃</span>
              </div>
              <div class="weather__meta">
                <div><span>空气湿度</span><b>{{ data?.weather?.humidity ?? '—' }}%</b></div>
                <div><span>风力</span><b>{{ data?.weather?.wind || '—' }}</b></div>
                <div><span>空气质量</span><b>{{ data?.weather?.quality || '—' }}</b></div>
              </div>
            </div>

            <div class="device-mini">
              <div v-for="device in data?.devices || []" :key="device.id" class="device-mini__row">
                <span class="device-mini__name">{{ device.name }}</span>
                <span class="device-mini__value">{{ device.value }}</span>
                <StatusTag :status="device.status" />
              </div>
              <EmptyState v-if="!data?.devices?.length" description="暂无设备数据" />
            </div>
          </div>
        </el-col>
      </el-row>
    </template>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { Refresh, CaretTop, CaretBottom, Pouring, Box } from '@element-plus/icons-vue'
import { getOverview } from '@/api/board'
import { useTenantStore } from '@/stores/tenant'
import { useTimer } from '@/composables/useTimer'
import { formatNumber } from '@/utils/format'
import PageWrapper from '@/components/PageWrapper.vue'
import ChartCard from '@/components/ChartCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import EChart from '@/components/EChart.vue'
import StatusTag from '@/components/StatusTag.vue'

const tenantStore = useTenantStore()
const loading = ref(false)
const error = ref(false)
const data = ref(null)
const clock = ref('')
const timer = useTimer()

function tick() {
  clock.value = new Date().toLocaleString('zh-CN', { hour12: false })
}

async function loadData() {
  loading.value = true
  error.value = false
  try {
    data.value = await getOverview()
  } catch {
    error.value = true
    data.value = null
  } finally {
    loading.value = false
  }
}

const envOption = computed(() => {
  const trend = data.value?.envTrend
  if (!trend) return {}
  return {
    color: ['#1f6feb', '#16a75c', '#f59e0b'],
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.96)',
      borderColor: '#e4ecf5',
      textStyle: { color: '#3c4a5e', fontSize: 13 },
      extraCssText: 'box-shadow: 0 8px 24px rgba(15, 23, 42, 0.1);'
    },
    legend: {
      top: 0,
      right: 10,
      icon: 'roundRect',
      itemWidth: 14,
      itemHeight: 7,
      textStyle: { color: '#5a6b85', fontSize: 14 }
    },
    grid: { left: 10, right: 20, top: 48, bottom: 10, containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: trend.times,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#8a99ad', fontSize: 13 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#eef3f9', type: 'dashed' } },
      axisLabel: { color: '#8a99ad', fontSize: 13 }
    },
    series: [
      {
        name: '空气温度(℃)',
        type: 'line',
        smooth: true,
        showSymbol: false,
        lineStyle: { width: 2.5 },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(31, 111, 235, 0.22)' },
              { offset: 1, color: 'rgba(31, 111, 235, 0)' }
            ]
          }
        },
        data: trend.temperature
      },
      {
        name: '空气湿度(%)',
        type: 'line',
        smooth: true,
        showSymbol: false,
        lineStyle: { width: 2.5 },
        data: trend.humidity
      },
      {
        name: '土壤墒情(%)',
        type: 'line',
        smooth: true,
        showSymbol: false,
        lineStyle: { width: 2.5 },
        data: trend.soil
      }
    ]
  }
})

const pieTable = computed(() => {
  const pie = data.value?.devicePie || []
  const colors = ['#1f6feb', '#16a75c', '#17b8c9', '#f59e0b', '#8a6cf5']
  const total = pie.reduce((sum, item) => sum + (item.value || 0), 0)
  const rows = pie.map((item, index) => ({
    name: item.name,
    value: item.value || 0,
    ratio: total ? Math.round(((item.value || 0) / total) * 100) : 0,
    color: colors[index % colors.length]
  }))
  return { total, rows }
})

const resourceTable = computed(() => {
  const resource = data.value?.resourceUse
  if (!resource) return { avgWater: 0, rows: [] }
  const rows = resource.dates.map((date, index) => {
    const water = resource.water[index] ?? 0
    const prev = index > 0 ? resource.water[index - 1] : null
    const delta = prev ? Number((((water - prev) / prev) * 100).toFixed(1)) : null
    return { date, water, fertilizer: resource.fertilizer[index] ?? 0, delta }
  })
  const waterTotal = rows.reduce((sum, row) => sum + row.water, 0)
  return {
    avgWater: rows.length ? Math.round(waterTotal / rows.length) : 0,
    rows
  }
})

function resourceSummary({ columns, data: rows }) {
  const waterTotal = rows.reduce((sum, row) => sum + row.water, 0)
  const fertilizerTotal = rows.reduce((sum, row) => sum + row.fertilizer, 0)
  return columns.map((column, index) => {
    if (index === 0) return '7 日合计'
    if (column.property === 'water') return waterTotal
    if (column.property === 'fertilizer') return fertilizerTotal
    return '—'
  })
}

onMounted(() => {
  tick()
  timer.start(tick, 1000)
  loadData()
})

watch(
  () => tenantStore.tenantId,
  () => loadData()
)
</script>

<style scoped>
.clock {
  font-size: 17px;
  color: var(--text-muted);
  font-variant-numeric: tabular-nums;
}

.table-hint {
  font-size: 18px;
  color: var(--text-muted);
  font-variant-numeric: tabular-nums;
}

.quantity-value {
  white-space: nowrap;
}

.summary-table {
  font-size: 18px;
}

.summary-table :deep(th.el-table__cell) {
  height: 50px;
  padding: 0 12px;
  font-size: 18px;
}

.summary-table :deep(td.el-table__cell) {
  height: 54px;
  padding: 0 12px;
}

.summary-table :deep(.el-table__footer-wrapper td.el-table__cell) {
  height: 54px;
  padding: 0 12px;
  font-weight: 600;
  color: var(--text-primary);
  background: var(--bg-soft);
}

.share {
  display: flex;
  align-items: center;
  gap: 8px;
}

.share :deep(.el-progress) {
  flex: 1;
  min-width: 0;
}

.share__text {
  width: 40px;
  text-align: right;
  font-size: 16px;
  color: var(--text-regular);
  font-variant-numeric: tabular-nums;
}

.delta {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.delta.is-up {
  color: #0f8a4c;
}

.delta.is-down {
  color: #e5484d;
}

.delta.is-flat {
  color: var(--text-muted);
  font-weight: 400;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.kpi-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  overflow: hidden;
}

.kpi-card::after {
  content: '';
  position: absolute;
  right: -30px;
  top: -30px;
  width: 90px;
  height: 90px;
  border-radius: 50%;
  opacity: 0.1;
}

.kpi-card--blue::after {
  background: #1f6feb;
}

.kpi-card--green::after {
  background: #16a75c;
}

.kpi-card--orange::after {
  background: #f59e0b;
}

.kpi-card--purple::after {
  background: #8a6cf5;
}

.kpi-card__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 50px;
  height: 50px;
  border-radius: 12px;
  font-size: 27px;
  flex-shrink: 0;
}

.kpi-card--blue .kpi-card__icon {
  color: #1f6feb;
  background: #eaf1fe;
}

.kpi-card--green .kpi-card__icon {
  color: #16a75c;
  background: #e8f8ef;
}

.kpi-card--orange .kpi-card__icon {
  color: #f59e0b;
  background: #fff6e6;
}

.kpi-card--purple .kpi-card__icon {
  color: #8a6cf5;
  background: #f1edfe;
}

.kpi-card__main {
  flex: 1;
  min-width: 0;
}

.kpi-card__label {
  font-size: 17px;
  color: var(--text-muted);
}

.kpi-card__value {
  margin-top: 4px;
  font-size: 32px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.15;
  font-variant-numeric: tabular-nums;
}

.kpi-card__value em {
  margin-left: 4px;
  font-size: 16px;
  font-weight: 400;
  font-style: normal;
  color: var(--text-muted);
}

.kpi-card__trend {
  align-self: flex-start;
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 16px;
  font-weight: 600;
}

.kpi-card__trend.is-up {
  color: #0f8a4c;
}

.kpi-card__trend.is-down {
  color: #e5484d;
}

.info-card {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 320px;
  padding: 18px 20px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}

.info-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-light);
}

.info-card__head h3 {
  margin: 0;
  font-size: 19px;
  color: var(--text-primary);
}

.info-card__sub {
  font-size: 16px;
  color: var(--text-muted);
}

.todo-list,
.alarm-list {
  flex: 1;
  margin: 8px 0 0;
  padding: 0;
  list-style: none;
  overflow-y: auto;
  max-height: 260px;
}

.todo-item {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px dashed var(--border-light);
}

.todo-item:last-child {
  border-bottom: none;
}

.todo-item__dot {
  width: 8px;
  height: 8px;
  margin-top: 6px;
  border-radius: 50%;
  flex-shrink: 0;
}

.todo-item__dot.is-danger {
  background: #e5484d;
}

.todo-item__dot.is-warning {
  background: #f59e0b;
}

.todo-item__dot.is-info {
  background: #1f6feb;
}

.todo-item__main {
  min-width: 0;
}

.todo-item__title {
  font-size: 17px;
  color: var(--text-regular);
  line-height: 1.5;
}

.todo-item__meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 5px;
  font-size: 16px;
  color: var(--text-muted);
}

.alarm-item {
  padding: 10px 0;
  border-bottom: 1px dashed var(--border-light);
}

.alarm-item:last-child {
  border-bottom: none;
}

.alarm-item__title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 17px;
  color: var(--text-regular);
}

.alarm-item__meta {
  margin-top: 5px;
  padding-left: 2px;
  font-size: 16px;
  color: var(--text-muted);
}

.weather {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 14px 0;
}

.weather__temp {
  display: flex;
  align-items: baseline;
  color: var(--brand-primary);
}

.weather__value {
  font-size: 46px;
  font-weight: 700;
  line-height: 1;
}

.weather__unit {
  margin-left: 4px;
  font-size: 20px;
}

.weather__meta {
  display: flex;
  flex-direction: column;
  gap: 7px;
  font-size: 16px;
  color: var(--text-muted);
}

.weather__meta div {
  display: flex;
  gap: 8px;
}

.weather__meta b {
  color: var(--text-regular);
  font-weight: 600;
}

.device-mini {
  border-top: 1px solid var(--border-light);
  padding-top: 6px;
}

.device-mini__row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  border-bottom: 1px dashed var(--border-light);
}

.device-mini__row:last-child {
  border-bottom: none;
}

.device-mini__name {
  flex: 1;
  min-width: 0;
  font-size: 17px;
  color: var(--text-regular);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.device-mini__value {
  font-size: 16px;
  color: var(--text-muted);
  white-space: nowrap;
}

.resource-list {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 14px;
  padding: 14px 0;
}

.resource-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  background: var(--bg-page);
}

.resource-item__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  height: 46px;
  border-radius: 12px;
  font-size: 24px;
  flex-shrink: 0;
}

.resource-item__icon.is-water {
  color: #17b8c9;
  background: #e5f7fa;
}

.resource-item__icon.is-fertilizer {
  color: #f59e0b;
  background: #fff6e6;
}

.resource-item__main {
  flex: 1;
  min-width: 0;
}

.resource-item__label {
  font-size: 17px;
  color: var(--text-muted);
}

.resource-item__value {
  margin-top: 4px;
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.15;
  font-variant-numeric: tabular-nums;
}

.resource-item__value em {
  margin-left: 4px;
  font-size: 16px;
  font-weight: 400;
  font-style: normal;
  color: var(--text-muted);
}

.resource-tip {
  padding-top: 10px;
  border-top: 1px dashed var(--border-light);
  font-size: 16px;
  color: var(--text-muted);
  line-height: 1.6;
}

@media (max-width: 1200px) {
  .kpi-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .kpi-grid {
    grid-template-columns: 1fr;
  }

  .mt16 {
    margin-top: 12px;
  }
}
</style>
