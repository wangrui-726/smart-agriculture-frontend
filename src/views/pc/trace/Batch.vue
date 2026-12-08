<template>
  <PageWrapper title="溯源批次管理" :subtitle="`${tenantStore.tenantName} · 采收批次建档与溯源码赋码`">
    <template #extra>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增批次</el-button>
    </template>

    <SearchForm v-model="query" :fields="searchFields" @search="search" @reset="reset" />

    <div class="app-card table-panel">
      <TableToolbar show-refresh @refresh="load">
        <template #left>
          <span class="table-panel__summary">共 {{ total }} 个批次</span>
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
        <template #batchNo="{ row }">
          <code class="batch-no">{{ row.batchNo }}</code>
        </template>
        <template #quantity="{ row }">
          {{ formatNumber(row.quantity) }} {{ row.unit }}
        </template>
        <template #status="{ row }">
          <StatusTag :status="row.status" :text="statusText[row.status]" />
        </template>
        <template #actions="{ row }">
          <el-button type="primary" link :icon="Grid" @click="openQr(row)">溯源码</el-button>
          <el-button type="primary" link :icon="Edit" @click="openEdit(row)">编辑</el-button>
          <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
        </template>
      </DataTable>
    </div>

    <FormDialog
      v-model="dialogVisible"
      :title="form.id ? '编辑批次' : '新增批次'"
      :form-data="form"
      :rules="rules"
      :loading="saving"
      width="600px"
      @submit="handleSubmit"
    >
      <el-form-item label="批次号" prop="batchNo">
        <el-input v-model="form.batchNo" maxlength="20" placeholder="如 H-20261105-01" />
      </el-form-item>
      <el-form-item label="作物" prop="crop">
        <el-select v-model="form.crop" placeholder="请选择作物" style="width: 100%">
          <el-option v-for="item in cropOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="地块" prop="plotName">
        <el-input v-model="form.plotName" maxlength="20" placeholder="如 A 区 1 号棚" />
      </el-form-item>
      <el-form-item label="采收日期" prop="harvestDate">
        <el-date-picker
          v-model="form.harvestDate"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="请选择采收日期"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="采收数量" prop="quantity">
        <el-input-number v-model="form.quantity" :min="1" :max="99999" style="width: 160px" />
        <el-select v-model="form.unit" style="width: 100px; margin-left: 10px">
          <el-option label="kg" value="kg" />
          <el-option label="吨" value="吨" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio value="pending">待赋码</el-radio>
          <el-radio value="active">已赋码</el-radio>
          <el-radio value="closed">已归档</el-radio>
        </el-radio-group>
      </el-form-item>
    </FormDialog>

    <el-dialog v-model="qrVisible" title="批次溯源码" width="380px" append-to-body>
      <div v-if="qrRow" class="qr-panel">
        <div class="qr-panel__box">
          <QrcodeVue :value="qrValue" :size="200" level="M" render-as="svg" />
        </div>
        <div class="qr-panel__meta">
          <strong>{{ qrRow.batchNo }}</strong>
          <span>{{ qrRow.crop }} · {{ qrRow.plotName }} · {{ formatNumber(qrRow.quantity) }} {{ qrRow.unit }}</span>
          <code class="qr-panel__code">{{ qrCodeText }}</code>
          <span class="qr-panel__url">{{ qrValue }}</span>
        </div>
        <p class="qr-panel__tip">手机与电脑连接同一 Wi-Fi，微信扫码即可打开溯源页（演示）</p>
      </div>
      <template #footer>
        <el-button type="primary" @click="qrVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </PageWrapper>
</template>

<script setup>
import { onMounted, reactive, ref, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Grid } from '@element-plus/icons-vue'
import QrcodeVue from 'qrcode.vue'
import { getBatchList, createBatch, updateBatch, deleteBatch } from '@/api/trace'
import { buildTraceDetailUrl } from '@/utils/traceLink'
import { useTenantStore } from '@/stores/tenant'
import { useTable } from '@/composables/useTable'
import { formatNumber } from '@/utils/format'
import PageWrapper from '@/components/PageWrapper.vue'
import SearchForm from '@/components/SearchForm.vue'
import DataTable from '@/components/DataTable.vue'
import TableToolbar from '@/components/TableToolbar.vue'
import FormDialog from '@/components/FormDialog.vue'
import StatusTag from '@/components/StatusTag.vue'

const tenantStore = useTenantStore()
const saving = ref(false)
const dialogVisible = ref(false)

const cropOptions = ['番茄', '黄瓜', '草莓', '生菜', '辣椒', '水稻']
const statusText = { pending: '待赋码', active: '已赋码', closed: '已归档' }

const searchFields = [
  { prop: 'keyword', label: '批次号', placeholder: '批次号 / 作物' },
  {
    prop: 'crop',
    label: '作物',
    type: 'select',
    options: cropOptions.map((item) => ({ label: item, value: item }))
  },
  {
    prop: 'status',
    label: '状态',
    type: 'select',
    options: Object.entries(statusText).map(([value, label]) => ({ label, value }))
  },
  { prop: 'dateRange', label: '采收日期', type: 'daterange', default: [] }
]

const columns = [
  { prop: 'batchNo', label: '批次号', slot: 'batchNo', minWidth: 190, className: 'cell-nowrap' },
  { prop: 'crop', label: '作物', width: '90' },
  { prop: 'plotName', label: '地块', minWidth: 120 },
  { prop: 'harvestDate', label: '采收日期', width: '120' },
  { prop: 'quantity', label: '采收数量', slot: 'quantity', width: '120' },
  { prop: 'traceCodeCount', label: '溯源码数', width: '100', align: 'right' },
  { prop: 'operator', label: '操作人', width: '100' },
  { prop: 'status', label: '状态', slot: 'status', width: '100' },
  { label: '操作', slot: 'actions', width: '200', fixed: 'right' }
]

