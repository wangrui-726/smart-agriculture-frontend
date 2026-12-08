<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { SwitchButton, TurnOff } from '@element-plus/icons-vue'
import { batchControl, getControlDevices, switchDevice } from '@/api/iot'
import PageWrapper from '@/components/PageWrapper.vue'

const devices = ref([])

const onlineCount = computed(() => devices.value.filter((item) => item.status === 'online').length)
const runningCount = computed(() => devices.value.filter((item) => item.running).length)

const loadControl = async () => {
  try {
    const data = await getControlDevices()
    devices.value = data.list
    commandLogs.value = data.logs
  } catch {
    devices.value = []
    commandLogs.value = []
  }
}

onMounted(loadControl)

const selectedDevices = ref([])

// 安全锁：锁定状态下禁止任何控制指令下发，防止误触
const safetyLock = ref(true)

const handleLockChange = async (value) => {
  if (value) {
    ElMessage.info('安全锁已开启，设备控制指令已锁定')
    return
  }
  try {
    await ElMessageBox.confirm(
      '解锁后即可下发设备启停与批量控制指令，请确认当前环境安全。是否解锁？',
      '解除安全锁',
      { type: 'warning', confirmButtonText: '确认解锁', cancelButtonText: '取消' }
    )
    ElMessage.success('安全锁已解除，请谨慎操作')
  } catch {
    safetyLock.value = true
  }
}

const assertUnlocked = () => {
  if (!safetyLock.value) return true
  ElMessage.warning('安全锁已开启，请先解除安全锁后再下发指令')
  return false
}

const commandLogs = ref([])

const handleSelectionChange = (rows) => {
  selectedDevices.value = rows
}

const handleSwitchChange = async (row) => {
  if (!assertUnlocked()) {
    row.running = !row.running
    return
  }
  const action = row.running ? '开启' : '停止'
  try {
    await switchDevice({ id: row.id, running: row.running })
    await loadControl()
    ElMessage.success(`指令下发成功：${row.name} 已${action}`)
  } catch {
    row.running = !row.running
  }
}

const handleBatch = async (running) => {
  if (!assertUnlocked()) return
  const action = running ? '开启' : '关闭'
  const targetCount = devices.value.filter((item) => item.status === 'online').length

  if (!targetCount) {
    ElMessage.warning('当前没有在线设备，无法下发指令')
    return
  }

  try {
    await ElMessageBox.confirm(
      `将向 ${targetCount} 台在线设备下发「${action}」指令，是否继续？`,
      `一键${action}全部`,
      {
        type: 'warning',
        confirmButtonText: `确认${action}`,
        cancelButtonText: '取消'
      }
    )
  } catch {
    return
  }

  try {
    await batchControl({ running })
    await loadControl()
    ElMessage.success(`一键${action}指令已下发成功`)
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const handleBatchSelected = async (running) => {
  if (!assertUnlocked()) return
  const action = running ? '开启' : '停止'
  const targets = selectedDevices.value.filter((item) => item.status === 'online')

  if (!selectedDevices.value.length) {
    ElMessage.warning('请先在表格中勾选设备')
    return
  }

  if (!targets.length) {
    ElMessage.warning('所选设备均处于离线状态，无法下发指令')
    return
  }

  try {
    await ElMessageBox.confirm(
      `将对选中的 ${targets.length} 台在线设备执行「${action}」，是否继续？`,
      `批量${action}`,
      { type: 'warning', confirmButtonText: `确认${action}`, cancelButtonText: '取消' }
    )
  } catch {
    return
  }

  try {
    await batchControl({ running, ids: targets.map((item) => item.id) })
    await loadControl()
    ElMessage.success(`批量${action}指令已下发成功`)
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}
</script>

<template>
  <PageWrapper title="远程控制" subtitle="设备开关、模式切换与操作日志">
    <div class="control-page">
    <el-card shadow="never" class="control-card">
      <template #header>
        <div class="control-header">
          <div>
            <div class="control-title">设备远程控制</div>
            <div class="control-summary">
              在线设备 {{ onlineCount }} 台，运行中 {{ runningCount }} 台
              <el-tag
                class="control-lock-tag"
                size="small"
                :type="safetyLock ? 'danger' : 'success'"
                effect="light"
                round
              >
                安全锁{{ safetyLock ? '已锁定' : '已解锁' }}
              </el-tag>
            </div>
          </div>
          <div class="control-actions">
            <span class="control-lock">
              <span class="control-lock__label">安全锁</span>
              <el-switch
                v-model="safetyLock"
                inline-prompt
                active-text="锁"
                inactive-text="开"
                @change="handleLockChange"
              />
            </span>
            <el-button type="success" :icon="SwitchButton" :disabled="safetyLock" @click="handleBatch(true)">一键开启全部</el-button>
            <el-button type="danger" :icon="TurnOff" :disabled="safetyLock" @click="handleBatch(false)">一键关闭全部</el-button>
            <el-button plain type="success" :disabled="safetyLock" @click="handleBatchSelected(true)">批量开启选中</el-button>
            <el-button plain type="danger" :disabled="safetyLock" @click="handleBatchSelected(false)">批量停止选中</el-button>
          </div>
        </div>
      </template>

      <el-table :data="devices" border stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="name" label="设备名称" min-width="180" />
        <el-table-column prop="code" label="设备编号" min-width="140" />
        <el-table-column prop="type" label="设备类型" min-width="130" />
        <el-table-column prop="location" label="安装位置" min-width="120" />
        <el-table-column label="连接状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'online' ? 'success' : 'info'" round>
              {{ row.status === 'online' ? '在线' : '离线' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastCommand" label="最近指令" min-width="190" />
        <el-table-column label="启停控制" width="140" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.running"
              :disabled="row.status !== 'online' || safetyLock"
              inline-prompt
              active-text="开"
              inactive-text="关"
              @change="handleSwitchChange(row)"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="never" class="log-card">
      <template #header>
        <div class="control-header">
          <span>操作日志</span>
          <el-tag type="info" effect="plain" round>最近 {{ commandLogs.length }} 条</el-tag>
        </div>
      </template>

      <el-table :data="commandLogs" border stripe max-height="320">
        <el-table-column prop="time" label="操作时间" width="220" />
        <el-table-column prop="device" label="设备名称" min-width="220" />
        <el-table-column prop="action" label="执行动作" width="120">
          <template #default="{ row }">
            <el-tag :type="row.action === '开启' ? 'success' : 'info'">{{ row.action }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
  </PageWrapper>
</template>

<style scoped>
.control-card {
  min-height: 480px;
}

.control-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.control-title {
  font-size: 22px;
  font-weight: 700;
  color: #1f2937;
}

.control-summary {
  margin-top: 6px;
  color: #94a3b8;
  font-size: 17px;
  font-weight: 400;
}

.control-lock-tag {
  margin-left: 8px;
  vertical-align: 1px;
}

.control-lock {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-right: 4px;
}

.control-lock__label {
  font-size: 16px;
  color: #64748b;
}

.control-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.log-card {
  margin-top: 18px;
}
</style>
