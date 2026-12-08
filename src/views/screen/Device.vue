<template>
  <ScreenAdapter>
    <div class="screen-page">
      <ScreenHeader
        title="设备运维大屏"
        subtitle="DEVICE OPERATION & MAINTENANCE"
        :farm-name="data?.farmName"
      />

      <div v-if="loading" class="screen-state">数据加载中…</div>
      <div v-else-if="error" class="screen-state">
        <span>设备数据加载失败</span>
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
            <ScreenPanel title="近 7 日在线率" extra="设备在线趋势" height="440px">
              <EChart :option="onlineOption" height="370px" />
            </ScreenPanel>

            <ScreenPanel title="设备类型分布" extra="接入设备" height="356px">
              <EChart :option="typeOption" height="285px" />
            </ScreenPanel>
          </div>

          <div class="column">
            <ScreenPanel title="故障类型统计" :extra="activeFaultName" height="400px">
              <EChart :option="faultOption" height="335px" />
            </ScreenPanel>

            <ScreenPanel title="设备运行状态" extra="实时上报" height="396px" plain>
              <div class="device-list">
                <div class="device-list__head">
                  <span>设备</span>
                  <span>类型</span>
                  <span>地块</span>
                  <span>状态</span>
                  <span>可用率</span>
                </div>
                <div v-for="item in data.deviceList" :key="item.id" class="device-list__row">
                  <span class="device-list__name">{{ item.name }}</span>
                  <span class="device-list__type">{{ item.type }}</span>
                  <span class="device-list__plot">{{ item.plot }}</span>
                  <span class="device-list__status" :class="`is-${item.status}`">
                    {{ item.status === 'online' ? '在线' : '离线' }}
                  </span>
                  <span class="device-list__uptime">{{ item.uptime }}%</span>
                </div>
              </div>
            </ScreenPanel>
          </div>

          <div class="column">
            <ScreenPanel title="设备告警" :extra="`维保完成率 ${data.maintenanceRate}%`" height="420px" plain>
              <div class="alarm-list">
                <div v-for="item in data.deviceAlarms" :key="item.id" class="alarm-list__item">
                  <span class="alarm-list__dot" :class="`is-${item.level}`"></span>
                  <div class="alarm-list__content">
                    <span>{{ item.title }}</span>
                    <small>{{ item.device }} · {{ item.time }}</small>
                  </div>
                  <span class="alarm-list__status" :class="`is-${item.status}`">{{ statusText[item.status] }}</span>
                </div>
                <div v-if="!data.deviceAlarms.length" class="alarm-list__empty">暂无设备告警</div>
              </div>
            </ScreenPanel>

            <ScreenPanel title="维保计划" extra="未来 14 天" height="376px" plain>
              <div class="maintenance">
                <div v-for="item in data.maintenance" :key="item.device" class="maintenance__item">
                  <span class="maintenance__dot" :class="`is-${item.status}`"></span>
                  <div class="maintenance__content">
                    <span>{{ item.device }}</span>
                    <small>{{ item.planDate }} · {{ item.owner }}</small>
                  </div>
                  <span class="maintenance__status" :class="`is-${item.status}`">
                    {{ maintenanceText[item.status] }}
                  </span>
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
import { getScreenDevice } from '@/api/screen'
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
const activeFault = ref(0)

const statusText = { pending: '待处理', processing: '处理中', handled: '已处理' }
const maintenanceText = { pending: '待执行', warning: '需关注', done: '已完成' }

const activeFaultName = computed(() => {
  const list = data.value?.faultTypes || []
  return list[activeFault.value]?.name || '故障类型'
})

