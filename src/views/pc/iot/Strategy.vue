<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Delete, Plus } from '@element-plus/icons-vue'
import { createStrategy, deleteStrategy, getStrategyList, updateStrategyStatus } from '@/api/iot'
import PageWrapper from '@/components/PageWrapper.vue'

const strategyFormRef = ref()

const sensorOptions = [
  { label: '空气温度', value: 'temperature' },
  { label: '空气湿度', value: 'humidity' },
  { label: '土壤湿度', value: 'soil' },
  { label: '光照强度', value: 'light' },
  { label: '二氧化碳浓度', value: 'co2' }
]

const deviceOptions = [
  { label: '温控风机', value: 'fan' },
  { label: '灌溉阀门', value: 'valve' },
  { label: '补光灯', value: 'light' },
  { label: '卷帘机', value: 'curtain' },
  { label: '水肥一体机', value: 'fertilizer' }
]

const sensorLabel = (value) => sensorOptions.find((item) => item.value === value)?.label || '-'
const deviceLabel = (value) => deviceOptions.find((item) => item.value === value)?.label || '-'

const sceneTemplates = [
  { name: '高温通风', desc: '温度 > 32℃ 时开启温控风机', config: { triggerType: 'env', sensor: 'temperature', operator: 'gt', threshold: 32, targetDevice: 'fan', action: 'on' } },
  { name: '低温保温', desc: '温度 < 12℃ 时开启卷帘机', config: { triggerType: 'env', sensor: 'temperature', operator: 'lt', threshold: 12, targetDevice: 'curtain', action: 'on' } },
  { name: '干旱灌溉', desc: '土壤湿度 < 25% 时开启灌溉阀门', config: { triggerType: 'env', sensor: 'soil', operator: 'lt', threshold: 25, targetDevice: 'valve', action: 'on' } },
  { name: '夜间补光', desc: '每天 18:00 开启补光灯', config: { triggerType: 'timer', sensor: 'temperature', operator: 'gt', threshold: 0, scheduleTime: '18:00', targetDevice: 'light', action: 'on' } }
]

const applyTemplate = (template) => {
  Object.assign(form, { name: `${template.name}策略` }, template.config)
  ElMessage.success(`已套用场景模板：${template.name}`)
}

const form = reactive({
  name: '',
  triggerType: 'env',
  sensor: 'temperature',
  operator: 'gt',
  threshold: 30,
  scheduleTime: '',
  targetDevice: 'fan',
  action: 'on'
})

const rules = {
  name: [{ required: true, message: '请输入策略名称', trigger: 'blur' }],
  sensor: [{ required: true, message: '请选择触发传感器', trigger: 'change' }],
  operator: [{ required: true, message: '请选择比较方式', trigger: 'change' }],
  threshold: [
    { required: true, message: '请输入触发阈值', trigger: 'blur' }
  ],
  scheduleTime: [{ required: true, message: '请选择定时触发时间', trigger: 'change' }],
  targetDevice: [{ required: true, message: '请选择执行设备', trigger: 'change' }],
  action: [{ required: true, message: '请选择执行动作', trigger: 'change' }]
}

const strategies = ref([])

const loadStrategies = async () => {
  try {
    const { list } = await getStrategyList()
    strategies.value = list
  } catch {
    strategies.value = []
  }
}

onMounted(loadStrategies)

const conditionText = (item) => {
  if (item.triggerType === 'timer') {
    return `每天 ${item.scheduleTime || '--:--'} 定时触发`
  }
  const symbol = item.operator === 'gt' ? '大于' : '小于'
  return `${sensorLabel(item.sensor)} ${symbol} ${item.threshold}`
}

const actionText = (item) => `${deviceLabel(item.targetDevice)} ${item.action === 'on' ? '开启' : '关闭'}`

