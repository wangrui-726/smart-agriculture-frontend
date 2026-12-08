<template>
  <PageWrapper title="告警统计分析" :subtitle="`${tenantStore.tenantName} · 告警趋势与类型构成`">
    <SearchForm v-model="query" :fields="searchFields" @search="search" @reset="reset" />

    <el-row :gutter="16" class="metric-row">
      <el-col v-for="item in metricItems" :key="item.label" :xs="12" :sm="12" :lg="6">
        <MetricCard
          :label="item.label"
          :value="item.value"
          :unit="item.unit"
          :icon="item.icon"
          :color="item.color"
        />
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt16">
      <el-col :xs="24" :lg="12">
        <ChartCard
          title="告警趋势"
          desc="最近 7 日告警总量与严重级"
          :loading="loading"
          :empty="!error && !overview.trend.dates.length"
          :error="error"
          @retry="load"
          min-height="330px"
        >
          <el-table
            :data="trendRows"
            class="summary-table"
            size="small"
            show-summary
            :summary-method="trendSummary"
          >
            <el-table-column prop="date" label="日期" min-width="130" />
            <el-table-column prop="total" label="告警总量（次）" min-width="130" align="right" />
            <el-table-column prop="critical" label="严重告警（次）" min-width="130" align="right" />
            <el-table-column label="总量较前日" min-width="120" align="right">
              <template #default="{ row }">
                <span v-if="row.delta === null" class="delta is-flat">—</span>
                <span v-else class="delta" :class="row.delta >= 0 ? 'is-up' : 'is-down'">
                  <el-icon>
                    <CaretTop v-if="row.delta >= 0" />
                    <CaretBottom v-else />
                  </el-icon>
                  {{ Math.abs(row.delta) }}
                </span>
              </template>
            </el-table-column>
          </el-table>
        </ChartCard>
      </el-col>
      <el-col :xs="24" :lg="12">
        <ChartCard
          title="告警类型占比"
          desc="按告警类型统计"
          :loading="loading"
          :empty="!error && !overview.types.length"
          :error="error"
          @retry="load"
          min-height="330px"
        >
          <template #extra>
            <span class="table-hint">共 {{ typesTable.total }} 次</span>
          </template>
          <el-table :data="typesTable.rows" class="summary-table" size="small">
            <el-table-column prop="name" label="告警类型" min-width="120" />
            <el-table-column prop="value" label="告警次数" width="130" align="right" label-class-name="cell-nowrap">
              <template #default="{ row }">{{ row.value }} 次</template>
            </el-table-column>
            <el-table-column label="占比" min-width="150">
              <template #default="{ row }">
                <div class="share">
                  <el-progress
                    :percentage="row.ratio"
                    :stroke-width="6"
                    :show-text="false"
                    :color="row.color"
                  />
                  <span class="share__text">{{ row.ratio }}%</span>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </ChartCard>
      </el-col>
    </el-row>

    <div class="app-card table-panel mt16">
      <TableToolbar show-refresh @refresh="load">
        <template #left>
          <span class="table-panel__summary">共 {{ total }} 条告警明细</span>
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
        <template #duration="{ row }">{{ row.duration }} 小时</template>
      </DataTable>
    </div>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { CaretBottom, CaretTop } from '@element-plus/icons-vue'
import { getAlarmStats } from '@/api/report'
import { useTenantStore } from '@/stores/tenant'
import { formatNumber } from '@/utils/format'
import PageWrapper from '@/components/PageWrapper.vue'
import SearchForm from '@/components/SearchForm.vue'
import MetricCard from '@/components/MetricCard.vue'
import ChartCard from '@/components/ChartCard.vue'
import DataTable from '@/components/DataTable.vue'
import TableToolbar from '@/components/TableToolbar.vue'
import StatusTag from '@/components/StatusTag.vue'

const tenantStore = useTenantStore()

const loading = ref(false)
const error = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const overview = reactive({
  kpis: { total: 0, critical: 0, handledRate: 0, avgDuration: 0 },
  trend: { dates: [], total: [], critical: [] },
  types: []
})

const query = reactive({ level: '', status: '', type: '' })

const alarmTypes = ['温度异常', '湿度异常', '土壤缺水', '设备离线', '虫害预警']

const searchFields = [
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
    options: alarmTypes.map((item) => ({ label: item, value: item })),
    placeholder: '全部类型'
  }
]

const levelText = { critical: '严重', warning: '警告', info: '提示' }
const levelStatus = { critical: 'high', warning: 'warning', info: 'info' }
const statusText = { pending: '待处理', processing: '处理中', handled: '已处理' }
const statusTag = { pending: 'pending', processing: 'processing', handled: 'done' }

