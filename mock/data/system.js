export const tenants = [
  {
    id: 'tenant001',
    name: '智慧农业示范园',
    shortName: '示范园',
    code: 'SX-JK-2026-11-02',
    contact: '王芮',
    phone: '13800000021',
    status: 'active',
    plan: '标准版',
    createdAt: '2026-11-02'
  },
  {
    id: 'tenant002',
    name: '绿野生态农场',
    shortName: '绿野农场',
    code: 'TENANT-002',
    contact: '李明',
    phone: '13900000032',
    status: 'active',
    plan: '基础版',
    createdAt: '2026-11-05'
  },
  {
    id: 'tenant003',
    name: '云岭果蔬基地',
    shortName: '云岭基地',
    code: 'TENANT-003',
    contact: '赵芸',
    phone: '13700000043',
    status: 'disabled',
    plan: '旗舰版',
    createdAt: '2026-10-18'
  },
  {
    id: 'tenant004',
    name: '沃野家庭农场',
    shortName: '沃野农场',
    code: 'TENANT-004',
    contact: '陈晨',
    phone: '13600000054',
    status: 'active',
    plan: '基础版',
    createdAt: '2026-09-12'
  },
  {
    id: 'tenant005',
    name: '青禾蔬菜合作社',
    shortName: '青禾合作社',
    code: 'TENANT-005',
    contact: '刘洋',
    phone: '13500000065',
    status: 'disabled',
    plan: '标准版',
    createdAt: '2026-08-30'
  },
  {
    id: 'tenant006',
    name: '丰泽农业园区',
    shortName: '丰泽园区',
    code: 'TENANT-006',
    contact: '周静',
    phone: '13400000076',
    status: 'active',
    plan: '旗舰版',
    createdAt: '2026-07-06'
  }
]

export const users = [
  {
    id: 'U001',
    username: 'admin',
    password: '123456',
    realName: '王芮',
    phone: '13800000021',
    email: 'wangrui@demo.farm',
    roleKey: 'admin',
    roleName: '系统超级管理员',
    tenantId: 'tenant001',
    deptName: '平台运营部',
    avatar: '',
    permissions: ['*:*:*']
  },
  {
    id: 'U002',
    username: 'manager',
    password: '123456',
    realName: '李阳',
    phone: '13800000022',
    email: 'liyang@demo.farm',
    roleKey: 'manager',
    roleName: '园区管理员',
    tenantId: 'tenant001',
    deptName: '园区生产部',
    avatar: '',
    permissions: [
      'dashboard:overview:view',
      'dashboard:growth:view',
      'dashboard:pest:view',
      'farm:*:*',
      'trace:*:*',
      'report:*:*',
      'gis:*:*',
      'iot:device:list',
      'iot:alarm:list',
      'iot:alarm:handle'
    ]
  },
  {
    id: 'U003',
    username: 'operator',
    password: '123456',
    realName: '张敏',
    phone: '13800000033',
    email: 'zhangmin@demo.farm',
    roleKey: 'operator',
    roleName: '运维人员',
    tenantId: 'tenant001',
    deptName: '设备运维部',
    avatar: '',
    permissions: [
      'dashboard:overview:view',
      'iot:device:list',
      'iot:sensor:list',
      'iot:video:list',
      'iot:alarm:list',
      'iot:alarm:handle',
      'iot:strategy:list',
      'iot:control:execute',
      'report:alarm:list'
    ]
  },
  {
    id: 'U004',
    username: 'worker',
    password: '123456',
    realName: '张大山',
    phone: '13800000055',
    email: 'worker@demo.farm',
    roleKey: 'worker',
    roleName: '农户',
    tenantId: 'tenant001',
    deptName: 'A 区种植组',
    avatar: '',
    permissions: ['iot:device:view', 'farm:workorder:accept', 'farm:attendance:add']
  },
  {
    id: 'U005',
    username: 'regulator',
    password: '123456',
    realName: '陈建国',
    phone: '13800000044',
    email: 'regulator@demo.farm',
    roleKey: 'regulator',
    roleName: '监管人员',
    tenantId: 'tenant001',
    deptName: '农产品质量监管科',
    avatar: '',
    permissions: [
      'dashboard:overview:view',
      'trace:batch:list',
      'trace:report:list',
      'trace:report:detail',
      'report:trace:list',
      'report:alarm:list',
      'h5:trace:view',
      'h5:trace:report'
    ]
  },
  {
    id: 'U006',
    username: 'admin2',
    password: '123456',
    realName: '李明',
    phone: '13900000032',
    email: 'liming@demo.farm',
    roleKey: 'manager',
    roleName: '园区管理员',
    tenantId: 'tenant002',
    deptName: '绿野农场管理部',
    avatar: '',
    permissions: ['*:*:*']
  }
]

