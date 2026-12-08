<template>
  <ScreenAdapter>
    <div class="screen-page">
      <ScreenHeader
        title="环境监测大屏"
        subtitle="FARM ENVIRONMENT MONITORING"
        :farm-name="data?.farmName"
      />

      <div v-if="loading" class="screen-state">数据加载中…</div>
      <div v-else-if="error" class="screen-state">
        <span>环境数据加载失败</span>
        <el-button size="small" @click="load">重新加载</el-button>
      </div>

      <template v-else-if="data">
        <div class="env-kpi-row">
          <div v-for="metric in data.metrics" :key="metric.key" class="env-kpi">
            <div class="env-kpi__head">
              <span>{{ metric.name }}</span>
              <span class="env-kpi__status" :class="`is-${metric.status}`">
                {{ metric.status === 'warning' ? '超阈值' : '正常' }}
              </span>
            </div>
            <div class="env-kpi__value" :style="{ color: metric.color }">
              <strong>{{ metric.value }}</strong>
              <small>{{ metric.unit }}</small>
            </div>
            <div class="env-kpi__range">
              适宜范围 {{ metric.min }} — {{ metric.max }} {{ metric.unit }}
            </div>
          </div>
        </div>

        <div class="main-grid">
          <div class="column">
            <ScreenPanel title="多地块温度趋势" :extra="activePlotName" height="434px">
              <EChart :option="tempOption" height="365px" />
            </ScreenPanel>

            <ScreenPanel title="空气湿度趋势" extra="近 24 小时" height="352px">
              <EChart :option="humidityOption" height="282px" />
            </ScreenPanel>
          </div>

          <div class="column">
            <ScreenPanel title="地块温度对比" extra="实时" height="394px">
              <EChart :option="plotBarOption" height="325px" />
            </ScreenPanel>

            <ScreenPanel title="光照强度趋势" extra="前 2 个地块" height="392px">
              <EChart :option="lightOption" height="323px" />
            </ScreenPanel>
          </div>

          <div class="column">
            <ScreenPanel title="实时气象" :extra="data.weather.quality" height="232px">
              <div class="weather">
                <div class="weather__temp">
                  <strong>{{ data.weather.temp }}</strong><small>℃</small>
                </div>
                <div class="weather__info">
                  <span>{{ data.weather.text }} · {{ data.weather.wind }}</span>
                  <span>湿度 {{ data.weather.humidity }}% · 降雨 {{ data.weather.rainfall }}</span>
                </div>
                <p>{{ data.weather.forecast }}</p>
              </div>
            </ScreenPanel>

            <ScreenPanel title="未来 5 天预报" extra="适宜作业" height="250px" plain>
              <div class="forecast">
                <div v-for="item in data.forecast" :key="item.day" class="forecast__item">
                  <span class="forecast__day">{{ item.day }}</span>
                  <span class="forecast__weather">{{ item.weather }}</span>
                  <span class="forecast__temp">{{ item.low }}° / {{ item.high }}°</span>
                  <span class="forecast__humidity">{{ item.humidity }}%</span>
                </div>
              </div>
            </ScreenPanel>

            <ScreenPanel
              title="环境告警"
              :extra="`告警 ${data.alarms.length} · 传感器在线 ${data.sensorStats.online}/${data.sensorStats.total}`"
              height="288px"
              plain
            >
              <div class="alarm-list">
                <div
                  v-for="item in data.alarms.slice(0, 4)"
                  :key="item.id"
                  class="alarm-list__item"
                  :class="`is-${item.level}`"
                >
                  <span class="alarm-list__dot"></span>
                  <div class="alarm-list__content">
                    <span>{{ item.title }}</span>
                    <small>{{ item.plot }} · {{ item.time }}</small>
                  </div>
                  <span class="alarm-list__status">{{ statusText[item.status] }}</span>
                </div>
                <div v-if="data.offlineSensors.length" class="alarm-list__offline">
                  离线设备：{{ data.offlineSensors[0].plotName }} · {{ data.offlineSensors[0].metricName }}
                </div>
              </div>
            </ScreenPanel>
          </div>
        </div>
      </template>
    </div>
  </ScreenAdapter>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getScreenEnvironment } from '@/api/screen'
