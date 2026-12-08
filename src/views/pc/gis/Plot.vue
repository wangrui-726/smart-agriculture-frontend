<template>
  <PageWrapper title="地块档案管理" :subtitle="`${tenantStore.tenantName} · 地块档案与多边形边界绘制`">
    <template #extra>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增地块</el-button>
    </template>

    <SearchForm v-model="query" :fields="searchFields" @search="search" @reset="reset" />

    <div class="app-card table-panel">
      <TableToolbar show-refresh @refresh="load">
        <template #left>
          <span class="table-panel__summary">共 {{ total }} 个地块</span>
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
        <template #area="{ row }">{{ row.area }} 亩</template>
        <template #status="{ row }">
          <StatusTag :status="statusTag[row.status]" :text="statusText[row.status]" />
        </template>
        <template #points="{ row }">{{ row.points.length }} 个顶点</template>
        <template #actions="{ row }">
          <div class="plot-actions">
            <el-button type="primary" link :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </div>
        </template>
      </DataTable>
    </div>

    <FormDialog
      v-model="dialogVisible"
      :title="form.id ? '编辑地块档案' : '新增地块档案'"
      :form-data="form"
      :rules="rules"
      :loading="saving"
      width="860px"
      @submit="handleSubmit"
    >
      <el-row :gutter="20">
        <el-col :xs="24" :lg="10">
          <el-form-item label="地块名称" prop="name">
            <el-input v-model="form.name" maxlength="30" placeholder="如 A 区 1 号棚" />
          </el-form-item>
          <el-form-item label="作物" prop="crop">
            <el-select v-model="form.crop" style="width: 100%" placeholder="请选择作物">
              <el-option v-for="item in cropOptions" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
          <el-form-item label="地块状态" prop="status">
            <el-radio-group v-model="form.status">
              <el-radio value="normal">正常</el-radio>
              <el-radio value="warning">预警</el-radio>
              <el-radio value="fallow">休耕</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="负责人" prop="owner">
            <el-input v-model="form.owner" maxlength="20" placeholder="请输入负责人" />
          </el-form-item>
          <el-form-item label="土壤类型" prop="soil">
            <el-select v-model="form.soil" style="width: 100%">
              <el-option v-for="item in soilOptions" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
          <el-form-item label="定植日期" prop="plantedAt">
            <el-date-picker
              v-model="form.plantedAt"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="请选择定植日期"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="预计产量" prop="yield">
            <el-input-number v-model="form.yield" :min="0" :max="999" :precision="1" style="width: 160px" />
            <span class="form-unit">吨</span>
          </el-form-item>
        </el-col>

        <el-col :xs="24" :lg="14">
          <el-form-item prop="points" class="drawing-item">
            <div class="drawing-panel">
              <div class="drawing-panel__head">
                <span>点击地图添加边界顶点</span>
                <div class="drawing-panel__actions">
                  <el-button size="small" :icon="RefreshLeft" @click="resetPoints">重置</el-button>
                  <el-button
                    size="small"
                    :icon="Delete"
                    :disabled="!form.points.length"
                    @click="undoPoint"
                  >
                    撤销
                  </el-button>
                </div>
              </div>
              <svg
                ref="drawRef"
                class="drawing-svg"
                viewBox="0 0 100 100"
                preserveAspectRatio="none"
                @click="handleDrawClick"
              >
                <defs>
                  <pattern id="draw-grid" width="5" height="5" patternUnits="userSpaceOnUse">
                    <path d="M 5 0 L 0 0 0 5" fill="none" stroke="#dfe8f2" stroke-width="0.4" />
                  </pattern>
                </defs>
                <rect x="0" y="0" width="100" height="100" fill="url(#draw-grid)" />
                <g class="drawing-context">
                  <polygon
                    v-for="plot in contextPlots"
                    :key="plot.id"
                    :points="toPointsAttr(plot.points)"
                    :stroke="plot.id === form.id ? '#f59e0b' : '#c7d5e6'"
                    :stroke-width="plot.id === form.id ? 1.2 : 0.6"
                    fill="none"
                  />
                </g>
                <polygon
                  v-if="form.points.length >= 2"
                  :points="toPointsAttr(form.points)"
                  fill="rgba(31, 111, 235, 0.18)"
                  stroke="#1f6feb"
                  stroke-width="1"
                />
                <circle
                  v-for="(point, index) in form.points"
                  :key="index"
                  :cx="point[0]"
                  :cy="point[1]"
                  r="1.4"
                  fill="#1f6feb"
                  stroke="#ffffff"
                  stroke-width="0.4"
                />
                <text
                  v-for="(point, index) in form.points"
                  :key="`label-${index}`"
                  :x="point[0]"
                  :y="point[1] - 2.2"
                  text-anchor="middle"
                  class="drawing-point-label"
                >
                  {{ index + 1 }}
                </text>
              </svg>
              <div class="drawing-panel__meta">
                <span>顶点：{{ form.points.length }} 个</span>
                <span>面积：{{ drawArea }} 亩</span>
                <span v-if="form.points.length < 3" class="drawing-panel__hint">
                  至少需要绘制 3 个顶点
                </span>
              </div>
            </div>
          </el-form-item>
        </el-col>
      </el-row>
    </FormDialog>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, RefreshLeft } from '@element-plus/icons-vue'