// A1 菜单权限管理使用的平台菜单注册表（与左侧导航同源，按钮节点不下发导航）
export const menuRecords = [
  { id: 'G1', parentId: null, name: '登录鉴权', type: 'dir', path: '/auth', component: '', permission: '', icon: 'User', sort: 1, status: 'active' },
  { id: 'A1', parentId: 'G1', name: '工作台首页', type: 'menu', path: '/dashboard', component: 'pc/Dashboard', permission: 'auth:home:view', icon: 'Odometer', sort: 1, status: 'active' },
  { id: 'A2', parentId: 'G1', name: '基本资料', type: 'menu', path: '/profile/basic', component: 'pc/profile/Basic', permission: 'auth:profile:view', icon: 'Contact', sort: 2, status: 'active' },
  { id: 'A3', parentId: 'G1', name: '修改密码', type: 'menu', path: '/profile/password', component: 'pc/profile/Password', permission: 'auth:password:edit', icon: 'Lock', sort: 3, status: 'active' },
  { id: 'G2', parentId: null, name: '基础管理', type: 'dir', path: '/system', component: '', permission: '', icon: 'Setting', sort: 2, status: 'active' },
  { id: 'M21', parentId: 'G2', name: '菜单权限管理', type: 'menu', path: '/system/menu', component: 'pc/system/Menu', permission: 'system:menu:list', icon: 'Menu', sort: 1, status: 'active' },
  { id: 'M211', parentId: 'M21', name: '新增菜单', type: 'button', path: '', component: '', permission: 'system:menu:add', icon: '', sort: 1, status: 'active' },
  { id: 'M212', parentId: 'M21', name: '编辑菜单', type: 'button', path: '', component: '', permission: 'system:menu:edit', icon: '', sort: 2, status: 'active' },
  { id: 'M213', parentId: 'M21', name: '删除菜单', type: 'button', path: '', component: '', permission: 'system:menu:delete', icon: '', sort: 3, status: 'active' },
  { id: 'M22', parentId: 'G2', name: '租户管理', type: 'menu', path: '/system/tenant', component: 'pc/system/Tenant', permission: 'system:tenant:list', icon: 'OfficeBuilding', sort: 2, status: 'active' },
  { id: 'M24', parentId: 'G2', name: '用户管理', type: 'menu', path: '/system/users', component: 'pc/system/User', permission: 'system:user:list', icon: 'User', sort: 3, status: 'active' },
  { id: 'M241', parentId: 'M24', name: '新增用户', type: 'button', path: '', component: '', permission: 'system:user:add', icon: '', sort: 1, status: 'active' },
  { id: 'M242', parentId: 'M24', name: '编辑用户', type: 'button', path: '', component: '', permission: 'system:user:edit', icon: '', sort: 2, status: 'active' },
  { id: 'M243', parentId: 'M24', name: '删除用户', type: 'button', path: '', component: '', permission: 'system:user:delete', icon: '', sort: 3, status: 'active' },
  { id: 'M25', parentId: 'G2', name: '角色管理', type: 'menu', path: '/system/roles', component: 'pc/system/Role', permission: 'system:role:list', icon: 'Avatar', sort: 4, status: 'active' },
  { id: 'M26', parentId: 'G2', name: '日志审计', type: 'menu', path: '/system/logs', component: 'pc/system/Logs', permission: 'system:log:list', icon: 'Document', sort: 5, status: 'active' },
  { id: 'G3', parentId: null, name: '物联监控', type: 'dir', path: '/iot', component: '', permission: '', icon: 'Cpu', sort: 3, status: 'active' },
  { id: 'M41', parentId: 'G3', name: '设备台账', type: 'menu', path: '/iot/devices', component: 'pc/iot/Device', permission: 'iot:device:list', icon: 'Grid', sort: 1, status: 'active' },
  { id: 'M42', parentId: 'G3', name: '传感器数据监测', type: 'menu', path: '/iot/sensor', component: 'pc/iot/Sensor', permission: 'iot:sensor:list', icon: 'DataLine', sort: 2, status: 'active' },
  { id: 'M43', parentId: 'G3', name: '视频监控', type: 'menu', path: '/iot/video', component: 'pc/iot/Video', permission: 'iot:video:list', icon: 'VideoCamera', sort: 3, status: 'active' },
  { id: 'M44', parentId: 'G3', name: '告警列表', type: 'menu', path: '/iot/alarm', component: 'pc/iot/Alarm', permission: 'iot:alarm:list', icon: 'Bell', sort: 4, status: 'active' },
  { id: 'M441', parentId: 'M44', name: '处理告警', type: 'button', path: '', component: '', permission: 'iot:alarm:handle', icon: '', sort: 1, status: 'active' },
  { id: 'M45', parentId: 'G3', name: '设备联动策略', type: 'menu', path: '/iot/strategy', component: 'pc/iot/Strategy', permission: 'iot:strategy:list', icon: 'Connection', sort: 5, status: 'active' },
  { id: 'M46', parentId: 'G3', name: '设备远程控制', type: 'menu', path: '/iot/control', component: 'pc/iot/Control', permission: 'iot:control:execute', icon: 'Operation', sort: 6, status: 'active' },
  { id: 'G4', parentId: null, name: '农事溯源', type: 'dir', path: '/farm', component: '', permission: '', icon: 'Calendar', sort: 4, status: 'active' },
  { id: 'M81', parentId: 'G4', name: '农事计划', type: 'menu', path: '/farm/plans', component: 'pc/farm/Plan', permission: 'farm:plan:list', icon: 'Calendar', sort: 1, status: 'active' },
  { id: 'M82', parentId: 'G4', name: '农事台账', type: 'menu', path: '/farm/ledger', component: 'pc/farm/Ledger', permission: 'farm:ledger:list', icon: 'Notebook', sort: 2, status: 'active' },
  { id: 'M83', parentId: 'G4', name: '农资领用', type: 'menu', path: '/farm/inputs', component: 'pc/farm/Input', permission: 'farm:input:list', icon: 'Box', sort: 3, status: 'active' },
  { id: 'M84', parentId: 'G4', name: '采收登记', type: 'menu', path: '/farm/harvest', component: 'pc/farm/Harvest', permission: 'farm:harvest:list', icon: 'Cherry', sort: 4, status: 'active' },
  { id: 'M23', parentId: 'G4', name: '人员管理', type: 'menu', path: '/system/staff', component: 'pc/system/Staff', permission: 'system:staff:list', icon: 'UserFilled', sort: 5, status: 'active' },
  { id: 'M31', parentId: 'G4', name: '溯源批次管理', type: 'menu', path: '/trace/batch', component: 'pc/trace/Batch', permission: 'trace:batch:list', icon: 'Files', sort: 6, status: 'active' },
  { id: 'M311', parentId: 'M31', name: '生成溯源码', type: 'button', path: '', component: '', permission: 'trace:batch:code', icon: '', sort: 1, status: 'active' },
  { id: 'M32', parentId: 'G4', name: '农残检测报告', type: 'menu', path: '/trace/report', component: 'pc/trace/Report', permission: 'trace:report:list', icon: 'DocumentChecked', sort: 7, status: 'active' },
  { id: 'M321', parentId: 'M32', name: '查看检测报告', type: 'button', path: '', component: '', permission: 'trace:report:detail', icon: '', sort: 1, status: 'active' },
  { id: 'M61', parentId: 'G4', name: '园区地图总览', type: 'menu', path: '/gis/overview', component: 'pc/gis/Overview', permission: 'gis:overview:view', icon: 'MapLocation', sort: 8, status: 'active' },
  { id: 'M62', parentId: 'G4', name: '地块档案管理', type: 'menu', path: '/gis/plot', component: 'pc/gis/Plot', permission: 'gis:plot:list', icon: 'Position', sort: 9, status: 'active' },
  { id: 'M621', parentId: 'M62', name: '绘制地块边界', type: 'button', path: '', component: '', permission: 'gis:plot:draw', icon: '', sort: 1, status: 'active' },
  { id: 'M63', parentId: 'G4', name: '图层管理', type: 'menu', path: '/gis/layer', component: 'pc/gis/Layers', permission: 'gis:layer:list', icon: 'Operation', sort: 10, status: 'active' },
  { id: 'G5', parentId: null, name: '扫码溯源', type: 'dir', path: '/h5', component: '', permission: '', icon: 'Cellphone', sort: 5, status: 'active' },
  { id: 'M71', parentId: 'G5', name: '溯源首页', type: 'menu', path: '/h5/trace/start', component: 'h5/trace/Start', permission: 'h5:trace:view', icon: 'Postcard', sort: 1, status: 'active' },
  { id: 'M72', parentId: 'G5', name: '溯源详情', type: 'menu', path: '/h5/trace/detail', component: 'h5/trace/Detail', permission: 'h5:trace:view', icon: 'DocumentChecked', sort: 2, status: 'active' },
  { id: 'M73', parentId: 'G5', name: '检测报告公示', type: 'menu', path: '/h5/trace/report', component: 'h5/trace/Report', permission: 'h5:trace:report', icon: 'Tickets', sort: 3, status: 'active' },
  { id: 'M74', parentId: 'G5', name: '防伪验证', type: 'menu', path: '/h5/trace/verify', component: 'h5/trace/Verify', permission: 'h5:trace:verify', icon: 'Lock', sort: 4, status: 'active' },
  { id: 'G6', parentId: null, name: '数据大屏', type: 'dir', path: '/data', component: '', permission: '', icon: 'Monitor', sort: 6, status: 'active' },
  { id: 'M11', parentId: 'G6', name: '数据分析总览', type: 'menu', path: '/dashboard/overview', component: 'pc/dashboard/Overview', permission: 'dashboard:overview:view', icon: 'Odometer', sort: 1, status: 'active' },
  { id: 'M12', parentId: 'G6', name: '作物长势分析', type: 'menu', path: '/dashboard/growth', component: 'pc/dashboard/Growth', permission: 'dashboard:growth:view', icon: 'TrendCharts', sort: 2, status: 'active' },
  { id: 'M13', parentId: 'G6', name: '病虫害预警分析', type: 'menu', path: '/dashboard/pest', component: 'pc/dashboard/Pest', permission: 'dashboard:pest:view', icon: 'Warning', sort: 3, status: 'active' },
  { id: 'M51', parentId: 'G6', name: '综合报表中心', type: 'menu', path: '/report/center', component: 'pc/report/Center', permission: 'report:center:list', icon: 'Document', sort: 4, status: 'active' },
  { id: 'M511', parentId: 'M51', name: '生成报表', type: 'button', path: '', component: '', permission: 'report:center:generate', icon: '', sort: 1, status: 'active' },
  { id: 'M52', parentId: 'G6', name: '告警统计分析', type: 'menu', path: '/report/alarm', component: 'pc/report/Alarm', permission: 'report:alarm:list', icon: 'Bell', sort: 5, status: 'active' },
  { id: 'M53', parentId: 'G6', name: '溯源查询统计', type: 'menu', path: '/report/trace', component: 'pc/report/Trace', permission: 'report:trace:list', icon: 'Share', sort: 6, status: 'active' },
  { id: 'S1', parentId: 'G6', name: '智慧农业总览大屏', type: 'menu', path: '/screen/overview', component: 'screen/Overview', permission: 'screen:overview:view', icon: 'Monitor', sort: 7, status: 'active' },
  { id: 'S2', parentId: 'G6', name: '环境监测大屏', type: 'menu', path: '/screen/environment', component: 'screen/Environment', permission: 'screen:env:view', icon: 'Monitor', sort: 8, status: 'active' },
  { id: 'S3', parentId: 'G6', name: '农事与采收统计大屏', type: 'menu', path: '/screen/farm', component: 'screen/Farm', permission: 'screen:farm:view', icon: 'Monitor', sort: 9, status: 'active' },
  { id: 'S4', parentId: 'G6', name: '设备运维大屏', type: 'menu', path: '/screen/device', component: 'screen/Device', permission: 'screen:device:view', icon: 'Monitor', sort: 10, status: 'active' }
]

