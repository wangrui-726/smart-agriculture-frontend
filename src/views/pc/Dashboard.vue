<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { Connection, Setting, Sunny, Ticket, Van } from '@element-plus/icons-vue'
import { getHomeOverview } from '@/api/board'

const router = useRouter()
const lineChartRef = ref()
const pieChartRef = ref()
let lineChart = null
let pieChart = null

const todoList = ref([])

const quickActions = [
  { label: '设备总览', path: '/iot/devices', icon: Connection },
  { label: '设备控制', path: '/iot/control', icon: Setting },
  { label: '农事工单', path: '/farm/plans', icon: Ticket },
  { label: '采收管理', path: '/farm/harvest', icon: Van }
]

const goTodo = () => router.push('/farm/plans')

const todayAlerts = ref(0)
const overview = ref({ onlineDevices: 0, todayHarvest: '0' })

const stats = computed(() => [
  { title: '在线设备', value: String(overview.value.onlineDevices), unit: '台', icon: Connection, color: '#16a34a', bg: 'rgba(22, 163, 74, 0.12)' },
  { title: '今日告警', value: String(todayAlerts.value), unit: '条', icon: Sunny, color: '#ef4444', bg: 'rgba(239, 68, 68, 0.12)' },
  { title: '待办工单', value: String(todoList.value.length), unit: '项', icon: Ticket, color: '#f59e0b', bg: 'rgba(245, 158, 11, 0.12)' },
  { title: '今日采收', value: overview.value.todayHarvest, unit: '吨', icon: Van, color: '#0ea5e9', bg: 'rgba(14, 165, 233, 0.12)' }
])

const alerts = ref([])

const levelType = (level) => {
  if (level === '严重') return 'danger'
  if (level === '警告') return 'warning'
  return 'info'
}

const initLineChart = (trend = {}) => {
  if (!lineChartRef.value) return
  lineChart = echarts.init(lineChartRef.value)
  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: {
      data: ['温度', '湿度'],
      bottom: 0,
      itemGap: 24,
      itemWidth: 14,
      itemHeight: 8,
      textStyle: { fontSize: 13, color: '#475569' }
    },
    grid: { left: 46, right: 46, top: 24, bottom: 52 },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: trend.categories || ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '24:00'],
      axisLabel: { fontSize: 12, color: '#64748b', margin: 12 },
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#e2e8f0' } }
    },
    yAxis: [
      {
        type: 'value',
        max: 40,
        interval: 10,
        axisLabel: { fontSize: 12, color: '#64748b' },
        splitLine: { lineStyle: { color: '#f1f5f9' } }
      },
      {
        type: 'value',
        max: 100,
        interval: 25,
        axisLabel: { fontSize: 12, color: '#64748b' },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '温度',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 7,
        data: trend.temperature || [18.5, 17.8, 21.6, 28.4, 33.2, 24.8, 20.6],
        lineStyle: { width: 2.5, color: '#f59e0b' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 158, 11, 0.34)' },
            { offset: 1, color: 'rgba(245, 158, 11, 0.02)' }
          ])
        },
        itemStyle: { color: '#f59e0b' }
      },
      {
        name: '湿度',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 7,
        yAxisIndex: 1,
        data: trend.humidity || [72, 76, 68, 55, 48, 60, 70],
        lineStyle: { width: 2.5, color: '#0ea5e9' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(14, 165, 233, 0.32)' },
            { offset: 1, color: 'rgba(14, 165, 233, 0.02)' }
          ])
        },
        itemStyle: { color: '#0ea5e9' }
      }
    ]
  })
}

const initPieChart = (types) => {
  if (!pieChartRef.value) return
  pieChart = echarts.init(pieChartRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: {
      bottom: 0,
      itemGap: 14,
      itemWidth: 10,
      itemHeight: 10,
      textStyle: { fontSize: 12, color: '#475569' }
    },
    color: ['#16a34a', '#0ea5e9', '#f59e0b', '#ef4444', '#8b5cf6'],
    series: [
      {
        name: '告警类型占比',
        type: 'pie',
        radius: ['40%', '62%'],
        center: ['50%', '44%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 8, borderColor: '#ffffff', borderWidth: 2 },
        label: {
          show: true,
          formatter: '{d}%',
          fontSize: 12,
          color: '#475569'
        },
        labelLine: { length: 8, length2: 8 },
        data: types || []
      }
    ]
  })
}

