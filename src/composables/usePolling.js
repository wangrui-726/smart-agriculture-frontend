import { onBeforeUnmount } from 'vue'

/**
 * 轮询封装：页面隐藏时暂停，可见时恢复，卸载销毁；避免多页面叠加定时器
 */
export function usePolling(task, interval = 3000) {
  let timer = null
  let active = false

  function tick() {
    if (document.hidden) return
    task()
  }

  function handleVisibility() {
    if (!active) return
    if (document.hidden) {
      if (timer) {
        clearInterval(timer)
        timer = null
      }
    } else if (!timer) {
      task()
      timer = setInterval(tick, interval)
    }
  }

  function start() {
    if (active) return
    active = true
    task()
    timer = setInterval(tick, interval)
    document.addEventListener('visibilitychange', handleVisibility)
  }

  function stop() {
    active = false
    if (timer) {
      clearInterval(timer)
      timer = null
    }
    document.removeEventListener('visibilitychange', handleVisibility)
  }

  onBeforeUnmount(stop)

  return { start, stop }
}