const staffSeeds = [
  ['张大山', '种植主管', 'A 区 1 号棚', '2021-03-08', 186],
  ['李秀兰', '技术员', 'A 区 2 号棚', '2022-05-16', 174],
  ['赵铁柱', '农机手', 'B 区农机站', '2020-09-01', 168],
  ['刘小梅', '植保员', 'B 区 3 号棚', '2023-02-20', 162],
  ['陈建国', '质检员', '质检实验室', '2021-11-11', 158],
  ['周春梅', '种植农户', 'C 区 1 号棚', '2024-04-09', 152],
  ['孙志强', '仓库管理员', '农资仓库', '2022-08-23', 149],
  ['吴桂芳', '种植农户', 'C 区 2 号棚', '2024-07-15', 145],
  ['郑海峰', '技术员', 'D 区试验棚', '2023-06-01', 141],
  ['冯玉兰', '种植农户', 'D 区 3 号棚', '2025-01-06', 132],
  ['李明', '园区管理员', '管理部', '2020-05-18', 191],
  ['王丽', '技术员', '1 号棚', '2022-03-14', 177],
  ['孙浩', '农机手', '农机站', '2021-10-25', 169],
  ['周敏', '植保员', '3 号棚', '2023-09-12', 163],
  ['徐强', '质检员', '质检室', '2022-12-01', 155],
  ['马丽娟', '种植农户', '2 号棚', '2024-06-20', 148],
  ['高伟', '仓库管理员', '仓库', '2023-04-07', 142],
  ['赵芸', '基地负责人', '管理部', '2019-11-19', 188],
  ['钱进', '技术员', '1 号棚', '2022-07-08', 172],
  ['孙梅', '植保员', '2 号棚', '2023-03-21', 161],
  ['李国庆', '农机手', '农机站', '2021-08-30', 157],
  ['周涛', '质检员', '质检室', '2024-02-14', 151]
]

