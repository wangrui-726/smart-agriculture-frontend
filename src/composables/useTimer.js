import { onBeforeUnmount } from 'vue'

/**
 * 定时器安全封装：组件卸载自动清理，重复 start 会先停止旧定时器
 * 页面切到后台时暂停，回到前台后恢复，避免隐藏标签页空转
 */
export function useTimer() {
  let timer = null
  let savedCallback = null
  let savedInterval = 0
  let paused = false

  function stop() {
    if (timer) {
      clearInterval(timer)
    }
    timer = null
    paused = false
    savedCallback = null
  }

  function start(callback, interval = 3000, immediate = false) {
    stop()
    savedCallback = callback
    savedInterval = interval
    paused = false
    if (immediate) callback()
    timer = setInterval(callback, interval)
  }

  function handleVisibility() {
    if (document.hidden) {
      if (timer) {
        clearInterval(timer)
        timer = null
        paused = true
      }
    } else if (paused && savedCallback) {
      paused = false
      timer = setInterval(savedCallback, savedInterval)
    }
  }

  document.addEventListener('visibilitychange', handleVisibility)

  onBeforeUnmount(() => {
    document.removeEventListener('visibilitychange', handleVisibility)
    stop()
  })

  return { start, stop }
}
