<template>
  <ScreenAdapter>
    <div class="screen-page">
      <ScreenHeader
        title="智慧农业总览大屏"
        subtitle="SMART AGRICULTURE OVERVIEW"
        :farm-name="data?.farmName"
      />

      <div v-if="loading" class="screen-state">数据加载中…</div>
      <div v-else-if="error" class="screen-state">
        <span>大屏数据加载失败</span>
        <el-button size="small" @click="load">重新加载</el-button>
      </div>

      <template v-else-if="data">
        <div class="kpi-row">
          <ScreenKpi
            v-for="item in data.kpis"
            :key="item.label"
            :label="item.label"
            :value="item.value"
            :unit="item.unit"
            :trend="item.trend"
            :color="item.color"
            :icon="item.icon"
          />
        </div>

        <div class="main-grid">
          <div class="column">
            <ScreenPanel title="环境趋势" extra="近 24 小时" height="470px">
              <EChart :option="envOption" height="400px" />
            </ScreenPanel>

            <ScreenPanel title="园区气象" :extra="data.weather.text" height="326px">
              <div class="weather">
                <div class="weather__main">
                  <div class="weather__temp">
                    <strong>{{ data.weather.temp }}</strong><small>℃</small>
                  </div>
                  <div class="weather__desc">
                    <span>{{ data.weather.text }}</span>
                    <small>空气质量 {{ data.weather.quality }}</small>
                  </div>
                </div>
                <div class="weather__grid">
                  <div>
                    <span>空气湿度</span>
                    <strong>{{ data.weather.humidity }}%</strong>
                  </div>
                  <div>
                    <span>风向风力</span>
                    <strong>{{ data.weather.wind }}</strong>
                  </div>
                  <div>
                    <span>日出 / 日落</span>
                    <strong>{{ data.weather.sunrise }} / {{ data.weather.sunset }}</strong>
                  </div>
                  <div>
                    <span>今日降雨</span>
                    <strong>{{ data.weather.rainfall }}</strong>
                  </div>
                </div>
                <p class="weather__tip">{{ data.weather.forecast }}</p>
              </div>
            </ScreenPanel>
          </div>

          <div class="column">
            <ScreenPanel title="产量趋势" extra="近 6 个月 · 吨" height="470px">
              <EChart :option="yieldOption" height="400px" />
            </ScreenPanel>

            <ScreenPanel title="作物分布" extra="按种植面积" height="326px">
              <EChart :option="cropOption" height="260px" />
            </ScreenPanel>
          </div>

          <div class="column">
            <ScreenPanel
              title="实时告警"
              :extra="`待处理 ${data.pendingAlarms} 条`"
              height="470px"
              plain
            >
              <div class="feed">
                <div
                  v-for="item in visibleAlarms"
                  :key="item.id"
                  class="feed__item"
                  :class="`is-${item.level}`"
                >
                  <span class="feed__dot"></span>
                  <div class="feed__content">
                    <div class="feed__title">{{ item.title }}</div>
                    <div class="feed__meta">{{ item.plot }} · {{ item.time }}</div>
                  </div>
                  <span class="feed__tag">{{ alarmText[item.level] }}</span>
                </div>
                <div v-if="!visibleAlarms.length" class="feed__empty">暂无告警</div>
              </div>
            </ScreenPanel>

            <ScreenPanel title="设备构成" extra="按设备类型" height="326px">
              <EChart :option="deviceOption" height="260px" />
            </ScreenPanel>
          </div>
        </div>
      </template>
    </div>
  </ScreenAdapter>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getScreenOverview } from '@/api/screen'
import { useTimer } from '@/composables/useTimer'
import ScreenAdapter from '@/components/ScreenAdapter.vue'
import ScreenHeader from '@/components/ScreenHeader.vue'
import ScreenPanel from '@/components/ScreenPanel.vue'
import ScreenKpi from '@/components/ScreenKpi.vue'
import EChart from '@/components/EChart.vue'

const timer = useTimer()

const loading = ref(false)
const error = ref(false)
const data = ref(null)
const envIndex = ref(0)
const feedOffset = ref(0)

const alarmText = { critical: '严重', warning: '警告', info: '提示' }

const ENV_METRICS = [
  { key: 'temperature', name: '空气温度', unit: '℃', color: '#ff8a65', axis: 0 },
  { key: 'humidity', name: '空气湿度', unit: '%', color: '#4a90ff', axis: 1 },
  { key: 'soil', name: '土壤湿度', unit: '%', color: '#34c77b', axis: 1 }
]

const visibleAlarms = computed(() => {
  const list = data.value?.alarmFeed || []
  if (list.length <= 4) return list
  return list.slice(feedOffset.value, feedOffset.value + 4)
})

