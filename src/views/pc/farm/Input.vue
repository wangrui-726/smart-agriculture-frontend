<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Box, Plus, Refresh, Search, Warning } from '@element-plus/icons-vue'
import { getInputList, inputInbound, inputOutbound, inputStocktake } from '@/api/farm'
import PageWrapper from '@/components/PageWrapper.vue'

const query = reactive({
  keyword: '',
  category: ''
})

const page = reactive({
  current: 1,
  size: 10
})

const categoryOptions = ['种子种苗', '肥料', '农药', '农膜', '工具耗材']

const inventories = ref([])

const loadInputs = async () => {
  try {
    const { list } = await getInputList()
    inventories.value = list
  } catch {
    inventories.value = []
  }
}

onMounted(loadInputs)

const isLowStock = (row) => row.quantity <= row.warning

const filteredInventories = computed(() => {
  return inventories.value.filter((item) => {
    const keyword = query.keyword.trim()
    const matchKeyword = !keyword || item.name.includes(keyword) || item.supplier.includes(keyword)
    const matchCategory = !query.category || item.category === query.category
    return matchKeyword && matchCategory
  })
})

const total = computed(() => filteredInventories.value.length)
const pagedInventories = computed(() => {
  const start = (page.current - 1) * page.size
  return filteredInventories.value.slice(start, start + page.size)
})

const totalCategory = computed(() => new Set(inventories.value.map((item) => item.category)).size)
const warningCount = computed(() => inventories.value.filter((item) => isLowStock(item)).length)
const totalQuantity = computed(() => inventories.value.reduce((sum, item) => sum + item.quantity, 0))

const statCards = computed(() => [
  { title: '农资总类数', value: inventories.value.length, unit: '项', icon: Box, color: '#0ea5e9', bg: 'rgba(14, 165, 233, 0.12)' },
  { title: '库存预警数', value: warningCount.value, unit: '项', icon: Warning, color: '#ef4444', bg: 'rgba(239, 68, 68, 0.12)' },
  { title: '库存总量', value: totalQuantity.value, unit: '件', icon: Box, color: '#16a34a', bg: 'rgba(22, 163, 74, 0.12)' }
])

const rowClassName = ({ row }) => (isLowStock(row) ? 'low-stock-row' : '')

const dialogVisible = ref(false)
const inboundFormRef = ref()
const inboundForm = reactive({
  targetId: '',
  quantity: 10,
  operator: '王芮',
  remark: ''
})

const inboundRules = {
  targetId: [{ required: true, message: '请选择入库农资', trigger: 'change' }],
  quantity: [
    { required: true, message: '请输入入库数量', trigger: 'blur' },
    { type: 'number', min: 1, message: '入库数量必须大于 0', trigger: 'blur' }
  ],
  operator: [{ required: true, message: '请输入经办人', trigger: 'blur' }]
}

const openInbound = () => {
  dialogVisible.value = true
  inboundFormRef.value?.clearValidate()
}

