<script setup>
import { computed, onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { getMobileAlerts, handleMobileAlert } from '@/api/mobile'

const activeTab = ref('all')
const refreshing = ref(false)

const alerts = ref([])

const loadAlerts = async () => {
  try {
    const { list } = await getMobileAlerts()
    alerts.value = list
  } catch {
    alerts.value = []
  }
}

onMounted(loadAlerts)

const filteredAlerts = computed(() => {
  if (activeTab.value === 'all') return alerts.value
  return alerts.value.filter((item) => item.status === activeTab.value)
})

const levelType = (level) => {
  return level === '严重' ? 'danger' : level === '警告' ? 'warning' : 'primary'
}

const onRefresh = async () => {
  await loadAlerts()
  refreshing.value = false
  showToast(`已刷新，共 ${alerts.value.length} 条告警`)
}

const detailVisible = ref(false)
const activeAlert = ref(null)

const openDetail = (alert) => {
  activeAlert.value = alert
  detailVisible.value = true
}

const handleProcess = async () => {
  if (!activeAlert.value) return

  try {
    await handleMobileAlert({ id: activeAlert.value.id })
    activeAlert.value.status = '已处理'
    detailVisible.value = false
    showToast({ type: 'success', message: '告警已标记为已处理' })
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}
</script>

<template>
  <div class="mobile-alerts">
    <van-nav-bar title="告警消息" fixed placeholder />

    <van-tabs v-model:active="activeTab" sticky offset-top="46">
      <van-tab title="全部" name="all" />
      <van-tab title="未处理" name="未处理" />
      <van-tab title="处理中" name="处理中" />
      <van-tab title="已处理" name="已处理" />
    </van-tabs>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="alert-list">
        <div v-for="alert in filteredAlerts" :key="alert.id" class="alert-card" @click="openDetail(alert)">
          <div class="alert-top">
            <van-tag :type="levelType(alert.level)">{{ alert.level }}</van-tag>
            <span class="alert-status">{{ alert.status }}</span>
          </div>
          <div class="alert-title">{{ alert.content }}</div>
          <div class="alert-meta">来源：{{ alert.device }} ｜ {{ alert.time }}</div>
        </div>

        <van-empty v-if="!filteredAlerts.length" description="暂无告警" />
      </div>
    </van-pull-refresh>

    <van-popup v-model:show="detailVisible" round position="bottom">
      <div class="detail-panel">
        <div class="detail-title">告警详情</div>

        <van-cell-group inset>
          <van-cell title="告警类型" :value="activeAlert?.type" />
          <van-cell title="告警级别">
            <template #value>
              <van-tag :type="levelType(activeAlert?.level)">{{ activeAlert?.level }}</van-tag>
            </template>
          </van-cell>
          <van-cell title="来源设备" :value="activeAlert?.device" />
          <van-cell title="发生时间" :value="activeAlert?.time" />
          <van-cell title="处理状态" :value="activeAlert?.status" />
          <van-cell title="告警内容" :label="activeAlert?.content" />
        </van-cell-group>

        <div class="detail-actions">
          <van-button round block plain @click="detailVisible = false">关闭</van-button>
          <van-button
            v-if="activeAlert && activeAlert.status !== '已处理'"
            round
            block
            type="primary"
            @click="handleProcess"
          >
            确认处理
          </van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<style scoped>
.mobile-alerts {
  min-height: calc(100vh - 64px);
  background: #f7f8fa;
}

.alert-list {
  padding: 12px 16px 20px;
}

.alert-card {
  background: #ffffff;
  border-radius: 14px;
  padding: 14px;
  margin-bottom: 12px;
}

.alert-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.alert-status {
  color: #94a3b8;
  font-size: 12px;
}

.alert-title {
  margin-top: 10px;
  color: #1f2937;
  font-weight: 600;
}

.alert-meta {
  margin-top: 8px;
  color: #94a3b8;
  font-size: 12px;
}

.detail-panel {
  padding: 20px 0 28px;
}

.detail-title {
  margin-bottom: 16px;
  text-align: center;
  color: #1f2937;
  font-size: 16px;
  font-weight: 600;
}

.detail-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin: 18px 16px 0;
}
</style>