const envOption = computed(() => {
  const trend = data.value?.envTrend
  if (!trend) return {}
  return {
    color: ENV_METRICS.map((item) => item.color),
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(6,22,42,.95)', borderColor: 'rgba(64,158,255,.45)', textStyle: { color: '#d9ecff' } },
    legend: { top: 0, right: 8, icon: 'roundRect', itemWidth: 12, itemHeight: 6, itemGap: 12, textStyle: { color: '#9cc3e8', fontSize: 12 } },
    grid: { left: 8, right: 12, top: 38, bottom: 8, containLabel: true },
    xAxis: {
      type: 'category',
      data: trend.times,
      boundaryGap: false,
      axisLine: { lineStyle: { color: 'rgba(64,158,255,.25)' } },
      axisTick: { show: false },
      axisLabel: { color: '#6f9bc7', fontSize: 12, interval: 3 }
    },
    yAxis: [
      {
        type: 'value',
        name: '℃',
        nameTextStyle: { color: '#6f9bc7' },
        axisLabel: { color: '#6f9bc7', fontSize: 12 },
        splitLine: { lineStyle: { color: 'rgba(64,158,255,.12)' } }
      },
      {
        type: 'value',
        name: '%',
        nameTextStyle: { color: '#6f9bc7' },
        axisLabel: { color: '#6f9bc7', fontSize: 12 },
        splitLine: { show: false }
      }
    ],
    series: ENV_METRICS.map((item, index) => ({
      name: item.name,
      type: 'line',
      smooth: true,
      symbol: 'none',
      yAxisIndex: item.axis,
      data: trend[item.key],
      lineStyle: {
        width: index === envIndex.value ? 3 : 1.6,
        opacity: index === envIndex.value ? 1 : 0.35
      },
      areaStyle: index === envIndex.value ? { opacity: 0.18 } : undefined
    }))
  }
})

const yieldOption = computed(() => {
  const trend = data.value?.yieldTrend
  if (!trend) return {}
  return {
    color: ['#4a90ff', '#34c77b', '#f5a524'],
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(6,22,42,.95)', borderColor: 'rgba(64,158,255,.45)', textStyle: { color: '#d9ecff' } },
    legend: { top: 0, right: 8, icon: 'roundRect', itemWidth: 12, itemHeight: 6, itemGap: 12, textStyle: { color: '#9cc3e8', fontSize: 12 } },
    grid: { left: 8, right: 12, top: 38, bottom: 8, containLabel: true },
    xAxis: {
      type: 'category',
      data: trend.months,
      axisLine: { lineStyle: { color: 'rgba(64,158,255,.25)' } },
      axisTick: { show: false },
      axisLabel: { color: '#6f9bc7', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#6f9bc7', fontSize: 12 },
      splitLine: { lineStyle: { color: 'rgba(64,158,255,.12)' } }
    },
    series: trend.series.map((row, index) => ({
      name: row.name,
      type: 'bar',
      barWidth: 16,
      data: row.data,
      itemStyle: {
        borderRadius: [3, 3, 0, 0],
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: ['#4a90ff', '#34c77b', '#f5a524'][index] },
            { offset: 1, color: 'rgba(31,111,235,.15)' }
          ]
        }
      }
    }))
  }
})

const cropOption = computed(() => {
  const list = data.value?.cropDistribution || []
  return {
    color: ['#4a90ff', '#34c77b', '#f5a524', '#a78bfa', '#22d3ee', '#ff8a65'],
    tooltip: { trigger: 'item', backgroundColor: 'rgba(6,22,42,.95)', borderColor: 'rgba(64,158,255,.45)', textStyle: { color: '#d9ecff' } },
    legend: { orient: 'vertical', right: 20, top: 'center', icon: 'circle', textStyle: { color: '#9cc3e8', fontSize: 12 } },
    series: [
      {
        type: 'pie',
        radius: ['38%', '62%'],
        center: ['38%', '52%'],
        padAngle: 2,
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 4, borderColor: 'rgba(6,22,42,.9)', borderWidth: 2 },
        label: { color: '#9cc3e8', fontSize: 12, formatter: '{b}\n{d}%' },
        labelLine: { length: 8, length2: 10, lineStyle: { color: 'rgba(64,158,255,.4)' } },
        labelLayout: { hideOverlap: true },
        data: list
      }
    ]
  }
})

