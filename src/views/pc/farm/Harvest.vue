<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { DataAnalysis, Histogram, TrendCharts, Van, Download, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { createHarvest, getHarvestList } from '@/api/farm'
import { exportToCsv } from '@/utils/export'
import PageWrapper from '@/components/PageWrapper.vue'

const query = reactive({
  crop: '',
  plot: '',
  dateRange: []
})

const page = reactive({
  current: 1,
  size: 10
})

const exportLoading = ref(false)

const cropOptions = ['番茄', '黄瓜', '草莓', '生菜', '辣椒', '茄子']

const records = ref([])

const loadHarvests = async () => {
  try {
    const { list } = await getHarvestList({
      crop: query.crop,
      plot: query.plot,
      dateRange: query.dateRange
    })
    records.value = list
  } catch {
    records.value = []
  }
}

onMounted(loadHarvests)

const filteredRecords = computed(() => {
  return records.value.filter((item) => {
    const cropKeyword = query.crop.trim()
    const plotKeyword = query.plot.trim()
    const matchCrop = !cropKeyword || item.crop.includes(cropKeyword)
    const matchPlot = !plotKeyword || item.plot.includes(plotKeyword)
    const matchDate =
      !query.dateRange?.length ||
      (item.time.slice(0, 10) >= query.dateRange[0] && item.time.slice(0, 10) <= query.dateRange[1])

    return matchCrop && matchPlot && matchDate
  })
})

const total = computed(() => filteredRecords.value.length)
const pagedRecords = computed(() => {
  const start = (page.current - 1) * page.size
  return filteredRecords.value.slice(start, start + page.size)
})

const gradeType = (grade) => {
  const map = { A: 'success', B: 'warning', C: 'info' }
  return map[grade] || 'info'
}

const harvestStats = computed(() => {
  const list = filteredRecords.value
  const totalWeight = list.reduce((sum, item) => sum + item.weight, 0)
  const gradeARate = list.length ? Math.round((list.filter((item) => item.grade === 'A').length / list.length) * 100) : 0
  const avgWeight = list.length ? totalWeight / list.length : 0

  return [
    { title: '采收批次', value: list.length, unit: '批', icon: Van, color: '#0ea5e9', bg: 'rgba(14, 165, 233, 0.12)' },
    { title: '累计采收量', value: totalWeight.toFixed(1), unit: 'kg', icon: TrendCharts, color: '#16a34a', bg: 'rgba(22, 163, 74, 0.12)' },
    { title: 'A 级占比', value: gradeARate, unit: '%', icon: Histogram, color: '#f59e0b', bg: 'rgba(245, 158, 11, 0.12)' },
    { title: '平均单批重量', value: avgWeight.toFixed(1), unit: 'kg', icon: DataAnalysis, color: '#8b5cf6', bg: 'rgba(139, 92, 246, 0.12)' }
  ]
})

const handleSearch = () => {
  page.current = 1
}

const handleReset = () => {
  query.crop = ''
  query.plot = ''
  query.dateRange = []
  page.current = 1
}

const handleExport = () => {
  exportLoading.value = true

  setTimeout(() => {
    exportToCsv(
      '采收数据.csv',
      ['批次号', '作物', '地块', '重量(kg)', '品级', '采收人', '采收时间'],
      filteredRecords.value.map((item) => [
        item.batchNo,
        item.crop,
        item.plot,
        item.weight,
        item.grade,
        item.operator,
        item.time
      ])
    )

    exportLoading.value = false
    ElMessage.success(`导出成功，共 ${filteredRecords.value.length} 条采收记录`)
  }, 800)
}

const batchVisible = ref(false)
const batchFormRef = ref()

const batchForm = reactive({
  batchNo: '',
  crop: '',
  plot: '',
  weight: 0,
  grade: 'A',
  operator: '',
  time: ''
})

const batchRules = {
  batchNo: [{ required: true, message: '请输入批次号', trigger: 'blur' }],
  crop: [{ required: true, message: '请选择作物', trigger: 'change' }],
  plot: [{ required: true, message: '请输入地块', trigger: 'blur' }],
  weight: [
    { required: true, message: '请输入采收重量', trigger: 'blur' },
    { type: 'number', min: 0.1, message: '采收重量必须大于 0', trigger: 'blur' }
  ],
  grade: [{ required: true, message: '请选择品级', trigger: 'change' }],
  operator: [{ required: true, message: '请输入采收人', trigger: 'blur' }],
  time: [{ required: true, message: '请选择采收时间', trigger: 'change' }]
}

const openBatch = () => {
  const now = new Date()
  const pad = (value) => String(value).padStart(2, '0')
  const datePart = `${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}`

  batchForm.batchNo = `HV${datePart}${String(records.value.length + 1).padStart(3, '0')}`
  batchForm.crop = ''
  batchForm.plot = ''
  batchForm.weight = 0
  batchForm.grade = 'A'
  batchForm.operator = ''
  batchForm.time = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}`
  batchVisible.value = true
  nextTick(() => batchFormRef.value?.clearValidate())
}

const submitBatch = async () => {
  if (!batchFormRef.value) return
  const valid = await batchFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    const record = await createHarvest({
      batchNo: batchForm.batchNo,
      crop: batchForm.crop,
      plot: batchForm.plot,
      weight: Number(batchForm.weight),
      grade: batchForm.grade,
      operator: batchForm.operator,
      time: batchForm.time
    })

    records.value.unshift(record)
    batchVisible.value = false
    page.current = 1
    ElMessage.success('采收批次登记成功')
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}
</script>

<template>
  <PageWrapper title="采收管理" subtitle="采收批次、产量记录与库存入库">
    <div class="harvest-page">
    <el-row :gutter="18">
      <el-col v-for="item in harvestStats" :key="item.title" :xs="12" :sm="12" :md="6">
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
        <el-form-item label="作物">
          <el-select v-model="query.crop" placeholder="请选择作物" clearable filterable allow-create style="width: 160px">
            <el-option v-for="crop in cropOptions" :key="crop" :label="crop" :value="crop" />
          </el-select>
        </el-form-item>

        <el-form-item label="地块">
          <el-input v-model="query.plot" placeholder="请输入地块名称" clearable style="width: 200px" />
        </el-form-item>

        <el-form-item label="采收日期">
          <el-date-picker
            v-model="query.dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 280px"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="table-header">
          <span>采收记录</span>
          <div class="table-header-actions">
            <el-button type="primary" :icon="Plus" @click="openBatch">新增采收批次</el-button>
            <el-button type="success" :icon="Download" :loading="exportLoading" @click="handleExport">
              {{ exportLoading ? '导出中...' : '导出数据' }}
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="pagedRecords" border stripe>
        <el-table-column prop="batchNo" label="批次号" min-width="170" />
        <el-table-column prop="crop" label="作物" width="110" />
        <el-table-column prop="weight" label="重量（kg）" width="130" align="right">
          <template #default="{ row }">{{ row.weight.toFixed(1) }}</template>
        </el-table-column>
        <el-table-column prop="grade" label="品级" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="gradeType(row.grade)" effect="dark" round>{{ row.grade }} 级</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operator" label="采收人" width="120" />
        <el-table-column prop="time" label="采收时间" width="180" />
        <el-table-column prop="plot" label="地块" min-width="150" />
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

    <el-dialog v-model="batchVisible" title="新增采收批次" width="560px">
      <el-form ref="batchFormRef" :model="batchForm" :rules="batchRules" label-width="90px">
        <el-form-item label="批次号" prop="batchNo">
          <el-input v-model="batchForm.batchNo" placeholder="请输入批次号" />
        </el-form-item>
        <el-form-item label="作物" prop="crop">
          <el-select v-model="batchForm.crop" placeholder="请选择作物" style="width: 100%">
            <el-option v-for="crop in cropOptions" :key="crop" :label="crop" :value="crop" />
          </el-select>
        </el-form-item>
        <el-form-item label="地块" prop="plot">
          <el-input v-model="batchForm.plot" placeholder="例如：1 号温室 A 区" />
        </el-form-item>
        <el-form-item label="重量(kg)" prop="weight">
          <el-input-number v-model="batchForm.weight" :min="0.1" :precision="1" :step="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="品级" prop="grade">
          <el-radio-group v-model="batchForm.grade">
            <el-radio value="A">A 级</el-radio>
            <el-radio value="B">B 级</el-radio>
            <el-radio value="C">C 级</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="采收人" prop="operator">
          <el-input v-model="batchForm.operator" placeholder="请输入采收人" />
        </el-form-item>
        <el-form-item label="采收时间" prop="time">
          <el-date-picker
            v-model="batchForm.time"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm"
            placeholder="请选择采收时间"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="batchVisible = false">取消</el-button>
        <el-button type="primary" @click="submitBatch">确认登记</el-button>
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

.table-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.table-header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
