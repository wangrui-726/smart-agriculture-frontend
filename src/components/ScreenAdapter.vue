<template>
  <div ref="rootRef" class="screen-adapter">
    <div class="screen-adapter__stage" :style="stageStyle">
      <slot />
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'

const props = defineProps({
  width: { type: Number, default: 1920 },
  height: { type: Number, default: 1080 }
})

const rootRef = ref(null)
const scale = ref(1)
let rafId = null

const stageStyle = computed(() => ({
  width: `${props.width}px`,
  height: `${props.height}px`,
  transform: `translate(-50%, -50%) scale(${scale.value})`,
  transformOrigin: 'center center'
}))

function calcScale() {
  const viewportWidth = window.innerWidth
  const viewportHeight = window.innerHeight
  scale.value = Math.min(viewportWidth / props.width, viewportHeight / props.height)
}

function handleResize() {
  if (rafId) cancelAnimationFrame(rafId)
  rafId = requestAnimationFrame(calcScale)
}

onMounted(() => {
  calcScale()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  if (rafId) cancelAnimationFrame(rafId)
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.screen-adapter {
  position: fixed;
  inset: 0;
  overflow: hidden;
  background: var(--screen-bg);
}

.screen-adapter__stage {
  position: absolute;
  top: 50%;
  left: 50%;
}
</style>