import { useTimer } from '@/composables/useTimer'
import ScreenAdapter from '@/components/ScreenAdapter.vue'
import ScreenHeader from '@/components/ScreenHeader.vue'
import ScreenPanel from '@/components/ScreenPanel.vue'
import EChart from '@/components/EChart.vue'

const timer = useTimer()

const loading = ref(false)
const error = ref(false)
const data = ref(null)
const activePlot = ref(0)

const PLOT_COLORS = ['#4a90ff', '#34c77b', '#f5a524', '#a78bfa', '#22d3ee', '#ff8a65']
const statusText = { pending: '待处理', processing: '处理中', handled: '已处理' }

const activePlotName = computed(() => {
  const series = data.value?.temperatureTrend.series || []
  return series[activePlot.value]?.plotName || '实时'
})

const baseGrid = { left: 8, right: 16, top: 38, bottom: 8, containLabel: true }
const baseTooltip = {
  trigger: 'axis',
  backgroundColor: 'rgba(6,22,42,.95)',
  borderColor: 'rgba(64,158,255,.45)',
  textStyle: { color: '#d9ecff' }
}

function categoryAxis(times) {
  return {
    type: 'category',
    data: times,
    boundaryGap: false,
    axisLine: { lineStyle: { color: 'rgba(64,158,255,.25)' } },
    axisTick: { show: false },
    axisLabel: { color: '#6f9bc7', fontSize: 12, interval: 3 }
  }
}

function valueAxis(unit) {
  return {
    type: 'value',
    name: unit,
    nameTextStyle: { color: '#6f9bc7', fontSize: 12 },
    axisLabel: { color: '#6f9bc7', fontSize: 12 },
    splitLine: { lineStyle: { color: 'rgba(64,158,255,.12)' } }
  }
}

const tempOption = computed(() => {
  const trend = data.value?.temperatureTrend
  if (!trend) return {}
  return {
    color: PLOT_COLORS,
    tooltip: baseTooltip,
    legend: { top: 0, right: 8, icon: 'roundRect', itemWidth: 12, itemHeight: 6, itemGap: 12, textStyle: { color: '#9cc3e8', fontSize: 12 } },
    grid: baseGrid,
    xAxis: categoryAxis(trend.times),
    yAxis: valueAxis('℃'),
    series: trend.series.map((row, index) => ({
      name: row.plotName,
      type: 'line',
      smooth: true,
      symbol: 'none',
      data: row.data,
      lineStyle: {
        width: index === activePlot.value ? 3 : 1.6,
        opacity: index === activePlot.value ? 1 : 0.35
      },
      areaStyle: index === activePlot.value ? { opacity: 0.16 } : undefined
    }))
  }
})

const humidityOption = computed(() => {
  const trend = data.value?.humidityTrend
  if (!trend) return {}
  return {
    color: ['#4a90ff', '#34c77b', '#f5a524', '#a78bfa'],
    tooltip: baseTooltip,
    legend: { top: 0, right: 8, icon: 'roundRect', itemWidth: 12, itemHeight: 6, itemGap: 12, textStyle: { color: '#9cc3e8', fontSize: 12 } },
    grid: baseGrid,
    xAxis: categoryAxis(trend.times),
    yAxis: valueAxis('%'),
    series: trend.series.map((row) => ({
      name: row.plotName,
      type: 'line',
      smooth: true,
      symbol: 'none',
      data: row.data,
      lineStyle: { width: 1.6, opacity: 0.75 }
    }))
  }
})

