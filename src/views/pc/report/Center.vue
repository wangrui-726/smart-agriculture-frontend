<template>
  <PageWrapper title="综合报表中心" :subtitle="`${tenantStore.tenantName} · 多类型报表生成与历史归档`">
    <template #extra>
      <el-button
        v-permission="'report:center:generate'"
        type="primary"
        :icon="Plus"
        @click="openGenerate()"
      >
        生成报表
      </el-button>
    </template>

    <SearchForm v-model="query" :fields="searchFields" @search="search" @reset="reset" />

    <div v-loading="loading" class="report-grid">
      <EmptyState
        v-if="error"
        type="error"
        description="报表目录加载失败，请重试"
        @retry="load"
      />
      <el-row v-else :gutter="16">
        <el-col v-for="item in catalog" :key="item.key" :xs="24" :sm="12" :lg="8">
          <div class="report-card">
            <div class="report-card__head">
              <div class="report-card__icon" :style="{ color: item.color, background: `${item.color}1a` }">
                <el-icon><component :is="item.icon" /></el-icon>
              </div>
              <div class="report-card__title">
                <span>{{ item.name }}</span>
                <em>累计 {{ item.total }} 份</em>
              </div>
            </div>
            <p class="report-card__desc">{{ item.desc }}</p>
            <div class="report-card__foot">
              <span>最近生成：{{ item.lastGenerated }}</span>
              <el-button
                v-permission="'report:center:generate'"
                type="primary"
                link
                :icon="DocumentAdd"
                @click="openGenerate(item)"
              >
                生成
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="app-card table-panel mt16">
      <TableToolbar show-refresh @refresh="load">
        <template #left>
          <span class="table-panel__summary">共 {{ total }} 份历史报表</span>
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
        <template #format="{ row }">
          <el-tag size="small" effect="plain" :type="row.format === 'PDF' ? 'primary' : 'success'">
            {{ row.format }}
          </el-tag>
        </template>
        <template #status="{ row }">
          <el-tag v-if="row.status === 'generating'" size="small" type="warning" effect="light">
            生成中
          </el-tag>
          <el-tag v-else size="small" type="success" effect="light">已完成</el-tag>
        </template>
        <template #actions="{ row }">
          <div class="row-actions">
            <el-button
              type="primary"
              link
              :icon="Download"
              :disabled="row.status === 'generating'"
              @click="handleDownload(row)"
            >
              下载
            </el-button>
          </div>
        </template>
      </DataTable>
    </div>

    <FormDialog
      v-model="dialogVisible"
      title="生成报表"
      :form-data="form"
      :rules="rules"
      :loading="saving"
      width="560px"
      @submit="handleSubmit"
    >
      <el-form-item label="报表类型" prop="typeKey">
        <el-select v-model="form.typeKey" placeholder="请选择报表类型" style="width: 100%">
          <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="统计区间" prop="dateRange">
        <el-date-picker
          v-model="form.dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="导出格式" prop="format">
        <el-radio-group v-model="form.format">
          <el-radio value="PDF">PDF</el-radio>
          <el-radio value="XLSX">XLSX</el-radio>
        </el-radio-group>
      </el-form-item>
    </FormDialog>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, DocumentAdd, Download } from '@element-plus/icons-vue'
import { getReportCenter, generateReport } from '@/api/report'
import { exportToExcel, printReport } from '@/utils/export'
import { useTenantStore } from '@/stores/tenant'
import PageWrapper from '@/components/PageWrapper.vue'
import SearchForm from '@/components/SearchForm.vue'
import DataTable from '@/components/DataTable.vue'
import TableToolbar from '@/components/TableToolbar.vue'
import FormDialog from '@/components/FormDialog.vue'
import EmptyState from '@/components/EmptyState.vue'

const tenantStore = useTenantStore()

const loading = ref(false)
const error = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const catalog = ref([])
const typeOptions = ref([])
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const query = reactive({ keyword: '', typeKey: '' })

const searchFields = computed(() => [
  { prop: 'keyword', label: '关键词', placeholder: '报表名称 / 创建人' },
  {
    prop: 'typeKey',
    label: '报表类型',
    type: 'select',
    options: typeOptions.value,
    placeholder: '全部类型'
  }
])

