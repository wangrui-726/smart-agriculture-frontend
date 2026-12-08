// 物联网管理演示数据：设备台账、设备详情、联动策略、远程控制
export const iotDeviceCatalog = [
  { id: 1, name: '1 号温室环境监测站', type: '环境监测站', status: 'online', location: '1 号温室', temperature: 24.6, humidity: 61.8, power: '正常', lastUpdate: '2026-11-03 10:20' },
  { id: 2, name: '1 号温室温控风机', type: '温控风机', status: 'online', location: '1 号温室', temperature: 25.1, humidity: 60.4, power: '正常', lastUpdate: '2026-11-03 10:18' },
  { id: 3, name: '2 号温室灌溉阀门', type: '灌溉阀门', status: 'offline', location: '2 号温室', temperature: 0, humidity: 0, power: '断电', lastUpdate: '2026-11-03 08:42' },
  { id: 4, name: '育苗区补光灯 A', type: '补光灯', status: 'online', location: '育苗区', temperature: 23.2, humidity: 66.5, power: '正常', lastUpdate: '2026-11-03 10:21' },
  { id: 5, name: '水肥一体机 1 号', type: '水肥一体机', status: 'online', location: '水肥泵房', temperature: 21.8, humidity: 58.1, power: '正常', lastUpdate: '2026-11-03 10:15' },
  { id: 6, name: '3 号温室卷帘机', type: '卷帘机', status: 'offline', location: '3 号温室', temperature: 0, humidity: 0, power: '检修', lastUpdate: '2026-11-02 18:30' },
  { id: 7, name: '2 号温室环境监测站', type: '环境监测站', status: 'online', location: '2 号温室', temperature: 26.3, humidity: 57.2, power: '正常', lastUpdate: '2026-11-03 10:19' },
  { id: 8, name: '育苗区补光灯 B', type: '补光灯', status: 'online', location: '育苗区', temperature: 23.5, humidity: 65.9, power: '正常', lastUpdate: '2026-11-03 10:16' },
  { id: 9, name: '园区 LoRa 网关 1 号', type: '物联网网关', status: 'online', location: '园区中控室', temperature: 0, humidity: 0, power: '正常', lastUpdate: '2026-11-03 10:21' },
  { id: 10, name: '育苗区 LoRa 网关 2 号', type: '物联网网关', status: 'online', location: '育苗区', temperature: 0, humidity: 0, power: '正常', lastUpdate: '2026-11-03 10:20' },
  { id: 11, name: '3 号温室边缘网关', type: '物联网网关', status: 'offline', location: '3 号温室', temperature: 0, humidity: 0, power: '断电', lastUpdate: '2026-11-02 19:05' }
]

export const iotDeviceDetails = [
  {
    id: 1,
    name: '1 号温室环境监测站',
    code: 'IOT-ENV-001',
    mac: 'A4:C1:38:2F:1B:90',
    type: '环境监测站',
    status: 'online',
    location: '1 号温室 A 区',
    ip: '192.168.10.21',
    firmware: 'v2.4.1',
    lastUpdate: '2026-11-05 10:20'
  },
  {
    id: 2,
    name: '1 号温室温控风机',
    code: 'IOT-FAN-001',
    mac: 'A4:C1:38:2F:1C:23',
    type: '温控风机',
    status: 'online',
    location: '1 号温室 B 区',
    ip: '192.168.10.31',
    firmware: 'v1.8.0',
    lastUpdate: '2026-11-05 10:18'
  },
  {
    id: 3,
    name: '2 号温室灌溉阀门',
    code: 'IOT-VAL-002',
    mac: 'A4:C1:38:2F:1D:57',
    type: '灌溉阀门',
    status: 'offline',
    location: '2 号温室 C 区',
    ip: '192.168.10.42',
    firmware: 'v1.5.6',
    lastUpdate: '2026-11-05 08:42'
  }
]

export const iotDeviceHours = Array.from({ length: 24 }, (_, index) => {
  const hour = (index + 1) % 24
  return `${String(hour).padStart(2, '0')}:00`
})

