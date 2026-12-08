<template>
  <PageWrapper title="溯源查询统计" :subtitle="`${tenantStore.tenantName} · 扫码趋势与查询渠道`">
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
          title="扫码查询趋势"
          desc="最近 14 日扫码量与有效查询"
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
            <el-table-column prop="scans" label="扫码量（次）" min-width="130" align="right" />
            <el-table-column prop="valid" label="有效查询（次）" min-width="130" align="right" />
            <el-table-column label="扫码量较前日" min-width="130" align="right">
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
          title="查询渠道占比"
          desc="微信 / 小程序 / 网页 / 监管"
          :loading="loading"
          :empty="!error && !overview.channels.length"
          :error="error"
          @retry="load"
          min-height="330px"
        >
          <template #extra>
            <span class="table-hint">共 {{ channelsTable.total }} 次</span>
          </template>
          <el-table :data="channelsTable.rows" class="summary-table" size="small">
            <el-table-column prop="name" label="查询渠道" min-width="120" />
            <el-table-column prop="value" label="查询次数" width="130" align="right" label-class-name="cell-nowrap">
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
          <span class="table-panel__summary">共 {{ total }} 条查询明细</span>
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
        <template #code="{ row }">
          <code class="trace-code">{{ row.code }}</code>
        </template>
        <template #result="{ row }">
          <StatusTag
            :status="row.result === 'valid' ? 'qualified' : 'unqualified'"
            :text="row.result === 'valid' ? '有效' : '无效'"
          />
        </template>
      </DataTable>
    </div>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { CaretBottom, CaretTop } from '@element-plus/icons-vue'
import { getTraceStats } from '@/api/report'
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
  kpis: { scans: 0, validRate: 0, invalid: 0, coverage: 0 },
  trend: { dates: [], scans: [], valid: [] },
  channels: []
})

const query = reactive({ keyword: '', channel: '', result: '' })

const searchFields = [
  { prop: 'keyword', label: '关键词', placeholder: '溯源码 / 产品 / 批次' },
  {
    prop: 'channel',
    label: '查询渠道',
    type: 'select',
    options: ['微信扫码', '小程序', '网页查询', '监管抽查'].map((item) => ({
      label: item,
      value: item
    })),
    placeholder: '全部渠道'
  },
  {
    prop: 'result',
    label: '查询结果',
    type: 'select',
    options: [
      { label: '有效', value: 'valid' },
      { label: '无效', value: 'invalid' }
    ],
    placeholder: '全部结果'
  }
]

const columns = [
  { prop: 'code', label: '溯源码', slot: 'code', minWidth: 200 },
  { prop: 'product', label: '产品', width: '110' },
  { prop: 'batchNo', label: '批次号', minWidth: 150, className: 'cell-nowrap' },
  { prop: 'region', label: '地区', width: '100' },
  { prop: 'channel', label: '渠道', width: '120' },
  { prop: 'result', label: '结果', slot: 'result', width: '100' },
  { prop: 'time', label: '查询时间', width: '170', className: 'cell-nowrap' }
]

const metricItems = computed(() => [
  {
    label: '累计扫码量',
    value: formatNumber(overview.kpis.scans),
    unit: '次',
    icon: 'View',
    color: '#1f6feb'
  },
  {
    label: '有效查询率',
    value: overview.kpis.validRate,
    unit: '%',
    icon: 'CircleCheckFilled',
    color: '#16a75c'
  },
  {
    label: '无效查询',
    value: formatNumber(overview.kpis.invalid),
    unit: '次',
    icon: 'Warning',
    color: '#e5484d'
  },
  {
    label: '批次覆盖率',
    value: overview.kpis.coverage,
    unit: '%',
    icon: 'Postcard',
    color: '#f59e0b'
  }
])

const trendRows = computed(() =>
  overview.trend.dates.map((date, index) => {
    const scans = overview.trend.scans[index] ?? 0
    const valid = overview.trend.valid[index] ?? 0
    const prev = index > 0 ? overview.trend.scans[index - 1] : null
    return { date, scans, valid, delta: prev === null ? null : scans - prev }
  })
)

function trendSummary({ columns, data: rows }) {
  const scansSum = rows.reduce((sum, row) => sum + row.scans, 0)
  const validSum = rows.reduce((sum, row) => sum + row.valid, 0)
  return columns.map((column, index) => {
    if (index === 0) return '14 日合计'
    if (column.property === 'scans') return scansSum
    if (column.property === 'valid') return validSum
    return '—'
  })
}

const channelsTable = computed(() => {
  const colors = ['#1f6feb', '#16a75c', '#f59e0b', '#17b8c9']
  const total = overview.channels.reduce((sum, item) => sum + (item.value || 0), 0)
  const rows = overview.channels.map((item, index) => ({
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
    const res = await getTraceStats({
      ...query,
      page: page.value,
      pageSize: pageSize.value
    })
    list.value = res.list || []
    total.value = res.total || 0
    overview.kpis = res.kpis || overview.kpis
    overview.trend = res.trend || { dates: [], scans: [], valid: [] }
    overview.channels = res.channels || []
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
  Object.assign(query, { keyword: '', channel: '', result: '' })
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

.trace-code {
  display: inline-block;
  padding: 2px 8px;
  font-size: 20px;
  color: var(--brand-primary);
  background: #eaf1fe;
  border-radius: 6px;
  white-space: nowrap;
}
</style>
