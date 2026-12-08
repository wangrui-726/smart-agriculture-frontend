<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, VideoPause, VideoPlay } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getDeviceDetail } from '@/api/iot'
import { useEChart } from '@/composables/useEChart'
import PageWrapper from '@/components/PageWrapper.vue'

const route = useRoute()
const router = useRouter()
const chartRef = ref()
const { setOption } = useEChart(chartRef)

const device = ref({
  id: 0,
  name: '',
  code: '',
  mac: '',
  type: '',
  status: 'online',
  location: '',
  ip: '',
  firmware: '',
  lastUpdate: ''
})

const hours = ref([])
const temperatureData = ref([])
const commLogs = ref([])

const loadDetail = async () => {
  try {
    const data = await getDeviceDetail(Number(route.params.id))
    device.value = data.device
    hours.value = data.hours
    temperatureData.value = data.temperature
    commLogs.value = data.commLogs
    renderChart()
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const renderChart = () => {
  setOption({
    tooltip: { trigger: 'axis', formatter: '{b}<br/>温度：{c} ℃' },
    legend: {
      data: ['温度'],
      bottom: 0,
      itemGap: 24,
      textStyle: { fontSize: 15, color: '#475569' }
    },
    grid: { left: 56, right: 32, top: 42, bottom: 70 },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: hours.value,
      axisLabel: { fontSize: 13, color: '#64748b', interval: 2 },
      axisLine: { lineStyle: { color: '#e2e8f0' } }
    },
    yAxis: {
      type: 'value',
      min: 10,
      max: 40,
      axisLabel: { fontSize: 14, color: '#64748b' },
      splitLine: { lineStyle: { color: '#f1f5f9' } }
    },
    series: [
      {
        name: '温度',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 7,
        data: temperatureData.value,
        lineStyle: { width: 3, color: '#16a34a' },
        itemStyle: { color: '#16a34a' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(22, 163, 74, 0.34)' },
            { offset: 1, color: 'rgba(22, 163, 74, 0.02)' }
          ])
        },
        markPoint: {
          symbolSize: 52,
          label: { fontSize: 12 },
          data: [
            { type: 'max', name: '最高' },
            { type: 'min', name: '最低' }
          ]
        }
      }
    ]
  })
}

const goBack = () => {
  router.push('/iot/devices')
}

const handleStart = () => {
  ElMessage.success(`设备「${device.value.name}」已启动`)
}

const handleStop = () => {
  ElMessage.success(`设备「${device.value.name}」已停止`)
}

onMounted(loadDetail)
</script>

<template>
  <PageWrapper title="设备详情" subtitle="运行指标、实时视频与控制记录">
    <div class="device-detail-page">
    <div class="page-toolbar">
      <el-button :icon="ArrowLeft" @click="goBack">返回</el-button>
      <span class="page-title">{{ device.name }}</span>
      <el-tag :type="device.status === 'online' ? 'success' : 'info'" size="large" round>
        {{ device.status === 'online' ? '在线' : '离线' }}
      </el-tag>
    </div>

    <el-card shadow="never" class="info-card">
      <template #header>设备基本信息</template>

      <el-descriptions :column="3" border>
        <el-descriptions-item label="设备名称">{{ device.name }}</el-descriptions-item>
        <el-descriptions-item label="设备编号">{{ device.code }}</el-descriptions-item>
        <el-descriptions-item label="MAC 地址">{{ device.mac }}</el-descriptions-item>
        <el-descriptions-item label="设备类型">{{ device.type }}</el-descriptions-item>
        <el-descriptions-item label="安装位置">{{ device.location }}</el-descriptions-item>
        <el-descriptions-item label="IP 地址">{{ device.ip }}</el-descriptions-item>
        <el-descriptions-item label="固件版本">{{ device.firmware }}</el-descriptions-item>
        <el-descriptions-item label="最近上报">{{ device.lastUpdate }}</el-descriptions-item>
        <el-descriptions-item label="运行状态">
          <el-tag :type="device.status === 'online' ? 'success' : 'info'">
            {{ device.status === 'online' ? '在线' : '离线' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card shadow="never" class="chart-card">
      <template #header>近 24 小时温度趋势</template>
      <div ref="chartRef" class="history-chart" />
    </el-card>

    <el-card shadow="never" class="control-card">
      <template #header>设备控制</template>
      <div class="control-panel">
        <div class="control-hint">当前设备状态：{{ device.status === 'online' ? '在线' : '离线' }}，可远程执行启停操作</div>
        <div class="control-actions">
          <el-button type="primary" :icon="VideoPlay" @click="handleStart">启动</el-button>
          <el-button type="danger" plain :icon="VideoPause" @click="handleStop">停止</el-button>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="log-card">
      <template #header>
        <div class="log-header">
          <span>通信日志</span>
          <el-tag type="info" effect="plain" round>最近 {{ commLogs.length }} 条</el-tag>
        </div>
      </template>

      <el-table :data="commLogs" border stripe>
        <el-table-column prop="time" label="通信时间" width="200" />
        <el-table-column prop="type" label="通信类型" width="140" />
        <el-table-column prop="content" label="通信内容" min-width="280" />
        <el-table-column prop="cost" label="响应耗时" width="120" />
        <el-table-column prop="result" label="结果" width="120">
          <template #default="{ row }">
            <el-tag :type="row.result === '成功' ? 'success' : 'warning'">{{ row.result }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
  </PageWrapper>
</template>

<style scoped>
.page-toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.page-title {
  font-size: 25px;
  font-weight: 800;
  color: #0f172a;
}

.info-card {
  margin-bottom: 18px;
}

.chart-card {
  margin-bottom: 18px;
}

.control-card {
  margin-bottom: 18px;
}

.log-card {
  margin-bottom: 10px;
}

.log-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.history-chart {
  width: 100%;
  height: 420px;
}

.control-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
}

.control-hint {
  color: #64748b;
  font-size: 19px;
}

.control-actions {
  display: flex;
  gap: 14px;
}
</style>