const staffTenantMap = {
  tenant001: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9],
  tenant002: [10, 11, 12, 13, 14, 15, 16],
  tenant003: [17, 18, 19, 20, 21]
}

export const staffs = Object.entries(staffTenantMap).flatMap(([tenantId, indexes]) =>
  indexes.map((seedIndex, index) => {
    const [name, role, plotName, hireDate, monthHours] = staffSeeds[seedIndex]
    return {
      id: `S-${tenantId}-${String(index + 1).padStart(2, '0')}`,
      tenantId,
      name,
      staffNo: `STAFF-${String(seedIndex + 1).padStart(3, '0')}`,
      role,
      plotName,
      phone: `138${String(10000000 + seedIndex * 137).slice(0, 8)}`,
      hireDate,
      monthHours,
      status: index === indexes.length - 1 && tenantId === 'tenant003' ? 'disabled' : 'active',
      attendanceRate: 92 + (seedIndex % 8)
    }
  })
)

const overviewMenu = {
  id: 'M-DASHBOARD-OVERVIEW',
  name: 'DashboardOverview',
  path: '/dashboard/overview',
  component: 'pc/dashboard/Overview',
  meta: { title: '数据分析总览', icon: 'TrendCharts' }
}

const growthMenu = {
  id: 'M-DASHBOARD-GROWTH',
  name: 'DashboardGrowth',
  path: '/dashboard/growth',
  component: 'pc/dashboard/Growth',
  meta: { title: '作物长势分析', icon: 'TrendCharts' }
}

