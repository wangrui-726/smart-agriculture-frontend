<template>
  <PageWrapper title="农残检测报告管理" :subtitle="`${tenantStore.tenantName} · 检测报告归档与结论查询`">
    <template #extra>
      <el-button :icon="Upload" @click="openUpload">上传报告</el-button>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增报告</el-button>
    </template>

    <SearchForm v-model="query" :fields="searchFields" @search="search" @reset="reset" />

    <div class="app-card table-panel">
      <TableToolbar show-refresh @refresh="load">
        <template #left>
          <span class="table-panel__summary">共 {{ total }} 份检测报告</span>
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
        <template #reportNo="{ row }">
          <code class="report-no">{{ row.reportNo }}</code>
        </template>
        <template #conclusion="{ row }">
          <StatusTag :status="row.conclusion" :text="conclusionText[row.conclusion]" />
        </template>
        <template #actions="{ row }">
          <div class="report-actions">
            <el-button type="primary" link :icon="View" @click="openDetail(row)">详情</el-button>
            <el-button type="primary" link :icon="Download" @click="handleDownload(row)">下载</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </div>
        </template>
      </DataTable>
    </div>

    <el-dialog v-model="detailVisible" title="检测报告详情" width="720px" append-to-body>
      <template v-if="detail">
        <el-descriptions :column="2" border size="default">
          <el-descriptions-item label="报告编号">{{ detail.reportNo }}</el-descriptions-item>
          <el-descriptions-item label="批次号">{{ detail.batchNo }}</el-descriptions-item>
          <el-descriptions-item label="作物">{{ detail.crop }}</el-descriptions-item>
          <el-descriptions-item label="检测机构">{{ detail.institution }}</el-descriptions-item>
          <el-descriptions-item label="检测人">{{ detail.inspector }}</el-descriptions-item>
          <el-descriptions-item label="检测日期">{{ detail.reportDate }}</el-descriptions-item>
          <el-descriptions-item label="检测结论" :span="2">
            <StatusTag :status="detail.conclusion" :text="conclusionText[detail.conclusion]" />
          </el-descriptions-item>
        </el-descriptions>

        <div class="detail-subtitle">检测项目明细</div>
        <el-table :data="detail.items" border stripe>
          <el-table-column prop="name" label="检测项目" min-width="140" />
          <el-table-column prop="result" label="检测结果" width="120" />
          <el-table-column prop="limit" label="标准限值" width="120" />
          <el-table-column prop="unit" label="单位" width="100" />
        </el-table>
      </template>
      <template #footer>
        <el-button :icon="Download" @click="handleDownload(detail)">下载报告</el-button>
        <el-button type="primary" @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="uploadVisible" title="上传检测报告" width="520px" append-to-body>
      <el-upload
        v-model:file-list="uploadFiles"
        drag
        accept=".pdf,.jpg,.jpeg,.png"
        :auto-upload="false"
        :limit="1"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">将报告文件拖到此处，或 <em>点击选择文件</em></div>
        <template #tip>
          <div class="el-upload__tip">支持 PDF / JPG / PNG，单文件不超过 10MB（演示环境不会真实上传）</div>
        </template>
      </el-upload>
      <template #footer>
        <el-button @click="uploadVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!uploadFiles.length" @click="handleUploadSubmit">
          确认上传
        </el-button>
      </template>
    </el-dialog>

    <FormDialog
      v-model="dialogVisible"
      title="新增检测报告"
      :form-data="form"
      :rules="rules"
      :loading="saving"
      width="600px"
      @submit="handleSubmit"
    >
      <el-form-item label="批次号" prop="batchNo">
        <el-select
          v-model="form.batchNo"
          filterable
          placeholder="请选择溯源批次"
          style="width: 100%"
          :loading="batchLoading"
        >
          <el-option
            v-for="batch in batchOptions"
            :key="batch.batchNo"
            :label="`${batch.batchNo}（${batch.crop}）`"
            :value="batch.batchNo"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="检测机构" prop="institution">
        <el-select v-model="form.institution" placeholder="请选择检测机构" style="width: 100%">
          <el-option v-for="item in institutionOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="检测日期" prop="reportDate">
        <el-date-picker
          v-model="form.reportDate"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="请选择检测日期"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="检测项目" prop="project">
        <el-select v-model="form.project" style="width: 100%">
          <el-option v-for="item in projectOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="检测结果" prop="result">
        <el-input v-model="form.result" placeholder="如 0.012" style="width: 100%" />
      </el-form-item>
      <el-form-item label="标准限值" prop="limit">
        <el-input v-model="form.limit" placeholder="如 ≤ 0.05" style="width: 100%" />
      </el-form-item>
      <el-form-item label="检测结论" prop="conclusion">
        <el-radio-group v-model="form.conclusion">
          <el-radio value="qualified">合格</el-radio>
          <el-radio value="unqualified">不合格</el-radio>
          <el-radio value="pending">待复检</el-radio>
        </el-radio-group>
      </el-form-item>
    </FormDialog>
  </PageWrapper>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, View, Delete, Download, Upload, UploadFilled } from '@element-plus/icons-vue'