const columns = [
  { prop: 'title', label: '告警内容', minWidth: 220 },
  { prop: 'level', label: '等级', slot: 'level', width: '90' },
  { prop: 'type', label: '类型', width: '110' },
  { prop: 'status', label: '状态', slot: 'status', width: '110' },
  { prop: 'duration', label: '处理耗时', slot: 'duration', width: '100' },
  { prop: 'handler', label: '处理人', width: '100' },
  { prop: 'time', label: '触发时间', width: '170', className: 'cell-nowrap' }
]

const metricItems = computed(() => [
  {
    label: '告警总量',
    value: formatNumber(overview.kpis.total),
    unit: '次',
    icon: 'Bell',
    color: '#1f6feb'
  },
  {
    label: '严重告警',
    value: formatNumber(overview.kpis.critical),
    unit: '次',
    icon: 'CircleCloseFilled',
    color: '#e5484d'
  },
  {
    label: '处理完成率',
    value: overview.kpis.handledRate,
    unit: '%',
    icon: 'CircleCheckFilled',
    color: '#16a75c'
  },
  {
    label: '平均处理时长',
    value: overview.kpis.avgDuration,
    unit: '小时',
    icon: 'Timer',
    color: '#f59e0b'
  }
])

const trendRows = computed(() =>
  overview.trend.dates.map((date, index) => {
    const total = overview.trend.total[index] ?? 0
    const critical = overview.trend.critical[index] ?? 0
    const prev = index > 0 ? overview.trend.total[index - 1] : null
    return { date, total, critical, delta: prev === null ? null : total - prev }
  })
)

function trendSummary({ columns, data: rows }) {
  const totalSum = rows.reduce((sum, row) => sum + row.total, 0)
  const criticalSum = rows.reduce((sum, row) => sum + row.critical, 0)
  return columns.map((column, index) => {
    if (index === 0) return '7 日合计'
    if (column.property === 'total') return totalSum
    if (column.property === 'critical') return criticalSum
    return '—'
  })
}

const typesTable = computed(() => {
  const colors = ['#1f6feb', '#16a75c', '#f59e0b', '#17b8c9', '#e5484d']
  const total = overview.types.reduce((sum, item) => sum + (item.value || 0), 0)
  const rows = overview.types.map((item, index) => ({
    name: item.name,
    value: item.value || 0,
    ratio: total ? Math.round(((item.value || 0) / total) * 100) : 0,
    color: colors[index % colors.length]
  }))
  return { total, rows }
})

async function load() {
  loading.value = true
  error.value = false
  try {
    const res = await getAlarmStats({
      ...query,
      page: page.value,
      pageSize: pageSize.value
    })
    list.value = res.list || []
    total.value = res.total || 0
    overview.kpis = res.kpis || overview.kpis
    overview.trend = res.trend || { dates: [], total: [], critical: [] }
    overview.types = res.types || []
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
  Object.assign(query, { level: '', status: '', type: '' })
  page.value = 1
  load()
}

function handlePageChange(current, size) {
  page.value = current
  pageSize.value = size
  load()
}

onMounted(load)

watch(
  () => tenantStore.tenantId,
  () => search()
)
</script>

<style scoped>
.metric-row {
  row-gap: 16px;
}

.metric-row + :deep(.el-row) {
  margin-top: 16px;
}

.table-hint {
  font-size: 18px;
  color: var(--text-muted);
  font-variant-numeric: tabular-nums;
}

.summary-table {
  font-size: 18px;
}

.summary-table :deep(th.el-table__cell) {
  height: 50px;
  padding: 0 12px;
  font-size: 18px;
}

.summary-table :deep(td.el-table__cell) {
  height: 54px;
  padding: 0 12px;
}

.summary-table :deep(.el-table__footer-wrapper td.el-table__cell) {
  height: 54px;
  padding: 0 12px;
  font-weight: 600;
  color: var(--text-primary);
  background: var(--bg-soft);
}

.share {
  display: flex;
  align-items: center;
  gap: 8px;
}

.share :deep(.el-progress) {
  flex: 1;
  min-width: 0;
}

.share__text {
  width: 40px;
  text-align: right;
  font-size: 16px;
  color: var(--text-regular);
  font-variant-numeric: tabular-nums;
}

.delta {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.delta.is-up {
  color: #0f8a4c;
}

.delta.is-down {
  color: #e5484d;
}

.delta.is-flat {
  color: var(--text-muted);
  font-weight: 400;
}

.table-panel {
  padding: 16px 18px 18px;
}

.table-panel__summary {
  font-size: 16px;
  color: var(--text-muted);
}
</style>
