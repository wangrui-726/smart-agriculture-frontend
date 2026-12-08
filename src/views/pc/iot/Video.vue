<template>
  <PageWrapper title="视频监控" :subtitle="`${tenantStore.tenantName} · 多画面实时预览与抓拍`">
    <template #extra>
      <div class="online-chip">
        <span class="online-chip__dot"></span>
        在线 {{ stats.online }} / {{ stats.total }} 路
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="load">刷新</el-button>
    </template>

    <SearchForm v-model="query" :fields="searchFields" @search="search" @reset="reset" />

    <EmptyState
      v-if="error"
      type="error"
      description="视频列表加载失败，请重试"
      @retry="load"
    />

    <EmptyState
      v-else-if="!loading && !list.length"
      description="当前筛选条件下暂无摄像头"
    />

    <div v-else v-loading="loading" class="video-grid">
      <div v-for="camera in list" :key="camera.id" class="app-card video-card">
        <div class="video-card__head">
          <div class="video-card__title">
            <span>{{ camera.name }}</span>
            <small>{{ camera.plotName }}</small>
          </div>
          <StatusTag :status="camera.status" />
        </div>

        <div
          class="video-screen"
          :class="{ 'is-offline': camera.status === 'offline', 'is-flash': flashId === camera.id }"
        >
          <VideoScene :scene="camera.scene" :online="camera.status === 'online'" />
          <span class="video-screen__scan"></span>
          <div v-if="camera.status === 'online'" class="video-screen__overlay">
            <span class="video-screen__rec"><i></i>REC</span>
            <span class="video-screen__time">{{ nowText }}</span>
          </div>
          <div v-else class="video-screen__offline">
            <el-icon><VideoCamera /></el-icon>
            <span>信号中断</span>
          </div>
        </div>

        <div class="video-card__meta">
          <span>{{ sceneLabel(camera.scene) }}</span>
          <span>{{ camera.resolution }}</span>
          <span>{{ camera.fps }} fps</span>
        </div>

        <div class="video-card__ops">
          <span class="video-card__storage">存储 {{ camera.storageDays }} 天</span>
          <div>
            <el-button link type="primary" :icon="FullScreen" @click="openFullscreen(camera)">
              全屏
            </el-button>
            <el-button
              link
              type="primary"
              :icon="Camera"
              :disabled="camera.status === 'offline'"
              @click="handleSnapshot(camera)"
            >
              抓拍
            </el-button>
            <el-button link type="primary" :icon="VideoPlay" @click="openPlayback(camera)">
              录像回放
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="fullscreenVisible"
      fullscreen
      destroy-on-close
      class="video-dialog"
      :title="currentCamera?.name"
    >
      <div v-if="currentCamera" class="video-fullscreen">
        <div class="video-fullscreen__screen">
          <VideoScene
            :scene="currentCamera.scene"
            :online="currentCamera.status === 'online'"
          />
          <span class="video-screen__scan"></span>
          <div v-if="currentCamera.status === 'online'" class="video-screen__overlay">
            <span class="video-screen__rec"><i></i>REC</span>
            <span class="video-screen__time">{{ nowText }}</span>
          </div>
          <div v-else class="video-screen__offline">
            <el-icon><VideoCamera /></el-icon>
            <span>信号中断</span>
          </div>
        </div>
        <div class="video-fullscreen__meta">
          <span>{{ currentCamera.plotName }}</span>
          <span>{{ sceneLabel(currentCamera.scene) }}</span>
          <span>{{ currentCamera.resolution }} · {{ currentCamera.fps }} fps</span>
          <span>上线时间 {{ currentCamera.onlineAt }}</span>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      v-model="playbackVisible"
      width="820px"
      destroy-on-close
      class="playback-dialog"
      :title="`录像回放 · ${playbackCamera?.name || ''}`"
    >
      <div v-if="playbackCamera" class="playback">
        <div class="playback__screen">
          <VideoScene :scene="playbackCamera.scene" :online="true" />
          <span class="video-screen__scan"></span>
          <div class="video-screen__overlay">
            <span class="playback__badge"><el-icon><VideoPlay /></el-icon>回放</span>
            <span class="video-screen__time">{{ playbackTimeText }}</span>
          </div>
        </div>

        <div class="playback__toolbar">
          <el-date-picker
            v-model="playbackDate"
            type="date"
            value-format="YYYY-MM-DD"
            :clearable="false"
            :disabled-date="disableFutureDate"
            style="width: 150px"
            @change="handlePlaybackDateChange"
          />
          <el-button
            circle
            :icon="playbackPlaying ? VideoPause : VideoPlay"
            @click="togglePlayback"
          />
          <el-radio-group v-model="playbackSpeed" size="small">
            <el-radio-button v-for="speed in [1, 2, 4]" :key="speed" :value="speed">
              {{ speed }}x
            </el-radio-button>
          </el-radio-group>
          <span class="playback__hint">支持最近 {{ playbackCamera.storageDays }} 天录像（演示数据）</span>
        </div>

        <div class="playback__timeline">
          <el-slider
            v-model="playbackSeconds"
            :min="0"
            :max="DAY_SECONDS"
            :step="60"
            :format-tooltip="formatSeconds"
            :marks="timelineMarks"
          />
        </div>
      </div>
      <template #footer>
        <el-button @click="playbackVisible = false">关闭</el-button>
        <el-button type="primary" :icon="Download" @click="handleDownloadClip">下载片段</el-button>
      </template>
    </el-dialog>
  </PageWrapper>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Camera, Download, FullScreen, Refresh, VideoCamera, VideoPause, VideoPlay } from '@element-plus/icons-vue'
