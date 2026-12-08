<template>
  <ScreenAdapter>
    <div class="screen-page">
      <ScreenHeader
        title="农事与采收统计大屏"
        subtitle="FARM OPERATION & HARVEST"
        :farm-name="data?.farmName"
      />

      <div v-if="loading" class="screen-state">数据加载中…</div>
      <div v-else-if="error" class="screen-state">
        <span>农事数据加载失败</span>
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
            <ScreenPanel title="采收趋势" extra="近 6 个月 · 吨" height="440px">
              <EChart :option="harvestOption" height="370px" />
            </ScreenPanel>

            <ScreenPanel title="农事类型分布" extra="本月作业量" height="356px">
              <EChart :option="operationOption" height="285px" />
            </ScreenPanel>
          </div>

          <div class="column">
            <ScreenPanel title="作物采收进度" :extra="activeCropName" height="400px">
              <EChart :option="progressOption" height="335px" />
            </ScreenPanel>

            <ScreenPanel title="今日采收记录" extra="批次与质检" height="396px" plain>
              <div class="record-list">
                <div class="record-list__head">
                  <span>批次</span>
                  <span>作物 / 地块</span>
                  <span class="record-list__num">重量</span>
                  <span class="record-list__center">状态</span>
                </div>
                <div v-for="item in data.harvestRecords" :key="item.batch" class="record-list__row">
                  <span class="record-list__batch">{{ item.batch }}</span>
                  <span class="record-list__crop">{{ item.crop }} · {{ item.plot }}</span>
                  <span class="record-list__weight">{{ item.weight }} 吨</span>
                  <span
                    class="record-list__status"
                    :class="`is-${item.status}`"
                  >
                    {{ item.status === 'qualified' ? '已质检' : '待质检' }}
                  </span>
                </div>
              </div>
            </ScreenPanel>
          </div>

          <div class="column">
            <ScreenPanel title="农事任务" :extra="`${data.tasks.length} 项`" height="420px" plain>
              <div class="task-list">
                <div v-for="item in data.tasks" :key="item.id" class="task-list__item">
                  <span class="task-list__dot" :class="`is-${item.status}`"></span>
                  <div class="task-list__content">
                    <span>{{ item.title }}</span>
                    <small>{{ item.plot }} · {{ item.owner }} · {{ item.deadline }}</small>
                  </div>
                  <span class="task-list__status" :class="`is-${item.status}`">
                    {{ taskText[item.status] }}
                  </span>
                </div>
              </div>
            </ScreenPanel>

            <ScreenPanel title="用工排行" extra="本月工时" height="376px">
              <div class="labor">
                <div v-for="item in data.laborRanking" :key="item.name" class="labor__item">
                  <div class="labor__row">
                    <span class="labor__name">{{ item.name }}</span>
                    <span class="labor__hours">{{ item.hours }} h</span>
                  </div>
                  <div class="labor__bar">
                    <i :style="{ width: `${(item.hours / maxLaborHours) * 100}%` }"></i>
                  </div>
                  <div class="labor__meta">
                    <span>完成 {{ item.tasks }} 项</span>
                    <span>效率 {{ item.efficiency }}%</span>
                  </div>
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
import { getScreenFarm } from '@/api/screen'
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
const activeCrop = ref(0)

const taskText = { pending: '待开始', processing: '进行中', handled: '已完成' }

const activeCropName = computed(() => {
  const list = data.value?.cropProgress || []
  return list[activeCrop.value]?.name || '实时采收'
})

const maxLaborHours = computed(() =>
  Math.max(...(data.value?.laborRanking || []).map((item) => item.hours), 1)
)

const baseTooltip = {
  trigger: 'axis',
  backgroundColor: 'rgba(6,22,42,.95)',
  borderColor: 'rgba(64,158,255,.45)',
  textStyle: { color: '#d9ecff' }
}