import {
  getReportList,
  getReportDetail,
  createReport,
  deleteReport,
  getBatchList
} from '@/api/trace'
import { useTenantStore } from '@/stores/tenant'
import { useTable } from '@/composables/useTable'
import { printReport } from '@/utils/export'
import PageWrapper from '@/components/PageWrapper.vue'
import SearchForm from '@/components/SearchForm.vue'
import DataTable from '@/components/DataTable.vue'
import TableToolbar from '@/components/TableToolbar.vue'
import FormDialog from '@/components/FormDialog.vue'
import StatusTag from '@/components/StatusTag.vue'

const tenantStore = useTenantStore()
const saving = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detail = ref(null)
const batchLoading = ref(false)
const batchOptions = ref([])

const conclusionText = {
  qualified: '合格',
  unqualified: '不合格',
  pending: '待复检'
}

const institutionOptions = ['省农科院检测中心', '市农产品质量检测站', '绿检第三方检测']
const projectOptions = ['毒死蜱', '克百威', '铅（Pb）', '硝酸盐']

const searchFields = [
  { prop: 'keyword', label: '报告编号', placeholder: '报告号 / 批次号 / 作物' },
  {
    prop: 'conclusion',
    label: '检测结论',
    type: 'select',
    options: Object.entries(conclusionText).map(([value, label]) => ({ label, value }))
  }
]

const columns = [
  { prop: 'reportNo', label: '报告编号', slot: 'reportNo', minWidth: 200, className: 'cell-nowrap' },
  { prop: 'batchNo', label: '批次号', minWidth: 150 },
  { prop: 'crop', label: '作物', width: '90' },
  { prop: 'institution', label: '检测机构', minWidth: 170 },
  { prop: 'inspector', label: '检测人', width: '100' },
  { prop: 'conclusion', label: '结论', slot: 'conclusion', width: '100' },
  { prop: 'reportDate', label: '检测日期', width: '150', className: 'cell-nowrap' },
  { label: '操作', slot: 'actions', width: '270', fixed: 'right' }
]

const { query, list, total, loading, error, page, pageSize, load, search, reset, handlePageChange } =
  useTable(getReportList, { keyword: '', conclusion: '' })

const form = reactive({
  batchNo: '',
  institution: institutionOptions[0],
  reportDate: '',
  project: projectOptions[0],
  result: '0.010',
  limit: '≤ 0.05',
  conclusion: 'qualified'
})

