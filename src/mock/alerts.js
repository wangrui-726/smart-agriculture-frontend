// 告警演示数据：时间按当前时刻动态生成，PC 工作台、移动端与告警接口共用同一份数据
const pad = (value) => String(value).padStart(2, '0')

const formatTime = (date) =>
  `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`

const hoursAgo = (hours) => formatTime(new Date(Date.now() - hours * 60 * 60 * 1000))

export const alertList = [
  { id: 1, time: hoursAgo(1), device: '3号温湿度传感器', plot: '3 号棚', content: '棚内温度达到 35.2℃，超过阈值 30℃', level: '严重', status: '未处理', type: '温度异常' },
  { id: 2, time: hoursAgo(3), device: '2号土壤湿度传感器', plot: '2 号棚', content: '土壤湿度低于 25%，需要及时灌溉', level: '警告', status: '处理中', type: '湿度异常' },
  { id: 3, time: hoursAgo(6), device: '1号虫情测报灯', plot: '育苗棚', content: '设备离线超过 30 分钟', level: '警告', status: '未处理', type: '设备离线' },
  { id: 4, time: hoursAgo(8), device: '5号温湿度传感器', plot: '育苗棚', content: '育苗棚湿度低于 48%，请检查通风与灌溉', level: '警告', status: '未处理', type: '湿度异常' },
  { id: 5, time: hoursAgo(9), device: '1号温湿度传感器', plot: '1 号棚', content: '棚内温度 33.8℃ 接近阈值，已联动风机降温', level: '警告', status: '处理中', type: '温度异常' },
  { id: 6, time: hoursAgo(12), device: '3号虫情测报灯', plot: '3 号棚', content: '设备离线超过 45 分钟', level: '警告', status: '处理中', type: '设备离线' },
  { id: 7, time: hoursAgo(14), device: '4号温湿度传感器', plot: '2 号棚', content: '午间棚温短时冲高至 34.1℃', level: '警告', status: '已处理', type: '温度异常' },
  { id: 8, time: hoursAgo(18), device: '6号土壤湿度传感器', plot: '试验田', content: '土壤湿度 27%，灌溉后恢复正常', level: '提示', status: '已处理', type: '湿度异常' },
  { id: 9, time: hoursAgo(20), device: '4号水肥一体机', plot: '水肥泵房', content: '肥料余量低于安全库存', level: '提示', status: '已处理', type: '库存预警' },
  { id: 10, time: hoursAgo(26), device: '2号温湿度传感器', plot: '2 号棚', content: '棚内温度达到 35.6℃，超过阈值 30℃', level: '严重', status: '已处理', type: '温度异常' },
  { id: 11, time: hoursAgo(28), device: '2号土壤湿度传感器', plot: '2 号棚', content: '土壤湿度低于 26%，已提醒灌溉', level: '警告', status: '已处理', type: '湿度异常' },
  { id: 12, time: hoursAgo(30), device: '2号视频监控', plot: '育苗棚', content: '画面出现遮挡，请检查镜头', level: '提示', status: '已处理', type: '其他' },
  { id: 13, time: hoursAgo(32), device: '3号温湿度传感器', plot: '3 号棚', content: '夜间棚温骤降 5.8℃，请注意保温', level: '警告', status: '已处理', type: '温度异常' },
  { id: 14, time: hoursAgo(36), device: '2号视频监控', plot: '育苗棚', content: '设备离线 20 分钟后自动恢复', level: '提示', status: '已处理', type: '设备离线' },
  { id: 15, time: hoursAgo(40), device: '1号农资仓库', plot: '仓储区', content: '复合肥库存低于安全值 20%', level: '提示', status: '未处理', type: '库存预警' },
  { id: 16, time: hoursAgo(45), device: '5号温湿度传感器', plot: '育苗棚', content: '棚内温度短时升至 32.4℃', level: '提示', status: '已处理', type: '温度异常' },
  { id: 17, time: hoursAgo(50), device: '4号土壤湿度传感器', plot: '试验田', content: '土壤湿度低于 25%，需要及时灌溉', level: '警告', status: '已处理', type: '湿度异常' },
  { id: 18, time: hoursAgo(52), device: '6号温湿度传感器', plot: '试验田', content: '棚内温度 33.2℃，请加强通风', level: '警告', status: '已处理', type: '温度异常' },
  { id: 19, time: hoursAgo(60), device: '4号水肥一体机', plot: '水肥泵房', content: '控制器离线 35 分钟', level: '警告', status: '已处理', type: '设备离线' },
  { id: 20, time: hoursAgo(68), device: '7号温湿度传感器', plot: '试验田', content: '棚内温度 31.9℃，接近阈值', level: '提示', status: '已处理', type: '温度异常' }
]

export const todayAlertCount = () => {
  const today = formatTime(new Date()).slice(0, 10)
  return alertList.filter((item) => item.time.startsWith(today)).length
}

export const alertTypeStats = () => {
  const counts = new Map()
  alertList.forEach((item) => counts.set(item.type, (counts.get(item.type) || 0) + 1))
  return [...counts].map(([name, value]) => ({ name, value }))
}