const harvestOption = computed(() => {
  const trend = data.value?.harvestTrend
  if (!trend) return {}
  return {
    color: ['#4a90ff', '#34c77b'],
    tooltip: baseTooltip,
    legend: {
      top: 4,
      right: 8,
      icon: 'roundRect',
      itemWidth: 14,
      itemHeight: 8,
      itemGap: 16,
      textStyle: { color: '#9cc3e8', fontSize: 12 }
    },
    grid: { left: 8, right: 16, top: 46, bottom: 8, containLabel: true },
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
    series: [
      {
        name: trend.series[0].name,
        type: 'bar',
        barWidth: 18,
        data: trend.series[0].data,
        itemStyle: {
          borderRadius: [4, 4, 0, 0],
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: '#4a90ff' },
              { offset: 1, color: 'rgba(31,111,235,.15)' }
            ]
          }
        }
      },
      {
        name: trend.series[1].name,
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        data: trend.series[1].data,
        lineStyle: { width: 2, color: '#34c77b' },
        itemStyle: { color: '#34c77b' }
      }
    ]
  }
})

const operationOption = computed(() => {
  const list = data.value?.operationTypes || []
  return {
    color: ['#22d3ee', '#4a90ff', '#a78bfa', '#34c77b', '#f5a524'],
    tooltip: { trigger: 'item', backgroundColor: 'rgba(6,22,42,.95)', borderColor: 'rgba(64,158,255,.45)', textStyle: { color: '#d9ecff' } },
    legend: { orient: 'vertical', right: 16, top: 'center', icon: 'circle', itemGap: 10, textStyle: { color: '#9cc3e8', fontSize: 12 } },
    series: [
      {
        type: 'pie',
        radius: ['38%', '62%'],
        center: ['33%', '52%'],
        padAngle: 2,
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 4, borderColor: 'rgba(6,22,42,.9)', borderWidth: 2 },
        label: { color: '#9cc3e8', fontSize: 12, formatter: '{b}\n{c} 次' },
        labelLayout: { hideOverlap: true },
        labelLine: { length: 8, length2: 10, lineStyle: { color: 'rgba(64,158,255,.4)' } },
        data: list
      }
    ]
  }
})

const progressOption = computed(() => {
  const list = data.value?.cropProgress || []
  return {
    tooltip: { ...baseTooltip, trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 8, right: 84, top: 24, bottom: 8, containLabel: true },
    xAxis: {
      type: 'value',
      max: 100,
      axisLabel: { color: '#6f9bc7', fontSize: 12, formatter: '{value}%' },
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
        barWidth: 18,
        data: list.map((item, index) => ({
          value: item.value,
          itemStyle: {
            opacity: index === activeCrop.value ? 1 : 0.35,
            borderRadius: [0, 6, 6, 0],
            color: index === activeCrop.value ? '#22d3ee' : '#4a90ff'
          }
        })),
        label: {
          show: true,
          position: 'right',
          color: '#9cc3e8',
          fontSize: 12,
          formatter: (params) => `${params.value}% · ${list[params.dataIndex]?.crop || ''}`
        }
      }
    ]
  }
})

function rotate() {
  const total = data.value?.cropProgress.length || 0
  if (!total) return
  activeCrop.value = (activeCrop.value + 1) % total
}