const onlineOption = computed(() => {
  const trend = data.value?.onlineTrend
  if (!trend) return {}
  return {
    color: ['#22d3ee'],
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(6,22,42,.95)', borderColor: 'rgba(64,158,255,.45)', textStyle: { color: '#d9ecff' }, valueFormatter: (value) => `${value}%` },
    grid: { left: 8, right: 24, top: 44, bottom: 8, containLabel: true },
    xAxis: {
      type: 'category',
      data: trend.days,
      boundaryGap: false,
      axisLine: { lineStyle: { color: 'rgba(64,158,255,.25)' } },
      axisTick: { show: false },
      axisLabel: { color: '#6f9bc7', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      min: 90,
      max: 100,
      axisLabel: { color: '#6f9bc7', fontSize: 12, formatter: '{value}%' },
      splitLine: { lineStyle: { color: 'rgba(64,158,255,.12)' } }
    },
    series: [
      {
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        data: trend.data,
        lineStyle: { width: 2, color: '#22d3ee' },
        itemStyle: { color: '#22d3ee', borderColor: '#061224', borderWidth: 2 },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(34,211,238,.28)' },
              { offset: 1, color: 'rgba(34,211,238,.02)' }
            ]
          }
        },
        label: { show: true, position: 'top', color: '#7fd4ff', fontSize: 12, formatter: '{c}%' }
      }
    ]
  }
})

const typeOption = computed(() => {
  const list = data.value?.typeDistribution || []
  return {
    color: ['#4a90ff', '#22d3ee', '#34c77b', '#f5a524', '#a78bfa', '#ff8a65'],
    tooltip: { trigger: 'item', backgroundColor: 'rgba(6,22,42,.95)', borderColor: 'rgba(64,158,255,.45)', textStyle: { color: '#d9ecff' } },
    legend: { orient: 'vertical', right: 16, top: 'center', icon: 'circle', itemGap: 10, textStyle: { color: '#9cc3e8', fontSize: 12 } },
    series: [
      {
        type: 'pie',
        radius: ['38%', '62%'],
        center: ['33%', '52%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 4, borderColor: 'rgba(6,22,42,.9)', borderWidth: 2 },
        label: { color: '#9cc3e8', fontSize: 12, formatter: '{b}\n{c} 台' },
        labelLayout: { hideOverlap: true },
        labelLine: { length: 8, length2: 10, lineStyle: { color: 'rgba(64,158,255,.4)' } },
        data: list
      }
    ]
  }
})

const faultOption = computed(() => {
  const list = data.value?.faultTypes || []
  if (!list.length) return {}
  return {
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(6,22,42,.95)', borderColor: 'rgba(64,158,255,.45)', textStyle: { color: '#d9ecff' }, axisPointer: { type: 'shadow' } },
    grid: { left: 8, right: 56, top: 20, bottom: 16, containLabel: true },
    xAxis: {
      type: 'value',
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
        barWidth: 24,
        data: list.map((item, index) => ({
          value: item.value,
          itemStyle: {
            borderRadius: [0, 6, 6, 0],
            opacity: index === activeFault.value ? 1 : 0.35,
            color: index === activeFault.value ? '#f5a524' : '#4a90ff'
          }
        })),
        label: { show: true, position: 'right', color: '#9cc3e8', fontSize: 12, formatter: '{c} 起' }
      }
    ]
  }
})

function rotate() {
  const total = data.value?.faultTypes.length || 0
  if (!total) return
  activeFault.value = (activeFault.value + 1) % total
}