const plotBarOption = computed(() => {
  const list = data.value?.plotBars || []
  return {
    color: PLOT_COLORS,
    tooltip: { ...baseTooltip, trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 8, right: 24, top: 30, bottom: 8, containLabel: true },
    xAxis: {
      type: 'value',
      name: '℃',
      nameGap: 10,
      nameTextStyle: { color: '#6f9bc7', fontSize: 12 },
      axisLabel: { color: '#6f9bc7', fontSize: 12 },
      splitLine: { lineStyle: { color: 'rgba(64,158,255,.12)' } }
    },
    yAxis: {
      type: 'category',
      data: list.map((item) => item.name),
      axisLine: { lineStyle: { color: 'rgba(64,158,255,.25)' } },
      axisTick: { show: false },
      axisLabel: { color: '#9cc3e8', fontSize: 12 }
    },
    series: [
      {
        type: 'bar',
        barWidth: 16,
        data: list.map((item, index) => ({
          value: item.value,
          itemStyle: {
            opacity: index === activePlot.value ? 1 : 0.35,
            borderRadius: [0, 6, 6, 0]
          }
        })),
        label: {
          show: true,
          position: 'right',
          color: '#9cc3e8',
          fontSize: 12,
          formatter: '{c} ℃'
        }
      }
    ]
  }
})

const lightOption = computed(() => {
  const trend = data.value?.lightTrend
  if (!trend) return {}
  return {
    color: ['#f5a524', '#22d3ee'],
    tooltip: baseTooltip,
    legend: { top: 0, right: 8, icon: 'roundRect', itemWidth: 12, itemHeight: 6, itemGap: 12, textStyle: { color: '#9cc3e8', fontSize: 12 } },
    grid: baseGrid,
    xAxis: categoryAxis(trend.times),
    yAxis: valueAxis('klx'),
    series: trend.series.map((row) => ({
      name: row.plotName,
      type: 'line',
      smooth: true,
      symbol: 'none',
      data: row.data,
      lineStyle: { width: 1.6, opacity: 0.9 },
      areaStyle: { opacity: 0.12 }
    }))
  }
})

function rotate() {
  const total = data.value?.temperatureTrend.series.length || 0
  if (!total) return
  activePlot.value = (activePlot.value + 1) % total
}

async function load() {
  loading.value = true
  error.value = false
  try {
    data.value = await getScreenEnvironment()
    activePlot.value = 0
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  load()
  timer.start(rotate, 5000)
})
</script>

<style scoped>
.screen-page {
  position: relative;
  width: 100%;
  height: 1080px;
  padding: 18px 28px 24px;
  box-sizing: border-box;
  color: #d9ecff;
  background:
    radial-gradient(circle at 50% 0%, rgba(23, 184, 201, 0.2), transparent 55%),
    radial-gradient(circle at 92% 90%, rgba(31, 111, 235, 0.14), transparent 45%),
    linear-gradient(180deg, #071a33 0%, #061224 60%, #040c1a 100%);
  overflow: hidden;
}

.screen-page::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image: linear-gradient(rgba(64, 158, 255, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(64, 158, 255, 0.04) 1px, transparent 1px);
  background-size: 60px 60px;
  pointer-events: none;
}

.screen-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  height: 820px;
  font-size: 15px;
  color: #7f9ec2;
}

.env-kpi-row {
  position: relative;
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-top: 14px;
}

.env-kpi {
  height: 112px;
  padding: 12px 16px;
  box-sizing: border-box;
  background: linear-gradient(135deg, rgba(18, 48, 88, 0.9), rgba(8, 25, 47, 0.92));
  border: 1px solid rgba(64, 158, 255, 0.24);
  box-shadow: inset 0 0 24px rgba(23, 184, 201, 0.12);
}

.env-kpi__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  font-size: 13px;
  line-height: 18px;
  color: #86a8cd;
}