async function load() {
  loading.value = true
  error.value = false
  try {
    data.value = await getScreenFarm()
    activeCrop.value = 0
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
    radial-gradient(circle at 50% 0%, rgba(245, 165, 36, 0.14), transparent 55%),
    radial-gradient(circle at 6% 88%, rgba(52, 199, 123, 0.12), transparent 45%),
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
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-top: 14px;
}

.main-grid {
  position: relative;
  display: grid;
  grid-template-columns: 560px 1fr 480px;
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

.record-list {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding-top: 2px;
  box-sizing: border-box;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: rgba(74, 144, 255, 0.35) transparent;
}

.record-list__head,
.record-list__row {
  display: grid;
  grid-template-columns: 150px 1fr 92px 78px;
  align-items: center;
  gap: 10px;
  padding: 0 8px;
}

.record-list__head {
  flex-shrink: 0;
  height: 34px;
  font-size: 13px;
  font-weight: 500;
  color: #6f9bc7;
  border-bottom: 1px solid rgba(64, 158, 255, 0.18);
}

.record-list__row {
  flex: 1 1 auto;
  min-height: 46px;
  max-height: 48px;
  font-size: 13px;
  color: #9cc3e8;
  border-bottom: 1px solid rgba(64, 158, 255, 0.08);
}

.record-list__row:last-child {
  border-bottom: none;
}

.record-list__batch {
  color: #7fd4ff;
  font-family: 'Consolas', monospace;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.record-list__crop {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.record-list__num {
  text-align: right;
  font-variant-numeric: tabular-nums;
}

.record-list__center {
  text-align: center;
}

.record-list__weight {
  color: #d9ecff;
}

.record-list__status {
  justify-self: center;
  min-width: 58px;
  font-size: 11px;
  line-height: 1.5;
  text-align: center;
  padding: 2px 8px;
  border-radius: 9px;
  color: #34c77b;
  background: rgba(52, 199, 123, 0.1);
  border: 1px solid rgba(52, 199, 123, 0.28);
  white-space: nowrap;
}

.record-list__status.is-pending {
  color: #f7c46c;
  background: rgba(245, 165, 36, 0.1);
  border-color: rgba(245, 165, 36, 0.3);
}

.task-list {
  display: flex;
  flex-direction: column;
  height: 100%;
  box-sizing: border-box;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: rgba(74, 144, 255, 0.35) transparent;
}

.task-list__item {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1 1 auto;
  min-height: 52px;
  padding: 0 8px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.task-list__item:last-child {
  border-bottom: none;
}

.task-list__dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #4a90ff;
  box-shadow: 0 0 8px #4a90ff;
  flex-shrink: 0;
}

.task-list__dot.is-processing {
  background: #34c77b;
  box-shadow: 0 0 8px #34c77b;
}

.task-list__dot.is-handled {
  background: #6f9bc7;
  box-shadow: none;
}

.task-list__content {
  flex: 1;
  min-width: 0;
}

.task-list__content span {
  display: block;
  font-size: 13px;
  line-height: 1.4;
  color: #d9ecff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.task-list__content small {
  display: block;
  margin-top: 4px;
  font-size: 11px;
  line-height: 1.4;
  color: #6f9bc7;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.task-list__status {
  flex-shrink: 0;
  font-size: 11px;
  line-height: 1.5;
  padding: 2px 8px;
  border-radius: 9px;
  color: #f7c46c;
  background: rgba(245, 165, 36, 0.1);
  border: 1px solid rgba(245, 165, 36, 0.3);
  white-space: nowrap;
}

.task-list__status.is-processing {
  color: #7fd4ff;
  background: rgba(74, 144, 255, 0.1);
  border-color: rgba(74, 144, 255, 0.3);
}

.task-list__status.is-handled {
  color: #9cc3e8;
  background: rgba(111, 155, 199, 0.1);
  border-color: rgba(111, 155, 199, 0.25);
}

.labor {
  display: flex;
  flex-direction: column;
  height: 100%;
  box-sizing: border-box;
  gap: 10px;
  padding: 4px 8px 0;
}

.labor__item {
  display: flex;
  flex: 1 1 auto;
  flex-direction: column;
  justify-content: center;
  min-height: 0;
}

.labor__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  font-size: 13px;
  line-height: 1.4;
}

.labor__name {
  min-width: 0;
  color: #d9ecff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.labor__hours {
  flex-shrink: 0;
  color: #7fd4ff;
  font-family: 'Consolas', monospace;
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}

.labor__bar {
  height: 6px;
  margin-top: 6px;
  border-radius: 3px;
  background: rgba(64, 158, 255, 0.12);
  overflow: hidden;
}

.labor__bar i {
  display: block;
  height: 100%;
  border-radius: 3px;
  background: linear-gradient(90deg, #1f6feb, #22d3ee);
  box-shadow: 0 0 8px rgba(34, 211, 238, 0.45);
}

.labor__meta {
  display: flex;
  justify-content: space-between;
  margin-top: 4px;
  font-size: 11px;
  line-height: 1.4;
  color: #6f9bc7;
}
</style>
