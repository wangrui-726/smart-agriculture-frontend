<template>
  <PageWrapper title="告警列表" :subtitle="`${tenantStore.tenantName} · 告警分级与处理状态流转`">
    <SearchForm v-model="query" :fields="searchFields" @search="search" @reset="reset" />

    <div class="metric-grid">
      <MetricCard
        label="待处理告警"
        :value="stats.pending"
        unit="条"
        icon="Bell"
        color="#f59e0b"
      />
      <MetricCard
        label="严重告警"
        :value="stats.critical"
        unit="条"
        icon="CircleCloseFilled"
        color="#e5484d"
      />
      <MetricCard
        label="处理中"
        :value="stats.processing"
        unit="条"
        icon="Loading"
        color="#1f6feb"
      />
      <MetricCard
        label="已完成"
        :value="stats.handled"
        unit="条"
        icon="CircleCheckFilled"
        color="#16a75c"
      />
    </div>

    <div class="app-card table-panel mt16">
      <TableToolbar show-refresh @refresh="load">
        <template #left>
          <span class="table-panel__summary">
            共 {{ total }} 条告警 · 完成率 {{ stats.handledRate }}%
          </span>
        </template>
      </TableToolbar>

      <DataTable
        :columns="columns"
        :data="list"
        :loading="loading"
        :error="error"
        :total="total"
        :page="page"
        :page-size="pageSize"
        @page-change="handlePageChange"
        @retry="load"
      >
        <template #level="{ row }">
          <StatusTag :status="levelStatus[row.level]" :text="levelText[row.level]" />
        </template>
        <template #status="{ row }">
          <StatusTag :status="statusTag[row.status]" :text="statusText[row.status]" />
        </template>
        <template #actions="{ row }">
          <div class="alarm-actions">
            <el-button type="primary" link :icon="View" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 'pending'"
              type="primary"
              link
              :icon="VideoPlay"
              @click="handleStart(row)"
            >
              开始处理
            </el-button>
            <el-button
              v-else-if="row.status === 'processing'"
              type="success"
              link
              :icon="CircleCheck"
              @click="handleFinish(row)"
            >
              标记已处理
            </el-button>
            <span v-else class="table-panel__done">已闭环</span>
          </div>
        </template>
      </DataTable>
    </div>

    <el-dialog v-model="detailVisible" title="告警详情" width="640px">
      <div v-if="detail" class="alarm-detail">
        <div class="alarm-detail__head">
          <div>
            <div class="alarm-detail__title">{{ detail.title }}</div>
            <div class="alarm-detail__sub">{{ detail.id }} · {{ detail.createdAt }}</div>
          </div>
          <StatusTag :status="statusTag[detail.status]" :text="statusText[detail.status]" />
        </div>

        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="告警等级">
            <StatusTag :status="levelStatus[detail.level]" :text="levelText[detail.level]" />
          </el-descriptions-item>
          <el-descriptions-item label="告警类型">{{ detail.type }}</el-descriptions-item>
          <el-descriptions-item label="所属地块">{{ detail.plot }}</el-descriptions-item>
          <el-descriptions-item label="关联设备">{{ detail.device }}</el-descriptions-item>
          <el-descriptions-item label="处理人">
            {{ detail.handler || '—' }}
          </el-descriptions-item>
          <el-descriptions-item label="处理完成时间">
            {{ detail.handledAt || '—' }}
          </el-descriptions-item>
          <el-descriptions-item label="处理耗时">
            {{ detail.duration ? `${detail.duration} 小时` : '—' }}
          </el-descriptions-item>
          <el-descriptions-item label="触发时间">{{ detail.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="告警描述" :span="2">
            {{ detail.description }}
          </el-descriptions-item>
          <el-descriptions-item label="处理说明" :span="2">
            {{ detail.note || '暂无处理说明' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button
          v-if="detail && detail.status === 'pending'"
          type="primary"
          :loading="saving"
          :disabled="saving"
          @click="handleStart(detail)"
        >
          开始处理
        </el-button>
        <el-button
          v-else-if="detail && detail.status === 'processing'"
          type="success"
          :loading="saving"
          :disabled="saving"
          @click="handleFinish(detail)"
        >
          标记已处理
        </el-button>
      </template>
    </el-dialog>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CircleCheck, View, VideoPlay } from '@element-plus/icons-vue'
import { getIotAlarms, updateAlarmStatus } from '@/api/iot'
import { useTenantStore } from '@/stores/tenant'
import { useUserStore } from '@/stores/user'
import PageWrapper from '@/components/PageWrapper.vue'
import SearchForm from '@/components/SearchForm.vue'
import MetricCard from '@/components/MetricCard.vue'
import DataTable from '@/components/DataTable.vue'
import TableToolbar from '@/components/TableToolbar.vue'
import StatusTag from '@/components/StatusTag.vue'

const tenantStore = useTenantStore()
const userStore = useUserStore()

const loading = ref(false)
const error = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const stats = reactive({
  total: 0,
  pending: 0,
  processing: 0,
  handled: 0,
  critical: 0,
  handledRate: 0
})

const query = reactive({ keyword: '', level: '', status: '', type: '' })
const types = ref([])

const detailVisible = ref(false)
const detail = ref(null)

const levelText = { critical: '严重', warning: '警告', info: '提示' }
const levelStatus = { critical: 'high', warning: 'warning', info: 'low' }
const statusText = { pending: '待处理', processing: '处理中', handled: '已处理' }
const statusTag = { pending: 'pending', processing: 'processing', handled: 'done' }

const searchFields = computed(() => [
  { prop: 'keyword', label: '关键词', placeholder: '告警 / 设备 / 地块' },
  {
    prop: 'level',
    label: '告警等级',
    type: 'select',
    options: [
      { label: '严重', value: 'critical' },
      { label: '警告', value: 'warning' },
      { label: '提示', value: 'info' }
    ],
    placeholder: '全部等级'
  },
  {
    prop: 'status',
    label: '处理状态',
    type: 'select',
    options: [
      { label: '待处理', value: 'pending' },
      { label: '处理中', value: 'processing' },
      { label: '已处理', value: 'handled' }
    ],
    placeholder: '全部状态'
  },
  {
    prop: 'type',
    label: '告警类型',
    type: 'select',
    options: types.value.map((item) => ({ label: item, value: item })),
    placeholder: '全部类型'
  }
])

const columns = [
  { prop: 'title', label: '告警内容', minWidth: 230 },
  { prop: 'level', label: '等级', slot: 'level', width: '92' },
  { prop: 'type', label: '类型', width: '110' },
  { prop: 'plot', label: '地块', minWidth: 130 },
  { prop: 'device', label: '关联设备', minWidth: 150 },
  { prop: 'createdAt', label: '触发时间', width: '180', className: 'cell-nowrap' },
  { prop: 'status', label: '状态', slot: 'status', width: '100' },
  { prop: 'handler', label: '处理人', width: '100' },
  { label: '操作', slot: 'actions', width: '240', fixed: 'right' }
]

async function load() {
  loading.value = true
  error.value = false
  try {
    const res = await getIotAlarms({
      ...query,
      page: page.value,
      pageSize: pageSize.value
    })
    list.value = res.list || []
    total.value = res.total || 0
    Object.assign(stats, res.stats || stats)
    if (Array.isArray(res.types) && res.types.length) {
      types.value = res.types
    }
    if (detail.value) {
      const updated = list.value.find((item) => item.id === detail.value.id)
      if (updated) detail.value = updated
    }
  } catch {
    error.value = true
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  load()
}

function reset() {
  Object.assign(query, { keyword: '', level: '', status: '', type: '' })
  page.value = 1
  load()
}

async function handlePageChange(current, size) {
  page.value = current
  pageSize.value = size
  load()
}

// 流转后当前页可能变空，自动回退一页再加载
async function reloadAfterStatusChange() {
  await load()
  if (!list.value.length && page.value > 1) {
    page.value -= 1
    await load()
  }
  // 通知顶部导航刷新待处理告警角标
  window.dispatchEvent(new CustomEvent('iot:alarm-changed'))
}

function openDetail(row) {
  detail.value = row
  detailVisible.value = true
}

async function handleStart(row) {
  try {
    await ElMessageBox.confirm(
      `将开始处理告警「${row.title}」，处理人记为「${userStore.displayName}」，是否继续？`,
      '开始处理',
      { type: 'warning', confirmButtonText: '开始处理', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  saving.value = true
  try {
    await updateAlarmStatus({ id: row.id, status: 'processing' })
    ElMessage.success('告警已进入处理中')
    detailVisible.value = false
    await reloadAfterStatusChange()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

async function handleFinish(row) {
  let note = ''
  try {
    const result = await ElMessageBox.prompt(
      '请填写现场处理说明（2—80 个字符），提交后告警将转为已处理。',
      '标记已处理',
      {
        confirmButtonText: '确认处理',
        cancelButtonText: '取消',
        inputType: 'textarea',
        inputPlaceholder: '如：已现场核查并调整阈值，设备恢复正常',
        inputValidator: (value) => {
          const text = String(value || '').trim()
          if (!text) return '请填写处理说明'
          if (text.length < 2) return '处理说明至少 2 个字符'
          if (text.length > 80) return '处理说明不能超过 80 个字符'
          return true
        }
      }
    )
    note = String(result.value || '').trim()
  } catch {
    return
  }
  saving.value = true
  try {
    await updateAlarmStatus({ id: row.id, status: 'handled', note })
    ElMessage.success('告警已标记为已处理')
    detailVisible.value = false
    await reloadAfterStatusChange()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

onMounted(load)

watch(
  () => tenantStore.tenantId,
  () => {
    Object.assign(query, { keyword: '', level: '', status: '', type: '' })
    page.value = 1
    load()
  }
)
</script>

<style scoped>
.metric-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.table-panel {
  padding: 16px 18px 18px;
}

.table-panel__summary {
  font-size: 16px;
  color: var(--text-muted);
}

/* 操作列：文字按钮单行排列 */
.alarm-actions {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  white-space: nowrap;
}

.alarm-actions .el-button {
  font-size: 17px;
  font-weight: 500;
}

.alarm-actions .el-button + .el-button {
  margin-left: 0;
}

.table-panel__done {
  font-size: 17px;
  color: var(--text-muted);
}

.alarm-detail__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 14px;
}

.alarm-detail__title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.alarm-detail__sub {
  margin-top: 6px;
  font-size: 15px;
  color: var(--text-muted);
}
</style>
