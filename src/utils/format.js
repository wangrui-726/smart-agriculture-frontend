import dayjs from 'dayjs'

export function formatDate(value, pattern = 'YYYY-MM-DD') {
  if (!value) return '—'
  return dayjs(value).format(pattern)
}

export function formatDateTime(value) {
  return formatDate(value, 'YYYY-MM-DD HH:mm')
}

export function formatNumber(value, digits = 0) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) return '—'
  return Number(value).toLocaleString('zh-CN', {
    minimumFractionDigits: digits,
    maximumFractionDigits: digits
  })
}

export function relativeTime(value) {
  if (!value) return '—'
  const diff = dayjs().diff(dayjs(value), 'minute')
  if (diff < 1) return '刚刚'
  if (diff < 60) return `${diff} 分钟前`
  if (diff < 1440) return `${Math.floor(diff / 60)} 小时前`
  return `${Math.floor(diff / 1440)} 天前`
}
