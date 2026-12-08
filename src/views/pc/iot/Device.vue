<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh, Search, Lightning, Odometer, Sunny, Cloudy, Filter, Connection } from '@element-plus/icons-vue'
import { getDeviceList } from '@/api/iot'
import PageWrapper from '@/components/PageWrapper.vue'

const router = useRouter()

const query = reactive({
  keyword: '',
  type: '',
  status: ''
})

const typeOptions = ['环境监测站', '温控风机', '灌溉阀门', '补光灯', '水肥一体机', '卷帘机', '物联网网关']

const typeIconMap = {
  环境监测站: Odometer,
  温控风机: Cloudy,
  灌溉阀门: Filter,
  补光灯: Sunny,
  水肥一体机: Lightning,
  卷帘机: Odometer,
  物联网网关: Connection
}

const devices = ref([])

const loadDevices = async () => {
  try {
    const { list } = await getDeviceList()
    devices.value = list
  } catch {
    devices.value = []
  }
}

onMounted(loadDevices)

const filteredDevices = computed(() => {
  return devices.value.filter((device) => {
    const matchKeyword = !query.keyword || device.name.includes(query.keyword) || device.location.includes(query.keyword)
    const matchType = !query.type || device.type === query.type
    const matchStatus = !query.status || device.status === query.status

    return matchKeyword && matchType && matchStatus
  })
})

const handleSearch = () => {
  ElMessage.success('已按条件筛选设备')
}

const handleReset = () => {
  query.keyword = ''
  query.type = ''
  query.status = ''
}

const goDetail = (id) => {
  router.push(`/iot/devices/${id}`)
}
</script>

<template>
  <PageWrapper title="设备台账" subtitle="园区设备档案、在线状态与远程入口">
    <div class="devices-page">
    <el-card shadow="never" class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="设备名称 / 安装位置" clearable style="width: 220px" />
        </el-form-item>

        <el-form-item label="设备类型">
          <el-select v-model="query.type" placeholder="请选择设备类型" clearable style="width: 180px">
            <el-option v-for="type in typeOptions" :key="type" :label="type" :value="type" />
          </el-select>
        </el-form-item>

        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="请选择状态" clearable style="width: 140px">
            <el-option label="在线" value="online" />
            <el-option label="离线" value="offline" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="16">
      <el-col v-for="device in filteredDevices" :key="device.id" :xs="24" :sm="12" :md="8" :lg="6">
        <el-card class="device-card" shadow="hover" @click="goDetail(device.id)">
          <template #header>
            <div class="device-header">
              <div class="device-title">
                <span class="device-icon">
                  <el-icon :size="20"><component :is="typeIconMap[device.type] || Odometer" /></el-icon>
                </span>
                <span class="device-name">{{ device.name }}</span>
              </div>
              <el-tag :type="device.status === 'online' ? 'success' : 'info'" round>
                {{ device.status === 'online' ? '在线' : '离线' }}
              </el-tag>
            </div>
          </template>

          <div class="device-body">
            <div class="device-meta">
              <div class="meta-item">
                <span class="meta-label">设备类型</span>
                <span class="meta-value">{{ device.type }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">安装位置</span>
                <span class="meta-value">{{ device.location }}</span>
              </div>
            </div>
            <div class="device-metrics">
              <div class="metric">
                <div class="metric-value">{{ device.status === 'online' ? device.temperature : '--' }}</div>
                <div class="metric-label">温度 ℃</div>
              </div>
              <div class="metric">
                <div class="metric-value">{{ device.status === 'online' ? device.humidity : '--' }}</div>
                <div class="metric-label">湿度 %RH</div>
              </div>
            </div>
            <div class="device-foot">
              <div class="foot-row">
                <span class="label">供电状态</span>
                <span class="foot-value">{{ device.power }}</span>
              </div>
              <div class="foot-row">
                <span class="label">最近上报</span>
                <span class="foot-value">{{ device.lastUpdate }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
  </PageWrapper>
</template>

<style scoped>
.search-card {
  margin-bottom: 16px;
}

.device-card {
  margin-bottom: 16px;
  cursor: pointer;
  border: 1px solid transparent;
  transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s ease;
}

.device-card:hover {
  transform: translateY(-6px);
  border-color: #bbf7d0;
  box-shadow: 0 16px 34px rgba(15, 23, 42, 0.14);
}

.device-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.device-title {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.device-icon {
  width: 40px;
  height: 40px;
  flex: 0 0 40px;
  border-radius: 10px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #16a34a;
  background: rgba(22, 163, 74, 0.12);
}

.device-name {
  font-weight: 700;
  color: #1f2937;
  font-size: 21px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.device-body {
  color: #475569;
  font-size: 17px;
}

.device-meta {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  padding: 2px 0 12px;
  border-bottom: 1px dashed #eef2f7;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.meta-label {
  font-size: 16px;
  color: #94a3b8;
}

.meta-value {
  font-size: 17px;
  font-weight: 600;
  color: #334155;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.label {
  font-size: 16px;
  color: #94a3b8;
}

.device-metrics {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin: 14px 0;
}

.metric {
  padding: 12px 10px;
  border-radius: 8px;
  background: #f8fafc;
  text-align: center;
}

.metric-value {
  font-size: 30px;
  font-weight: 700;
  color: #16a34a;
}

.metric-label {
  margin-top: 6px;
  font-size: 16px;
  color: #94a3b8;
}

.device-foot {
  padding-top: 2px;
}

.foot-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 5px 0;
}

.foot-value {
  font-weight: 500;
  color: #334155;
  white-space: nowrap;
}
</style>