async function load() {
  loading.value = true
  error.value = false
  try {
    data.value = await getScreenDevice()
    activeFault.value = 0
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
    radial-gradient(circle at 50% 0%, rgba(167, 139, 250, 0.16), transparent 55%),
    radial-gradient(circle at 90% 88%, rgba(31, 111, 235, 0.16), transparent 45%),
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

.device-list {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding-top: 2px;
  box-sizing: border-box;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: rgba(74, 144, 255, 0.35) transparent;
}

.device-list__head,
.device-list__row {
  display: grid;
  grid-template-columns: 1.4fr 88px 1fr 54px 64px;
  align-items: center;
  gap: 8px;
  padding: 0 8px;
}

.device-list__head {
  flex-shrink: 0;
  height: 34px;
  font-size: 13px;
  font-weight: 500;
  color: #6f9bc7;
  border-bottom: 1px solid rgba(64, 158, 255, 0.18);
}

.device-list__head > span:nth-child(4) {
  text-align: center;
}

.device-list__head > span:nth-child(5) {
  text-align: right;
}

.device-list__row {
  flex: 1 1 auto;
  min-height: 44px;
  font-size: 13px;
  color: #9cc3e8;
  border-bottom: 1px solid rgba(64, 158, 255, 0.08);
}

.device-list__row:last-child {
  border-bottom: none;
}

.device-list__name {
  color: #d9ecff;
}

.device-list__name,
.device-list__type,
.device-list__plot {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.device-list__status {
  justify-self: center;
  min-width: 48px;
  font-size: 11px;
  line-height: 1.5;
  text-align: center;
  padding: 2px 0;
  border-radius: 9px;
  color: #34c77b;
  background: rgba(52, 199, 123, 0.1);
  border: 1px solid rgba(52, 199, 123, 0.28);
  white-space: nowrap;
}

.device-list__status.is-offline {
  color: #ff8f8f;
  background: rgba(255, 107, 107, 0.1);
  border-color: rgba(255, 107, 107, 0.3);
}

.device-list__uptime {
  text-align: right;
  color: #7fd4ff;
  font-family: 'Consolas', monospace;
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}

.alarm-list {
  display: flex;
  flex-direction: column;
  height: 100%;
  box-sizing: border-box;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: rgba(74, 144, 255, 0.35) transparent;
}

.alarm-list__item {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1 1 auto;
  min-height: 52px;
  padding: 0 8px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.alarm-list__item:last-child {
  border-bottom: none;
}

.alarm-list__dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #4a90ff;
  box-shadow: 0 0 8px #4a90ff;
  flex-shrink: 0;
}

.alarm-list__dot.is-critical {
  background: #ff6b6b;
  box-shadow: 0 0 8px #ff6b6b;
}

.alarm-list__dot.is-warning {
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
  line-height: 1.4;
  color: #d9ecff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.alarm-list__content small {
  display: block;
  margin-top: 4px;
  font-size: 11px;
  line-height: 1.4;
  color: #6f9bc7;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.alarm-list__status {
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

.alarm-list__status.is-processing {
  color: #7fd4ff;
  background: rgba(74, 144, 255, 0.1);
  border-color: rgba(74, 144, 255, 0.3);
}

.alarm-list__status.is-handled {
  color: #9cc3e8;
  background: rgba(111, 155, 199, 0.1);
  border-color: rgba(111, 155, 199, 0.25);
}

.alarm-list__empty {
  display: flex;
  flex: 1 1 auto;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: #6f9bc7;
}

.maintenance {
  display: flex;
  flex-direction: column;
  height: 100%;
  box-sizing: border-box;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: rgba(74, 144, 255, 0.35) transparent;
}

.maintenance__item {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1 1 auto;
  min-height: 52px;
  padding: 0 8px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.maintenance__item:last-child {
  border-bottom: none;
}

.maintenance__dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #4a90ff;
  flex-shrink: 0;
}

.maintenance__dot.is-warning {
  background: #f5a524;
  box-shadow: 0 0 8px #f5a524;
}

.maintenance__dot.is-done {
  background: #34c77b;
}

.maintenance__content {
  flex: 1;
  min-width: 0;
}

.maintenance__content span {
  display: block;
  font-size: 13px;
  line-height: 1.4;
  color: #d9ecff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.maintenance__content small {
  display: block;
  margin-top: 4px;
  font-size: 11px;
  line-height: 1.4;
  color: #6f9bc7;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.maintenance__status {
  flex-shrink: 0;
  font-size: 11px;
  line-height: 1.5;
  padding: 2px 8px;
  border-radius: 9px;
  color: #7fd4ff;
  background: rgba(74, 144, 255, 0.1);
  border: 1px solid rgba(74, 144, 255, 0.3);
  white-space: nowrap;
}

.maintenance__status.is-warning {
  color: #f7c46c;
  background: rgba(245, 165, 36, 0.1);
  border-color: rgba(245, 165, 36, 0.3);
}

.maintenance__status.is-done {
  color: #34c77b;
  background: rgba(52, 199, 123, 0.1);
  border-color: rgba(52, 199, 123, 0.28);
}
</style>