import { getVideoList } from '@/api/iot'
import { useTenantStore } from '@/stores/tenant'
import { useTimer } from '@/composables/useTimer'
import PageWrapper from '@/components/PageWrapper.vue'
import SearchForm from '@/components/SearchForm.vue'
import StatusTag from '@/components/StatusTag.vue'
import EmptyState from '@/components/EmptyState.vue'
import VideoScene from './VideoScene.vue'

const tenantStore = useTenantStore()
const timer = useTimer()
const playbackTimer = useTimer()

const FALLBACK_SCENES = [
  { value: 'greenhouse', label: '温室大棚' },
  { value: 'seedling', label: '育苗棚' },
  { value: 'field', label: '大田' },
  { value: 'storage', label: '仓储区' },
  { value: 'gate', label: '园区大门' }
]

const loading = ref(false)
const error = ref(false)
const list = ref([])
const sceneOptions = ref(FALLBACK_SCENES)
const stats = reactive({ total: 0, online: 0, offline: 0, storageDays: 0 })

const query = reactive({ keyword: '', scene: '', status: '' })

const searchFields = computed(() => [
  { prop: 'keyword', label: '摄像头', placeholder: '名称 / 地块' },
  {
    prop: 'scene',
    label: '场景',
    type: 'select',
    options: sceneOptions.value,
    placeholder: '全部场景'
  },
  {
    prop: 'status',
    label: '状态',
    type: 'select',
    options: [
      { label: '在线', value: 'online' },
      { label: '离线', value: 'offline' }
    ],
    placeholder: '全部状态'
  }
])

const nowText = ref('')
const flashId = ref('')
const fullscreenVisible = ref(false)
const currentCamera = ref(null)

let flashTimeout = null

const pad = (value) => String(value).padStart(2, '0')

