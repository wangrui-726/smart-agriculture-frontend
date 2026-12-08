// 农事模块演示数据：计划工单、生产台账、农资库存、采收批次
export const farmPlans = [
  { id: 1, orderNo: 'WO20261105001', plot: '1 号温室 A 区', content: '番茄整枝打杈', owner: '李阳', deadline: '2026-11-06', status: '待派发' },
  { id: 2, orderNo: 'WO20261105002', plot: '2 号温室 B 区', content: '黄瓜水肥冲施', owner: '张敏', deadline: '2026-11-05', status: '进行中' },
  { id: 3, orderNo: 'WO20261105003', plot: '3 号温室 C 区', content: '草莓病虫害巡查', owner: '赵磊', deadline: '2026-11-05', status: '已完成' },
  { id: 4, orderNo: 'WO20261105004', plot: '育苗区', content: '生菜补光策略执行', owner: '王芮', deadline: '2026-11-07', status: '进行中' },
  { id: 5, orderNo: 'WO20261105005', plot: '4 号温室', content: '辣椒采收准备', owner: '刘娜', deadline: '2026-11-04', status: '已逾期' },
  { id: 6, orderNo: 'WO20261105006', plot: '1 号温室 B 区', content: '番茄蘸花授粉', owner: '周雨', deadline: '2026-11-06', status: '待派发' },
  { id: 7, orderNo: 'WO20261105007', plot: '2 号温室 A 区', content: '滴灌带检修更换', owner: '陈浩', deadline: '2026-11-08', status: '进行中' },
  { id: 8, orderNo: 'WO20261105008', plot: '5 号温室', content: '棚膜清洁除尘', owner: '孙悦', deadline: '2026-11-09', status: '待派发' }
]

export const farmLedgers = [
  { id: 1, time: '2026-11-05 09:20', type: '整枝', content: '1 号温室番茄整枝打杈，去除侧枝 120 株', operator: '李阳', plot: '1 号温室 A 区' },
  { id: 2, time: '2026-11-05 08:40', type: '水肥', content: '2 号温室黄瓜水肥冲施，水溶肥 15kg', operator: '张敏', plot: '2 号温室 B 区' },
  { id: 3, time: '2026-11-05 08:05', type: '环控', content: '育苗区补光灯定时开启，累计补光 4 小时', operator: '王芮', plot: '育苗区' },
  { id: 4, time: '2026-11-04 17:30', type: '植保', content: '3 号温室草莓病虫害巡查，未发现异常', operator: '赵磊', plot: '3 号温室 C 区' },
  { id: 5, time: '2026-11-04 15:10', type: '采收', content: '4 号温室辣椒采收 860kg，A 级占比 78%', operator: '刘娜', plot: '4 号温室' },
  { id: 6, time: '2026-11-04 10:25', type: '授粉', content: '1 号温室番茄蘸花授粉，完成 300 株', operator: '周雨', plot: '1 号温室 B 区' },
  { id: 7, time: '2026-11-03 16:50', type: '整枝', content: '2 号温室黄瓜落蔓整枝，清理病叶', operator: '陈浩', plot: '2 号温室 A 区' },
  { id: 8, time: '2026-11-03 14:15', type: '植保', content: '5 号温室悬挂黄板 40 张，防治白粉虱', operator: '孙悦', plot: '5 号温室' },
  { id: 9, time: '2026-11-03 09:30', type: '水肥', content: '4 号温室滴灌系统冲洗，更换过滤器滤芯', operator: '李阳', plot: '4 号温室' },
  { id: 10, time: '2026-11-02 16:00', type: '采收', content: '2 号温室黄瓜采收 1240kg，B 级为主', operator: '张敏', plot: '2 号温室 B 区' }
]

export const farmInputs = [
  { id: 1, name: '番茄种子', category: '种子种苗', unit: '包', quantity: 12, warning: 20, supplier: '寿光种业' },
  { id: 2, name: '大量元素水溶肥', category: '肥料', unit: '袋', quantity: 36, warning: 20, supplier: '中化农业' },
  { id: 3, name: '生物农药', category: '农药', unit: '瓶', quantity: 8, warning: 15, supplier: '绿源生物' },
  { id: 4, name: 'PO 农膜', category: '农膜', unit: '卷', quantity: 5, warning: 4, supplier: '鲁华塑业' },
  { id: 5, name: '滴灌带', category: '工具耗材', unit: '卷', quantity: 3, warning: 6, supplier: '大禹节水' },
  { id: 6, name: '黄瓜嫁接苗', category: '种子种苗', unit: '盘', quantity: 60, warning: 40, supplier: '育苗中心' },
  { id: 7, name: '磷酸二氢钾', category: '肥料', unit: '袋', quantity: 18, warning: 12, supplier: '云图控股' },
  { id: 8, name: '黄板', category: '工具耗材', unit: '箱', quantity: 2, warning: 5, supplier: '绿康农资' }
]

export const farmHarvests = [
  { id: 1, batchNo: 'HV20261105001', crop: '番茄', weight: 1580, grade: 'A', operator: '刘娜', time: '2026-11-05 09:20', plot: '1 号温室 A 区' },
  { id: 2, batchNo: 'HV20261104002', crop: '黄瓜', weight: 1240, grade: 'B', operator: '张敏', time: '2026-11-04 16:10', plot: '2 号温室 B 区' },
  { id: 3, batchNo: 'HV20261104001', crop: '辣椒', weight: 860, grade: 'A', operator: '李阳', time: '2026-11-04 10:35', plot: '4 号温室' },
  { id: 4, batchNo: 'HV20261103003', crop: '草莓', weight: 320, grade: 'A', operator: '赵磊', time: '2026-11-03 15:45', plot: '3 号温室 C 区' },
  { id: 5, batchNo: 'HV20261103002', crop: '生菜', weight: 680, grade: 'B', operator: '王芮', time: '2026-11-03 11:20', plot: '育苗区' },
  { id: 6, batchNo: 'HV20261103001', crop: '茄子', weight: 940, grade: 'A', operator: '周雨', time: '2026-11-03 08:50', plot: '5 号温室' },
  { id: 7, batchNo: 'HV20261102002', crop: '番茄', weight: 1320, grade: 'C', operator: '陈浩', time: '2026-11-02 17:00', plot: '1 号温室 B 区' },
  { id: 8, batchNo: 'HV20261102001', crop: '黄瓜', weight: 1100, grade: 'A', operator: '孙悦', time: '2026-11-02 09:30', plot: '2 号温室 A 区' },
  { id: 9, batchNo: 'HV20261101001', crop: '辣椒', weight: 720, grade: 'B', operator: '刘娜', time: '2026-11-01 14:25', plot: '4 号温室' },
  { id: 10, batchNo: 'HV20261031001', crop: '草莓', weight: 290, grade: 'A', operator: '赵磊', time: '2026-10-31 10:10', plot: '3 号温室 C 区' }
]

export const checkinStartPhoto = '/images/plan/checkin-start.jpg'
export const checkinFinishPhoto = '/images/plan/checkin-finish.jpg'