.env-kpi__head > span:first-child {
  min-width: 0;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.env-kpi__status {
  display: inline-flex;
  align-items: center;
  flex-shrink: 0;
  padding: 1px 8px;
  font-size: 12px;
  line-height: 18px;
  white-space: nowrap;
  border-radius: 9px;
  color: #34c77b;
  background: rgba(52, 199, 123, 0.12);
  border: 1px solid rgba(52, 199, 123, 0.3);
}

.env-kpi__status.is-warning {
  color: #f7c46c;
  background: rgba(245, 165, 36, 0.12);
  border-color: rgba(245, 165, 36, 0.35);
}

.env-kpi__value {
  display: flex;
  align-items: baseline;
  gap: 6px;
  margin-top: 6px;
}

.env-kpi__value strong {
  font-family: 'DIN Alternate', 'Consolas', monospace;
  font-size: 30px;
  line-height: 1;
}

.env-kpi__value small {
  font-size: 12px;
  color: #6f9bc7;
}

.env-kpi__range {
  margin-top: 6px;
  font-size: 12px;
  line-height: 16px;
  color: #6f9bc7;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.main-grid {
  position: relative;
  display: grid;
  grid-template-columns: 620px 1fr 500px;
  gap: 16px;
  height: 802px;
  margin-top: 16px;
}

.column {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 0;
}

.weather {
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-height: 0;
  padding: 0;
  overflow: hidden;
}

.weather__temp strong {
  font-family: 'DIN Alternate', 'Consolas', monospace;
  font-size: 40px;
  color: #eaf6ff;
  text-shadow: 0 0 16px rgba(34, 211, 238, 0.5);
}

.weather__temp small {
  margin-left: 4px;
  font-size: 14px;
  color: #22d3ee;
}

.weather__info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 13px;
  color: #9cc3e8;
}

.weather p {
  margin: 0;
  padding: 6px 10px;
  font-size: 12px;
  line-height: 1.6;
  color: #9cc3e8;
  background: rgba(23, 184, 201, 0.08);
  border-left: 2px solid #22d3ee;
}

.forecast {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  padding-top: 0;
}

.forecast__item {
  display: grid;
  grid-template-columns: 56px 1fr 76px 56px;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-height: 0;
  padding: 0;
  font-size: 12px;
  color: #9cc3e8;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.forecast__item:last-child {
  border-bottom: none;
}

.forecast__day {
  color: #d9ecff;
  white-space: nowrap;
}

.forecast__weather {
  min-width: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.forecast__temp {
  text-align: right;
  white-space: nowrap;
  color: #7fd4ff;
}

.forecast__humidity {
  text-align: right;
  white-space: nowrap;
  color: #6f9bc7;
}

.alarm-list {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  overflow-y: auto;
}

.alarm-list__item {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
  padding: 5px 0;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.alarm-list__item:last-child {
  border-bottom: none;
}

.alarm-list__dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #4a90ff;
  box-shadow: 0 0 8px #4a90ff;
  flex-shrink: 0;
}

.alarm-list__item.is-critical .alarm-list__dot {
  background: #ff6b6b;
  box-shadow: 0 0 8px #ff6b6b;
}

.alarm-list__item.is-warning .alarm-list__dot {
  background: #f5a524;
  box-shadow: 0 0 8px #f5a524;
}

.alarm-list__content {
  flex: 1;
  min-width: 0;
}

.alarm-list__content span {
  display: block;
  font-size: 13px;
  line-height: 20px;
  color: #d9ecff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.alarm-list__content small {
  display: block;
  margin-top: 2px;
  font-size: 12px;
  line-height: 16px;
  color: #6f9bc7;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.alarm-list__status {
  flex-shrink: 0;
  font-size: 12px;
  line-height: 18px;
  color: #7fd4ff;
  white-space: nowrap;
}

.alarm-list__offline {
  flex-shrink: 0;
  margin-top: auto;
  padding: 6px 10px;
  font-size: 12px;
  line-height: 17px;
  color: #ff8f8f;
  background: rgba(255, 107, 107, 0.08);
  border-left: 2px solid rgba(255, 107, 107, 0.5);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.screen-page :deep(.screen-panel__extra) {
  flex-shrink: 0;
  font-size: 12px;
  line-height: 18px;
  color: #8aa99a;
}
</style>
