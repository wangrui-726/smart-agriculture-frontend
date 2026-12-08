<template>
  <PageWrapper title="租户管理" subtitle="平台租户档案与启停状态；业务数据按顶部 tenantId 请求头隔离">
    <template #extra>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增租户</el-button>
    </template>

    <div class="tenant-page">
    <el-alert
      type="info"
      :closable="false"
      show-icon
      class="tenant-tip"
      title="切换当前登录租户请使用顶部导航栏；此处停用租户后，该租户账号将无法再次登录。"
    />

    <SearchForm v-model="query" :fields="searchFields" @search="search" @reset="reset" />

    <div class="app-card table-panel">
      <TableToolbar show-refresh @refresh="load">
        <template #left>
          <span class="table-panel__summary">共 {{ total }} 个租户</span>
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
        <template #name="{ row }">
          <div class="tenant-name">
            <span class="tenant-name__main">{{ row.name }}</span>
            <code class="tenant-name__code">{{ row.code }}</code>
          </div>
        </template>
        <template #plan="{ row }">
          <el-tag size="small">{{ row.plan }}</el-tag>
        </template>
        <template #status="{ row }">
          <StatusTag :status="row.status" />
        </template>
        <template #actions="{ row }">
          <div class="tenant-actions">
            <el-button type="primary" link :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button
              :type="row.status === 'active' ? 'warning' : 'success'"
              link
              :icon="SwitchButton"
              @click="handleToggle(row)"
            >
              {{ row.status === 'active' ? '停用' : '启用' }}
            </el-button>
          </div>
        </template>
      </DataTable>
    </div>
    </div>

    <FormDialog
      v-model="dialogVisible"
      :title="form.id ? '编辑租户' : '新增租户'"
      :form-data="form"
      :rules="rules"
      :loading="saving"
      @submit="handleSubmit"
    >
      <el-form-item label="租户名称" prop="name">
        <el-input v-model="form.name" maxlength="24" placeholder="如 沃野家庭农场" />
      </el-form-item>
      <el-form-item label="租户编码" prop="code">
        <el-input v-model="form.code" maxlength="20" placeholder="4-20 位字母、数字或短横线" />
      </el-form-item>
      <el-form-item label="联系人" prop="contact">
        <el-input v-model="form.contact" maxlength="12" placeholder="请输入联系人" />
      </el-form-item>
      <el-form-item label="联系电话" prop="phone">
        <el-input v-model="form.phone" maxlength="11" placeholder="请输入 11 位手机号" />
      </el-form-item>
      <el-form-item label="套餐" prop="plan">
        <el-select v-model="form.plan" style="width: 100%">
          <el-option v-for="item in planOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio value="active">启用</el-radio>
          <el-radio value="disabled">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </FormDialog>
  </PageWrapper>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, SwitchButton } from '@element-plus/icons-vue'
import { getTenantList, createTenant, updateTenant, toggleTenantStatus } from '@/api/system'
import { useTenantStore } from '@/stores/tenant'
import { useTable } from '@/composables/useTable'
import PageWrapper from '@/components/PageWrapper.vue'
import SearchForm from '@/components/SearchForm.vue'
import DataTable from '@/components/DataTable.vue'
import TableToolbar from '@/components/TableToolbar.vue'
import FormDialog from '@/components/FormDialog.vue'
import StatusTag from '@/components/StatusTag.vue'

const tenantStore = useTenantStore()
const planOptions = ['基础版', '标准版', '旗舰版']

const saving = ref(false)
const dialogVisible = ref(false)

const searchFields = [
  { prop: 'keyword', label: '租户名称', placeholder: '名称 / 编码' },
  {
    prop: 'status',
    label: '状态',
    type: 'select',
    options: [
      { label: '启用', value: 'active' },
      { label: '停用', value: 'disabled' }
    ]
  },
  {
    prop: 'plan',
    label: '套餐',
    type: 'select',
    options: planOptions.map((item) => ({ label: item, value: item }))
  }
]

