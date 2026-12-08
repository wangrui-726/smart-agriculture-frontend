<template>
  <PageWrapper title="病虫害预警分析" :subtitle="`${tenantStore.tenantName} · 预警分级、趋势监控与处置闭环`">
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
      <el-col :xs="24" :lg="14">
        <ChartCard
          title="预警趋势"
          desc="最近 7 日新增预警数量"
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
            <el-table-column prop="date" label="日期" min-width="140" />
            <el-table-column prop="value" label="新增预警（条）" min-width="130" align="right" />
            <el-table-column label="较前日" min-width="110" align="right">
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
      <el-col :xs="24" :lg="10">
        <ChartCard
          title="病虫害类型分布"
          desc="按病虫名称统计预警条数"
          :loading="loading"
          :empty="!error && !overview.distribution.length"
          :error="error"
          @retry="load"
          min-height="330px"
        >
          <template #extra>
            <span class="table-hint">共 {{ distributionTable.total }} 条</span>
          </template>
          <el-table :data="distributionTable.rows" class="summary-table" size="small">
            <el-table-column prop="name" label="病虫害" min-width="96" />
            <el-table-column prop="value" label="条数" width="82" align="right">
              <template #default="{ row }">{{ row.value }} 条</template>
            </el-table-column>
            <el-table-column label="占比" min-width="130">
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
          <span class="table-panel__summary">共 {{ total }} 条预警记录</span>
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
          <StatusTag :status="row.level" :text="levelText[row.level]" />
        </template>
        <template #status="{ row }">
          <StatusTag
            :status="row.status === 'handled' ? 'done' : 'pending'"
            :text="row.status === 'handled' ? '已处置' : '待处置'"
          />
        </template>
        <template #actions="{ row }">
          <div class="pest-actions">
            <el-button
              v-if="row.status !== 'handled'"
              type="primary"
              link
              :icon="CircleCheck"
              @click="handleRow(row)"
            >
              标记处置
            </el-button>
            <span v-else class="table-panel__done">已闭环</span>
          </div>
        </template>
      </DataTable>
    </div>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CaretBottom, CaretTop, CircleCheck } from '@element-plus/icons-vue'
import { getPestData, handlePest } from '@/api/report'
import { useTenantStore } from '@/stores/tenant'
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
  stats: { total: 0, high: 0, pending: 0, handledRate: 0 },
  trend: { dates: [], data: [] },
  distribution: []
})

const query = reactive({ keyword: '', type: '', level: '' })

const searchFields = [
  { prop: 'keyword', label: '关键词', placeholder: '病虫害 / 地块' },
  {
    prop: 'type',
    label: '类型',
    type: 'select',
    options: [
      { label: '虫害', value: '虫害' },
      { label: '病害', value: '病害' }
    ],
    placeholder: '全部类型'
  },
  {
    prop: 'level',
    label: '风险等级',
    type: 'select',
    options: [
      { label: '高风险', value: 'high' },
      { label: '中风险', value: 'mid' },
      { label: '低风险', value: 'low' }
    ],
    placeholder: '全部等级'
  }
]

const levelText = { high: '高风险', mid: '中风险', low: '低风险' }

const columns = [
  { prop: 'pestName', label: '病虫害', minWidth: 110 },
  { prop: 'type', label: '类型', width: '80' },
  { prop: 'level', label: '风险等级', slot: 'level', width: '100' },
  { prop: 'crop', label: '作物', width: '80' },
  { prop: 'plotName', label: '地块', minWidth: 120 },
  { prop: 'status', label: '处置状态', slot: 'status', width: '100' },
  { prop: 'handler', label: '处置人', width: '100' },
  { prop: 'time', label: '预警时间', minWidth: 170, className: 'cell-nowrap' },
  { label: '操作', slot: 'actions', width: '160', fixed: 'right' }
]

const metricItems = computed(() => [
  { label: '预警总数', value: overview.stats.total, unit: '条', icon: 'WarningFilled', color: '#f59e0b' },
  { label: '高风险预警', value: overview.stats.high, unit: '条', icon: 'CircleCloseFilled', color: '#e5484d' },
  { label: '待处置', value: overview.stats.pending, unit: '条', icon: 'Clock', color: '#1f6feb' },
  { label: '处置率', value: overview.stats.handledRate, unit: '%', icon: 'CircleCheckFilled', color: '#16a75c' }
])

const trendRows = computed(() =>
  overview.trend.dates.map((date, index) => {
    const value = overview.trend.data[index] ?? 0
    const prev = index > 0 ? overview.trend.data[index - 1] : null
    return { date, value, delta: prev === null ? null : value - prev }
  })
)

function trendSummary({ columns, data: rows }) {
  const total = rows.reduce((sum, row) => sum + row.value, 0)
  return columns.map((column, index) => {
    if (index === 0) return '7 日合计'
    if (column.property === 'value') return total
    return '—'
  })
}

const distributionTable = computed(() => {
  const colors = ['#1f6feb', '#16a75c', '#f59e0b', '#17b8c9', '#8a6cf5', '#e5484d']
  const total = overview.distribution.reduce((sum, item) => sum + (item.value || 0), 0)
  const rows = overview.distribution.map((item, index) => ({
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
    const res = await getPestData({
      ...query,
      page: page.value,
      pageSize: pageSize.value
    })
    list.value = res.list || []
    total.value = res.total || 0
    overview.stats = res.stats || overview.stats
    overview.trend = res.trend || { dates: [], data: [] }
    overview.distribution = res.distribution || []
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
  Object.assign(query, { keyword: '', type: '', level: '' })
  page.value = 1
  load()
}

function handlePageChange(current, size) {
  page.value = current
  pageSize.value = size
  load()
}

async function handleRow(row) {
  try {
    await ElMessageBox.confirm(
      `确认将「${row.plotName} · ${row.pestName}」标记为已处置？`,
      '处置确认',
      { type: 'warning', confirmButtonText: '确认处置', cancelButtonText: '取消' }
    )
    await handlePest(row.id)
    ElMessage.success('预警已标记为已处置')
    load()
  } catch {
    // 取消操作或接口异常，错误提示由拦截器处理
  }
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

.table-panel__done {
  font-size: 17px;
  color: var(--text-muted);
}

/* 操作列：文字按钮单行排列，与其他列表页一致 */
.pest-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  white-space: nowrap;
}

.pest-actions .el-button {
  font-size: 17px;
  font-weight: 500;
}

.pest-actions .el-button + .el-button {
  margin-left: 0;
}
</style>