const pestMenu = {
  id: 'M-DASHBOARD-PEST',
  name: 'DashboardPest',
  path: '/dashboard/pest',
  component: 'pc/dashboard/Pest',
  meta: { title: '病虫害预警分析', icon: 'Warning' }
}

const systemMenus = {
  id: 'M-SYSTEM',
  path: '/system',
  meta: { title: '基础管理', icon: 'Setting' },
  children: [
    {
      id: 'M-SYSTEM-MENU',
      name: 'SystemMenu',
      path: '/system/menu',
      component: 'pc/system/Menu',
      meta: { title: '菜单权限管理', icon: 'Menu' }
    },
    {
      id: 'M-SYSTEM-TENANT',
      name: 'SystemTenant',
      path: '/system/tenant',
      component: 'pc/system/Tenant',
      meta: { title: '租户管理', icon: 'OfficeBuilding' }
    },
    {
      id: 'M-SYSTEM-USER',
      name: 'SystemUser',
      path: '/system/users',
      component: 'pc/system/User',
      meta: { title: '用户管理', icon: 'User' }
    },
    {
      id: 'M-SYSTEM-ROLE',
      name: 'SystemRole',
      path: '/system/roles',
      component: 'pc/system/Role',
      meta: { title: '角色管理', icon: 'Avatar' }
    },
    {
      id: 'M-SYSTEM-LOG',
      name: 'SystemLog',
      path: '/system/logs',
      component: 'pc/system/Logs',
      meta: { title: '日志审计', icon: 'Document' }
    }
  ]
}

