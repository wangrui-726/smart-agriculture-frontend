// 系统管理演示数据：用户、角色权限、登录日志、操作日志
export const systemUsers = [
  { id: 1, username: 'wangrui', name: '王芮', role: '系统超级管理员', phone: '13800000001', email: 'wangrui@example.com', department: '平台运营部', base: '智慧农业示范园区', status: '启用', lastLogin: '2026-11-03 09:12' },
  { id: 2, username: 'liyang', name: '李阳', role: '园区管理员', phone: '13800000002', email: 'liyang@example.com', department: '基地生产部', base: '一号种植基地', status: '启用', lastLogin: '2026-11-03 08:44' },
  { id: 3, username: 'zhangmin', name: '张敏', role: '运维人员', phone: '13800000003', email: 'zhangmin@example.com', department: '设备运维部', base: '二号种植基地', status: '启用', lastLogin: '2026-11-02 17:26' },
  { id: 4, username: 'chenjie', name: '陈杰', role: '监管人员', phone: '13800000004', email: 'chenjie@example.com', department: '数据分析部', base: '智慧农业示范园区', status: '停用', lastLogin: '2026-10-30 14:02' },
  { id: 5, username: 'liuna', name: '刘娜', role: '园区管理员', phone: '13800000005', email: 'liuna@example.com', department: '基地生产部', base: '三号种植基地', status: '启用', lastLogin: '2026-11-01 11:20' },
  { id: 6, username: 'zhaolei', name: '赵磊', role: '运维人员', phone: '13800000006', email: 'zhaolei@example.com', department: '设备运维部', base: '一号种植基地', status: '启用', lastLogin: '2026-11-03 07:58' },
  { id: 7, username: 'sunqi', name: '孙琪', role: '农户', phone: '13800000007', email: 'sunqi@example.com', department: '外部协作', base: '四号种植基地', status: '停用', lastLogin: '2026-10-28 16:40' },
  { id: 8, username: 'zhouyu', name: '周雨', role: '监管人员', phone: '13800000008', email: 'zhouyu@example.com', department: '数据分析部', base: '智慧农业示范园区', status: '启用', lastLogin: '2026-11-02 10:18' },
  { id: 9, username: 'wufan', name: '吴凡', role: '园区管理员', phone: '13800000009', email: 'wufan@example.com', department: '基地生产部', base: '二号种植基地', status: '启用', lastLogin: '2026-11-03 09:56' },
  { id: 10, username: 'zhengshuang', name: '郑爽', role: '运维人员', phone: '13800000010', email: 'zhengshuang@example.com', department: '设备运维部', base: '三号种植基地', status: '启用', lastLogin: '2026-11-01 15:12' },
  { id: 11, username: 'hejun', name: '何军', role: '农户', phone: '13800000011', email: 'hejun@example.com', department: '外部协作', base: '四号种植基地', status: '启用', lastLogin: '2026-10-31 09:03' },
  { id: 12, username: 'guoxi', name: '郭溪', role: '监管人员', phone: '13800000012', email: 'guoxi@example.com', department: '数据分析部', base: '智慧农业示范园区', status: '停用', lastLogin: '2026-10-27 13:37' }
]

export const systemRoles = [
  { key: 'admin', name: '系统超级管理员', desc: '平台底层维护：租户、菜单、用户与安全审计', userCount: 1 },
  { key: 'manager', name: '园区管理员', desc: '农事计划、工单调度、农资与溯源批次管理', userCount: 2 },
  { key: 'operator', name: '运维人员', desc: '设备监控、告警处置与自动化策略配置', userCount: 1 },
  { key: 'worker', name: '农户', desc: '移动端接单、现场打卡与采收登记', userCount: 1 },
  { key: 'regulator', name: '监管人员', desc: '审查农残报告、溯源访问量与操作合规性', userCount: 1 }
]

