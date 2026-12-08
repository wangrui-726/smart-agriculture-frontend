<template>
  <PageWrapper title="日志审计" :subtitle="`${tenantStore.tenantName} · 登录与操作行为留痕审计`">
    <div class="logs-page">
    <div class="app-card logs-panel">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="登录日志" name="login" />
        <el-tab-pane label="操作日志" name="operation" />
      </el-tabs>

      <SearchForm v-model="query" :fields="searchFields" @search="search" @reset="reset" />

      <TableToolbar show-refresh @refresh="load">
        <template #left>
          <span class="logs-panel__summary">共 {{ total }} 条记录</span>
        </template>
      </TableToolbar>

      <DataTable
        :columns="columns"
        :data="pagedList"
        :loading="loading"
        :total="total"
        :page="page"
        :page-size="pageSize"
        @page-change="handlePageChange"
      >
        <template #status="{ row }">
          <StatusTag
            :status="row.status === 'success' ? 'done' : 'unqualified'"
            :text="row.status === 'success' ? '成功' : '失败'"
          />
        </template>
      </DataTable>
    </div>
    </div>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useTenantStore } from '@/stores/tenant'
import { getAuditLogs } from '@/api/system'
import PageWrapper from '@/components/PageWrapper.vue'
import SearchForm from '@/components/SearchForm.vue'
import TableToolbar from '@/components/TableToolbar.vue'
import DataTable from '@/components/DataTable.vue'
import StatusTag from '@/components/StatusTag.vue'

const tenantStore = useTenantStore()

const activeTab = ref('login')
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)

const query = reactive({ keyword: '', status: '' })

const searchFields = [
  { prop: 'keyword', label: '关键词', placeholder: '账号 / 姓名 / IP' },
  {
    prop: 'status',
    label: '结果',
    type: 'select',
    options: [
      { label: '成功', value: 'success' },
      { label: '失败', value: 'fail' }
    ],
    placeholder: '全部结果'
  }
]

const logsByType = ref({ login: [], operation: [] })

const loadLogs = async (type = activeTab.value) => {
  loading.value = true
  try {
    const data = await getAuditLogs({ type, keyword: query.keyword, status: query.status })
    logsByType.value[data.type] = data.list
  } catch {
    logsByType.value[type] = []
  } finally {
    loading.value = false
  }
}

onMounted(() => loadLogs())

const sourceMap = computed(() => logsByType.value)

const columns = computed(() => {
  const base = [
    { prop: 'time', label: '时间', width: '230', 'class-name': 'cell-nowrap' },
    { prop: 'username', label: '账号', width: '130' },
    { prop: 'name', label: '姓名', width: '110' }
  ]
  if (activeTab.value === 'login') {
    return [
      ...base,
      { prop: 'ip', label: '登录 IP', minWidth: 160 },
      { prop: 'location', label: '登录地点', width: '130' },
      { prop: 'client', label: '客户端', minWidth: 190 },
      { prop: 'status', label: '结果', slot: 'status', width: '110' }
    ]
  }
  return [
    ...base,
    { prop: 'module', label: '操作模块', width: '150' },
    { prop: 'action', label: '操作类型', width: '120' },
    { prop: 'detail', label: '操作内容', minWidth: 240, showOverflowTooltip: true },
    { prop: 'ip', label: '操作 IP', minWidth: 150 },
    { prop: 'status', label: '结果', slot: 'status', width: '110' }
  ]
})

const filteredList = computed(() => {
  const keyword = query.keyword.trim().toLowerCase()
  return sourceMap.value[activeTab.value].filter((item) => {
    const matchKeyword =
      !keyword ||
      item.username.toLowerCase().includes(keyword) ||
      item.name.toLowerCase().includes(keyword) ||
      item.ip.toLowerCase().includes(keyword)
    const matchStatus = !query.status || item.status === query.status
    return matchKeyword && matchStatus
  })
})

const total = computed(() => filteredList.value.length)

const pagedList = computed(() => {
  const start = (page.value - 1) * pageSize.value
  return filteredList.value.slice(start, start + pageSize.value)
})

function search() {
  page.value = 1
  loadLogs()
}

function reset() {
  Object.assign(query, { keyword: '', status: '' })
  page.value = 1
  loadLogs()
}

function handleTabChange() {
  page.value = 1
  loadLogs(activeTab.value)
}

function handlePageChange(current, size) {
  page.value = current
  pageSize.value = size
}

function load() {
  loadLogs()
}
</script>

<style scoped>
.logs-panel {
  padding: 12px 18px 18px;
}

.logs-panel :deep(.el-tabs) {
  margin-bottom: 4px;
}

.logs-panel__summary {
  font-size: 16px;
  color: var(--text-muted);
}
</style>