import { getGisOverview, getPlotList, createPlot, updatePlot, deletePlot } from '@/api/gis'
import { useTenantStore } from '@/stores/tenant'
import { useTable } from '@/composables/useTable'
import { toPointsAttr, areaInMu, isPolygonValid } from '@/utils/gis'
import PageWrapper from '@/components/PageWrapper.vue'
import SearchForm from '@/components/SearchForm.vue'
import DataTable from '@/components/DataTable.vue'
import TableToolbar from '@/components/TableToolbar.vue'
import FormDialog from '@/components/FormDialog.vue'
import StatusTag from '@/components/StatusTag.vue'

const tenantStore = useTenantStore()

const cropOptions = ['番茄', '黄瓜', '草莓', '生菜', '辣椒', '水稻', '小麦', '菠菜']
const soilOptions = ['壤土', '沙壤土', '黏壤土', '水稻土', '基质土']
const statusText = { normal: '正常', warning: '预警', fallow: '休耕' }
const statusTag = { normal: 'normal', warning: 'warning', fallow: 'low' }

const searchFields = [
  { prop: 'keyword', label: '关键词', placeholder: '地块名称 / 负责人' },
  {
    prop: 'crop',
    label: '作物',
    type: 'select',
    options: cropOptions.map((item) => ({ label: item, value: item })),
    placeholder: '全部作物'
  },
  {
    prop: 'status',
    label: '状态',
    type: 'select',
    options: [
      { label: '正常', value: 'normal' },
      { label: '预警', value: 'warning' },
      { label: '休耕', value: 'fallow' }
    ],
    placeholder: '全部状态'
  }
]

const columns = [
  { prop: 'name', label: '地块名称', minWidth: 140 },
  { prop: 'crop', label: '作物', width: '90' },
  { prop: 'area', label: '面积', slot: 'area', width: '100' },
  { prop: 'status', label: '状态', slot: 'status', width: '90' },
  { prop: 'owner', label: '负责人', width: '100' },
  { prop: 'soil', label: '土壤', width: '100' },
  { prop: 'plantedAt', label: '定植日期', width: '150', className: 'cell-nowrap' },
  { prop: 'points', label: '边界', slot: 'points', width: '100' },
  { prop: 'updatedAt', label: '更新时间', minWidth: 140 },
  { label: '操作', slot: 'actions', width: '200', fixed: 'right' }
]

const { query, list, total, loading, error, page, pageSize, load, search, reset, handlePageChange } =
  useTable(getPlotList, { keyword: '', crop: '', status: '' })

const dialogVisible = ref(false)
const saving = ref(false)
const drawRef = ref(null)
const contextPlots = ref([])
const originalPoints = ref([])

const form = reactive({
  id: '',
  name: '',
  crop: '番茄',
  status: 'normal',
  owner: '',
  soil: '壤土',
  plantedAt: '',
  yield: 0,
  points: []
})