const traceMenus = {
  id: 'M-TRACE',
  path: '/trace',
  meta: { title: '溯源管理', icon: 'Postcard' },
  children: [
    {
      id: 'M-TRACE-BATCH',
      name: 'TraceBatch',
      path: '/trace/batch',
      component: 'pc/trace/Batch',
      meta: { title: '溯源批次管理', icon: 'Files' }
    },
    {
      id: 'M-TRACE-REPORT',
      name: 'TraceReport',
      path: '/trace/report',
      component: 'pc/trace/Report',
      meta: { title: '农残检测报告', icon: 'DocumentChecked' }
    }
  ]
}

const reportMenus = {
  id: 'M-REPORT',
  path: '/report',
  meta: { title: '报表分析', icon: 'PieChart' },
  children: [
    {
      id: 'M-REPORT-CENTER',
      name: 'ReportCenter',
      path: '/report/center',
      component: 'pc/report/Center',
      meta: { title: '综合报表中心', icon: 'Document' }
    },
    {
      id: 'M-REPORT-ALARM',
      name: 'ReportAlarm',
      path: '/report/alarm',
      component: 'pc/report/Alarm',
      meta: { title: '告警统计分析', icon: 'Bell' }
    },
    {
      id: 'M-REPORT-TRACE',
      name: 'ReportTrace',
      path: '/report/trace',
      component: 'pc/report/Trace',
      meta: { title: '溯源查询统计', icon: 'Share' }
    }
  ]
}

