# 智慧农业综合管理平台

基于 Vue 3 + Vite 的智慧农业前端项目，包含 PC 管理端、可视化大屏、消费者溯源 H5 与农户移动端。所有业务数据通过本地 Mock 服务模拟，无需后端即可运行。

## 技术栈

- Vue 3、Vite、Vue Router、Pinia
- Element Plus（PC 管理端）
- Vant 4（移动端 H5）
- ECharts（图表与大屏）
- Axios + Mock.js（请求封装与本地 Mock）

## 启动方式

```bash
npm install
npm run dev
```

默认访问地址：`http://localhost:5173`

```bash
npm run build
npm run preview
```

## 演示账号

| 角色 | 账号 | 密码 | 登录入口 |
| --- | --- | --- | --- |
| 系统超级管理员 | admin | 123456 | PC `/login` |
| 园区管理员 | manager | 123456 | PC `/login` |
| 运维人员 | operator | 123456 | PC `/login` |
| 监管人员 | regulator | 123456 | PC `/login` |
| 农户 | worker | 123456 | 移动端 `/m/login` |

PC 登录页需输入右侧 4 位图形验证码；移动端可使用“指纹快捷登录”，登录页已默认填入农户演示账号。

## 页面入口

- PC 登录：`/login`
- 工作台首页：`/dashboard`
- 数据分析总览：`/dashboard/overview`
- 移动端登录：`/m/login`
- 移动端工作台：`/m/dashboard`
- 可视化大屏：`/screen/overview`
- 消费者溯源 H5：`/h5/trace/start`

## 目录结构

```
mock/                     Mock 服务与数据
src/
├── api/                  按业务划分的接口封装
├── assets/styles/        全局样式与主题变量
├── components/           通用组件
├── composables/          组合式函数
├── directives/           权限指令
├── layout/               PC / 大屏 / H5 / 移动端布局
├── router/               路由与导航守卫
├── stores/               Pinia 状态（用户、权限、租户）
├── utils/                请求、权限、格式化等工具
└── views/
    ├── pc/               PC 管理端（Login.vue、Dashboard.vue，模块目录内按页面命名）
    ├── screen/           可视化大屏（Overview.vue、Environment.vue 等）
    ├── h5/trace/         消费者溯源 H5（Start.vue、Detail.vue 等）
    └── mobile/           农户移动端（每页一个 .vue 文件）
```

页面不再使用“同名文件夹 + index.vue”的嵌套方式。PC 页面直接放在所属模块目录中，例如 `pc/system/User.vue`、`pc/iot/Device.vue`、`pc/farm/Plan.vue`。

## 功能模块

- 工作台：园区总览、待办事项、最新告警、快捷入口
- 数据分析：总览、作物长势、病虫害预警
- 系统配置：菜单权限、租户、人员、用户、角色
- 溯源管理：批次管理、农残检测报告
- 设备管理：设备台账、设备详情、传感器监测、视频监控、告警、联动策略、远程控制
- 农事管理：农事计划与工单、农事台账、农资领用、采收登记
- 报表分析：综合报表、告警统计、溯源统计
- GIS 地图：园区总览、地块档案、图层管理
- 可视化大屏：总览、环境监测、农事采收、设备运维
- 消费者 H5：溯源查询、溯源详情、检测报告、防伪验证
- 农户移动端：登录、工作台、环境、视频、控制、告警、工单、地块、采收、个人中心

## 路由约定

- PC 端菜单由 Mock 接口按角色下发，动态注册到 `Root` 布局下。
- `/m` 为农户移动端独立入口，使用本地登录状态与移动端布局。
- `/h5` 为消费者溯源页面，无需登录。
- 《前端页面清单》中的部分路径通过重定向映射到项目实际路由，例如 `/system/menus` → `/system/menu`、`/analysis/overview` → `/dashboard/overview`。