function clockText() {
  const date = new Date()
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

function sceneLabel(scene) {
  return sceneOptions.value.find((item) => item.value === scene)?.label || scene
}

async function load() {
  loading.value = true
  error.value = false
  try {
    const res = await getVideoList({ ...query })
    list.value = res.list || []
    Object.assign(stats, res.stats || { total: 0, online: 0, offline: 0, storageDays: 0 })
    if (Array.isArray(res.scenes) && res.scenes.length) {
      sceneOptions.value = res.scenes
    }
  } catch {
    error.value = true
    list.value = []
  } finally {
    loading.value = false
  }
}

function search() {
  load()
}

function reset() {
  Object.assign(query, { keyword: '', scene: '', status: '' })
  load()
}

function openFullscreen(camera) {
  if (!camera) return
  if (camera.status !== 'online') {
    ElMessage.warning('该摄像头当前离线，无法查看实时画面')
    return
  }
  currentCamera.value = camera
  fullscreenVisible.value = true
}

function handleSnapshot(camera) {
  flashId.value = camera.id
  if (flashTimeout) clearTimeout(flashTimeout)
  flashTimeout = setTimeout(() => {
    flashId.value = ''
  }, 700)
  ElMessage.success(`已抓拍「${camera.name}」画面，抓拍记录已保存（演示）`)
}

// ---------- 录像回放（演示） ----------
const DAY_SECONDS = 24 * 3600
const playbackVisible = ref(false)
const playbackCamera = ref(null)
const playbackDate = ref('')
const playbackSeconds = ref(0)
const playbackPlaying = ref(false)
const playbackSpeed = ref(1)

const timelineMarks = {
  0: '00:00',
  21600: '06:00',
  43200: '12:00',
  64800: '18:00',
  86400: '24:00'
}

const playbackTimeText = computed(
  () => `${playbackDate.value} ${formatSeconds(playbackSeconds.value)}`
)

function formatSeconds(total) {
  const value = Math.min(Math.max(total, 0), DAY_SECONDS)
  const h = Math.floor(value / 3600)
  const m = Math.floor((value % 3600) / 60)
  const s = value % 60
  return `${pad(h)}:${pad(m)}:${pad(s)}`
}

function secondsOfNow() {
  const date = new Date()
  return date.getHours() * 3600 + date.getMinutes() * 60 + date.getSeconds()
}

function disableFutureDate(date) {
  const today = new Date()
  today.setHours(23, 59, 59, 999)
  return date.getTime() > today.getTime()
}

function openPlayback(camera) {
  if (!camera) return
  playbackCamera.value = camera
  playbackDate.value = clockText().slice(0, 10)
  playbackSeconds.value = Math.max(0, secondsOfNow() - 600)
  playbackSpeed.value = 1
  playbackVisible.value = true
  startPlayback()
}

function tickPlayback() {
  playbackSeconds.value += playbackSpeed.value * 10
  if (playbackSeconds.value >= DAY_SECONDS) {
    playbackSeconds.value = DAY_SECONDS
    stopPlayback()
    ElMessage.info('已回放到当日录像末尾')
  }
}

function startPlayback() {
  playbackPlaying.value = true
  playbackTimer.start(tickPlayback, 500)
}

function stopPlayback() {
  playbackPlaying.value = false
  playbackTimer.stop()
}

function togglePlayback() {
  if (playbackPlaying.value) stopPlayback()
  else startPlayback()
}

function handlePlaybackDateChange() {
  playbackSeconds.value = 0
  ElMessage.success(`已加载 ${playbackDate.value} 的录像（演示数据）`)
}

function handleDownloadClip() {
  ElMessage.info('演示环境暂未提供真实录像下载，已生成下载任务（演示）')
}

watch(playbackVisible, (visible) => {
  if (!visible) stopPlayback()
})

onBeforeUnmount(() => {
  if (flashTimeout) clearTimeout(flashTimeout)
})

onMounted(() => {
  nowText.value = clockText()
  timer.start(() => {
    nowText.value = clockText()
  }, 1000)
  load()
})

watch(
  () => tenantStore.tenantId,
  () => {
    Object.assign(query, { keyword: '', scene: '', status: '' })
    // 切换租户时关闭全屏预览并清空画面状态，避免残留上一租户画面
    fullscreenVisible.value = false
    currentCamera.value = null
    playbackVisible.value = false
    playbackCamera.value = null
    flashId.value = ''
    if (flashTimeout) {
      clearTimeout(flashTimeout)
      flashTimeout = null
    }
    load()
  }
)
</script>

<style scoped>
.online-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 5px 12px;
  font-size: 15px;
  color: #0f8a4c;
  background: #e8f8ef;
  border: 1px solid #c4ecd7;
  border-radius: 20px;
}