export const systemPermissionTree = [
  { id: 'dashboard', label: '数据分析' },
  {
    id: 'farm',
    label: '农事管理',
    children: [
      { id: 'farm-plans', label: '农事计划' },
      { id: 'farm-ledger', label: '农事台账' },
      { id: 'farm-inputs', label: '农资管理' },
      { id: 'farm-harvest', label: '采收管理' }
    ]
  },
  {
    id: 'iot',
    label: '设备管理',
    children: [
      { id: 'iot-devices', label: '设备台账' },
      { id: 'iot-sensor', label: '传感器监测' },
      { id: 'iot-video', label: '视频监控' },
      { id: 'iot-alarm', label: '告警列表' },
      { id: 'iot-strategy', label: '联动策略' },
      { id: 'iot-control', label: '远程控制' }
    ]
  },
  {
    id: 'trace',
    label: '溯源管理',
    children: [
      { id: 'trace-batch', label: '溯源批次' },
      { id: 'trace-report', label: '检测报告' }
    ]
  },
  {
    id: 'report',
    label: '报表分析',
    children: [
      { id: 'report-center', label: '综合报表中心' },
      { id: 'report-alarm', label: '告警统计' },
      { id: 'report-trace', label: '溯源查询统计' }
    ]
  },
  {
    id: 'gis',
    label: 'GIS 地图',
    children: [
      { id: 'gis-overview', label: '园区地图总览' },
      { id: 'gis-plot', label: '地块档案' },
      { id: 'gis-layer', label: '图层管理' }
    ]
  },
  {
    id: 'screen',
    label: '可视化大屏',
    children: [
      { id: 'screen-overview', label: '总览大屏' },
      { id: 'screen-environment', label: '环境监测大屏' },
      { id: 'screen-farm', label: '农事采收大屏' },
      { id: 'screen-device', label: '设备运维大屏' }
    ]
  },
  {
    id: 'h5',
    label: '消费者溯源 H5',
    children: [
      { id: 'h5-trace', label: '溯源详情' },
      { id: 'h5-report', label: '报告公示' },
      { id: 'h5-verify', label: '防伪验证' }
    ]
  },
  {
    id: 'system',
    label: '系统配置',
    children: [
      { id: 'system-menu', label: '菜单权限管理' },
      { id: 'system-tenant', label: '租户管理' },
      { id: 'system-staff', label: '人员管理' },
      { id: 'system-users', label: '用户管理' },
      { id: 'system-roles', label: '角色管理' }
    ]
  },
  {
    id: 'profile',
    label: '个人中心',
    children: [
      { id: 'profile-basic', label: '基本资料' },
      { id: 'profile-password', label: '修改密码' }
    ]
  }
]

export const systemRolePermissions = {
  admin: [
    'dashboard', 'farm', 'farm-plans', 'farm-ledger', 'farm-inputs', 'farm-harvest',
    'iot', 'iot-devices', 'iot-sensor', 'iot-video', 'iot-alarm', 'iot-strategy', 'iot-control',
    'trace', 'trace-batch', 'trace-report',
    'report', 'report-center', 'report-alarm', 'report-trace',
    'gis', 'gis-overview', 'gis-plot', 'gis-layer',
    'screen', 'screen-overview', 'screen-environment', 'screen-farm', 'screen-device',
    'h5', 'h5-trace', 'h5-report', 'h5-verify',
    'system', 'system-menu', 'system-tenant', 'system-staff', 'system-users', 'system-roles',
    'profile', 'profile-basic', 'profile-password'
  ],
  manager: [
    'dashboard',
    'farm', 'farm-plans', 'farm-ledger', 'farm-inputs', 'farm-harvest',
    'iot', 'iot-devices', 'iot-alarm',
    'trace', 'trace-batch', 'trace-report',
    'report', 'report-center', 'report-alarm', 'report-trace',
    'gis', 'gis-overview', 'gis-plot', 'gis-layer',
    'screen', 'screen-overview', 'screen-environment', 'screen-farm',
    'h5', 'h5-trace', 'h5-report',
    'profile', 'profile-basic', 'profile-password'
  ],
  operator: [
    'dashboard',
    'iot', 'iot-devices', 'iot-sensor', 'iot-video', 'iot-alarm', 'iot-strategy', 'iot-control',
    'report', 'report-alarm',
    'screen', 'screen-device',
    'profile', 'profile-basic', 'profile-password'
  ],
  worker: [
    'dashboard',
    'farm', 'farm-plans', 'farm-harvest',
    'profile', 'profile-password'
  ],
  regulator: [
    'dashboard',
    'trace', 'trace-batch', 'trace-report',
    'report', 'report-trace', 'report-alarm',
    'h5', 'h5-trace', 'h5-report', 'h5-verify',
    'profile', 'profile-basic', 'profile-password'
  ]
}

