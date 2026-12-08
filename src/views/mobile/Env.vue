<script setup>
import { onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { getMobileEnv, refreshMobileEnv } from '@/api/mobile'

const updateTime = ref('')
const metrics = ref([])

const loadEnv = async () => {
  try {
    const data = await getMobileEnv()
    updateTime.value = data.updateTime
    metrics.value = data.metrics
  } catch {
    metrics.value = []
  }
}

onMounted(loadEnv)

const refresh = async () => {
  try {
    const data = await refreshMobileEnv()
    updateTime.value = data.updateTime
    metrics.value = data.metrics
    showToast('环境数据已刷新')
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}
</script>

<template>
  <div class="mobile-env">
    <van-nav-bar title="实时环境数据" fixed placeholder />

    <van-notice-bar
      left-icon="volume-o"
      text="1 号温室当前环境整体稳定，土壤湿度偏低，建议关注灌溉计划。"
      wrapable
    />

    <div class="update-row">
      <span>最近更新：{{ updateTime }}</span>
      <van-button size="small" type="primary" plain @click="refresh">刷新</van-button>
    </div>

    <van-grid :column-num="2" :border="false" class="env-grid">
      <van-grid-item v-for="item in metrics" :key="item.name">
        <div class="metric-card">
          <div class="metric-name">{{ item.name }}</div>
          <div class="metric-value">
            {{ item.value.toFixed(item.precision) }}
            <span>{{ item.unit }}</span>
          </div>
          <van-tag :type="item.type" size="medium">{{ item.status }}</van-tag>
        </div>
      </van-grid-item>
    </van-grid>
  </div>
</template>

<style scoped>
.mobile-env {
  min-height: calc(100vh - 64px);
  background: #f7f8fa;
}

.update-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  color: #64748b;
  font-size: 13px;
}

.env-grid {
  padding-bottom: 8px;
}

.metric-card {
  width: 100%;
  padding: 14px 10px;
  text-align: center;
}

.mobile-env :deep(.van-grid-item__content) {
  padding: 6px;
  background: transparent;
}

.metric-name {
  color: #64748b;
  font-size: 13px;
}

.metric-value {
  margin: 8px 0;
  font-size: 26px;
  font-weight: 700;
  color: var(--m-accent, #0f9d9b);
}

.metric-value span {
  font-size: 12px;
  color: #94a3b8;
}
</style>
