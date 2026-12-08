<template>
  <PageWrapper title="人员管理" :subtitle="`${tenantStore.tenantName} · 园区人员档案与工时统计`">
    <template #extra>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增人员</el-button>
    </template>

    <div class="staff-page">
    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="10">
        <ChartCard
          title="本月人员工时统计"
          desc="按人员统计当月累计工时"
          :loading="chartLoading"
          :empty="!worktime.staffHours.length"
          min-height="380px"
        >
          <template #extra>
            <el-tag effect="plain" size="small">人均 {{ worktime.avgHours }} h</el-tag>
          </template>
          <EChart :option="hoursOption" height="380px" />
        </ChartCard>
      </el-col>
      <el-col :xs="24" :lg="7">
        <ChartCard
          title="工作量统计"
          desc="按地块汇总当月投入工时"
          :loading="chartLoading"
          :empty="!worktime.plotWorkload.length"
          min-height="380px"
        >
          <template #extra>
            <el-tag effect="plain" size="small">Top 6 地块</el-tag>
          </template>
          <EChart :option="workloadOption" height="380px" />
        </ChartCard>
      </el-col>
      <el-col :xs="24" :lg="7">
        <ChartCard
          title="岗位分布"
          desc="按岗位统计在册人数"
          :loading="chartLoading"
          :empty="!worktime.roles.length"
          min-height="380px"
        >
          <EChart :option="roleOption" height="380px" />
        </ChartCard>
      </el-col>
    </el-row>

    <SearchForm v-model="query" :fields="searchFields" class="mt16" @search="search" @reset="reset" />

    <div class="app-card table-panel">
      <TableToolbar show-refresh @refresh="refreshAll">
        <template #left>
          <span class="table-panel__summary">共 {{ total }} 名人员</span>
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
          <div class="staff-name">
            <el-avatar :size="28" class="staff-name__avatar">
              {{ (row.name || '农').slice(0, 1) }}
            </el-avatar>
            <span class="staff-name__main">{{ row.name }}</span>
            <span class="staff-name__sub">{{ row.staffNo }}</span>
          </div>
        </template>
        <template #monthHours="{ row }">{{ row.monthHours }} h</template>
        <template #status="{ row }">
          <StatusTag :status="row.status" :text="row.status === 'active' ? '在职' : '离职'" />
        </template>
        <template #actions="{ row }">
          <el-button type="primary" link :icon="Edit" @click="openEdit(row)">编辑</el-button>
        </template>
      </DataTable>
    </div>
    </div>

    <FormDialog
      v-model="dialogVisible"
      :title="form.id ? '编辑人员' : '新增人员'"
      :form-data="form"
      :rules="rules"
      :loading="saving"
      width="600px"
      @submit="handleSubmit"
    >
      <el-form-item label="姓名" prop="name">
        <el-input v-model="form.name" maxlength="12" placeholder="请输入姓名" />
      </el-form-item>
      <el-form-item label="工号" prop="staffNo">
        <el-input v-model="form.staffNo" maxlength="16" placeholder="如 STAFF-012" />
      </el-form-item>
      <el-form-item label="岗位" prop="role">
        <el-select v-model="form.role" style="width: 100%">
          <el-option v-for="item in roleOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="所属地块" prop="plotName">
        <el-input v-model="form.plotName" maxlength="20" placeholder="如 A 区 1 号棚" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="form.phone" maxlength="11" placeholder="请输入 11 位手机号" />
      </el-form-item>
      <el-form-item label="入职日期" prop="hireDate">
        <el-date-picker
          v-model="form.hireDate"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="请选择入职日期"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="本月工时" prop="monthHours">
        <el-input-number v-model="form.monthHours" :min="0" :max="400" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio value="active">在职</el-radio>
          <el-radio value="disabled">离职</el-radio>
        </el-radio-group>
      </el-form-item>
    </FormDialog>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Edit } from '@element-plus/icons-vue'
import { getStaffList, createStaff, updateStaff, getStaffWorktime } from '@/api/system'
import { useTenantStore } from '@/stores/tenant'
import { useTable } from '@/composables/useTable'
import PageWrapper from '@/components/PageWrapper.vue'
import SearchForm from '@/components/SearchForm.vue'
import DataTable from '@/components/DataTable.vue'
import TableToolbar from '@/components/TableToolbar.vue'
import FormDialog from '@/components/FormDialog.vue'
import StatusTag from '@/components/StatusTag.vue'
import ChartCard from '@/components/ChartCard.vue'
import EChart from '@/components/EChart.vue'

