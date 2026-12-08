<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { showToast } from 'vant'
import { addWorkLog as addWorkLogApi, getMobileTask, punchTask, uploadMobilePhoto } from '@/api/mobile'

const fileList = ref([])
const punchTime = ref('')

const workForm = reactive({
  start: '08:30',
  end: '12:00'
})

const workLogs = ref([])
const steps = ref([])

const task = ref({
  no: '',
  name: '',
  plot: '',
  owner: '',
  deadline: '',
  content: ''
})

const loadTask = async () => {
  try {
    const data = await getMobileTask()
    task.value = data.task
    steps.value = data.steps
    workLogs.value = data.workLogs
  } catch {
    task.value = { no: '', name: '', plot: '', owner: '', deadline: '', content: '' }
  }
}

onMounted(loadTask)

const parseMinutes = (text) => {
  const [hour, minute] = String(text).split(':').map(Number)
  return Number.isNaN(hour) || Number.isNaN(minute) ? null : hour * 60 + minute
}

const currentHours = computed(() => {
  const start = parseMinutes(workForm.start)
  const end = parseMinutes(workForm.end)
  if (start === null || end === null || end <= start) return 0
  return (end - start) / 60
})

const totalHours = computed(() => workLogs.value.reduce((sum, item) => sum + item.hours, 0))

const addWorkLog = async () => {
  if (currentHours.value <= 0) {
    showToast('结束时间需晚于开始时间')
    return
  }

  try {
    const record = await addWorkLogApi({
      taskNo: task.value.no,
      start: workForm.start,
      end: workForm.end
    })
    workLogs.value.unshift(record)
    showToast({ type: 'success', message: `已记录工时 ${record.hours} 小时` })
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const handlePunch = async () => {
  if (!fileList.value.length) {
    showToast('请先拍照上传执行照片')
    return
  }

  try {
    const photos = []
    for (const item of fileList.value) {
      if (item.file) {
        const uploaded = await uploadMobilePhoto(item.file)
        photos.push(uploaded.url)
      } else if (item.url || item.content) {
        photos.push(item.url || item.content)
      }
    }
    const data = await punchTask({
      taskNo: task.value.no,
      photos
    })
    punchTime.value = data.punchTime
    showToast({ type: 'success', message: '打卡成功，照片已上传' })
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}
</script>

<template>
  <div class="mobile-tasks">
    <van-nav-bar title="农事工单执行" fixed placeholder />

    <van-cell-group inset>
      <van-cell title="工单编号" :value="task.no" />
      <van-cell title="工单名称" :value="task.name" />
      <van-cell title="作业地块" :value="task.plot" />
      <van-cell title="负责人" :value="task.owner" />
      <van-cell title="完成时限" :value="task.deadline" />
      <van-cell title="工单内容" :label="task.content" />
    </van-cell-group>

    <div class="section-title">执行进度</div>
    <van-steps direction="vertical" :active="1">
      <van-step v-for="item in steps" :key="item.title">
        <h4>{{ item.title }}</h4>
        <p>{{ item.time }}</p>
      </van-step>
    </van-steps>

    <div class="section-title">工时记录</div>
    <van-cell-group inset>
      <van-field
        v-model="workForm.start"
        label="开始时间"
        placeholder="如 08:30"
        :rules="[{ pattern: /^\d{2}:\d{2}$/, message: '请输入 HH:mm 格式' }]"
      />
      <van-field
        v-model="workForm.end"
        label="结束时间"
        placeholder="如 17:30"
        :rules="[{ pattern: /^\d{2}:\d{2}$/, message: '请输入 HH:mm 格式' }]"
      />
      <van-cell title="本次工时" :value="`${currentHours} 小时`" />
      <van-cell title="累计工时" :value="`${totalHours} 小时`" />
    </van-cell-group>

    <div class="work-log-action">
      <van-button round block plain type="primary" @click="addWorkLog">记录工时</van-button>
    </div>

    <div v-if="workLogs.length" class="work-log-list">
      <div v-for="item in workLogs" :key="item.id" class="work-log-item">
        <span class="work-log-date">{{ item.date }}</span>
        <span class="work-log-time">{{ item.start }} - {{ item.end }}</span>
        <span class="work-log-hours">{{ item.hours }} 小时</span>
      </div>
    </div>

    <div class="section-title">打卡拍照</div>
    <van-cell-group inset>
      <van-cell title="执行照片" label="最多上传 3 张，请清晰体现作业结果。" />
      <div class="uploader-box">
        <van-uploader v-model="fileList" multiple :max-count="3" capture="camera" upload-text="拍照" />
      </div>
    </van-cell-group>

    <div class="punch-area">
      <van-button round block type="primary" @click="handlePunch">完成打卡</van-button>
      <div v-if="punchTime" class="punch-time">打卡时间：{{ punchTime }}</div>
    </div>
  </div>
</template>

<style scoped>
.mobile-tasks {
  min-height: calc(100vh - 64px);
  background: #f7f8fa;
}

.section-title {
  margin: 18px 18px 10px;
  color: #334155;
  font-weight: 600;
}

.uploader-box {
  padding: 0 16px 16px;
}

.work-log-action {
  padding: 0 16px;
}

.work-log-list {
  margin: 12px 16px 0;
  border-radius: 14px;
  overflow: hidden;
  background: #ffffff;
}

.work-log-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 14px;
  font-size: 13px;
  border-bottom: 1px solid #f1f5f9;
}

.work-log-item:last-child {
  border-bottom: none;
}

.work-log-date {
  color: #64748b;
}

.work-log-time {
  color: #334155;
}

.work-log-hours {
  color: var(--m-accent, #0f9d9b);
  font-weight: 600;
}

.punch-area {
  padding: 20px 16px 28px;
}

.punch-time {
  margin-top: 10px;
  text-align: center;
  color: var(--m-accent, #0f9d9b);
  font-size: 13px;
}
</style>