const columns = [
  { prop: 'name', label: '租户名称', slot: 'name', minWidth: 240, className: 'cell-nowrap' },
  { prop: 'contact', label: '联系人', width: '100' },
  { prop: 'phone', label: '联系电话', width: '160', className: 'cell-nowrap' },
  { prop: 'plan', label: '套餐', slot: 'plan', width: '100' },
  { prop: 'status', label: '状态', slot: 'status', width: '100' },
  { prop: 'createdAt', label: '创建时间', width: '140', className: 'cell-nowrap' },
  { label: '操作', slot: 'actions', width: '200', fixed: 'right' }
]

const { query, list, total, loading, error, page, pageSize, load, search, reset, handlePageChange } =
  useTable(getTenantList, { keyword: '', status: '', plan: '' })

const form = reactive({
  id: '',
  name: '',
  shortName: '',
  code: '',
  contact: '',
  phone: '',
  plan: '基础版',
  status: 'active'
})

const rules = {
  name: [{ required: true, message: '请输入租户名称', trigger: 'blur' }],
  code: [
    { required: true, message: '请输入租户编码', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9-]{4,20}$/, message: '4-20 位字母、数字或短横线', trigger: 'blur' }
  ],
  contact: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  plan: [{ required: true, message: '请选择套餐', trigger: 'change' }]
}

function openCreate() {
  Object.assign(form, {
    id: '',
    name: '',
    shortName: '',
    code: '',
    contact: '',
    phone: '',
    plan: '基础版',
    status: 'active'
  })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    name: row.name,
    shortName: row.shortName,
    code: row.code,
    contact: row.contact,
    phone: row.phone,
    plan: row.plan,
    status: row.status
  })
  dialogVisible.value = true
}

async function handleSubmit(payload) {
  if (payload.id && payload.id === tenantStore.tenantId && payload.status !== 'active') {
    ElMessage.warning('不能停用当前登录租户，请先切换租户')
    return
  }
  saving.value = true
  try {
    if (payload.id) {
      await updateTenant(payload)
      ElMessage.success('租户更新成功')
      if (payload.id === tenantStore.tenantId) {
        tenantStore.loadTenants().catch(() => {})
      }
    } else {
      await createTenant({ ...payload, shortName: payload.name })
      ElMessage.success('租户创建成功')
    }
    dialogVisible.value = false
    await load()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

async function handleToggle(row) {
  const nextStatus = row.status === 'active' ? 'disabled' : 'active'
  if (row.id === tenantStore.tenantId && nextStatus === 'disabled') {
    ElMessage.warning('不能停用当前登录租户，请先切换租户')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确定${nextStatus === 'active' ? '启用' : '停用'}租户「${row.name}」吗？`,
      '状态变更',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
    await toggleTenantStatus(row.id, nextStatus)
    ElMessage.success(nextStatus === 'active' ? '租户已启用' : '租户已停用')
    tenantStore.loadTenants().catch(() => {})
    load()
  } catch {
    // 取消或接口异常
  }
}

onMounted(load)

watch(
  () => tenantStore.tenantId,
  () => search()
)
</script>

<style scoped>
.tenant-tip {
  margin-bottom: 16px;
}

.table-panel {
  padding: 18px 20px 20px;
}

.table-panel__summary {
  font-size: 17px;
  color: var(--text-muted);
}

.tenant-name {
  display: flex;
  align-items: center;
  gap: 8px;
  white-space: nowrap;
}

.tenant-name__main {
  color: var(--text-primary);
  font-weight: 500;
}

.tenant-name__code {
  padding: 2px 8px;
  font-size: 16px;
  color: var(--text-muted);
  background: var(--bg-soft);
  border-radius: 6px;
}

/* 操作列：文字按钮单行排列 */
.tenant-actions {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  white-space: nowrap;
}

.tenant-actions .el-button {
  font-size: 17px;
  font-weight: 500;
}

.tenant-actions .el-button + .el-button {
  margin-left: 0;
}
</style>