const tenantStore = useTenantStore()
const saving = ref(false)
const dialogVisible = ref(false)
const chartLoading = ref(false)
const worktime = reactive({ staffHours: [], roles: [], plotWorkload: [], avgHours: 0 })

const roleOptions = [
  '种植主管',
  '技术员',
  '农机手',
  '植保员',
  '质检员',
  '种植农户',
  '仓库管理员',
  '园区管理员',
  '基地负责人'
]

const searchFields = [
  { prop: 'keyword', label: '姓名', placeholder: '姓名 / 工号' },
  {
    prop: 'role',
    label: '岗位',
    type: 'select',
    options: roleOptions.map((item) => ({ label: item, value: item }))
  },
  {
    prop: 'status',
    label: '状态',
    type: 'select',
    options: [
      { label: '在职', value: 'active' },
      { label: '离职', value: 'disabled' }
    ]
  }
]

const columns = [
  { prop: 'name', label: '姓名', slot: 'name', minWidth: 230, className: 'cell-nowrap' },
  { prop: 'role', label: '岗位', width: '140', className: 'cell-nowrap' },
  { prop: 'plotName', label: '所属地块', minWidth: 120 },
  { prop: 'phone', label: '手机号', width: '150', className: 'cell-nowrap' },
  { prop: 'hireDate', label: '入职日期', width: '140', className: 'cell-nowrap' },
  { prop: 'monthHours', label: '本月工时', slot: 'monthHours', width: '100', align: 'right' },
  { prop: 'status', label: '状态', slot: 'status', width: '90' },
  { label: '操作', slot: 'actions', width: '100', fixed: 'right' }
]

const { query, list, total, loading, error, page, pageSize, load, search, reset, handlePageChange } =
  useTable(getStaffList, { keyword: '', role: '', status: '' })

const form = reactive({
  id: '',
  name: '',
  staffNo: '',
  role: '种植农户',
  plotName: '',
  phone: '',
  hireDate: '',
  monthHours: 0,
  status: 'active'
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  staffNo: [
    { required: true, message: '请输入工号', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9-]{4,16}$/, message: '4-16 位字母、数字或短横线', trigger: 'blur' }
  ],
  role: [{ required: true, message: '请选择岗位', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  hireDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }]
}

const hoursOption = computed(() => {
  const rows = worktime.staffHours
  if (!rows.length) return {}
  return {
    color: ['#1f6feb'],
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, textStyle: { fontSize: 14 } },
    grid: { left: 8, right: 54, top: 20, bottom: 8, containLabel: true },
    xAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#eef3f9' } },
      axisLabel: { color: '#8a99ad', fontSize: 14 }
    },
    yAxis: {
      type: 'category',
      inverse: true,
      data: rows.map((item) => item.name),
      axisLine: { lineStyle: { color: '#e4ecf5' } },
      axisTick: { show: false },
      axisLabel: { color: '#5a6b85', fontSize: 14 }
    },
    series: [
      {
        type: 'bar',
        barWidth: 18,
        itemStyle: {
          borderRadius: [0, 8, 8, 0],
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 1,
            y2: 0,
            colorStops: [
              { offset: 0, color: '#4cc9f0' },
              { offset: 1, color: '#16a75c' }
            ]
          }
        },
        data: rows.map((item) => item.hours),
        label: {
          show: true,
          position: 'right',
          color: '#5a6b85',
          fontSize: 14,
          formatter: '{c} h'
        }
      }
    ]
  }
})