const submitStrategy = async () => {
  if (!strategyFormRef.value) return
  const valid = await strategyFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    const record = await createStrategy({ ...form })
    strategies.value.unshift(record)
    ElMessage.success('策略保存成功')
    strategyFormRef.value.resetFields()
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const resetForm = () => {
  strategyFormRef.value.resetFields()
}

const toggleStrategy = async (item) => {
  try {
    await updateStrategyStatus({ id: item.id, enabled: item.enabled })
  } catch {
    item.enabled = !item.enabled
  }
}

const removeStrategy = async (id) => {
  try {
    await deleteStrategy(id)
    strategies.value = strategies.value.filter((item) => item.id !== id)
    ElMessage.success('策略已删除')
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}
</script>

<template>
  <PageWrapper title="智能策略" subtitle="环境阈值、自动控制与策略下发">
    <el-row :gutter="18" class="strategy-page">
    <el-col :xs="24" :md="8">
      <el-card shadow="never" class="list-card">
        <template #header>
          <div class="card-header">
            <span>已配置策略</span>
            <el-tag type="success" effect="plain" round>{{ strategies.length }} 条</el-tag>
          </div>
        </template>

        <div v-if="strategies.length" class="strategy-list">
          <div v-for="item in strategies" :key="item.id" class="strategy-item">
            <div class="strategy-item-head">
              <span class="strategy-name">{{ item.name }}</span>
              <el-tag :type="item.enabled ? 'success' : 'info'" size="small" round>
                {{ item.enabled ? '启用中' : '已停用' }}
              </el-tag>
            </div>

            <div class="strategy-rule">
              <div class="rule-row">
                <span class="rule-label">如果</span>
                <span class="rule-text">{{ conditionText(item) }}</span>
              </div>
              <div class="rule-row">
                <span class="rule-label">那么</span>
                <span class="rule-text">{{ actionText(item) }}</span>
              </div>
            </div>

            <div class="strategy-item-foot">
              <el-switch v-model="item.enabled" size="small" @change="toggleStrategy(item)" />
              <el-button link type="danger" :icon="Delete" @click="removeStrategy(item.id)">删除</el-button>
            </div>
          </div>
        </div>

        <el-empty v-else description="暂未配置任何联动策略" />
      </el-card>
    </el-col>

    <el-col :xs="24" :md="16">
      <el-card shadow="never" class="form-card">
        <template #header>新建策略</template>

        <el-form ref="strategyFormRef" :model="form" :rules="rules" label-width="110px">
          <el-form-item label="场景模板">
            <div class="template-row">
              <el-button
                v-for="item in sceneTemplates"
                :key="item.name"
                plain
                type="success"
                :title="item.desc"
                @click="applyTemplate(item)"
              >
                {{ item.name }}
              </el-button>
            </div>
          </el-form-item>

          <el-form-item label="策略名称" prop="name">
            <el-input v-model="form.name" placeholder="例如：高温自动通风" clearable />
          </el-form-item>

          <el-form-item label="触发类型" prop="triggerType">
            <el-radio-group v-model="form.triggerType">
              <el-radio value="env">环境触发</el-radio>
              <el-radio value="timer">定时触发</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item v-if="form.triggerType === 'env'" label="触发条件">
            <div class="condition-row">
              <el-form-item prop="sensor" class="condition-item">
                <el-select v-model="form.sensor" placeholder="选择传感器">
                  <el-option v-for="item in sensorOptions" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
              </el-form-item>
              <el-form-item prop="operator" class="condition-item">
                <el-select v-model="form.operator" placeholder="比较方式">
                  <el-option label="大于" value="gt" />
                  <el-option label="小于" value="lt" />
                </el-select>
              </el-form-item>
              <el-form-item prop="threshold" class="condition-item">
                <el-input-number v-model="form.threshold" :min="0" :max="9999" controls-position="right" />
              </el-form-item>
            </div>
          </el-form-item>

          <el-form-item v-else label="触发时间" prop="scheduleTime">
            <el-time-select
              v-model="form.scheduleTime"
              start="00:00"
              step="00:30"
              end="23:30"
              placeholder="请选择每天的触发时间"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="执行设备" prop="targetDevice">
            <el-select v-model="form.targetDevice" placeholder="请选择目标设备" style="width: 100%">
              <el-option v-for="item in deviceOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>

          <el-form-item label="执行动作" prop="action">
            <el-radio-group v-model="form.action">
              <el-radio value="on">开启</el-radio>
              <el-radio value="off">关闭</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <div class="form-preview">
            预览：如果<b>{{ form.triggerType === 'timer' ? `每天 ${form.scheduleTime || '--:--'}` : `${sensorLabel(form.sensor)}${form.operator === 'gt' ? '大于' : '小于'}${form.threshold}` }}</b>，
            那么<b>{{ deviceLabel(form.targetDevice) }}{{ form.action === 'on' ? '开启' : '关闭' }}</b>
          </div>

          <div class="form-actions">
            <el-button @click="resetForm">清空表单</el-button>
            <el-button type="primary" :icon="Plus" @click="submitStrategy">保存策略</el-button>
          </div>
        </div>
      </el-card>
    </el-col>
  </el-row>
  </PageWrapper>
</template>

<style scoped>
/* 左右两栏等高，底部对齐 */
.strategy-page {
  align-items: stretch;
}

.strategy-page :deep(.el-col) {
  display: flex;
}

.list-card,
.form-card {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.list-card :deep(.el-card__body),
.form-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
}

.list-card :deep(.el-card__header),
.form-card :deep(.el-card__header) {
  padding: 18px 20px;
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
}

.template-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.strategy-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  flex: 1;
  overflow-y: auto;
  padding-right: 4px;
}

.strategy-item {
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 16px;
  background: #f8fafc;
  transition: box-shadow 0.2s ease, border-color 0.2s ease;
}

.strategy-item:hover {
  border-color: #bbf7d0;
  box-shadow: 0 8px 20px rgba(15, 23, 42, 0.06);
}

.strategy-item-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.strategy-name {
  font-size: 19px;
  font-weight: 700;
  color: #1f2937;
}

.strategy-rule {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 12px;
}

.rule-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 17px;
  color: #475569;
}

.rule-label {
  flex: 0 0 auto;
  padding: 2px 8px;
  font-size: 15px;
  font-weight: 600;
  color: #15803d;
  background: #e8f8ef;
  border-radius: 6px;
}

.rule-text {
  min-width: 0;
}

.strategy-item-foot {
  margin-top: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.condition-row {
  display: grid;
  grid-template-columns: 1.2fr 1fr 1fr;
  gap: 12px;
  width: 100%;
}

.condition-item {
  margin-bottom: 0;
}

.condition-item :deep(.el-select),
.condition-item :deep(.el-input-number) {
  width: 100%;
}

.form-card :deep(.el-form-item) {
  margin-bottom: 20px;
}

.form-footer {
  margin-top: auto;
  padding-top: 16px;
  border-top: 1px dashed var(--border-light);
}

.form-preview {
  width: 100%;
  padding: 14px 18px;
  border-radius: 12px;
  background: #f0fdf4;
  color: #166534;
  font-size: 18px;
  line-height: 1.7;
}

.form-preview b {
  color: #15803d;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 14px;
}

.form-actions .el-button + .el-button {
  margin-left: 0;
}
</style>