export const systemLoginLogs = [
  { id: 'L01', time: '2026-11-10 09:42:18', username: 'admin', name: '王芮', ip: '112.10.86.24', location: '浙江杭州', client: 'Chrome 130 / Windows 11', status: 'success' },
  { id: 'L02', time: '2026-11-10 08:57:03', username: 'manager', name: '李阳', ip: '112.10.86.31', location: '浙江杭州', client: 'Edge 130 / Windows 11', status: 'success' },
  { id: 'L03', time: '2026-11-10 08:12:45', username: 'worker', name: '张大山', ip: '223.104.64.18', location: '浙江嘉兴', client: '移动端 H5 / Android 14', status: 'success' },
  { id: 'L04', time: '2026-11-09 21:36:52', username: 'operator', name: '张敏', ip: '112.10.86.24', location: '浙江杭州', client: 'Chrome 130 / Windows 11', status: 'fail' },
  { id: 'L05', time: '2026-11-09 19:05:11', username: 'regulator', name: '陈建国', ip: '183.136.225.44', location: '浙江宁波', client: 'Safari 18 / macOS', status: 'success' },
  { id: 'L06', time: '2026-11-09 17:48:30', username: 'admin', name: '王芮', ip: '112.10.86.24', location: '浙江杭州', client: 'Chrome 130 / Windows 11', status: 'success' },
  { id: 'L07', time: '2026-11-09 16:22:09', username: 'manager', name: '李阳', ip: '112.10.86.31', location: '浙江杭州', client: 'Edge 130 / Windows 11', status: 'fail' },
  { id: 'L08', time: '2026-11-09 14:03:37', username: 'operator', name: '张敏', ip: '112.10.90.12', location: '浙江杭州', client: 'Chrome 130 / Windows 11', status: 'success' },
  { id: 'L09', time: '2026-11-09 11:29:55', username: 'worker', name: '张大山', ip: '223.104.64.18', location: '浙江嘉兴', client: '移动端 H5 / Android 14', status: 'success' },
  { id: 'L10', time: '2026-11-09 09:15:26', username: 'admin2', name: '李明', ip: '112.17.40.66', location: '浙江湖州', client: 'Chrome 129 / Windows 10', status: 'success' },
  { id: 'L11', time: '2026-11-08 20:41:12', username: 'admin', name: '王芮', ip: '112.10.86.24', location: '浙江杭州', client: 'Chrome 130 / Windows 11', status: 'success' },
  { id: 'L12', time: '2026-11-08 18:02:48', username: 'unknown', name: '—', ip: '45.155.204.9', location: '境外未知', client: '未知客户端', status: 'fail' },
  { id: 'L13', time: '2026-11-08 15:37:20', username: 'regulator', name: '陈建国', ip: '183.136.225.44', location: '浙江宁波', client: 'Safari 18 / macOS', status: 'success' },
  { id: 'L14', time: '2026-11-08 10:24:01', username: 'manager', name: '李阳', ip: '112.10.86.31', location: '浙江杭州', client: 'Edge 130 / Windows 11', status: 'success' }
]

