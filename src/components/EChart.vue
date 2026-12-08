<template>
  <div ref="containerRef" class="echart" :style="{ height }"></div>
</template>

<script setup>
import { nextTick, onMounted, ref, watch } from 'vue'
import { useEChart } from '@/composables/useEChart'

const props = defineProps({
  option: { type: Object, default: () => ({}) },
  height: { type: String, default: '300px' },
  loading: Boolean
})

const containerRef = ref(null)
const chartApi = useEChart(containerRef)

function render() {
  if (!containerRef.value) return
  chartApi.setOption(props.option || {})
  if (props.loading) chartApi.showLoading()
  else chartApi.hideLoading()
}

onMounted(() => {
  nextTick(render)
})

watch(
  () => props.option,
  () => render(),
  { deep: true }
)

watch(
  () => props.loading,
  (value) => {
    if (value) chartApi.showLoading()
    else chartApi.hideLoading()
  }
)
</script>

<style scoped>
.echart {
  width: 100%;
}
</style>