const rules = {
  name: [
    { required: true, message: '请输入地块名称', trigger: 'blur' },
    { min: 2, max: 30, message: '名称长度为 2—30 个字符', trigger: 'blur' }
  ],
  crop: [{ required: true, message: '请选择作物', trigger: 'change' }],
  status: [{ required: true, message: '请选择地块状态', trigger: 'change' }],
  owner: [{ required: true, message: '请输入负责人', trigger: 'blur' }],
  points: [
    {
      required: true,
      trigger: 'change',
      validator: (rule, value, callback) => {
        if (isPolygonValid(value)) callback()
        else callback(new Error('请在地图上绘制至少 3 个顶点，形成有效多边形'))
      }
    }
  ]
}

const drawArea = computed(() => areaInMu(form.points))

async function loadContextPlots() {
  try {
    const res = await getGisOverview()
    contextPlots.value = res.plots || []
  } catch {
    contextPlots.value = []
  }
}

function openCreate() {
  Object.assign(form, {
    id: '',
    name: '',
    crop: '番茄',
    status: 'normal',
    owner: '',
    soil: '壤土',
    plantedAt: '',
    yield: 0,
    points: []
  })
  originalPoints.value = []
  dialogVisible.value = true
  loadContextPlots()
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    name: row.name,
    crop: row.crop,
    status: row.status,
    owner: row.owner,
    soil: row.soil,
    plantedAt: row.plantedAt,
    yield: row.yield,
    points: row.points.map((point) => [...point])
  })
  originalPoints.value = row.points.map((point) => [...point])
  dialogVisible.value = true
  loadContextPlots()
}

function handleDrawClick(event) {
  const rect = event.currentTarget.getBoundingClientRect()
  const x = Number(Math.min(Math.max(((event.clientX - rect.left) / rect.width) * 100, 0), 100).toFixed(1))
  const y = Number(Math.min(Math.max(((event.clientY - rect.top) / rect.height) * 100, 0), 100).toFixed(1))
  form.points.push([x, y])
}

function undoPoint() {
  form.points.pop()
}

function resetPoints() {
  form.points = originalPoints.value.map((point) => [...point])
}

async function handleSubmit(payload) {
  saving.value = true
  try {
    if (payload.id) {
      await updatePlot(payload)
      ElMessage.success('地块档案更新成功')
    } else {
      await createPlot(payload)
      ElMessage.success('地块档案创建成功')
    }
    dialogVisible.value = false
    if (payload.id) {
      await load()
    } else {
      // 新增后回到第 1 页，避免新记录落在其他页码看不到
      await search()
    }
    loadContextPlots()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除地块「${row.name}」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deletePlot(row.id)
    ElMessage.success('地块档案已删除')
    // 删除的是当前页最后一条时回退一页，避免停留在空白页
    if (list.value.length === 1 && page.value > 1) {
      page.value -= 1
    }
    load()
    loadContextPlots()
  } catch {
    // 取消删除或接口异常
  }
}

onMounted(() => {
  load()
  loadContextPlots()
})

watch(
  () => tenantStore.tenantId,
  () => {
    search()
    loadContextPlots()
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

/* 操作按钮：与其他列表保持一致的文字按钮，单行排列 */
.plot-actions {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  white-space: nowrap;
}

.plot-actions .el-button {
  font-size: 17px;
  font-weight: 500;
}

.plot-actions .el-button + .el-button {
  margin-left: 0;
}

.form-unit {
  margin-left: 8px;
  font-size: 15px;
  color: var(--text-muted);
}

.drawing-item {
  margin-bottom: 0;
}

.drawing-item :deep(.el-form-item__content) {
  display: block;
}

.drawing-panel {
  width: 100%;
  overflow: hidden;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
}

.drawing-panel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 8px 10px;
  font-size: 15px;
  color: var(--text-muted);
  background: var(--bg-soft);
  border-bottom: 1px solid var(--border-light);
}

.drawing-svg {
  display: block;
  width: 100%;
  height: 300px;
  background: #f8fbf6;
  cursor: crosshair;
}

.drawing-point-label {
  font-size: 5.6px;
  fill: #1f6feb;
  font-weight: 600;
}

.drawing-panel__meta {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 8px 10px;
  font-size: 15px;
  color: var(--text-muted);
  background: var(--bg-soft);
  border-top: 1px solid var(--border-light);
}

.drawing-panel__hint {
  color: #b06f00;
}

@media (max-width: 992px) {
  .drawing-svg {
    height: 260px;
  }
}
</style>