export const systemOperationLogs = [
  { id: 'O01', time: '2026-11-10 09:58:42', username: 'admin', name: '王芮', module: '设备远程控制', action: '下发指令', detail: '开启「1 号温室温控风机」', ip: '112.10.86.24', status: 'success' },
  { id: 'O02', time: '2026-11-10 09:31:07', username: 'manager', name: '李阳', module: '农事计划', action: '派发工单', detail: 'WO-20261110-03 派发至张大山', ip: '112.10.86.31', status: 'success' },
  { id: 'O03', time: '2026-11-10 08:44:53', username: 'operator', name: '张敏', module: '告警列表', action: '处理告警', detail: '标记「3 号棚温度超阈值」为已处理', ip: '112.10.90.12', status: 'success' },
  { id: 'O04', time: '2026-11-10 08:12:30', username: 'admin', name: '王芮', module: '系统配置', action: '编辑菜单', detail: '调整「图层管理」菜单排序', ip: '112.10.86.24', status: 'success' },
  { id: 'O05', time: '2026-11-09 19:22:15', username: 'manager', name: '李阳', module: '溯源批次', action: '生成溯源码', detail: '批次 H-20261109-02 赋码', ip: '112.10.86.31', status: 'success' },
  { id: 'O06', time: '2026-11-09 17:56:48', username: 'regulator', name: '陈建国', module: '农残检测报告', action: '查看报告', detail: '查看报告 RP-20261109-01', ip: '183.136.225.44', status: 'success' },
  { id: 'O07', time: '2026-11-09 16:40:22', username: 'operator', name: '张敏', module: '设备联动策略', action: '编辑策略', detail: '修改「高温联动卷帘」阈值', ip: '112.10.90.12', status: 'fail' },
  { id: 'O08', time: '2026-11-09 15:18:09', username: 'admin', name: '王芮', module: '用户管理', action: '新增用户', detail: '新增账号 admin2（李明）', ip: '112.10.86.24', status: 'success' },
  { id: 'O09', time: '2026-11-09 14:02:51', username: 'manager', name: '李阳', module: '采收登记', action: '新增登记', detail: '采收批次 H-20261109-02 登记 860kg', ip: '112.10.86.31', status: 'success' },
  { id: 'O10', time: '2026-11-09 11:47:36', username: 'worker', name: '张大山', module: '农事计划', action: '现场打卡', detail: '工单 WO-20261109-01 打卡签到', ip: '223.104.64.18', status: 'success' },
  { id: 'O11', time: '2026-11-09 10:25:14', username: 'admin', name: '王芮', module: '角色管理', action: '分配权限', detail: '为「运维人员」追加远程控制权限', ip: '112.10.86.24', status: 'success' },
  { id: 'O12', time: '2026-11-09 09:08:47', username: 'operator', name: '张敏', module: '设备台账', action: '删除设备', detail: '删除已报废设备 SN-OLD-009', ip: '112.10.90.12', status: 'fail' },
  { id: 'O13', time: '2026-11-08 18:33:29', username: 'manager', name: '李阳', module: '农资领用', action: '出库登记', detail: '复合肥出库 200kg 至 B 区', ip: '112.10.86.31', status: 'success' },
  { id: 'O14', time: '2026-11-08 16:51:03', username: 'admin', name: '王芮', module: '图层管理', action: '保存配置', detail: '更新图层配色与透明度', ip: '112.10.86.24', status: 'success' },
  { id: 'O15', time: '2026-11-08 14:16:38', username: 'regulator', name: '陈建国', module: '溯源查询统计', action: '导出报表', detail: '导出 10 月溯源访问量统计', ip: '183.136.225.44', status: 'success' },
  { id: 'O16', time: '2026-11-08 10:59:52', username: 'manager', name: '李阳', module: '地块档案', action: '编辑地块', detail: '更新「B 区 3 号棚」作物信息', ip: '112.10.86.31', status: 'success' }
]
