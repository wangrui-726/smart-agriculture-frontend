<script setup>
import { onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { batchMobileControl, getMobileControlDevices, switchMobileDevice } from '@/api/mobile'

const devices = ref([])

const loadDevices = async () => {
  try {
    const { list } = await getMobileControlDevices()
    devices.value = list
  } catch {
    devices.value = []
  }
}

onMounted(loadDevices)

const handleChange = async (row, value) => {
  if (row.status !== 'online') {
    showToast({ type: 'fail', message: `${row.name} 已离线` })
    return
  }

  try {
    await switchMobileDevice({ id: row.id, running: value })
    row.running = value
    showToast({ type: 'success', message: `${row.name} 已${value ? '开启' : '停止'}` })
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const batch = async (running) => {
  try {
    await batchMobileControl({ running })
    await loadDevices()
    showToast({ type: 'success', message: running ? '已批量开启' : '已批量停止' })
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}
</script>

<template>
  <div class="mobile-control">
    <van-nav-bar title="设备远程控制" fixed placeholder />

    <div class="batch-actions">
      <van-button round type="success" size="small" @click="batch(true)">一键开启</van-button>
      <van-button round type="danger" size="small" @click="batch(false)">一键停止</van-button>
    </div>

    <van-cell-group inset>
      <van-cell v-for="device in devices" :key="device.id" center :title="device.name" :label="device.location">
        <template #value>
          <div class="control-cell">
            <van-tag :type="device.status === 'online' ? 'success' : 'default'">
              {{ device.status === 'online' ? '在线' : '离线' }}
            </van-tag>
            <van-switch
              :model-value="device.running"
              size="30px"
              :disabled="device.status !== 'online'"
              active-color="#0f9d9b"
              @change="(value) => handleChange(device, value)"
            />
          </div>
        </template>
      </van-cell>
    </van-cell-group>

    <van-cell-group inset class="tip-group">
      <van-cell title="操作提示" label="离线设备不可远程控制，请现场检查供电与网络。" />
    </van-cell-group>
  </div>
</template>

<style scoped>
.mobile-control {
  min-height: calc(100vh - 64px);
  background: #f7f8fa;
}

.batch-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 12px 16px;
}

.control-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.tip-group {
  margin-top: 14px;
}
</style>
