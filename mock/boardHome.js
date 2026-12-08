import { ok } from './_utils'
import { alertList, alertTypeStats } from '../src/mock/alerts'

const homeTodos = [
  { id: 1, title: '1 号温室番茄整枝打杈', time: '今天 18:00 前', owner: '李阳', level: '紧急' },
  { id: 2, title: '3 号温室水肥一体机补水', time: '今天 20:00 前', owner: '王芮', level: '普通' },
  { id: 3, title: '2 号地块病虫害巡棚', time: '明天 09:00', owner: '周雨', level: '普通' },
  { id: 4, title: '5 号温室棚膜清洁除尘', time: '11 月 11 日', owner: '孙悦', level: '普通' },
  { id: 5, title: '4 号温室土壤墒情复测', time: '11 月 12 日', owner: '陈晨', level: '普通' }
]

const trend = {
  categories: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '24:00'],
  temperature: [18.5, 17.8, 21.6, 28.4, 33.2, 24.8, 20.6],
  humidity: [72, 76, 68, 55, 48, 60, 70]
}

const pad = (value) => String(value).padStart(2, '0')

export default [
  {
    url: '/api/board/home',
    method: 'get',
    response: () => {
      const date = new Date()
      const today = `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
      const todayAlerts = alertList.filter((item) => item.time.slice(0, 10) === today).length

      return ok({
        stats: {
          onlineDevices: 126,
          todayAlerts,
          todoCount: homeTodos.length,
          todayHarvest: '1.8'
        },
        todos: homeTodos,
        alerts: alertList.slice(0, 5),
        trend,
        alertTypes: alertTypeStats()
      })
    }
  }
]
