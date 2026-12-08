<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { createPlan, dispatchPlan, getPlanCheckins, getPlanList } from '@/api/farm'
import PageWrapper from '@/components/PageWrapper.vue'

const query = reactive({
  keyword: '',
  status: ''
})

const page = reactive({
  current: 1,
  size: 10
})

const statusOptions = ['待派发', '进行中', '已完成', '已逾期']

const orders = ref([])

const loadPlans = async () => {
  try {
    const { list } = await getPlanList()
    orders.value = list
  } catch {
    orders.value = []
  }
}

onMounted(loadPlans)

const filteredOrders = computed(() => {
  return orders.value.filter((item) => {
    const keyword = query.keyword.trim()
    const matchKeyword =
      !keyword ||
      item.orderNo.includes(keyword) ||
      item.content.includes(keyword) ||
      item.owner.includes(keyword) ||
      item.plot.includes(keyword)
    const matchStatus = !query.status || item.status === query.status
    return matchKeyword && matchStatus
  })
})

const total = computed(() => filteredOrders.value.length)
const pagedOrders = computed(() => {
  const start = (page.current - 1) * page.size
  return filteredOrders.value.slice(start, start + page.size)
})

const statusType = (status) => {
  const map = { 待派发: 'info', 进行中: 'warning', 已完成: 'success', 已逾期: 'danger' }
  return map[status] || 'info'
}

const dialogVisible = ref(false)
const orderFormRef = ref()
const orderForm = reactive({
  plot: '',
  content: '',
  owner: '',
  deadline: '',
  priority: '中'
})

const rules = {
  plot: [{ required: true, message: '请输入作业地块', trigger: 'blur' }],
  content: [{ required: true, message: '请输入工单内容', trigger: 'blur' }],
  owner: [{ required: true, message: '请选择负责人', trigger: 'change' }],
  deadline: [{ required: true, message: '请选择完成期限', trigger: 'change' }]
}

const ownerOptions = ['李阳', '张敏', '赵磊', '王芮', '刘娜', '周雨', '陈浩', '孙悦']

const openDialog = () => {
  dialogVisible.value = true
  orderFormRef.value?.clearValidate()
}

