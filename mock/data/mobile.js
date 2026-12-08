// 移动端演示数据：工作台、环境、视频、工单、地块、设备控制、个人中心
import { alertList } from '../../src/mock/alerts'

const now = new Date()
const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`

export const mobileStats = [
  { label: '在线设备', value: '126 台' },
  { label: '今日告警', value: `${alertList.filter((item) => item.time.slice(0, 10) === today).length} 条` },
  { label: '待办工单', value: '12 个' },
  { label: '今日采收', value: '2,380 kg' }
]

export const mobileTodos = [
  { id: 1, title: '10:30 前完成番茄整枝工单复核', label: '负责人：李阳' },
  { id: 2, title: '2 号温室灌溉阀门离线排查', label: '优先级：高' },
  { id: 3, title: '上传今日采收品级照片', label: '负责人：王芮' }
]

export const mobileEnvMetrics = [
  { name: '空气温度', value: 24.6, precision: 1, unit: '℃', status: '正常', type: 'success' },
  { name: '空气湿度', value: 61.8, precision: 1, unit: '%RH', status: '正常', type: 'success' },
  { name: '土壤温度', value: 19.8, precision: 1, unit: '℃', status: '正常', type: 'success' },
  { name: '土壤湿度', value: 42.5, precision: 1, unit: '%', status: '偏低', type: 'warning' },
  { name: '光照强度', value: 38.6, precision: 1, unit: 'klux', status: '正常', type: 'success' },
  { name: 'CO₂ 浓度', value: 986, precision: 0, unit: 'ppm', status: '偏高', type: 'danger' },
  { name: '大气压力', value: 101.3, precision: 1, unit: 'kPa', status: '正常', type: 'success' },
  { name: '风速', value: 2.4, precision: 1, unit: 'm/s', status: '正常', type: 'success' },
  { name: '水体温度', value: 20.4, precision: 1, unit: '℃', status: '正常', type: 'success' },
  { name: '水体 pH', value: 6.8, precision: 1, unit: '', status: '正常', type: 'success' },
  { name: '水体 EC', value: 1.62, precision: 2, unit: 'mS/cm', status: '正常', type: 'success' }
]

export const mobileCameras = ['1 号温室全景', '育苗区通道', '水肥泵房']

export const mobileTask = {
  no: 'WO20261103002',
  name: '番茄整枝打杈',
  plot: '1 号温室',
  owner: '李阳',
  deadline: '2026-11-05 18:00',
  content: '摘除病弱侧枝，保留健壮结果枝，完成后拍照上传。'
}

export const mobileTaskSteps = [
  { title: '工单已派发', time: '2026-11-03 08:30' },
  { title: '现场作业中', time: '2026-11-03 09:00' },
  { title: '完成验收', time: '待执行' }
]

export const mobileWorkLogs = [
  { id: 1, date: '2026-11-03', start: '08:30', end: '12:00', hours: 3.5 }
]

export const mobileParcels = [
  { id: 1, name: '1 号温室', area: '2.5 亩', crop: '番茄', soil: '壤土', manager: '李阳', irrigation: '滴灌', status: '生产中' },
  { id: 2, name: '2 号温室', area: '2.0 亩', crop: '黄瓜', soil: '沙壤土', manager: '张敏', irrigation: '滴灌', status: '生产中' },
  { id: 3, name: '3 号温室', area: '1.8 亩', crop: '草莓', soil: '基质栽培', manager: '赵磊', irrigation: '微喷', status: '休耕' },
  { id: 4, name: '育苗区', area: '0.8 亩', crop: '生菜', soil: '育苗基质', manager: '王芮', irrigation: '潮汐灌溉', status: '育苗中' }
]

export const mobileParcelEnv = {
  1: [
    { name: '空气温度', value: '24.6', unit: '℃' },
    { name: '空气湿度', value: '61.8', unit: '%RH' },
    { name: '土壤湿度', value: '42.5', unit: '%' },
    { name: '光照强度', value: '38.6', unit: 'klux' }
  ],
  2: [
    { name: '空气温度', value: '23.8', unit: '℃' },
    { name: '空气湿度', value: '65.2', unit: '%RH' },
    { name: '土壤湿度', value: '48.3', unit: '%' },
    { name: '光照强度', value: '35.2', unit: 'klux' }
  ],
  3: [
    { name: '空气温度', value: '22.4', unit: '℃' },
    { name: '空气湿度', value: '68.5', unit: '%RH' },
    { name: '土壤湿度', value: '51.2', unit: '%' },
    { name: '光照强度', value: '31.6', unit: 'klux' }
  ],
  4: [
    { name: '空气温度', value: '25.1', unit: '℃' },
    { name: '空气湿度', value: '70.4', unit: '%RH' },
    { name: '土壤湿度', value: '56.8', unit: '%' },
    { name: '光照强度', value: '42.3', unit: 'klux' }
  ]
}

export const mobileControlDevices = [
  { id: 1, name: '1 号温室温控风机', location: '1 号温室', status: 'online', running: true },
  { id: 2, name: '2 号温室灌溉阀门', location: '2 号温室', status: 'offline', running: false },
  { id: 3, name: '育苗区补光灯 A', location: '育苗区', status: 'online', running: false },
  { id: 4, name: '水肥一体机 1 号', location: '水肥泵房', status: 'online', running: true },
  { id: 5, name: '3 号温室卷帘机', location: '3 号温室', status: 'online', running: false }
]

export const mobileProfileSummary = {
  workorder: '12 个待办',
  alert: '3 条待处理',
  harvest: '本月 26 批'
}

export { alertList }
