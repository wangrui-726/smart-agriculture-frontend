import { onBeforeUnmount } from 'vue'
import echarts from '@/utils/echarts'

export function useEChart(elementRef) {
  let chart = null
  let observer = null

  function init() {
    if (chart || !elementRef.value) return chart
    chart = echarts.init(elementRef.value)
    if (typeof ResizeObserver !== 'undefined') {
      observer = new ResizeObserver(() => {
        chart?.resize()
      })
      observer.observe(elementRef.value)
    }
    return chart
  }

  function setOption(option, notMerge = true) {
    if (!chart) init()
    chart?.setOption(option || {}, notMerge)
  }

  function resize() {
    chart?.resize()
  }

  function showLoading() {
    chart?.showLoading({ text: '加载中…', color: '#16a75c', textColor: '#5a6b85' })
  }

  function hideLoading() {
    chart?.hideLoading()
  }

  function dispose() {
    observer?.disconnect()
    observer = null
    chart?.dispose()
    chart = null
  }

  onBeforeUnmount(dispose)

  return { init, setOption, resize, showLoading, hideLoading, dispose, getChart: () => chart }
}