const deviceOption = computed(() => {
  const list = data.value?.devicePie || []
  return {
    color: ['#22d3ee', '#4a90ff', '#a78bfa', '#34c77b', '#f5a524'],
    tooltip: { trigger: 'item', backgroundColor: 'rgba(6,22,42,.95)', borderColor: 'rgba(64,158,255,.45)', textStyle: { color: '#d9ecff' } },
    legend: { orient: 'vertical', right: 18, top: 'center', icon: 'circle', itemWidth: 8, itemHeight: 8, textStyle: { color: '#9cc3e8', fontSize: 12 } },
    series: [
      {
        type: 'pie',
        radius: ['34%', '58%'],
        center: ['35%', '52%'],
        itemStyle: { borderRadius: 4, borderColor: 'rgba(6,22,42,.9)', borderWidth: 2 },
        label: { show: false },
        labelLayout: { hideOverlap: true },
        data: list
      }
    ]
  }
})

function rotate() {
  if (!data.value) return
  envIndex.value = (envIndex.value + 1) % ENV_METRICS.length
  const total = data.value.alarmFeed?.length || 0
  if (total > 4) {
    feedOffset.value = (feedOffset.value + 1) % (total - 3)
  }
}

async function load() {
  loading.value = true
  error.value = false
  try {
    data.value = await getScreenOverview()
    envIndex.value = 0
    feedOffset.value = 0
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
    radial-gradient(circle at 50% 0%, rgba(31, 111, 235, 0.22), transparent 55%),
    radial-gradient(circle at 8% 92%, rgba(23, 184, 201, 0.12), transparent 45%),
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

.kpi-row {
  position: relative;
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-top: 14px;
}

.main-grid {
  position: relative;
  display: grid;
  grid-template-columns: 470px 1fr 470px;
  gap: 16px;
  height: 812px;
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
  gap: 12px;
  height: 100%;
  min-height: 0;
  padding: 0;
  overflow: hidden;
}

.weather__main {
  display: flex;
  align-items: center;
  gap: 18px;
}

.weather__temp strong {
  font-family: 'DIN Alternate', 'Consolas', monospace;
  font-size: 46px;
  color: #eaf6ff;
  text-shadow: 0 0 18px rgba(34, 211, 238, 0.55);
}

.weather__temp small {
  margin-left: 4px;
  font-size: 15px;
  color: #22d3ee;
}

.weather__desc {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 16px;
  color: #9cc3e8;
}

.weather__desc small {
  font-size: 12px;
  color: #6f9bc7;
}

.weather__grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px 16px;
  padding: 10px 12px;
  background: rgba(12, 40, 74, 0.55);
  border: 1px solid rgba(64, 158, 255, 0.16);
}

.weather__grid div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.weather__grid span {
  font-size: 12px;
  color: #6f9bc7;
}

.weather__grid strong {
  font-size: 13px;
  font-weight: 500;
  color: #d9ecff;
}

.weather__tip {
  margin: 0;
  padding: 8px 10px;
  font-size: 12px;
  line-height: 1.6;
  color: #9cc3e8;
  background: rgba(23, 184, 201, 0.08);
  border-left: 2px solid #22d3ee;
}

.feed {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  padding-top: 2px;
  overflow-y: auto;
}

.feed__item {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
  padding: 10px 0;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.feed__item:last-child {
  border-bottom: none;
}

.feed__dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #4a90ff;
  box-shadow: 0 0 8px #4a90ff;
  flex-shrink: 0;
}

.feed__item.is-critical .feed__dot {
  background: #ff6b6b;
  box-shadow: 0 0 8px #ff6b6b;
}

.feed__item.is-warning .feed__dot {
  background: #f5a524;
  box-shadow: 0 0 8px #f5a524;
}

.feed__content {
  flex: 1;
  min-width: 0;
}

.feed__title {
  font-size: 13px;
  line-height: 20px;
  color: #d9ecff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.feed__meta {
  margin-top: 2px;
  font-size: 12px;
  line-height: 16px;
  color: #6f9bc7;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.feed__tag {
  display: inline-flex;
  align-items: center;
  flex-shrink: 0;
  padding: 1px 9px;
  font-size: 12px;
  line-height: 18px;
  white-space: nowrap;
  border-radius: 9px;
  color: #9cc3e8;
  background: rgba(74, 144, 255, 0.14);
  border: 1px solid rgba(74, 144, 255, 0.28);
}

.feed__item.is-critical .feed__tag {
  color: #ff8f8f;
  background: rgba(255, 107, 107, 0.12);
  border-color: rgba(255, 107, 107, 0.35);
}

.feed__item.is-warning .feed__tag {
  color: #f7c46c;
  background: rgba(245, 165, 36, 0.12);
  border-color: rgba(245, 165, 36, 0.35);
}

.feed__empty {
  padding: 60px 0;
  text-align: center;
  font-size: 13px;
  color: #6f9bc7;
}

.screen-page :deep(.screen-panel__extra) {
  flex-shrink: 0;
  font-size: 12px;
  line-height: 18px;
  color: #8aa99a;
}
</style>