const gisMenus = {
  id: 'M-GIS',
  path: '/gis',
  meta: { title: 'GIS 地图', icon: 'MapLocation' },
  children: [
    {
      id: 'M-GIS-OVERVIEW',
      name: 'GisOverview',
      path: '/gis/overview',
      component: 'pc/gis/Overview',
      meta: { title: '园区地图总览', icon: 'MapLocation' }
    },
    {
      id: 'M-GIS-PLOT',
      name: 'GisPlot',
      path: '/gis/plot',
      component: 'pc/gis/Plot',
      meta: { title: '地块档案管理', icon: 'Position' }
    },
    {
      id: 'M-GIS-LAYER',
      name: 'GisLayer',
      path: '/gis/layer',
      component: 'pc/gis/Layers',
      meta: { title: '图层管理', icon: 'Operation' }
    }
  ]
}

const iotMenus = {
  id: 'M-IOT',
  path: '/iot',
  meta: { title: '物联监控', icon: 'Cpu' },
  children: [
    {
      id: 'M-IOT-DEVICE',
      name: 'IotDevice',
      path: '/iot/devices',
      component: 'pc/iot/Device',
      meta: { title: '设备台账', icon: 'Grid' }
    },
    {
      id: 'M-IOT-SENSOR',
      name: 'IotSensor',
      path: '/iot/sensor',
      component: 'pc/iot/Sensor',
      meta: { title: '传感器数据监测', icon: 'DataLine' }
    },
    {
      id: 'M-IOT-VIDEO',
      name: 'IotVideo',
      path: '/iot/video',
      component: 'pc/iot/Video',
      meta: { title: '视频监控', icon: 'VideoCamera' }
    },
    {
      id: 'M-IOT-ALARM',
      name: 'IotAlarm',
      path: '/iot/alarm',
      component: 'pc/iot/Alarm',
      meta: { title: '告警列表', icon: 'Bell' }
    },
    {
      id: 'M-IOT-STRATEGY',
      name: 'IotStrategy',
      path: '/iot/strategy',
      component: 'pc/iot/Strategy',
      meta: { title: '设备联动策略', icon: 'Connection' }
    },
    {
      id: 'M-IOT-CONTROL',
      name: 'IotControl',
      path: '/iot/control',
      component: 'pc/iot/Control',
      meta: { title: '设备远程控制', icon: 'Operation' }
    }
  ]
}

const staffMenu = {
  id: 'M-SYSTEM-STAFF',
  name: 'SystemStaff',
  path: '/system/staff',
  component: 'pc/system/Staff',
  meta: { title: '人员管理', icon: 'UserFilled' }
}

const farmItems = [
  {
    id: 'M-FARM-PLAN',
    name: 'FarmPlan',
    path: '/farm/plans',
    component: 'pc/farm/Plan',
    meta: { title: '农事计划', icon: 'Calendar' }
  },
  {
    id: 'M-FARM-LEDGER',
    name: 'FarmLedger',
    path: '/farm/ledger',
    component: 'pc/farm/Ledger',
    meta: { title: '农事台账', icon: 'Notebook' }
  },
  {
    id: 'M-FARM-INPUT',
    name: 'FarmInput',
    path: '/farm/inputs',
    component: 'pc/farm/Input',
    meta: { title: '农资领用', icon: 'Box' }
  },
  {
    id: 'M-FARM-HARVEST',
    name: 'FarmHarvest',
    path: '/farm/harvest',
    component: 'pc/farm/Harvest',
    meta: { title: '采收登记', icon: 'Cherry' }
  }
]

// 农事溯源：农事作业 + 人员 + 溯源批次 + GIS 地图归入同一业务模块
const farmMenus = {
  id: 'M-FARM',
  path: '/farm',
  meta: { title: '农事溯源', icon: 'Calendar' },
  children: [...farmItems, staffMenu, ...traceMenus.children, ...gisMenus.children]
}