export const iotTemperatureSeries = [
  18.2, 17.6, 17.1, 16.8, 16.5, 17.4, 19.2, 21.6,
  24.3, 26.8, 28.5, 30.1, 31.4, 32.0, 31.2, 29.6,
  27.4, 25.1, 23.2, 21.8, 20.6, 19.8, 19.1, 18.6
]

export const iotCommLogs = [
  { id: 1, time: '2026-11-05 10:20', type: '数据上报', content: '上报温度 24.6℃、湿度 62%RH', result: '成功', cost: '86 ms' },
  { id: 2, time: '2026-11-05 10:10', type: '心跳检测', content: 'MQTT 心跳包正常，连接保持', result: '成功', cost: '32 ms' },
  { id: 3, time: '2026-11-05 10:10', type: '指令下发', content: '下发「启动」控制指令', result: '成功', cost: '118 ms' },
  { id: 4, time: '2026-11-05 09:20', type: '数据上报', content: '上报温度 23.8℃、湿度 65%RH', result: '成功', cost: '91 ms' },
  { id: 5, time: '2026-11-05 08:20', type: '参数配置', content: '同步采集周期为 60 秒', result: '成功', cost: '76 ms' },
  { id: 6, time: '2026-11-05 08:10', type: '数据上报', content: '上报温度 22.4℃、湿度 68%RH', result: '超时重传', cost: '1.2 s' }
]

export const iotStrategies = [
  {
    id: 1,
    name: '高温自动通风',
    triggerType: 'env',
    sensor: 'temperature',
    operator: 'gt',
    threshold: 32,
    scheduleTime: '',
    targetDevice: 'fan',
    action: 'on',
    enabled: true
  },
  {
    id: 2,
    name: '夜间补光',
    triggerType: 'timer',
    sensor: 'temperature',
    operator: 'gt',
    threshold: 0,
    scheduleTime: '18:00',
    targetDevice: 'light',
    action: 'on',
    enabled: false
  },
  {
    id: 3,
    name: '土壤偏干自动灌溉',
    triggerType: 'env',
    sensor: 'soil',
    operator: 'lt',
    threshold: 25,
    targetDevice: 'valve',
    action: 'on',
    enabled: true
  }
]

export const iotControlDevices = [
  { id: 1, name: '1 号温室温控风机', code: 'IOT-FAN-001', type: '温控风机', location: '1 号温室', status: 'online', running: true, lastCommand: '2026-11-05 09:40 开启' },
  { id: 2, name: '2 号温室灌溉阀门', code: 'IOT-VAL-002', type: '灌溉阀门', location: '2 号温室', status: 'offline', running: false, lastCommand: '2026-11-05 08:10 停止' },
  { id: 3, name: '育苗区补光灯 A', code: 'IOT-LGT-00A', type: '补光灯', location: '育苗区', status: 'online', running: false, lastCommand: '2026-11-05 07:30 停止' },
  { id: 4, name: '水肥一体机 1 号', code: 'IOT-WFT-001', type: '水肥一体机', location: '水肥泵房', status: 'online', running: true, lastCommand: '2026-11-05 09:00 开启' },
  { id: 5, name: '3 号温室卷帘机', code: 'IOT-CRT-003', type: '卷帘机', location: '3 号温室', status: 'offline', running: false, lastCommand: '2026-11-04 18:30 停止' },
  { id: 6, name: '1 号温室内遮阳帘', code: 'IOT-SHD-001', type: '遮阳设备', location: '1 号温室', status: 'online', running: false, lastCommand: '2026-11-05 10:02 停止' }
]

export const iotCommandLogs = [
  { id: 1, time: '2026-11-05 10:02', device: '1 号温室内遮阳帘', action: '停止' },
  { id: 2, time: '2026-11-05 09:40', device: '1 号温室温控风机', action: '开启' },
  { id: 3, time: '2026-11-05 09:00', device: '水肥一体机 1 号', action: '开启' }
]