const loadHome = async () => {
  try {
    const data = await getHomeOverview()
    todoList.value = data.todos
    alerts.value = data.alerts
    todayAlerts.value = data.stats.todayAlerts
    overview.value = data.stats
    initLineChart(data.trend)
    initPieChart(data.alertTypes)
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const handleResize = () => {
  lineChart?.resize()
  pieChart?.resize()
}

onMounted(() => {
  loadHome()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  lineChart?.dispose()
  pieChart?.dispose()
  lineChart = null
  pieChart = null
})
</script>

<template>
  <div class="dashboard-page">
    <el-row :gutter="18">
      <el-col v-for="item in stats" :key="item.title" :xs="12" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div>
              <div class="stat-title">{{ item.title }}</div>
              <div class="stat-value">
                {{ item.value }}
                <span>{{ item.unit }}</span>
              </div>
            </div>
            <div class="stat-icon" :style="{ color: item.color, backgroundColor: item.bg }">
              <el-icon :size="30"><component :is="item.icon" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="18" class="dashboard-row charts-row">
      <el-col :xs="24" :md="16">
        <el-card shadow="never" class="chart-card">
          <template #header>温湿度趋势</template>
          <div ref="lineChartRef" class="line-chart" />
        </el-card>
      </el-col>

      <el-col :xs="24" :md="8">
        <el-card shadow="never" class="chart-card">
          <template #header>告警类型占比</template>
          <div ref="pieChartRef" class="pie-chart" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="18" class="dashboard-row fit-row">
      <el-col :xs="24" :md="12">
        <el-card shadow="never" class="todo-card">
          <template #header>
            <div class="alert-header">
              <span>待办事项</span>
              <el-tag type="warning" effect="plain" round>共 {{ todoList.length }} 项</el-tag>
            </div>
          </template>
          <ul class="todo-list">
            <li v-for="item in todoList" :key="item.id" @click="goTodo">
              <span class="todo-dot"></span>
              <div class="todo-main">
                <div class="todo-title">{{ item.title }}</div>
                <div class="todo-meta">{{ item.owner }} · {{ item.time }}</div>
              </div>
              <el-tag size="small" :type="item.level === '紧急' ? 'danger' : 'warning'" effect="plain">
                {{ item.level }}
              </el-tag>
            </li>
          </ul>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="12">
        <el-card shadow="never" class="todo-card">
          <template #header><span>快捷操作</span></template>
          <div class="quick-grid">
            <button
              v-for="item in quickActions"
              :key="item.path"
              type="button"
              class="quick-item"
              @click="router.push(item.path)"
            >
              <el-icon :size="28"><component :is="item.icon" /></el-icon>
              <span>{{ item.label }}</span>
            </button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="alert-card">
      <template #header>
        <div class="alert-header">
          <span>最新告警信息</span>
          <el-tag type="danger" effect="plain" round>共 {{ alerts.length }} 条</el-tag>
        </div>
      </template>

      <el-table :data="alerts" border stripe height="100%">
        <el-table-column prop="time" label="时间" width="200" />
        <el-table-column prop="device" label="设备名称" min-width="180" />
        <el-table-column prop="content" label="告警内容" min-width="320" />
        <el-table-column prop="level" label="级别" width="110">
          <template #default="{ row }">
            <el-tag :type="levelType(row.level)" effect="dark" round>{{ row.level }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
/* 一屏自适应：整页不滚动，各行按弹性高度分配，溢出由卡片内部消化 */
.dashboard-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 20px 24px;
  overflow: hidden;
}

.dashboard-page > .el-row {
  flex-shrink: 0;
}

.charts-row {
  flex: 1.6 1 0;
  min-height: 240px;
}

.charts-row > .el-col {
  height: 100%;
}

.fit-row {
  flex: 1 1 0;
  min-height: 0;
}

.fit-row > .el-col {
  height: 100%;
}

.stat-card {
  margin-bottom: 18px;
  border: 1px solid rgba(255, 255, 255, 0.72);
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.98), rgba(240, 253, 244, 0.9));
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 14px 30px rgba(15, 23, 42, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-title {
  color: #64748b;
  font-size: 22px;
  font-weight: 600;
}

.stat-value {
  margin-top: 10px;
  font-size: 47px;
  font-weight: 800;
  color: #0f172a;
  letter-spacing: 0.5px;
}

.stat-value span {
  font-size: 20px;
  color: #94a3b8;
  margin-left: 6px;
}

.stat-icon {
  width: 68px;
  height: 68px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.7), 0 8px 18px rgba(15, 23, 42, 0.08);
}

.dashboard-row {
  margin-bottom: 18px;
}

.chart-card {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chart-card :deep(.el-card__header) {
  flex-shrink: 0;
}

.chart-card :deep(.el-card__body) {
  flex: 1;
  min-height: 0;
}

.line-chart {
  width: 100%;
  height: 100%;
}

.pie-chart {
  width: 100%;
  height: 100%;
}

.todo-card {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.todo-card :deep(.el-card__header) {
  flex-shrink: 0;
}

.todo-card :deep(.el-card__body) {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  scrollbar-width: none;
}

.todo-card :deep(.el-card__body)::-webkit-scrollbar {
  display: none;
}

.alert-card {
  flex: 1 1 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.alert-card :deep(.el-card__header) {
  flex-shrink: 0;
}

.alert-card :deep(.el-card__body) {
  flex: 1;
  min-height: 0;
  padding: 8px 16px 12px;
}

.alert-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.todo-list {
  list-style: none;
  margin: 0;
  padding: 0;
}

.todo-list li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 4px;
  border-bottom: 1px solid #f1f5f9;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.todo-list li:last-child {
  border-bottom: none;
}

.todo-list li:hover {
  background-color: #f8fafc;
}

.todo-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: linear-gradient(135deg, #22c55e 0%, #0ea5e9 100%);
  flex-shrink: 0;
}

.todo-main {
  flex: 1;
  min-width: 0;
}

.todo-title {
  font-size: 22px;
  font-weight: 600;
  color: #0f172a;
}

.todo-meta {
  margin-top: 4px;
  font-size: 19px;
  color: #94a3b8;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
}

.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  height: 110px;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  background: linear-gradient(135deg, #f0fdf4 0%, #eff6ff 100%);
  color: #0f766e;
  font-size: 21px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.quick-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 22px rgba(15, 23, 42, 0.08);
}

/* 小窗口回退：允许页面自身滚动 */
@media (max-width: 768px) {
  .dashboard-page {
    overflow-y: auto;
  }

  .charts-row {
    flex: 0 0 auto;
  }

  .charts-row > .el-col,
  .fit-row > .el-col {
    height: auto;
  }

  .chart-card {
    height: 300px;
    margin-bottom: 18px;
  }

  .fit-row {
    flex: 0 0 auto;
  }

  .todo-card {
    height: 320px;
    margin-bottom: 18px;
  }

  .alert-card {
    flex: 0 0 auto;
    height: 320px;
  }
}
</style>