const submitInbound = async () => {
  if (!inboundFormRef.value) return
  const valid = await inboundFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    const record = await inputInbound({
      id: inboundForm.targetId,
      quantity: Number(inboundForm.quantity),
      operator: inboundForm.operator,
      remark: inboundForm.remark
    })
    await loadInputs()
    ElMessage.success(`${record.name} 入库 ${inboundForm.quantity} ${record.unit}，当前库存 ${record.quantity} ${record.unit}`)

    dialogVisible.value = false
    inboundFormRef.value.resetFields()
    inboundForm.quantity = 10
    inboundForm.operator = '王芮'
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const handleSearch = () => {
  page.current = 1
}

const outboundVisible = ref(false)
const outboundFormRef = ref()
const outboundForm = reactive({
  targetId: '',
  quantity: 1,
  operator: '王芮',
  remark: ''
})

const validateOutboundQuantity = (rule, value, callback) => {
  const target = inventories.value.find((item) => item.id === outboundForm.targetId)
  if (!value || value < 1) {
    callback(new Error('出库数量必须大于 0'))
    return
  }
  if (target && value > target.quantity) {
    callback(new Error(`出库数量不能超过当前库存 ${target.quantity} ${target.unit}`))
    return
  }
  callback()
}

const outboundRules = {
  targetId: [{ required: true, message: '请选择出库农资', trigger: 'change' }],
  quantity: [{ validator: validateOutboundQuantity, trigger: 'blur' }],
  operator: [{ required: true, message: '请输入经办人', trigger: 'blur' }]
}

const openOutbound = () => {
  outboundVisible.value = true
  outboundFormRef.value?.clearValidate()
}

const submitOutbound = async () => {
  if (!outboundFormRef.value) return
  const valid = await outboundFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    const record = await inputOutbound({
      id: outboundForm.targetId,
      quantity: Number(outboundForm.quantity),
      operator: outboundForm.operator,
      remark: outboundForm.remark
    })
    await loadInputs()
    ElMessage.success(`${record.name} 出库 ${outboundForm.quantity} ${record.unit}，当前库存 ${record.quantity} ${record.unit}`)

    outboundVisible.value = false
    outboundFormRef.value.resetFields()
    outboundForm.quantity = 1
    outboundForm.operator = '王芮'
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const stocktakeVisible = ref(false)
const stocktakeRows = ref([])

const openStocktake = () => {
  stocktakeRows.value = inventories.value.map((item) => ({
    id: item.id,
    name: item.name,
    unit: item.unit,
    bookQuantity: item.quantity,
    actualQuantity: item.quantity
  }))
  stocktakeVisible.value = true
}

const stocktakeDiff = (row) => row.actualQuantity - row.bookQuantity

const submitStocktake = async () => {
  try {
    const { changed } = await inputStocktake(
      stocktakeRows.value.map((row) => ({ id: row.id, actualQuantity: row.actualQuantity }))
    )
    await loadInputs()
    stocktakeVisible.value = false
    ElMessage.success(changed ? `盘点完成，已调整 ${changed} 项农资库存` : '盘点完成，账实一致')
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const handleReset = () => {
  query.keyword = ''
  query.category = ''
  page.current = 1
}
</script>

<template>
  <PageWrapper title="农资管理" subtitle="农资库存、采购出入库与盘点">
    <div class="inputs-page">
    <el-row :gutter="18">
      <el-col v-for="item in statCards" :key="item.title" :xs="24" :sm="8">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div>
              <div class="stat-title">{{ item.title }}</div>
              <div class="stat-value">
                {{ item.value }}
                <span>{{ item.unit }}</span>
              </div>
            </div>
            <div class="stat-icon" :style="{ color: item.color, backgroundColor: item.bg }">
              <el-icon :size="28"><component :is="item.icon" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="农资名称 / 供应商" clearable style="width: 220px" />
        </el-form-item>
        <el-form-item label="类别">
          <el-select v-model="query.category" placeholder="请选择类别" clearable style="width: 160px">
            <el-option v-for="category in categoryOptions" :key="category" :label="category" :value="category" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          <el-button type="success" :icon="Plus" @click="openInbound">入库登记</el-button>
          <el-button type="primary" :icon="Plus" @click="openOutbound">出库登记</el-button>
          <el-button :icon="Box" @click="openStocktake">库存盘点</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table :data="pagedInventories" border stripe :row-class-name="rowClassName">
        <el-table-column prop="name" label="农资名称" min-width="180" />
        <el-table-column prop="category" label="类别" width="130" />
        <el-table-column label="当前库存" width="150" align="center">
          <template #default="{ row }">
            <span :class="{ 'low-stock-text': isLowStock(row) }">{{ row.quantity }} {{ row.unit }}</span>
          </template>
        </el-table-column>
        <el-table-column label="预警阈值" width="150" align="center">
          <template #default="{ row }">{{ row.warning }} {{ row.unit }}</template>
        </el-table-column>
        <el-table-column label="库存状态" width="130" align="center">
          <template #default="{ row }">
            <el-tag :type="isLowStock(row) ? 'danger' : 'success'" effect="dark" round>
              {{ isLowStock(row) ? '库存预警' : '库存充足' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="supplier" label="供应商" min-width="150" />
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page.current"
          v-model:page-size="page.size"
          :page-sizes="[5, 10, 20]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="入库登记" width="560px" destroy-on-close>
      <el-form ref="inboundFormRef" :model="inboundForm" :rules="inboundRules" label-width="100px">
        <el-form-item label="入库农资" prop="targetId">
          <el-select v-model="inboundForm.targetId" placeholder="请选择农资" filterable style="width: 100%">
            <el-option
              v-for="item in inventories"
              :key="item.id"
              :label="`${item.name}（当前 ${item.quantity} ${item.unit}）`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="入库数量" prop="quantity">
          <el-input-number v-model="inboundForm.quantity" :min="1" :max="9999" style="width: 100%" />
        </el-form-item>

        <el-form-item label="经办人" prop="operator">
          <el-input v-model="inboundForm.operator" placeholder="请输入经办人" clearable />
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="inboundForm.remark" type="textarea" :rows="3" placeholder="选填：入库批次、来源等" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitInbound">确认入库</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="outboundVisible" title="出库登记" width="560px" destroy-on-close>
      <el-form ref="outboundFormRef" :model="outboundForm" :rules="outboundRules" label-width="100px">
        <el-form-item label="出库农资" prop="targetId">
          <el-select v-model="outboundForm.targetId" placeholder="请选择农资" filterable style="width: 100%">
            <el-option
              v-for="item in inventories"
              :key="item.id"
              :label="`${item.name}（当前 ${item.quantity} ${item.unit}）`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="出库数量" prop="quantity">
          <el-input-number v-model="outboundForm.quantity" :min="1" :max="9999" style="width: 100%" />
        </el-form-item>

        <el-form-item label="经办人" prop="operator">
          <el-input v-model="outboundForm.operator" placeholder="请输入经办人" clearable />
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="outboundForm.remark" type="textarea" :rows="3" placeholder="选填：领用地块、用途等" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="outboundVisible = false">取消</el-button>
        <el-button type="warning" @click="submitOutbound">确认出库</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="stocktakeVisible" title="库存盘点" width="760px" destroy-on-close>
      <el-table :data="stocktakeRows" border stripe max-height="420">
        <el-table-column prop="name" label="农资名称" min-width="150" />
        <el-table-column label="账面库存" width="130" align="center">
          <template #default="{ row }">{{ row.bookQuantity }} {{ row.unit }}</template>
        </el-table-column>
        <el-table-column label="实盘库存" width="180" align="center">
          <template #default="{ row }">
            <el-input-number v-model="row.actualQuantity" :min="0" :max="9999" size="small" />
          </template>
        </el-table-column>
        <el-table-column label="差异" width="120" align="center">
          <template #default="{ row }">
            <span :class="{ 'stocktake-diff': stocktakeDiff(row) !== 0 }">
              {{ stocktakeDiff(row) > 0 ? `+${stocktakeDiff(row)}` : stocktakeDiff(row) }}
            </span>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="stocktakeVisible = false">取消</el-button>
        <el-button type="primary" @click="submitStocktake">提交盘点结果</el-button>
      </template>
    </el-dialog>
  </div>
  </PageWrapper>
</template>

<style scoped>
.stat-card {
  margin-bottom: 18px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.98), rgba(240, 253, 244, 0.9));
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-title {
  color: #64748b;
  font-size: 19px;
  font-weight: 600;
}

.stat-value {
  margin-top: 10px;
  font-size: 35px;
  font-weight: 800;
  color: #0f172a;
}

.stat-value span {
  font-size: 17px;
  color: #94a3b8;
  margin-left: 6px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-card {
  margin-bottom: 16px;
}

.low-stock-text {
  color: #dc2626;
  font-weight: 800;
  font-size: 21px;
}

:deep(.low-stock-row) td {
  background-color: #fef2f2 !important;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.stocktake-diff {
  color: #dc2626;
  font-weight: 700;
}
</style>