const workloadOption = computed(() => {
  const rows = worktime.plotWorkload
  if (!rows.length) return {}
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, valueFormatter: (v) => `${v} h`, textStyle: { fontSize: 14 } },
    grid: { left: 8, right: 12, top: 36, bottom: 8, containLabel: true },
    xAxis: {
      type: 'category',
      data: rows.map((item) => item.name),
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#e4ecf5' } },
      axisLabel: { color: '#5a6b85', fontSize: 13, interval: 0, width: 84, overflow: 'truncate' }
    },
    yAxis: {
      type: 'value',
      name: '小时',
      nameTextStyle: { color: '#8a99ad', fontSize: 13, padding: [0, 0, 0, 8] },
      splitLine: { lineStyle: { color: '#eef3f9' } },
      axisLabel: { color: '#8a99ad', fontSize: 13 }
    },
    series: [
      {
        type: 'bar',
        barWidth: 22,
        itemStyle: {
          borderRadius: [8, 8, 0, 0],
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: '#5ec8f5' },
              { offset: 1, color: '#159a8f' }
            ]
          }
        },
        data: rows.map((item) => item.hours),
        label: { show: true, position: 'top', color: '#5a6b85', fontSize: 13 }
      }
    ]
  }
})

const roleOption = computed(() => {
  const roles = worktime.roles
  if (!roles.length) return {}
  return {
    color: ['#16a75c', '#2fb6c4', '#2f7fe0', '#7c8ff2', '#f0b03d', '#ef7d8c', '#58c79a', '#6c9fb8', '#b48ce8'],
    tooltip: { trigger: 'item', formatter: '{b}<br/>{c} 人（{d}%）', textStyle: { fontSize: 14 } },
    legend: {
      bottom: 0,
      icon: 'circle',
      itemGap: 10,
      itemWidth: 10,
      itemHeight: 10,
      textStyle: { color: '#5a6b85', fontSize: 13 }
    },
    series: [
      {
        type: 'pie',
        radius: ['42%', '68%'],
        center: ['50%', '42%'],
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 14, fontWeight: 600, color: '#16233a' } },
        data: roles
      }
    ]
  }
})

function nextStaffNo() {
  // 取当前列表最大工号 +1；mock 仍会对重复工号做二次校验
  const max = list.value.reduce((result, item) => {
    const num = Number(String(item.staffNo).replace(/\D/g, ''))
    return Number.isFinite(num) ? Math.max(result, num) : result
  }, 0)
  return `STAFF-${String(max + 1).padStart(3, '0')}`
}

function openCreate() {
  Object.assign(form, {
    id: '',
    name: '',
    staffNo: nextStaffNo(),
    role: '种植农户',
    plotName: '',
    phone: '',
    hireDate: new Date().toISOString().slice(0, 10),
    monthHours: 0,
    status: 'active'
  })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    name: row.name,
    staffNo: row.staffNo,
    role: row.role,
    plotName: row.plotName,
    phone: row.phone,
    hireDate: row.hireDate,
    monthHours: row.monthHours,
    status: row.status
  })
  dialogVisible.value = true
}

async function loadWorktime() {
  chartLoading.value = true
  try {
    const data = await getStaffWorktime()
    worktime.staffHours = data?.staffHours || []
    worktime.roles = data?.roles || []
    worktime.plotWorkload = data?.plotWorkload || []
    worktime.avgHours = data?.avgHours ?? 0
  } catch {
    worktime.staffHours = []
    worktime.roles = []
    worktime.plotWorkload = []
    worktime.avgHours = 0
  } finally {
    chartLoading.value = false
  }
}

function refreshAll() {
  load()
  loadWorktime()
}

async function handleSubmit(payload) {
  saving.value = true
  try {
    if (payload.id) {
      await updateStaff(payload)
      ElMessage.success('人员信息已更新')
    } else {
      await createStaff(payload)
      ElMessage.success('人员创建成功')
    }
    dialogVisible.value = false
    refreshAll()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

onMounted(refreshAll)

watch(
  () => tenantStore.tenantId,
  () => {
    // 切换租户后回到第 1 页，避免停留在旧租户的空页码
    search()
    loadWorktime()
  }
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

.staff-name {
  display: flex;
  align-items: center;
  gap: 8px;
  white-space: nowrap;
}

.staff-name__avatar {
  background: linear-gradient(135deg, #16a75c, #17b8c9);
  color: #fff;
  font-size: 16px;
  flex-shrink: 0;
}

.staff-name__main {
  font-size: 18px;
  font-weight: 500;
  color: var(--text-primary);
}

.staff-name__sub {
  font-size: 16px;
  color: var(--text-muted);
}
</style>