const columns = [
  { prop: 'name', label: '报表名称', minWidth: 200 },
  { prop: 'type', label: '类型', width: '150' },
  { prop: 'range', label: '统计区间', minWidth: 200, className: 'cell-nowrap' },
  { prop: 'format', label: '格式', slot: 'format', width: '70' },
  { prop: 'creator', label: '创建人', width: '90' },
  { prop: 'status', label: '状态', slot: 'status', width: '110' },
  { prop: 'generatedAt', label: '生成时间', width: '170', className: 'cell-nowrap' },
  { label: '操作', slot: 'actions', width: '130', fixed: 'right' }
]

const form = reactive({ typeKey: '', dateRange: [], format: 'PDF' })

const rules = {
  typeKey: [{ required: true, message: '请选择报表类型', trigger: 'change' }],
  dateRange: [
    {
      required: true,
      trigger: 'change',
      validator: (rule, value, callback) => {
        if (Array.isArray(value) && value.length === 2) callback()
        else callback(new Error('请选择统计区间'))
      }
    }
  ],
  format: [{ required: true, message: '请选择导出格式', trigger: 'change' }]
}

function formatDay(date) {
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${date.getFullYear()}-${month}-${day}`
}

function defaultRange() {
  const end = new Date()
  const start = new Date(end)
  start.setDate(end.getDate() - 6)
  return [formatDay(start), formatDay(end)]
}

async function load() {
  loading.value = true
  error.value = false
  try {
    const res = await getReportCenter({
      ...query,
      page: page.value,
      pageSize: pageSize.value
    })
    catalog.value = res.catalog || []
    typeOptions.value = res.types || []
    list.value = res.list || []
    total.value = res.total || 0
  } catch {
    error.value = true
    catalog.value = []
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
  Object.assign(query, { keyword: '', typeKey: '' })
  page.value = 1
  load()
}

function handlePageChange(current, size) {
  page.value = current
  pageSize.value = size
  load()
}

function openGenerate(item) {
  Object.assign(form, {
    typeKey: item?.key || '',
    dateRange: defaultRange(),
    format: 'PDF'
  })
  dialogVisible.value = true
}

async function handleSubmit(payload) {
  saving.value = true
  try {
    await generateReport({
      typeKey: payload.typeKey,
      startDate: payload.dateRange[0],
      endDate: payload.dateRange[1],
      format: payload.format
    })
    ElMessage.success('报表生成成功')
    dialogVisible.value = false
    search()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

// 各报表类型的演示指标明细，使导出文件具备真实内容
const REPORT_INDICATORS = {
  env: [
    ['空气温度（日均）', '23.6', '℃', '+1.8%'],
    ['空气湿度（日均）', '68.4', '%', '-2.1%'],
    ['土壤湿度（日均）', '31.2', '%', '+0.6%'],
    ['光照时长（累计）', '46.5', 'h', '+5.2%'],
    ['CO₂ 浓度（日均）', '512', 'ppm', '-0.8%'],
    ['环境告警次数', '3', '次', '-25.0%']
  ],
  growth: [
    ['平均株高', '38.6', 'cm', '+4.2%'],
    ['叶绿素 SPAD 均值', '42.3', '-', '+1.5%'],
    ['长势指数 NDVI', '0.72', '-', '+3.1%'],
    ['预计亩产', '2140', 'kg', '+2.4%'],
    ['距成熟期', '18', '天', '-3 天']
  ],
  pest: [
    ['新增预警', '12', '条', '-14.3%'],
    ['高风险预警', '2', '条', '-33.3%'],
    ['处置闭环率', '91.7', '%', '+4.1%'],
    ['平均处置时长', '5.6', '小时', '-0.8 小时'],
    ['高发地块数', '3', '个', '持平']
  ],
  trace: [
    ['检测批次', '18', '批', '+5.9%'],
    ['检测合格率', '98.6', '%', '+0.3%'],
    ['不合格批次', '1', '批', '-50.0%'],
    ['农残检出项', '2', '项', '-1 项'],
    ['报告出具时效', '1.2', '天', '-0.3 天']
  ],
  device: [
    ['设备总数', '128', '台', '+2 台'],
    ['在线率', '96.8', '%', '+1.2%'],
    ['平均离线时长', '18.5', '分钟', '-6.4%'],
    ['故障工单', '5', '单', '-16.7%'],
    ['远程控制成功率', '99.2', '%', '+0.4%']
  ],
  query: [
    ['扫码查询量', '3,842', '次', '+18.6%'],
    ['独立访客', '2,915', '人', '+15.2%'],
    ['防伪验证通过率', '99.5', '%', '+0.1%'],
    ['异地查询占比', '8.4', '%', '-1.2%'],
    ['报告页平均停留', '46', '秒', '+9.5%']
  ],
  'water-fert': [
    ['灌溉用水量', '912', 'm³', '-3.6%'],
    ['施肥总量', '318', 'kg', '+4.8%'],
    ['水肥一体机运行', '126', '小时', '+2.4%'],
    ['单方水产出', '16.8', 'kg/m³', '+1.9%'],
    ['节水率（同比漫灌）', '38.5', '%', '+2.2%']
  ],
  farm: [
    ['工单完成量', '46', '单', '+9.5%'],
    ['按时完成率', '93.5', '%', '+2.1%'],
    ['工时投入', '212', '小时', '-4.5%'],
    ['人均日作业', '7.8', '小时', '持平'],
    ['植保作业覆盖', '12', '棚', '+2 棚']
  ],
  harvest: [
    ['采收批次', '9', '批', '+12.5%'],
    ['采收总量', '7,860', 'kg', '+8.4%'],
    ['商品果率', '92.3', '%', '+1.1%'],
    ['平均单批产量', '873', 'kg', '-3.6%'],
    ['已赋码溯源批次占比', '100', '%', '持平']
  ]
}

function handleDownload(row) {
  const headers = ['指标', '数值', '单位', '环比变化']
  const rows = REPORT_INDICATORS[row.typeKey] || REPORT_INDICATORS.env
  const meta = [
    { label: '报表类型', value: row.type },
    { label: '统计区间', value: row.range },
    { label: '创建人', value: row.creator },
    { label: '生成时间', value: row.generatedAt },
    { label: '报表编号', value: row.id },
    { label: '导出格式', value: row.format }
  ]

  if (row.format === 'XLSX') {
    exportToExcel(`${row.name}.xlsx`, headers, rows, '指标明细')
    ElMessage.success(`已导出 Excel 文件：「${row.name}」`)
    return
  }

  const opened = printReport({
    title: row.name,
    subtitle: `${tenantStore.tenantName} · 统计区间 ${row.range}`,
    meta,
    headers,
    rows
  })
  if (opened) {
    ElMessage.success('已打开打印预览，在打印对话框中选择「另存为 PDF」即可')
  } else {
    ElMessage.warning('浏览器拦截了打印窗口，请允许本站弹出窗口后重试')
  }
}

onMounted(load)

watch(
  () => tenantStore.tenantId,
  () => search()
)
</script>

<style scoped>
.report-grid {
  min-height: 120px;
}

.report-grid :deep(.el-col) {
  margin-bottom: 16px;
}

.report-card {
  height: 100%;
  padding: 16px 18px 14px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}

.report-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 24px rgba(31, 111, 235, 0.1);
}

.report-card__head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.report-card__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  font-size: 23px;
  border-radius: 12px;
}

.report-card__title {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
}

.report-card__title em {
  font-style: normal;
  font-size: 16px;
  font-weight: 400;
  color: var(--text-muted);
}

.report-card__desc {
  margin: 12px 0 14px;
  font-size: 16px;
  line-height: 1.6;
  color: var(--text-muted);
}

.report-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding-top: 10px;
  border-top: 1px solid var(--border-light);
  font-size: 16px;
  color: var(--text-muted);
}

/* 操作列按钮：文字按钮单行排列 */
.row-actions {
  display: flex;
  align-items: center;
  flex-wrap: nowrap;
  gap: 10px;
}

.row-actions :deep(.el-button) {
  margin-left: 0;
  padding: 0;
  font-size: 17px;
  font-weight: 500;
}

.table-panel {
  padding: 16px 18px 18px;
}

.table-panel__summary {
  font-size: 16px;
  color: var(--text-muted);
}
</style>