// 仅农事作业（农户端使用）
const farmBaseMenus = {
  id: 'M-FARM',
  path: '/farm',
  meta: { title: '农事溯源', icon: 'Calendar' },
  children: farmItems
}

// 仅溯源批次与检测报告（监管人员使用）
const traceGroupMenus = {
  id: 'M-TRACE',
  path: '/trace',
  meta: { title: '农事溯源', icon: 'Postcard' },
  children: traceMenus.children
}

const screenMenus = {
  id: 'M-SCREEN',
  path: '/screen',
  meta: { title: '可视化大屏', icon: 'Monitor' },
  children: [
    {
      id: 'M-SCREEN-OVERVIEW',
      path: '/screen/overview',
      meta: { title: '智慧农业总览大屏', icon: 'DataBoard' }
    },
    {
      id: 'M-SCREEN-ENV',
      path: '/screen/environment',
      meta: { title: '环境监测大屏', icon: 'Sunny' }
    },
    {
      id: 'M-SCREEN-FARM',
      path: '/screen/farm',
      meta: { title: '农事与采收统计大屏', icon: 'Tickets' }
    },
    {
      id: 'M-SCREEN-DEVICE',
      path: '/screen/device',
      meta: { title: '设备运维大屏', icon: 'Cpu' }
    }
  ]
}

const h5Menus = {
  id: 'M-H5',
  path: '/h5',
  meta: { title: '扫码溯源', icon: 'Cellphone' },
  children: [
    {
      id: 'M-H5-START',
      path: '/h5/trace/start',
      meta: { title: '溯源首页', icon: 'Postcard' }
    },
    {
      id: 'M-H5-DETAIL',
      path: '/h5/trace/detail',
      meta: { title: '溯源详情', icon: 'DocumentChecked' }
    },
    {
      id: 'M-H5-REPORT',
      path: '/h5/trace/report',
      meta: { title: '检测报告公示', icon: 'Tickets' }
    },
    {
      id: 'M-H5-VERIFY',
      path: '/h5/trace/verify',
      meta: { title: '防伪验证', icon: 'Lock' }
    }
  ]
}

// 登录鉴权：工作台与个人中心（对应静态路由，无需动态注册）
const authMenus = {
  id: 'M-AUTH',
  path: '/auth',
  meta: { title: '登录鉴权', icon: 'User' },
  children: [
    { id: 'M-AUTH-HOME', path: '/dashboard', meta: { title: '工作台首页', icon: 'Odometer' } },
    { id: 'M-AUTH-PROFILE', path: '/profile/basic', meta: { title: '基本资料', icon: 'Contact' } },
    { id: 'M-AUTH-PASSWORD', path: '/profile/password', meta: { title: '修改密码', icon: 'Lock' } }
  ]
}

// 数据大屏：数据分析 + 报表分析 + 四套大屏
const dataMenus = {
  id: 'M-DATA',
  path: '/data',
  meta: { title: '数据大屏', icon: 'Monitor' },
  children: [overviewMenu, growthMenu, pestMenu, ...reportMenus.children, ...screenMenus.children]
}

// 平台完整菜单：严格按《体系结构设计报告》6 大业务模块划分
export const menusByRole = {
  admin: [authMenus, systemMenus, iotMenus, farmMenus, h5Menus, dataMenus],
  // 园区管理员：园区生产、溯源、设备与数据看板，不含平台级系统配置
  manager: [authMenus, iotMenus, farmMenus, h5Menus, dataMenus],
  // 运维人员：设备监控、告警处置、联动策略与远程控制
  operator: [authMenus, iotMenus, dataMenus],
  // 农户：移动端作业为主，PC 端保留工作台与农事入口
  worker: [authMenus, farmBaseMenus],
  // 监管人员：农残报告审查、溯源访问量与合规性核查
  regulator: [authMenus, traceGroupMenus, h5Menus, dataMenus]
}
