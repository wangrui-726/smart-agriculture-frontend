<script setup>
import { onMounted, ref } from 'vue'
import { showImagePreview, showToast } from 'vant'
import { getMobileVideos } from '@/api/mobile'

const activeCamera = ref(0)
const playing = ref(false)

const cameras = ref([])

const snapshotImage = ref('')

const snapshots = ref([])

const loadVideos = async () => {
  try {
    const data = await getMobileVideos()
    cameras.value = data.cameras
    snapshotImage.value = data.snapshotImage
  } catch {
    cameras.value = []
  }
}

onMounted(loadVideos)

const togglePlay = () => {
  playing.value = !playing.value
  showToast(playing.value ? '视频预览已开始' : '视频预览已停止')
}

const capture = () => {
  if (!playing.value) {
    showToast('请先开始预览后再抓拍')
    return
  }

  const now = new Date()
  const pad = (value) => String(value).padStart(2, '0')

  snapshots.value.unshift({
    id: Date.now(),
    camera: cameras.value[activeCamera.value],
    time: `${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`,
    image: snapshotImage.value
  })

  showToast({ type: 'success', message: '抓拍成功，已保存到抓拍记录' })
}

const previewSnapshot = (index) => {
  showImagePreview({ images: snapshots.value.map((item) => item.image), startPosition: index })
}
</script>

<template>
  <div class="mobile-video">
    <van-nav-bar title="视频预览" fixed placeholder />

    <van-tabs v-model:active="activeCamera" sticky offset-top="46">
      <van-tab v-for="camera in cameras" :key="camera" :title="camera" />
    </van-tabs>

    <div class="player-card">
      <div class="video-placeholder" :class="{ playing }">
        <van-icon name="play-circle-o" size="58" />
        <div class="video-title">{{ cameras[activeCamera] }}</div>
        <div class="video-status">{{ playing ? '实时预览中' : '点击按钮开始预览' }}</div>
      </div>

      <div class="player-actions">
        <van-button round block :type="playing ? 'danger' : 'primary'" @click="togglePlay">
          {{ playing ? '停止预览' : '开始预览' }}
        </van-button>
        <van-button round block plain type="success" class="capture-button" @click="capture">抓拍截图</van-button>
      </div>
    </div>

    <div v-if="snapshots.length" class="snapshot-section">
      <div class="snapshot-title">抓拍记录（{{ snapshots.length }}）</div>
      <div class="snapshot-list">
        <div v-for="(item, index) in snapshots" :key="item.id" class="snapshot-item" @click="previewSnapshot(index)">
          <van-image :src="item.image" fit="cover" class="snapshot-img" />
          <div class="snapshot-time">{{ item.camera }} {{ item.time }}</div>
        </div>
      </div>
    </div>

    <van-cell-group inset>
      <van-cell title="清晰度" value="1080P" />
      <van-cell title="码流" value="主码流" />
      <van-cell title="当前状态" :value="playing ? '播放中' : '待播放'" />
    </van-cell-group>
  </div>
</template>

<style scoped>
.mobile-video {
  min-height: calc(100vh - 64px);
  background: #f7f8fa;
}

.player-card {
  margin: 12px 16px;
}

.video-placeholder {
  height: 220px;
  border-radius: 14px;
  background: #0f172a;
  color: #cbd5e1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.video-placeholder.playing {
  background: linear-gradient(135deg, #166534, #0f172a);
  color: #ffffff;
}

.video-title {
  font-size: 16px;
  font-weight: 600;
}

.video-status {
  font-size: 12px;
  opacity: 0.8;
}

.player-actions {
  margin-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.snapshot-section {
  margin: 4px 16px 12px;
}

.snapshot-title {
  margin-bottom: 10px;
  color: #334155;
  font-size: 14px;
  font-weight: 600;
}

.snapshot-list {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding-bottom: 6px;
}

.snapshot-item {
  flex: 0 0 120px;
  border-radius: 10px;
  overflow: hidden;
  background: #ffffff;
}

.snapshot-img {
  width: 120px;
  height: 76px;
  display: block;
}

.snapshot-time {
  padding: 6px 0;
  text-align: center;
  color: #64748b;
  font-size: 12px;
}
</style>