const submitOrder = async () => {
  if (!orderFormRef.value) return
  const valid = await orderFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    const record = await createPlan({
      plot: orderForm.plot,
      content: orderForm.content,
      owner: orderForm.owner,
      deadline: orderForm.deadline,
      priority: orderForm.priority
    })
    orders.value.unshift(record)
    ElMessage.success('新建工单成功')
    dialogVisible.value = false
    page.current = 1
    orderFormRef.value.resetFields()
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const handleSearch = () => {
  page.current = 1
}

const checkinDialogVisible = ref(false)
const activeOrder = ref(null)

const checkinStartPhoto = '/images/plan/checkin-start.jpg'
const checkinFinishPhoto = '/images/plan/checkin-finish.jpg'
const checkinList = ref([])

const activeCheckins = computed(() => checkinList.value)

const openCheckin = async (row) => {
  activeOrder.value = row
  checkinDialogVisible.value = true
  try {
    const { list } = await getPlanCheckins(row.id)
    checkinList.value = list
  } catch {
    checkinList.value = []
  }
}

const detailVisible = ref(false)
const activeDetail = ref(null)

// 工单详情 - 现场打卡照片（演示）：待派发无照片，进行中 1 张，其余 2 张
const detailPhotos = computed(() => {
  const order = activeDetail.value
  if (!order || order.status === '待派发') return []
  const photos = [checkinStartPhoto]
  if (order.status !== '进行中') {
    photos.push(checkinFinishPhoto)
  }
  return photos
})

const openDetail = (row) => {
  activeDetail.value = row
  detailVisible.value = true
}

const dispatchVisible = ref(false)
const dispatchFormRef = ref()
const dispatchForm = reactive({ id: null, orderNo: '', owner: '' })

const dispatchRules = {
  owner: [{ required: true, message: '请选择负责人', trigger: 'change' }]
}

const openDispatch = (row) => {
  dispatchForm.id = row.id
  dispatchForm.orderNo = row.orderNo
  dispatchForm.owner = row.owner
  dispatchVisible.value = true
  nextTick(() => dispatchFormRef.value?.clearValidate())
}

const submitDispatch = async () => {
  if (!dispatchFormRef.value) return
  const valid = await dispatchFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    const record = await dispatchPlan({ id: dispatchForm.id, owner: dispatchForm.owner })
    const target = orders.value.find((item) => item.id === dispatchForm.id)
    if (target) {
      target.owner = record.owner
      target.status = record.status
    }

    dispatchVisible.value = false
    ElMessage.success(`工单已派发给「${dispatchForm.owner}」`)
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const handleReset = () => {
  query.keyword = ''
  query.status = ''
  page.current = 1
}
</script>

<template>
  <PageWrapper title="农事计划" subtitle="种植计划、作业工单与派发跟踪">
    <div class="plans-page">
    <el-card shadow="never" class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="工单号 / 内容 / 负责人" clearable style="width: 240px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="请选择状态" clearable style="width: 160px">
            <el-option v-for="status in statusOptions" :key="status" :label="status" :value="status" />
          </el-select>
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
          <span>农事工单列表</span>
          <el-button type="primary" :icon="Plus" @click="openDialog">新建工单</el-button>
        </div>
      </template>

      <el-table :data="pagedOrders" border stripe>
        <el-table-column prop="orderNo" label="工单号" min-width="160" />
        <el-table-column prop="plot" label="地块" min-width="150" />
        <el-table-column prop="content" label="工单内容" min-width="220" show-overflow-tooltip />
        <el-table-column prop="owner" label="负责人" width="110" />
        <el-table-column prop="deadline" label="期限" width="130" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" round>{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDetail(row)">详情</el-button>
            <el-button type="warning" link @click="openDispatch(row)">派单</el-button>
            <el-button type="success" link @click="openCheckin(row)">打卡记录</el-button>
          </template>
        </el-table-column>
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

    <el-dialog v-model="dialogVisible" title="新建工单" width="600px" destroy-on-close>
      <el-form ref="orderFormRef" :model="orderForm" :rules="rules" label-width="100px">
        <el-form-item label="作业地块" prop="plot">
          <el-input v-model="orderForm.plot" placeholder="例如：1 号温室 A 区" clearable />
        </el-form-item>
        <el-form-item label="工单内容" prop="content">
          <el-input v-model="orderForm.content" type="textarea" :rows="3" placeholder="请输入具体的农事作业内容" />
        </el-form-item>
        <el-form-item label="负责人" prop="owner">
          <el-select v-model="orderForm.owner" placeholder="请选择负责人">
            <el-option v-for="name in ownerOptions" :key="name" :label="name" :value="name" />
          </el-select>
        </el-form-item>
        <el-form-item label="完成期限" prop="deadline">
          <el-date-picker
            v-model="orderForm.deadline"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择完成期限"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-radio-group v-model="orderForm.priority">
            <el-radio value="高">高</el-radio>
            <el-radio value="中">中</el-radio>
            <el-radio value="低">低</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitOrder">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="checkinDialogVisible" :title="`打卡记录 - ${activeOrder?.orderNo || ''}`" width="680px">
      <div class="checkin-list">
        <div v-for="item in activeCheckins" :key="item.id" class="checkin-item">
          <el-image
            :src="item.photo"
            :preview-src-list="[item.photo]"
            fit="cover"
            class="checkin-photo"
            preview-teleported
          />
          <div class="checkin-info">
            <div class="checkin-head">
              <span class="checkin-note">{{ item.note }}</span>
              <el-tag type="success" effect="plain" round>已打卡</el-tag>
            </div>
            <div class="checkin-meta">打卡时间：{{ item.time }}</div>
            <div class="checkin-meta">打卡人员：{{ item.owner }} · {{ item.location }}</div>
          </div>
        </div>
      </div>

      <template #footer>
        <el-button type="primary" @click="checkinDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="工单详情" width="620px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="工单号">{{ activeDetail?.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(activeDetail?.status)" round>{{ activeDetail?.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="地块">{{ activeDetail?.plot }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ activeDetail?.owner }}</el-descriptions-item>
        <el-descriptions-item label="期限">{{ activeDetail?.deadline }}</el-descriptions-item>
        <el-descriptions-item label="创建人">王芮</el-descriptions-item>
        <el-descriptions-item label="工单内容" :span="2">{{ activeDetail?.content }}</el-descriptions-item>
      </el-descriptions>

      <div class="detail-photos">
        <div class="detail-photos__title">现场打卡照片</div>
        <template v-if="detailPhotos.length">
          <div class="detail-photos__grid">
            <el-image
              v-for="(photo, index) in detailPhotos"
              :key="photo"
              :src="photo"
              :preview-src-list="detailPhotos"
              :initial-index="index"
              fit="cover"
              class="detail-photo"
              preview-teleported
            />
          </div>
          <p class="detail-photos__meta">
            {{ activeDetail?.owner }} 于 {{ activeDetail?.deadline }} 现场打卡上传，共 {{ detailPhotos.length }} 张
          </p>
        </template>
        <p v-else class="detail-photos__empty">工单待派发，暂无打卡照片</p>
      </div>

      <template #footer>
        <el-button type="primary" @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="dispatchVisible" title="工单派单" width="520px">
      <el-form ref="dispatchFormRef" :model="dispatchForm" :rules="dispatchRules" label-width="90px">
        <el-form-item label="工单号">
          <el-input v-model="dispatchForm.orderNo" disabled />
        </el-form-item>
        <el-form-item label="负责人" prop="owner">
          <el-select v-model="dispatchForm.owner" placeholder="请选择负责人" style="width: 100%">
            <el-option v-for="owner in ownerOptions" :key="owner" :label="owner" :value="owner" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dispatchVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDispatch">确认派单</el-button>
      </template>
    </el-dialog>
  </div>
  </PageWrapper>
</template>

<style scoped>
.search-card {
  margin-bottom: 16px;
}

.table-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.checkin-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.checkin-item {
  display: flex;
  gap: 16px;
  padding: 14px;
  border: 1px solid #eef2f7;
  border-radius: 12px;
  background: #f8fafc;
}

.checkin-photo {
  width: 180px;
  height: 128px;
  flex: 0 0 180px;
  border-radius: 10px;
  cursor: pointer;
}

.checkin-info {
  flex: 1;
  min-width: 0;
}

.checkin-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 8px;
}

.checkin-note {
  color: #0f172a;
  font-size: 19px;
  font-weight: 700;
}

.checkin-meta {
  margin-top: 6px;
  color: #64748b;
  font-size: 17px;
}

.detail-photos {
  margin-top: 18px;
}

.detail-photos__title {
  font-size: 17px;
  font-weight: 600;
  color: #0f172a;
  margin-bottom: 10px;
}

.detail-photos__grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.detail-photo {
  width: 100%;
  height: 150px;
  border-radius: 10px;
  cursor: pointer;
}

.detail-photos__meta {
  margin: 8px 0 0;
  font-size: 15px;
  color: #94a3b8;
}

.detail-photos__empty {
  margin: 0;
  padding: 18px;
  font-size: 16px;
  color: #94a3b8;
  background: #f8fafc;
  border: 1px dashed #e2e8f0;
  border-radius: 10px;
  text-align: center;
}
</style>