.online-chip__dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #16a75c;
  animation: video-pulse 1.6s infinite;
}

@keyframes video-pulse {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0.35;
  }
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 16px;
  min-height: 160px;
}

.video-card {
  padding: 14px 16px 12px;
}

.video-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding-bottom: 10px;
}

.video-card__title {
  display: flex;
  align-items: baseline;
  gap: 8px;
  min-width: 0;
}

.video-card__title span {
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.video-card__title small {
  font-size: 15px;
  color: var(--text-muted);
  white-space: nowrap;
}

.video-screen {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 9;
  overflow: hidden;
  background: #1c2733;
  border-radius: 8px;
}

.video-screen.is-offline {
  filter: grayscale(0.7);
}

.video-screen.is-flash::after {
  content: '';
  position: absolute;
  inset: 0;
  background: #ffffff;
  animation: snapshot-flash 0.7s ease-out;
  z-index: 3;
}

@keyframes snapshot-flash {
  0% {
    opacity: 0.92;
  }
  100% {
    opacity: 0;
  }
}

.video-screen__scan {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0) 0%,
    rgba(255, 255, 255, 0.08) 48%,
    rgba(255, 255, 255, 0.16) 50%,
    rgba(255, 255, 255, 0.08) 52%,
    rgba(255, 255, 255, 0) 100%
  );
  background-size: 100% 220%;
  animation: scan-move 7s linear infinite;
  pointer-events: none;
  z-index: 1;
}

@keyframes scan-move {
  0% {
    background-position: 0 -120%;
  }
  100% {
    background-position: 0 120%;
  }
}

.video-screen__overlay {
  position: absolute;
  inset: 0;
  padding: 8px 10px;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  z-index: 2;
  pointer-events: none;
}

.video-screen__rec {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 2px 8px;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 1px;
  color: #ffffff;
  background: rgba(0, 0, 0, 0.45);
  border-radius: 10px;
}

.video-screen__rec i {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #ff4d4f;
  animation: rec-blink 1.2s infinite;
}

@keyframes rec-blink {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0.2;
  }
}

.video-screen__time {
  padding: 2px 8px;
  font-size: 14px;
  color: #ffffff;
  background: rgba(0, 0, 0, 0.45);
  border-radius: 4px;
}

.video-screen__offline {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 15px;
  color: #e4ecf5;
  letter-spacing: 2px;
  z-index: 2;
}

.video-screen__offline .el-icon {
  font-size: 29px;
  color: #8a99ad;
}

.video-card__meta {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 2px 0;
  font-size: 15px;
  color: var(--text-muted);
}

.video-card__ops {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  flex-wrap: nowrap;
  padding-top: 6px;
  border-top: 1px dashed var(--border-light);
  margin-top: 8px;
}

/* 三个操作按钮保持单行紧凑排列，不再竖着堆叠 */
.video-card__ops > div {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.video-card__ops :deep(.el-button) {
  margin-left: 0;
  padding: 2px 4px;
  font-size: 16px;
}

.video-card__storage {
  font-size: 15px;
  color: var(--text-muted);
  white-space: nowrap;
  flex-shrink: 0;
}

.video-fullscreen {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 0 4px 8px;
}

.video-fullscreen__screen {
  position: relative;
  flex: 1;
  overflow: hidden;
  background: #101820;
  border-radius: 10px;
  min-height: 0;
}

.video-fullscreen__meta {
  display: flex;
  align-items: center;
  gap: 18px;
  flex-wrap: wrap;
  font-size: 16px;
  color: var(--text-muted);
}

.playback__screen {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 9;
  overflow: hidden;
  background: #101820;
  border-radius: 10px;
}

.playback__badge {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 2px 8px;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 1px;
  color: #ffffff;
  background: rgba(31, 111, 235, 0.75);
  border-radius: 10px;
}

.playback__toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  padding-top: 14px;
}

.playback__hint {
  font-size: 15px;
  color: var(--text-muted);
}

.playback__timeline {
  padding: 6px 10px 0;
}

@media (max-width: 768px) {
  .video-grid {
    grid-template-columns: 1fr;
  }
}
</style>