const rules = {
  batchNo: [{ required: true, message: '请选择溯源批次', trigger: 'change' }],
  institution: [{ required: true, message: '请选择检测机构', trigger: 'change' }],
  reportDate: [{ required: true, message: '请选择检测日期', trigger: 'change' }],
  project: [{ required: true, message: '请选择检测项目', trigger: 'change' }],
  result: [{ required: true, message: '请输入检测结果', trigger: 'blur' }],
  limit: [{ required: true, message: '请输入标准限值', trigger: 'blur' }],
  conclusion: [{ required: true, message: '请选择检测结论', trigger: 'change' }]
}

async function loadBatchOptions() {
  batchLoading.value = true
  try {
    const res = await getBatchList({ page: 1, pageSize: 100 })
    batchOptions.value = res?.list || []
  } catch {
    batchOptions.value = []
  } finally {
    batchLoading.value = false
  }
}

function openCreate() {
  Object.assign(form, {
    batchNo: '',
    institution: institutionOptions[0],
    reportDate: new Date().toISOString().slice(0, 10),
    project: projectOptions[0],
    result: '0.010',
    limit: '≤ 0.05',
    conclusion: 'qualified'
  })
  dialogVisible.value = true
  loadBatchOptions()
}

async function openDetail(row) {
  try {
    detail.value = await getReportDetail(row.id)
    detailVisible.value = true
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  }
}

async function handleSubmit(payload) {
  saving.value = true
  try {
    await createReport(payload)
    ElMessage.success('检测报告创建成功')
    dialogVisible.value = false
    await load()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除报告「${row.reportNo}」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteReport(row.id)
    ElMessage.success('检测报告已删除')
    load()
  } catch {
    // 取消删除或接口异常
  }
}

// ---------- 报告上传 / 下载（演示） ----------
const uploadVisible = ref(false)
const uploadFiles = ref([])

function openUpload() {
  uploadFiles.value = []
  uploadVisible.value = true
}

function handleUploadSubmit() {
  const file = uploadFiles.value[0]
  if (file && file.size > 10 * 1024 * 1024) {
    ElMessage.warning('文件大小不能超过 10MB')
    return
  }
  uploadVisible.value = false
  ElMessage.success(`报告文件「${file?.name}」已上传归档（演示）`)
}

// 下载报告：生成可打印的 PDF 版式，浏览器可直接「另存为 PDF」
async function handleDownload(row) {
  if (!row) return
  let data = row
  if (!data.items) {
    try {
      data = await getReportDetail(row.id)
    } catch {
      return
    }
  }
  const opened = printReport({
    title: '农产品农药残留检测报告',
    subtitle: `报告编号：${data.reportNo || '--'}`,
    meta: [
      { label: '关联批次', value: data.batchNo || '--' },
      { label: '检测机构', value: data.institution || '--' },
      { label: '检测人', value: data.inspector || '--' },
      { label: '检测日期', value: data.reportDate || '--' },
      { label: '检测结论', value: conclusionText[data.conclusion] || '--' }
    ],
    headers: ['检测项目', '检测结果', '标准限值', '单位'],
    rows: (data.items || []).map((item) => [item.name, item.result, item.limit, item.unit])
  })
  if (!opened) {
    ElMessage.warning('浏览器拦截了新窗口，请允许本站弹出窗口后重试')
  }
}

onMounted(load)

watch(
  () => tenantStore.tenantId,
  () => search()
)
</script>

<style scoped>
.table-panel {
  padding: 16px 18px 18px;
}

.table-panel__summary {
  font-size: 16px;
  color: var(--text-muted);
}

/* 操作列：与其他列表一致的文字按钮，单行排列 */
.report-actions {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  white-space: nowrap;
}

.report-actions .el-button {
  font-size: 17px;
  font-weight: 500;
}

.report-actions .el-button + .el-button {
  margin-left: 0;
}

.report-no {
  padding: 1px 6px;
  font-family: inherit;
  font-size: 18px;
  font-weight: 500;
  color: var(--brand-primary);
  background: #eaf1fe;
  border-radius: 4px;
}

.detail-subtitle {
  margin: 18px 0 10px;
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
}
</style>