const { query, list, total, loading, error, page, pageSize, load, search, reset, handlePageChange } =
  useTable(getBatchList, { keyword: '', crop: '', status: '', dateRange: [] })

const form = reactive({
  id: '',
  batchNo: '',
  crop: '番茄',
  plotName: '',
  harvestDate: '',
  quantity: 100,
  unit: 'kg',
  status: 'pending'
})

const rules = {
  batchNo: [
    { required: true, message: '请输入批次号', trigger: 'blur' },
    { pattern: /^H-\d{8}-\d{2}$/, message: '格式应为 H-YYYYMMDD-序号', trigger: 'blur' }
  ],
  crop: [{ required: true, message: '请选择作物', trigger: 'change' }],
  plotName: [{ required: true, message: '请输入地块名称', trigger: 'blur' }],
  harvestDate: [{ required: true, message: '请选择采收日期', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入采收数量', trigger: 'change' }]
}

/** 按照当前日期和已有序号生成不重复的批次号 */
function todayBatchNo() {
  const now = new Date()
  const compact = `${now.getFullYear()}${String(now.getMonth() + 1).padStart(2, '0')}${String(now.getDate()).padStart(2, '0')}`
  const prefix = `H-${compact}-`
  // 按当日已有批次的序号递增，避免直接用分页 total 造成批次号重复
  const used = list.value
    .filter((item) => String(item.batchNo).startsWith(prefix))
    .map((item) => Number(String(item.batchNo).slice(prefix.length)))
    .filter((num) => Number.isFinite(num))
  const next = (used.length ? Math.max(...used) : 0) + 1
  return `${prefix}${String(next).padStart(2, '0')}`
}

/** 初始化新增表单并打开批次创建弹窗 */
function openCreate() {
  Object.assign(form, {
    id: '',
    batchNo: todayBatchNo(),
    crop: '番茄',
    plotName: '',
    harvestDate: new Date().toISOString().slice(0, 10),
    quantity: 100,
    unit: 'kg',
    status: 'pending'
  })
  dialogVisible.value = true
}

/** 将所选批次写入表单并打开编辑弹窗 */
function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    batchNo: row.batchNo,
    crop: row.crop,
    plotName: row.plotName,
    harvestDate: row.harvestDate,
    quantity: row.quantity,
    unit: row.unit,
    status: row.status
  })
  dialogVisible.value = true
}

/** 根据编辑状态提交新增或更新请求，并刷新批次列表 */
async function handleSubmit(payload) {
  saving.value = true
  try {
    if (payload.id) {
      await updateBatch(payload)
      ElMessage.success('批次更新成功')
    } else {
      await createBatch(payload)
      ElMessage.success('批次创建成功')
    }
    dialogVisible.value = false
    await load()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

/** 确认后删除所选批次，并刷新批次列表 */
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除批次「${row.batchNo}」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteBatch(row.id)
    ElMessage.success('批次已删除')
    load()
  } catch {
    // 取消删除或接口异常
  }
}

// 当前溯源码弹窗的显示状态及对应批次
const qrVisible = ref(false)
const qrRow = ref(null)

// 二维码使用与消费者 H5 详情页一致的路由和编码规则
const TRACE_CODE_PREFIX = 'TRC-'
const BATCH_CODE_PATTERN = /^H-/

/** 根据批次号生成与溯源档案匹配的 TRC- 编码 */
const qrCodeText = computed(() => {
  if (!qrRow.value) return ''
  return `${TRACE_CODE_PREFIX}${String(qrRow.value.batchNo).replace(BATCH_CODE_PATTERN, '')}`
})

/** 生成二维码实际承载的消费者溯源详情地址 */
const qrValue = computed(() =>
  qrRow.value ? buildTraceDetailUrl(qrCodeText.value) : ''
)

/** 打开批次溯源码弹窗，待赋码批次仅用于预览 */
function openQr(row) {
  if (row.status === 'pending') {
    ElMessage.warning('该批次尚未赋码，可先预览溯源码样式')
  }
  qrRow.value = row
  qrVisible.value = true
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

.batch-no {
  padding: 1px 6px;
  font-family: inherit;
  font-size: 18px;
  font-weight: 500;
  color: var(--brand-primary);
  background: #eaf1fe;
  border-radius: 4px;
}

.qr-panel {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
}

.qr-panel__box {
  padding: 14px;
  background: #ffffff;
  border: 1px solid var(--border-light);
  border-radius: 10px;
  box-shadow: 0 6px 18px rgba(15, 23, 42, 0.06);
}

.qr-panel__meta {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  font-size: 16px;
  color: var(--text-muted);
}

.qr-panel__meta strong {
  font-size: 18px;
  color: var(--text-primary);
}

.qr-panel__code {
  padding: 2px 8px;
  font-size: 15px;
  color: var(--brand-primary);
  background: #eaf1fe;
  border-radius: 4px;
}

.qr-panel__url {
  max-width: 280px;
  font-size: 15px;
  color: var(--text-muted);
  word-break: break-all;
  text-align: center;
}

.qr-panel__tip {
  margin: 0;
  font-size: 15px;
  color: var(--text-muted);
  text-align: center;
}
</style>
