-- 智慧农业综合管理平台 演示数据（由 mock 数据生成）
-- 执行顺序：01_core.sql -> 03_farm_trace.sql -> 04_iot.sql -> 05_gis_report.sql -> 06_screen_mobile_h5.sql -> 99_seed.sql
USE smart_agriculture;
SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM sys_login_log;
DELETE FROM sys_operation_log;
DELETE FROM sys_staff;
DELETE FROM sys_role_permission;
DELETE FROM sys_permission;
DELETE FROM sys_role_menu_config;
DELETE FROM sys_menu;
DELETE FROM sys_role;
DELETE FROM sys_user;
DELETE FROM sys_tenant;
DELETE FROM farm_plan_checkin;
DELETE FROM farm_plan;
DELETE FROM farm_ledger;
DELETE FROM farm_input_record;
DELETE FROM farm_input;
DELETE FROM farm_harvest;
DELETE FROM trace_report_item;
DELETE FROM trace_report;
DELETE FROM trace_batch;
DELETE FROM iot_metric;
DELETE FROM iot_plot;
DELETE FROM iot_sensor;
DELETE FROM iot_sensor_series;
DELETE FROM iot_camera;
DELETE FROM iot_alarm;
DELETE FROM iot_device;
DELETE FROM iot_device_comm_log;
DELETE FROM iot_strategy;
DELETE FROM iot_control_device;
DELETE FROM iot_command_log;
DELETE FROM gis_plot;
DELETE FROM gis_layer;
DELETE FROM gis_poi;
DELETE FROM gis_irrigation_zone;
DELETE FROM gis_road;
DELETE FROM pest_warning;
DELETE FROM report_catalog;
DELETE FROM report_record;
DELETE FROM mobile_work_log;
DELETE FROM mobile_control_device;
DELETE FROM mobile_harvest;
DELETE FROM mobile_alert;
DELETE FROM h5_scan_record;
DELETE FROM h5_trace_record;
DELETE FROM stat_snapshot;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO sys_tenant (id,name,short_name,code,contact,phone,status,plan,created_at) VALUES
  ('tenant001','智慧农业示范园','示范园','SX-JK-2026-11-02','王芮','13800000021','active','标准版','2026-11-02'),
  ('tenant002','绿野生态农场','绿野农场','TENANT-002','李明','13900000032','active','基础版','2026-11-05'),
  ('tenant003','云岭果蔬基地','云岭基地','TENANT-003','赵芸','13700000043','disabled','旗舰版','2026-10-18'),
  ('tenant004','沃野家庭农场','沃野农场','TENANT-004','陈晨','13600000054','active','基础版','2026-09-12'),
  ('tenant005','青禾蔬菜合作社','青禾合作社','TENANT-005','刘洋','13500000065','disabled','标准版','2026-08-30'),
  ('tenant006','丰泽农业园区','丰泽园区','TENANT-006','周静','13400000076','active','旗舰版','2026-07-06');

INSERT INTO sys_user (username,password,real_name,phone,email,role_key,role_name,tenant_id,dept_name,avatar,department,base,status,last_login,permissions,created_at) VALUES
  ('admin','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','王芮','13800000021','wangrui@demo.farm','admin','系统超级管理员','tenant001','平台运营部','','平台运营部','智慧农业示范园区','启用',NULL,'*:*:*','2026-11-02'),
  ('manager','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','李阳','13800000022','liyang@demo.farm','manager','园区管理员','tenant001','园区生产部','','园区生产部','智慧农业示范园区','启用',NULL,'dashboard:overview:view,dashboard:growth:view,dashboard:pest:view,farm:*:*,trace:*:*,report:*:*,gis:*:*,iot:device:list,iot:alarm:list,iot:alarm:handle','2026-11-02'),
  ('operator','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','张敏','13800000033','zhangmin@demo.farm','operator','运维人员','tenant001','设备运维部','','设备运维部','智慧农业示范园区','启用',NULL,'dashboard:overview:view,iot:device:list,iot:sensor:list,iot:video:list,iot:alarm:list,iot:alarm:handle,iot:strategy:list,iot:control:execute,report:alarm:list','2026-11-02'),
  ('worker','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','张大山','13800000055','worker@demo.farm','worker','农户','tenant001','A 区种植组','','A 区种植组','智慧农业示范园区','启用',NULL,'iot:device:view,farm:workorder:accept,farm:attendance:add','2026-11-02'),
  ('regulator','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','陈建国','13800000044','regulator@demo.farm','regulator','监管人员','tenant001','农产品质量监管科','','农产品质量监管科','智慧农业示范园区','启用',NULL,'dashboard:overview:view,trace:batch:list,trace:report:list,trace:report:detail,report:trace:list,report:alarm:list,h5:trace:view,h5:trace:report','2026-11-02'),
  ('admin2','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','李明','13900000032','liming@demo.farm','manager','园区管理员','tenant002','绿野农场管理部','','绿野农场管理部','智慧农业示范园区','启用',NULL,'*:*:*','2026-11-02'),
  ('wangrui','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','王芮','13800000001','wangrui@example.com','admin','系统超级管理员','tenant001','平台运营部','','平台运营部','智慧农业示范园区','启用','2026-11-03 09:12','dashboard','2026-11-02'),
  ('liyang','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','李阳','13800000002','liyang@example.com','manager','园区管理员','tenant001','基地生产部','','基地生产部','一号种植基地','启用','2026-11-03 08:44','dashboard','2026-11-02'),
  ('zhangmin','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','张敏','13800000003','zhangmin@example.com','operator','运维人员','tenant001','设备运维部','','设备运维部','二号种植基地','启用','2026-11-02 17:26','dashboard','2026-11-02'),
  ('chenjie','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','陈杰','13800000004','chenjie@example.com','regulator','监管人员','tenant001','数据分析部','','数据分析部','智慧农业示范园区','停用','2026-10-30 14:02','dashboard','2026-11-02'),
  ('liuna','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','刘娜','13800000005','liuna@example.com','manager','园区管理员','tenant001','基地生产部','','基地生产部','三号种植基地','启用','2026-11-01 11:20','dashboard','2026-11-02'),
  ('zhaolei','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','赵磊','13800000006','zhaolei@example.com','operator','运维人员','tenant001','设备运维部','','设备运维部','一号种植基地','启用','2026-11-03 07:58','dashboard','2026-11-02'),
  ('sunqi','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','孙琪','13800000007','sunqi@example.com','worker','农户','tenant001','外部协作','','外部协作','四号种植基地','停用','2026-10-28 16:40','dashboard','2026-11-02'),
  ('zhouyu','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','周雨','13800000008','zhouyu@example.com','regulator','监管人员','tenant001','数据分析部','','数据分析部','智慧农业示范园区','启用','2026-11-02 10:18','dashboard','2026-11-02'),
  ('wufan','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','吴凡','13800000009','wufan@example.com','manager','园区管理员','tenant001','基地生产部','','基地生产部','二号种植基地','启用','2026-11-03 09:56','dashboard','2026-11-02'),
  ('zhengshuang','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','郑爽','13800000010','zhengshuang@example.com','operator','运维人员','tenant001','设备运维部','','设备运维部','三号种植基地','启用','2026-11-01 15:12','dashboard','2026-11-02'),
  ('hejun','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','何军','13800000011','hejun@example.com','worker','农户','tenant001','外部协作','','外部协作','四号种植基地','启用','2026-10-31 09:03','dashboard','2026-11-02'),
  ('guoxi','$2b$10$8WtptIcyHGp.X2FZHy63AuM1SWpNdQrsWibqUJZiumOG6l/V05EYO','郭溪','13800000012','guoxi@example.com','regulator','监管人员','tenant001','数据分析部','','数据分析部','智慧农业示范园区','停用','2026-10-27 13:37','dashboard','2026-11-02');

INSERT INTO sys_role (role_key,name,description,user_count) VALUES
  ('admin','系统超级管理员','平台底层维护：租户、菜单、用户与安全审计',1),
  ('manager','园区管理员','农事计划、工单调度、农资与溯源批次管理',2),
  ('operator','运维人员','设备监控、告警处置与自动化策略配置',1),
  ('worker','农户','移动端接单、现场打卡与采收登记',1),
  ('regulator','监管人员','审查农残报告、溯源访问量与操作合规性',1);

INSERT INTO sys_menu (id,parent_id,name,type,path,component,permission,icon,sort,status) VALUES
  ('G1',NULL,'登录鉴权','dir','/auth','','','User',1,'active'),
  ('A1','G1','工作台首页','menu','/dashboard','pc/Dashboard','auth:home:view','Odometer',1,'active'),
  ('A2','G1','基本资料','menu','/profile/basic','pc/profile/Basic','auth:profile:view','Contact',2,'active'),
  ('A3','G1','修改密码','menu','/profile/password','pc/profile/Password','auth:password:edit','Lock',3,'active'),
  ('G2',NULL,'基础管理','dir','/system','','','Setting',2,'active'),
  ('M21','G2','菜单权限管理','menu','/system/menu','pc/system/Menu','system:menu:list','Menu',1,'active'),
  ('M211','M21','新增菜单','button','','','system:menu:add','',1,'active'),
  ('M212','M21','编辑菜单','button','','','system:menu:edit','',2,'active'),
  ('M213','M21','删除菜单','button','','','system:menu:delete','',3,'active'),
  ('M22','G2','租户管理','menu','/system/tenant','pc/system/Tenant','system:tenant:list','OfficeBuilding',2,'active'),
  ('M24','G2','用户管理','menu','/system/users','pc/system/User','system:user:list','User',3,'active'),
  ('M241','M24','新增用户','button','','','system:user:add','',1,'active'),
  ('M242','M24','编辑用户','button','','','system:user:edit','',2,'active'),
  ('M243','M24','删除用户','button','','','system:user:delete','',3,'active'),
  ('M25','G2','角色管理','menu','/system/roles','pc/system/Role','system:role:list','Avatar',4,'active'),
  ('M26','G2','日志审计','menu','/system/logs','pc/system/Logs','system:log:list','Document',5,'active'),
  ('G3',NULL,'物联监控','dir','/iot','','','Cpu',3,'active'),
  ('M41','G3','设备台账','menu','/iot/devices','pc/iot/Device','iot:device:list','Grid',1,'active'),
  ('M42','G3','传感器数据监测','menu','/iot/sensor','pc/iot/Sensor','iot:sensor:list','DataLine',2,'active'),
  ('M43','G3','视频监控','menu','/iot/video','pc/iot/Video','iot:video:list','VideoCamera',3,'active'),
  ('M44','G3','告警列表','menu','/iot/alarm','pc/iot/Alarm','iot:alarm:list','Bell',4,'active'),
  ('M441','M44','处理告警','button','','','iot:alarm:handle','',1,'active'),
  ('M45','G3','设备联动策略','menu','/iot/strategy','pc/iot/Strategy','iot:strategy:list','Connection',5,'active'),
  ('M46','G3','设备远程控制','menu','/iot/control','pc/iot/Control','iot:control:execute','Operation',6,'active'),
  ('G4',NULL,'农事溯源','dir','/farm','','','Calendar',4,'active'),
  ('M81','G4','农事计划','menu','/farm/plans','pc/farm/Plan','farm:plan:list','Calendar',1,'active'),
  ('M82','G4','农事台账','menu','/farm/ledger','pc/farm/Ledger','farm:ledger:list','Notebook',2,'active'),
  ('M83','G4','农资领用','menu','/farm/inputs','pc/farm/Input','farm:input:list','Box',3,'active'),
  ('M84','G4','采收登记','menu','/farm/harvest','pc/farm/Harvest','farm:harvest:list','Cherry',4,'active'),
  ('M23','G4','人员管理','menu','/system/staff','pc/system/Staff','system:staff:list','UserFilled',5,'active'),
  ('M31','G4','溯源批次管理','menu','/trace/batch','pc/trace/Batch','trace:batch:list','Files',6,'active'),
  ('M311','M31','生成溯源码','button','','','trace:batch:code','',1,'active'),
  ('M32','G4','农残检测报告','menu','/trace/report','pc/trace/Report','trace:report:list','DocumentChecked',7,'active'),
  ('M321','M32','查看检测报告','button','','','trace:report:detail','',1,'active'),
  ('M61','G4','园区地图总览','menu','/gis/overview','pc/gis/Overview','gis:overview:view','MapLocation',8,'active'),
  ('M62','G4','地块档案管理','menu','/gis/plot','pc/gis/Plot','gis:plot:list','Position',9,'active'),
  ('M621','M62','绘制地块边界','button','','','gis:plot:draw','',1,'active'),
  ('M63','G4','图层管理','menu','/gis/layer','pc/gis/Layers','gis:layer:list','Operation',10,'active'),
  ('G5',NULL,'扫码溯源','dir','/h5','','','Cellphone',5,'active'),
  ('M71','G5','溯源首页','menu','/h5/trace/start','h5/trace/Start','h5:trace:view','Postcard',1,'active'),
  ('M72','G5','溯源详情','menu','/h5/trace/detail','h5/trace/Detail','h5:trace:view','DocumentChecked',2,'active'),
  ('M73','G5','检测报告公示','menu','/h5/trace/report','h5/trace/Report','h5:trace:report','Tickets',3,'active'),
  ('M74','G5','防伪验证','menu','/h5/trace/verify','h5/trace/Verify','h5:trace:verify','Lock',4,'active'),
  ('G6',NULL,'数据大屏','dir','/data','','','Monitor',6,'active'),
  ('M11','G6','数据分析总览','menu','/dashboard/overview','pc/dashboard/Overview','dashboard:overview:view','Odometer',1,'active'),
  ('M12','G6','作物长势分析','menu','/dashboard/growth','pc/dashboard/Growth','dashboard:growth:view','TrendCharts',2,'active'),
  ('M13','G6','病虫害预警分析','menu','/dashboard/pest','pc/dashboard/Pest','dashboard:pest:view','Warning',3,'active'),
  ('M51','G6','综合报表中心','menu','/report/center','pc/report/Center','report:center:list','Document',4,'active'),
  ('M511','M51','生成报表','button','','','report:center:generate','',1,'active'),
  ('M52','G6','告警统计分析','menu','/report/alarm','pc/report/Alarm','report:alarm:list','Bell',5,'active'),
  ('M53','G6','溯源查询统计','menu','/report/trace','pc/report/Trace','report:trace:list','Share',6,'active'),
  ('S1','G6','智慧农业总览大屏','menu','/screen/overview','screen/Overview','screen:overview:view','Monitor',7,'active'),
  ('S2','G6','环境监测大屏','menu','/screen/environment','screen/Environment','screen:env:view','Monitor',8,'active'),
  ('S3','G6','农事与采收统计大屏','menu','/screen/farm','screen/Farm','screen:farm:view','Monitor',9,'active'),
  ('S4','G6','设备运维大屏','menu','/screen/device','screen/Device','screen:device:view','Monitor',10,'active');

INSERT INTO sys_permission (id,label,parent_id,sort) VALUES
  ('dashboard','数据分析',NULL,1),
  ('farm','农事管理',NULL,2),
  ('farm-plans','农事计划','farm',1),
  ('farm-ledger','农事台账','farm',2),
  ('farm-inputs','农资管理','farm',3),
  ('farm-harvest','采收管理','farm',4),
  ('iot','设备管理',NULL,3),
  ('iot-devices','设备台账','iot',1),
  ('iot-sensor','传感器监测','iot',2),
  ('iot-video','视频监控','iot',3),
  ('iot-alarm','告警列表','iot',4),
  ('iot-strategy','联动策略','iot',5),
  ('iot-control','远程控制','iot',6),
  ('trace','溯源管理',NULL,4),
  ('trace-batch','溯源批次','trace',1),
  ('trace-report','检测报告','trace',2),
  ('report','报表分析',NULL,5),
  ('report-center','综合报表中心','report',1),
  ('report-alarm','告警统计','report',2),
  ('report-trace','溯源查询统计','report',3),
  ('gis','GIS 地图',NULL,6),
  ('gis-overview','园区地图总览','gis',1),
  ('gis-plot','地块档案','gis',2),
  ('gis-layer','图层管理','gis',3),
  ('screen','可视化大屏',NULL,7),
  ('screen-overview','总览大屏','screen',1),
  ('screen-environment','环境监测大屏','screen',2),
  ('screen-farm','农事采收大屏','screen',3),
  ('screen-device','设备运维大屏','screen',4),
  ('h5','消费者溯源 H5',NULL,8),
  ('h5-trace','溯源详情','h5',1),
  ('h5-report','报告公示','h5',2),
  ('h5-verify','防伪验证','h5',3),
  ('system','系统配置',NULL,9),
  ('system-menu','菜单权限管理','system',1),
  ('system-tenant','租户管理','system',2),
  ('system-staff','人员管理','system',3),
  ('system-users','用户管理','system',4),
  ('system-roles','角色管理','system',5),
  ('profile','个人中心',NULL,10),
  ('profile-basic','基本资料','profile',1),
  ('profile-password','修改密码','profile',2);

INSERT INTO sys_role_permission (role_key,permission_key) VALUES
  ('admin','dashboard'),
  ('admin','farm'),
  ('admin','farm-plans'),
  ('admin','farm-ledger'),
  ('admin','farm-inputs'),
  ('admin','farm-harvest'),
  ('admin','iot'),
  ('admin','iot-devices'),
  ('admin','iot-sensor'),
  ('admin','iot-video'),
  ('admin','iot-alarm'),
  ('admin','iot-strategy'),
  ('admin','iot-control'),
  ('admin','trace'),
  ('admin','trace-batch'),
  ('admin','trace-report'),
  ('admin','report'),
  ('admin','report-center'),
  ('admin','report-alarm'),
  ('admin','report-trace'),
  ('admin','gis'),
  ('admin','gis-overview'),
  ('admin','gis-plot'),
  ('admin','gis-layer'),
  ('admin','screen'),
  ('admin','screen-overview'),
  ('admin','screen-environment'),
  ('admin','screen-farm'),
  ('admin','screen-device'),
  ('admin','h5'),
  ('admin','h5-trace'),
  ('admin','h5-report'),
  ('admin','h5-verify'),
  ('admin','system'),
  ('admin','system-menu'),
  ('admin','system-tenant'),
  ('admin','system-staff'),
  ('admin','system-users'),
  ('admin','system-roles'),
  ('admin','profile'),
  ('admin','profile-basic'),
  ('admin','profile-password'),
  ('manager','dashboard'),
  ('manager','farm'),
  ('manager','farm-plans'),
  ('manager','farm-ledger'),
  ('manager','farm-inputs'),
  ('manager','farm-harvest'),
  ('manager','iot'),
  ('manager','iot-devices'),
  ('manager','iot-alarm'),
  ('manager','trace'),
  ('manager','trace-batch'),
  ('manager','trace-report'),
  ('manager','report'),
  ('manager','report-center'),
  ('manager','report-alarm'),
  ('manager','report-trace'),
  ('manager','gis'),
  ('manager','gis-overview'),
  ('manager','gis-plot'),
  ('manager','gis-layer'),
  ('manager','screen'),
  ('manager','screen-overview'),
  ('manager','screen-environment'),
  ('manager','screen-farm'),
  ('manager','h5'),
  ('manager','h5-trace'),
  ('manager','h5-report'),
  ('manager','profile'),
  ('manager','profile-basic'),
  ('manager','profile-password'),
  ('operator','dashboard'),
  ('operator','iot'),
  ('operator','iot-devices'),
  ('operator','iot-sensor'),
  ('operator','iot-video'),
  ('operator','iot-alarm'),
  ('operator','iot-strategy'),
  ('operator','iot-control'),
  ('operator','report'),
  ('operator','report-alarm'),
  ('operator','screen'),
  ('operator','screen-device'),
  ('operator','profile'),
  ('operator','profile-basic'),
  ('operator','profile-password'),
  ('worker','dashboard'),
  ('worker','farm'),
  ('worker','farm-plans'),
  ('worker','farm-harvest'),
  ('worker','profile'),
  ('worker','profile-password'),
  ('regulator','dashboard'),
  ('regulator','trace'),
  ('regulator','trace-batch'),
  ('regulator','trace-report'),
  ('regulator','report'),
  ('regulator','report-trace'),
  ('regulator','report-alarm'),
  ('regulator','h5'),
  ('regulator','h5-trace'),
  ('regulator','h5-report'),
  ('regulator','h5-verify'),
  ('regulator','profile'),
  ('regulator','profile-basic'),
  ('regulator','profile-password');

INSERT INTO sys_role_menu_config (role_key,payload) VALUES
  ('admin','[{"id":"M-AUTH","path":"/auth","meta":{"title":"登录鉴权","icon":"User"},"children":[{"id":"M-AUTH-HOME","path":"/dashboard","meta":{"title":"工作台首页","icon":"Odometer"}},{"id":"M-AUTH-PROFILE","path":"/profile/basic","meta":{"title":"基本资料","icon":"Contact"}},{"id":"M-AUTH-PASSWORD","path":"/profile/password","meta":{"title":"修改密码","icon":"Lock"}}]},{"id":"M-SYSTEM","path":"/system","meta":{"title":"基础管理","icon":"Setting"},"children":[{"id":"M-SYSTEM-MENU","name":"SystemMenu","path":"/system/menu","component":"pc/system/Menu","meta":{"title":"菜单权限管理","icon":"Menu"}},{"id":"M-SYSTEM-TENANT","name":"SystemTenant","path":"/system/tenant","component":"pc/system/Tenant","meta":{"title":"租户管理","icon":"OfficeBuilding"}},{"id":"M-SYSTEM-USER","name":"SystemUser","path":"/system/users","component":"pc/system/User","meta":{"title":"用户管理","icon":"User"}},{"id":"M-SYSTEM-ROLE","name":"SystemRole","path":"/system/roles","component":"pc/system/Role","meta":{"title":"角色管理","icon":"Avatar"}},{"id":"M-SYSTEM-LOG","name":"SystemLog","path":"/system/logs","component":"pc/system/Logs","meta":{"title":"日志审计","icon":"Document"}}]},{"id":"M-IOT","path":"/iot","meta":{"title":"物联监控","icon":"Cpu"},"children":[{"id":"M-IOT-DEVICE","name":"IotDevice","path":"/iot/devices","component":"pc/iot/Device","meta":{"title":"设备台账","icon":"Grid"}},{"id":"M-IOT-SENSOR","name":"IotSensor","path":"/iot/sensor","component":"pc/iot/Sensor","meta":{"title":"传感器数据监测","icon":"DataLine"}},{"id":"M-IOT-VIDEO","name":"IotVideo","path":"/iot/video","component":"pc/iot/Video","meta":{"title":"视频监控","icon":"VideoCamera"}},{"id":"M-IOT-ALARM","name":"IotAlarm","path":"/iot/alarm","component":"pc/iot/Alarm","meta":{"title":"告警列表","icon":"Bell"}},{"id":"M-IOT-STRATEGY","name":"IotStrategy","path":"/iot/strategy","component":"pc/iot/Strategy","meta":{"title":"设备联动策略","icon":"Connection"}},{"id":"M-IOT-CONTROL","name":"IotControl","path":"/iot/control","component":"pc/iot/Control","meta":{"title":"设备远程控制","icon":"Operation"}}]},{"id":"M-FARM","path":"/farm","meta":{"title":"农事溯源","icon":"Calendar"},"children":[{"id":"M-FARM-PLAN","name":"FarmPlan","path":"/farm/plans","component":"pc/farm/Plan","meta":{"title":"农事计划","icon":"Calendar"}},{"id":"M-FARM-LEDGER","name":"FarmLedger","path":"/farm/ledger","component":"pc/farm/Ledger","meta":{"title":"农事台账","icon":"Notebook"}},{"id":"M-FARM-INPUT","name":"FarmInput","path":"/farm/inputs","component":"pc/farm/Input","meta":{"title":"农资领用","icon":"Box"}},{"id":"M-FARM-HARVEST","name":"FarmHarvest","path":"/farm/harvest","component":"pc/farm/Harvest","meta":{"title":"采收登记","icon":"Cherry"}},{"id":"M-SYSTEM-STAFF","name":"SystemStaff","path":"/system/staff","component":"pc/system/Staff","meta":{"title":"人员管理","icon":"UserFilled"}},{"id":"M-TRACE-BATCH","name":"TraceBatch","path":"/trace/batch","component":"pc/trace/Batch","meta":{"title":"溯源批次管理","icon":"Files"}},{"id":"M-TRACE-REPORT","name":"TraceReport","path":"/trace/report","component":"pc/trace/Report","meta":{"title":"农残检测报告","icon":"DocumentChecked"}},{"id":"M-GIS-OVERVIEW","name":"GisOverview","path":"/gis/overview","component":"pc/gis/Overview","meta":{"title":"园区地图总览","icon":"MapLocation"}},{"id":"M-GIS-PLOT","name":"GisPlot","path":"/gis/plot","component":"pc/gis/Plot","meta":{"title":"地块档案管理","icon":"Position"}},{"id":"M-GIS-LAYER","name":"GisLayer","path":"/gis/layer","component":"pc/gis/Layers","meta":{"title":"图层管理","icon":"Operation"}}]},{"id":"M-H5","path":"/h5","meta":{"title":"扫码溯源","icon":"Cellphone"},"children":[{"id":"M-H5-START","path":"/h5/trace/start","meta":{"title":"溯源首页","icon":"Postcard"}},{"id":"M-H5-DETAIL","path":"/h5/trace/detail","meta":{"title":"溯源详情","icon":"DocumentChecked"}},{"id":"M-H5-REPORT","path":"/h5/trace/report","meta":{"title":"检测报告公示","icon":"Tickets"}},{"id":"M-H5-VERIFY","path":"/h5/trace/verify","meta":{"title":"防伪验证","icon":"Lock"}}]},{"id":"M-DATA","path":"/data","meta":{"title":"数据大屏","icon":"Monitor"},"children":[{"id":"M-DASHBOARD-OVERVIEW","name":"DashboardOverview","path":"/dashboard/overview","component":"pc/dashboard/Overview","meta":{"title":"数据分析总览","icon":"TrendCharts"}},{"id":"M-DASHBOARD-GROWTH","name":"DashboardGrowth","path":"/dashboard/growth","component":"pc/dashboard/Growth","meta":{"title":"作物长势分析","icon":"TrendCharts"}},{"id":"M-DASHBOARD-PEST","name":"DashboardPest","path":"/dashboard/pest","component":"pc/dashboard/Pest","meta":{"title":"病虫害预警分析","icon":"Warning"}},{"id":"M-REPORT-CENTER","name":"ReportCenter","path":"/report/center","component":"pc/report/Center","meta":{"title":"综合报表中心","icon":"Document"}},{"id":"M-REPORT-ALARM","name":"ReportAlarm","path":"/report/alarm","component":"pc/report/Alarm","meta":{"title":"告警统计分析","icon":"Bell"}},{"id":"M-REPORT-TRACE","name":"ReportTrace","path":"/report/trace","component":"pc/report/Trace","meta":{"title":"溯源查询统计","icon":"Share"}},{"id":"M-SCREEN-OVERVIEW","path":"/screen/overview","meta":{"title":"智慧农业总览大屏","icon":"DataBoard"}},{"id":"M-SCREEN-ENV","path":"/screen/environment","meta":{"title":"环境监测大屏","icon":"Sunny"}},{"id":"M-SCREEN-FARM","path":"/screen/farm","meta":{"title":"农事与采收统计大屏","icon":"Tickets"}},{"id":"M-SCREEN-DEVICE","path":"/screen/device","meta":{"title":"设备运维大屏","icon":"Cpu"}}]}]'),
  ('manager','[{"id":"M-AUTH","path":"/auth","meta":{"title":"登录鉴权","icon":"User"},"children":[{"id":"M-AUTH-HOME","path":"/dashboard","meta":{"title":"工作台首页","icon":"Odometer"}},{"id":"M-AUTH-PROFILE","path":"/profile/basic","meta":{"title":"基本资料","icon":"Contact"}},{"id":"M-AUTH-PASSWORD","path":"/profile/password","meta":{"title":"修改密码","icon":"Lock"}}]},{"id":"M-IOT","path":"/iot","meta":{"title":"物联监控","icon":"Cpu"},"children":[{"id":"M-IOT-DEVICE","name":"IotDevice","path":"/iot/devices","component":"pc/iot/Device","meta":{"title":"设备台账","icon":"Grid"}},{"id":"M-IOT-SENSOR","name":"IotSensor","path":"/iot/sensor","component":"pc/iot/Sensor","meta":{"title":"传感器数据监测","icon":"DataLine"}},{"id":"M-IOT-VIDEO","name":"IotVideo","path":"/iot/video","component":"pc/iot/Video","meta":{"title":"视频监控","icon":"VideoCamera"}},{"id":"M-IOT-ALARM","name":"IotAlarm","path":"/iot/alarm","component":"pc/iot/Alarm","meta":{"title":"告警列表","icon":"Bell"}},{"id":"M-IOT-STRATEGY","name":"IotStrategy","path":"/iot/strategy","component":"pc/iot/Strategy","meta":{"title":"设备联动策略","icon":"Connection"}},{"id":"M-IOT-CONTROL","name":"IotControl","path":"/iot/control","component":"pc/iot/Control","meta":{"title":"设备远程控制","icon":"Operation"}}]},{"id":"M-FARM","path":"/farm","meta":{"title":"农事溯源","icon":"Calendar"},"children":[{"id":"M-FARM-PLAN","name":"FarmPlan","path":"/farm/plans","component":"pc/farm/Plan","meta":{"title":"农事计划","icon":"Calendar"}},{"id":"M-FARM-LEDGER","name":"FarmLedger","path":"/farm/ledger","component":"pc/farm/Ledger","meta":{"title":"农事台账","icon":"Notebook"}},{"id":"M-FARM-INPUT","name":"FarmInput","path":"/farm/inputs","component":"pc/farm/Input","meta":{"title":"农资领用","icon":"Box"}},{"id":"M-FARM-HARVEST","name":"FarmHarvest","path":"/farm/harvest","component":"pc/farm/Harvest","meta":{"title":"采收登记","icon":"Cherry"}},{"id":"M-SYSTEM-STAFF","name":"SystemStaff","path":"/system/staff","component":"pc/system/Staff","meta":{"title":"人员管理","icon":"UserFilled"}},{"id":"M-TRACE-BATCH","name":"TraceBatch","path":"/trace/batch","component":"pc/trace/Batch","meta":{"title":"溯源批次管理","icon":"Files"}},{"id":"M-TRACE-REPORT","name":"TraceReport","path":"/trace/report","component":"pc/trace/Report","meta":{"title":"农残检测报告","icon":"DocumentChecked"}},{"id":"M-GIS-OVERVIEW","name":"GisOverview","path":"/gis/overview","component":"pc/gis/Overview","meta":{"title":"园区地图总览","icon":"MapLocation"}},{"id":"M-GIS-PLOT","name":"GisPlot","path":"/gis/plot","component":"pc/gis/Plot","meta":{"title":"地块档案管理","icon":"Position"}},{"id":"M-GIS-LAYER","name":"GisLayer","path":"/gis/layer","component":"pc/gis/Layers","meta":{"title":"图层管理","icon":"Operation"}}]},{"id":"M-H5","path":"/h5","meta":{"title":"扫码溯源","icon":"Cellphone"},"children":[{"id":"M-H5-START","path":"/h5/trace/start","meta":{"title":"溯源首页","icon":"Postcard"}},{"id":"M-H5-DETAIL","path":"/h5/trace/detail","meta":{"title":"溯源详情","icon":"DocumentChecked"}},{"id":"M-H5-REPORT","path":"/h5/trace/report","meta":{"title":"检测报告公示","icon":"Tickets"}},{"id":"M-H5-VERIFY","path":"/h5/trace/verify","meta":{"title":"防伪验证","icon":"Lock"}}]},{"id":"M-DATA","path":"/data","meta":{"title":"数据大屏","icon":"Monitor"},"children":[{"id":"M-DASHBOARD-OVERVIEW","name":"DashboardOverview","path":"/dashboard/overview","component":"pc/dashboard/Overview","meta":{"title":"数据分析总览","icon":"TrendCharts"}},{"id":"M-DASHBOARD-GROWTH","name":"DashboardGrowth","path":"/dashboard/growth","component":"pc/dashboard/Growth","meta":{"title":"作物长势分析","icon":"TrendCharts"}},{"id":"M-DASHBOARD-PEST","name":"DashboardPest","path":"/dashboard/pest","component":"pc/dashboard/Pest","meta":{"title":"病虫害预警分析","icon":"Warning"}},{"id":"M-REPORT-CENTER","name":"ReportCenter","path":"/report/center","component":"pc/report/Center","meta":{"title":"综合报表中心","icon":"Document"}},{"id":"M-REPORT-ALARM","name":"ReportAlarm","path":"/report/alarm","component":"pc/report/Alarm","meta":{"title":"告警统计分析","icon":"Bell"}},{"id":"M-REPORT-TRACE","name":"ReportTrace","path":"/report/trace","component":"pc/report/Trace","meta":{"title":"溯源查询统计","icon":"Share"}},{"id":"M-SCREEN-OVERVIEW","path":"/screen/overview","meta":{"title":"智慧农业总览大屏","icon":"DataBoard"}},{"id":"M-SCREEN-ENV","path":"/screen/environment","meta":{"title":"环境监测大屏","icon":"Sunny"}},{"id":"M-SCREEN-FARM","path":"/screen/farm","meta":{"title":"农事与采收统计大屏","icon":"Tickets"}},{"id":"M-SCREEN-DEVICE","path":"/screen/device","meta":{"title":"设备运维大屏","icon":"Cpu"}}]}]'),
  ('operator','[{"id":"M-AUTH","path":"/auth","meta":{"title":"登录鉴权","icon":"User"},"children":[{"id":"M-AUTH-HOME","path":"/dashboard","meta":{"title":"工作台首页","icon":"Odometer"}},{"id":"M-AUTH-PROFILE","path":"/profile/basic","meta":{"title":"基本资料","icon":"Contact"}},{"id":"M-AUTH-PASSWORD","path":"/profile/password","meta":{"title":"修改密码","icon":"Lock"}}]},{"id":"M-IOT","path":"/iot","meta":{"title":"物联监控","icon":"Cpu"},"children":[{"id":"M-IOT-DEVICE","name":"IotDevice","path":"/iot/devices","component":"pc/iot/Device","meta":{"title":"设备台账","icon":"Grid"}},{"id":"M-IOT-SENSOR","name":"IotSensor","path":"/iot/sensor","component":"pc/iot/Sensor","meta":{"title":"传感器数据监测","icon":"DataLine"}},{"id":"M-IOT-VIDEO","name":"IotVideo","path":"/iot/video","component":"pc/iot/Video","meta":{"title":"视频监控","icon":"VideoCamera"}},{"id":"M-IOT-ALARM","name":"IotAlarm","path":"/iot/alarm","component":"pc/iot/Alarm","meta":{"title":"告警列表","icon":"Bell"}},{"id":"M-IOT-STRATEGY","name":"IotStrategy","path":"/iot/strategy","component":"pc/iot/Strategy","meta":{"title":"设备联动策略","icon":"Connection"}},{"id":"M-IOT-CONTROL","name":"IotControl","path":"/iot/control","component":"pc/iot/Control","meta":{"title":"设备远程控制","icon":"Operation"}}]},{"id":"M-DATA","path":"/data","meta":{"title":"数据大屏","icon":"Monitor"},"children":[{"id":"M-DASHBOARD-OVERVIEW","name":"DashboardOverview","path":"/dashboard/overview","component":"pc/dashboard/Overview","meta":{"title":"数据分析总览","icon":"TrendCharts"}},{"id":"M-DASHBOARD-GROWTH","name":"DashboardGrowth","path":"/dashboard/growth","component":"pc/dashboard/Growth","meta":{"title":"作物长势分析","icon":"TrendCharts"}},{"id":"M-DASHBOARD-PEST","name":"DashboardPest","path":"/dashboard/pest","component":"pc/dashboard/Pest","meta":{"title":"病虫害预警分析","icon":"Warning"}},{"id":"M-REPORT-CENTER","name":"ReportCenter","path":"/report/center","component":"pc/report/Center","meta":{"title":"综合报表中心","icon":"Document"}},{"id":"M-REPORT-ALARM","name":"ReportAlarm","path":"/report/alarm","component":"pc/report/Alarm","meta":{"title":"告警统计分析","icon":"Bell"}},{"id":"M-REPORT-TRACE","name":"ReportTrace","path":"/report/trace","component":"pc/report/Trace","meta":{"title":"溯源查询统计","icon":"Share"}},{"id":"M-SCREEN-OVERVIEW","path":"/screen/overview","meta":{"title":"智慧农业总览大屏","icon":"DataBoard"}},{"id":"M-SCREEN-ENV","path":"/screen/environment","meta":{"title":"环境监测大屏","icon":"Sunny"}},{"id":"M-SCREEN-FARM","path":"/screen/farm","meta":{"title":"农事与采收统计大屏","icon":"Tickets"}},{"id":"M-SCREEN-DEVICE","path":"/screen/device","meta":{"title":"设备运维大屏","icon":"Cpu"}}]}]'),
  ('worker','[{"id":"M-AUTH","path":"/auth","meta":{"title":"登录鉴权","icon":"User"},"children":[{"id":"M-AUTH-HOME","path":"/dashboard","meta":{"title":"工作台首页","icon":"Odometer"}},{"id":"M-AUTH-PROFILE","path":"/profile/basic","meta":{"title":"基本资料","icon":"Contact"}},{"id":"M-AUTH-PASSWORD","path":"/profile/password","meta":{"title":"修改密码","icon":"Lock"}}]},{"id":"M-FARM","path":"/farm","meta":{"title":"农事溯源","icon":"Calendar"},"children":[{"id":"M-FARM-PLAN","name":"FarmPlan","path":"/farm/plans","component":"pc/farm/Plan","meta":{"title":"农事计划","icon":"Calendar"}},{"id":"M-FARM-LEDGER","name":"FarmLedger","path":"/farm/ledger","component":"pc/farm/Ledger","meta":{"title":"农事台账","icon":"Notebook"}},{"id":"M-FARM-INPUT","name":"FarmInput","path":"/farm/inputs","component":"pc/farm/Input","meta":{"title":"农资领用","icon":"Box"}},{"id":"M-FARM-HARVEST","name":"FarmHarvest","path":"/farm/harvest","component":"pc/farm/Harvest","meta":{"title":"采收登记","icon":"Cherry"}}]}]'),
  ('regulator','[{"id":"M-AUTH","path":"/auth","meta":{"title":"登录鉴权","icon":"User"},"children":[{"id":"M-AUTH-HOME","path":"/dashboard","meta":{"title":"工作台首页","icon":"Odometer"}},{"id":"M-AUTH-PROFILE","path":"/profile/basic","meta":{"title":"基本资料","icon":"Contact"}},{"id":"M-AUTH-PASSWORD","path":"/profile/password","meta":{"title":"修改密码","icon":"Lock"}}]},{"id":"M-TRACE","path":"/trace","meta":{"title":"农事溯源","icon":"Postcard"},"children":[{"id":"M-TRACE-BATCH","name":"TraceBatch","path":"/trace/batch","component":"pc/trace/Batch","meta":{"title":"溯源批次管理","icon":"Files"}},{"id":"M-TRACE-REPORT","name":"TraceReport","path":"/trace/report","component":"pc/trace/Report","meta":{"title":"农残检测报告","icon":"DocumentChecked"}}]},{"id":"M-H5","path":"/h5","meta":{"title":"扫码溯源","icon":"Cellphone"},"children":[{"id":"M-H5-START","path":"/h5/trace/start","meta":{"title":"溯源首页","icon":"Postcard"}},{"id":"M-H5-DETAIL","path":"/h5/trace/detail","meta":{"title":"溯源详情","icon":"DocumentChecked"}},{"id":"M-H5-REPORT","path":"/h5/trace/report","meta":{"title":"检测报告公示","icon":"Tickets"}},{"id":"M-H5-VERIFY","path":"/h5/trace/verify","meta":{"title":"防伪验证","icon":"Lock"}}]},{"id":"M-DATA","path":"/data","meta":{"title":"数据大屏","icon":"Monitor"},"children":[{"id":"M-DASHBOARD-OVERVIEW","name":"DashboardOverview","path":"/dashboard/overview","component":"pc/dashboard/Overview","meta":{"title":"数据分析总览","icon":"TrendCharts"}},{"id":"M-DASHBOARD-GROWTH","name":"DashboardGrowth","path":"/dashboard/growth","component":"pc/dashboard/Growth","meta":{"title":"作物长势分析","icon":"TrendCharts"}},{"id":"M-DASHBOARD-PEST","name":"DashboardPest","path":"/dashboard/pest","component":"pc/dashboard/Pest","meta":{"title":"病虫害预警分析","icon":"Warning"}},{"id":"M-REPORT-CENTER","name":"ReportCenter","path":"/report/center","component":"pc/report/Center","meta":{"title":"综合报表中心","icon":"Document"}},{"id":"M-REPORT-ALARM","name":"ReportAlarm","path":"/report/alarm","component":"pc/report/Alarm","meta":{"title":"告警统计分析","icon":"Bell"}},{"id":"M-REPORT-TRACE","name":"ReportTrace","path":"/report/trace","component":"pc/report/Trace","meta":{"title":"溯源查询统计","icon":"Share"}},{"id":"M-SCREEN-OVERVIEW","path":"/screen/overview","meta":{"title":"智慧农业总览大屏","icon":"DataBoard"}},{"id":"M-SCREEN-ENV","path":"/screen/environment","meta":{"title":"环境监测大屏","icon":"Sunny"}},{"id":"M-SCREEN-FARM","path":"/screen/farm","meta":{"title":"农事与采收统计大屏","icon":"Tickets"}},{"id":"M-SCREEN-DEVICE","path":"/screen/device","meta":{"title":"设备运维大屏","icon":"Cpu"}}]}]');

INSERT INTO sys_staff (id,tenant_id,name,staff_no,role,plot_name,phone,hire_date,month_hours,status,attendance_rate) VALUES
  ('S-tenant001-01','tenant001','张大山','STAFF-001','种植主管','A 区 1 号棚','13810000000','2021-03-08',186,'active',92),
  ('S-tenant001-02','tenant001','李秀兰','STAFF-002','技术员','A 区 2 号棚','13810000137','2022-05-16',174,'active',93),
  ('S-tenant001-03','tenant001','赵铁柱','STAFF-003','农机手','B 区农机站','13810000274','2020-09-01',168,'active',94),
  ('S-tenant001-04','tenant001','刘小梅','STAFF-004','植保员','B 区 3 号棚','13810000411','2023-02-20',162,'active',95),
  ('S-tenant001-05','tenant001','陈建国','STAFF-005','质检员','质检实验室','13810000548','2021-11-11',158,'active',96),
  ('S-tenant001-06','tenant001','周春梅','STAFF-006','种植农户','C 区 1 号棚','13810000685','2024-04-09',152,'active',97),
  ('S-tenant001-07','tenant001','孙志强','STAFF-007','仓库管理员','农资仓库','13810000822','2022-08-23',149,'active',98),
  ('S-tenant001-08','tenant001','吴桂芳','STAFF-008','种植农户','C 区 2 号棚','13810000959','2024-07-15',145,'active',99),
  ('S-tenant001-09','tenant001','郑海峰','STAFF-009','技术员','D 区试验棚','13810001096','2023-06-01',141,'active',92),
  ('S-tenant001-10','tenant001','冯玉兰','STAFF-010','种植农户','D 区 3 号棚','13810001233','2025-01-06',132,'active',93);

INSERT INTO sys_login_log (id,time,username,name,ip,location,client,status) VALUES
  ('L01','2026-11-10 09:42:18','admin','王芮','112.10.86.24','浙江杭州','Chrome 130 / Windows 11','success'),
  ('L02','2026-11-10 08:57:03','manager','李阳','112.10.86.31','浙江杭州','Edge 130 / Windows 11','success'),
  ('L03','2026-11-10 08:12:45','worker','张大山','223.104.64.18','浙江嘉兴','移动端 H5 / Android 14','success'),
  ('L04','2026-11-09 21:36:52','operator','张敏','112.10.86.24','浙江杭州','Chrome 130 / Windows 11','fail'),
  ('L05','2026-11-09 19:05:11','regulator','陈建国','183.136.225.44','浙江宁波','Safari 18 / macOS','success'),
  ('L06','2026-11-09 17:48:30','admin','王芮','112.10.86.24','浙江杭州','Chrome 130 / Windows 11','success'),
  ('L07','2026-11-09 16:22:09','manager','李阳','112.10.86.31','浙江杭州','Edge 130 / Windows 11','fail'),
  ('L08','2026-11-09 14:03:37','operator','张敏','112.10.90.12','浙江杭州','Chrome 130 / Windows 11','success'),
  ('L09','2026-11-09 11:29:55','worker','张大山','223.104.64.18','浙江嘉兴','移动端 H5 / Android 14','success'),
  ('L10','2026-11-09 09:15:26','admin2','李明','112.17.40.66','浙江湖州','Chrome 129 / Windows 10','success'),
  ('L11','2026-11-08 20:41:12','admin','王芮','112.10.86.24','浙江杭州','Chrome 130 / Windows 11','success'),
  ('L12','2026-11-08 18:02:48','unknown','—','45.155.204.9','境外未知','未知客户端','fail'),
  ('L13','2026-11-08 15:37:20','regulator','陈建国','183.136.225.44','浙江宁波','Safari 18 / macOS','success'),
  ('L14','2026-11-08 10:24:01','manager','李阳','112.10.86.31','浙江杭州','Edge 130 / Windows 11','success');

INSERT INTO sys_operation_log (id,time,username,name,module,action,detail,ip,status) VALUES
  ('O01','2026-11-10 09:58:42','admin','王芮','设备远程控制','下发指令','开启「1 号温室温控风机」','112.10.86.24','success'),
  ('O02','2026-11-10 09:31:07','manager','李阳','农事计划','派发工单','WO-20261110-03 派发至张大山','112.10.86.31','success'),
  ('O03','2026-11-10 08:44:53','operator','张敏','告警列表','处理告警','标记「3 号棚温度超阈值」为已处理','112.10.90.12','success'),
  ('O04','2026-11-10 08:12:30','admin','王芮','系统配置','编辑菜单','调整「图层管理」菜单排序','112.10.86.24','success'),
  ('O05','2026-11-09 19:22:15','manager','李阳','溯源批次','生成溯源码','批次 H-20261109-02 赋码','112.10.86.31','success'),
  ('O06','2026-11-09 17:56:48','regulator','陈建国','农残检测报告','查看报告','查看报告 RP-20261109-01','183.136.225.44','success'),
  ('O07','2026-11-09 16:40:22','operator','张敏','设备联动策略','编辑策略','修改「高温联动卷帘」阈值','112.10.90.12','fail'),
  ('O08','2026-11-09 15:18:09','admin','王芮','用户管理','新增用户','新增账号 admin2（李明）','112.10.86.24','success'),
  ('O09','2026-11-09 14:02:51','manager','李阳','采收登记','新增登记','采收批次 H-20261109-02 登记 860kg','112.10.86.31','success'),
  ('O10','2026-11-09 11:47:36','worker','张大山','农事计划','现场打卡','工单 WO-20261109-01 打卡签到','223.104.64.18','success'),
  ('O11','2026-11-09 10:25:14','admin','王芮','角色管理','分配权限','为「运维人员」追加远程控制权限','112.10.86.24','success'),
  ('O12','2026-11-09 09:08:47','operator','张敏','设备台账','删除设备','删除已报废设备 SN-OLD-009','112.10.90.12','fail'),
  ('O13','2026-11-08 18:33:29','manager','李阳','农资领用','出库登记','复合肥出库 200kg 至 B 区','112.10.86.31','success'),
  ('O14','2026-11-08 16:51:03','admin','王芮','图层管理','保存配置','更新图层配色与透明度','112.10.86.24','success'),
  ('O15','2026-11-08 14:16:38','regulator','陈建国','溯源查询统计','导出报表','导出 10 月溯源访问量统计','183.136.225.44','success'),
  ('O16','2026-11-08 10:59:52','manager','李阳','地块档案','编辑地块','更新「B 区 3 号棚」作物信息','112.10.86.31','success');

INSERT INTO farm_plan (id,tenant_id,order_no,plot,content,owner,deadline,priority,status,created_at) VALUES
  (1,'tenant001','WO20261105001','1 号温室 A 区','番茄整枝打杈','李阳','2026-11-06','中','待派发','2026-11-05 08:30:00'),
  (2,'tenant001','WO20261105002','2 号温室 B 区','黄瓜水肥冲施','张敏','2026-11-05','中','进行中','2026-11-05 08:30:00'),
  (3,'tenant001','WO20261105003','3 号温室 C 区','草莓病虫害巡查','赵磊','2026-11-05','中','已完成','2026-11-05 08:30:00'),
  (4,'tenant001','WO20261105004','育苗区','生菜补光策略执行','王芮','2026-11-07','中','进行中','2026-11-05 08:30:00'),
  (5,'tenant001','WO20261105005','4 号温室','辣椒采收准备','刘娜','2026-11-04','中','已逾期','2026-11-05 08:30:00'),
  (6,'tenant001','WO20261105006','1 号温室 B 区','番茄蘸花授粉','周雨','2026-11-06','中','待派发','2026-11-05 08:30:00'),
  (7,'tenant001','WO20261105007','2 号温室 A 区','滴灌带检修更换','陈浩','2026-11-08','中','进行中','2026-11-05 08:30:00'),
  (8,'tenant001','WO20261105008','5 号温室','棚膜清洁除尘','孙悦','2026-11-09','中','待派发','2026-11-05 08:30:00');

INSERT INTO farm_plan_checkin (tenant_id,plan_id,checkin_time,owner,location,note,photo,created_at) VALUES
  ('tenant001',1,'2026-11-06 08:42','李阳','1 号温室 A 区','到场打卡，开始作业','/images/plan/checkin-start.jpg','2026-11-06 08:42'),
  ('tenant001',1,'2026-11-06 16:20','李阳','1 号温室 A 区','作业完成，拍照留档','/images/plan/checkin-finish.jpg','2026-11-06 16:20');

INSERT INTO farm_ledger (id,tenant_id,ledger_time,type,content,operator,plot,created_at) VALUES
  (1,'tenant001','2026-11-05 09:20','整枝','1 号温室番茄整枝打杈，去除侧枝 120 株','李阳','1 号温室 A 区','2026-11-05 09:20'),
  (2,'tenant001','2026-11-05 08:40','水肥','2 号温室黄瓜水肥冲施，水溶肥 15kg','张敏','2 号温室 B 区','2026-11-05 08:40'),
  (3,'tenant001','2026-11-05 08:05','环控','育苗区补光灯定时开启，累计补光 4 小时','王芮','育苗区','2026-11-05 08:05'),
  (4,'tenant001','2026-11-04 17:30','植保','3 号温室草莓病虫害巡查，未发现异常','赵磊','3 号温室 C 区','2026-11-04 17:30'),
  (5,'tenant001','2026-11-04 15:10','采收','4 号温室辣椒采收 860kg，A 级占比 78%','刘娜','4 号温室','2026-11-04 15:10'),
  (6,'tenant001','2026-11-04 10:25','授粉','1 号温室番茄蘸花授粉，完成 300 株','周雨','1 号温室 B 区','2026-11-04 10:25'),
  (7,'tenant001','2026-11-03 16:50','整枝','2 号温室黄瓜落蔓整枝，清理病叶','陈浩','2 号温室 A 区','2026-11-03 16:50'),
  (8,'tenant001','2026-11-03 14:15','植保','5 号温室悬挂黄板 40 张，防治白粉虱','孙悦','5 号温室','2026-11-03 14:15'),
  (9,'tenant001','2026-11-03 09:30','水肥','4 号温室滴灌系统冲洗，更换过滤器滤芯','李阳','4 号温室','2026-11-03 09:30'),
  (10,'tenant001','2026-11-02 16:00','采收','2 号温室黄瓜采收 1240kg，B 级为主','张敏','2 号温室 B 区','2026-11-02 16:00');

INSERT INTO farm_input (id,tenant_id,name,category,unit,quantity,warning,supplier,created_at) VALUES
  (1,'tenant001','番茄种子','种子种苗','包',12,20,'寿光种业','2026-11-01'),
  (2,'tenant001','大量元素水溶肥','肥料','袋',36,20,'中化农业','2026-11-01'),
  (3,'tenant001','生物农药','农药','瓶',8,15,'绿源生物','2026-11-01'),
  (4,'tenant001','PO 农膜','农膜','卷',5,4,'鲁华塑业','2026-11-01'),
  (5,'tenant001','滴灌带','工具耗材','卷',3,6,'大禹节水','2026-11-01'),
  (6,'tenant001','黄瓜嫁接苗','种子种苗','盘',60,40,'育苗中心','2026-11-01'),
  (7,'tenant001','磷酸二氢钾','肥料','袋',18,12,'云图控股','2026-11-01'),
  (8,'tenant001','黄板','工具耗材','箱',2,5,'绿康农资','2026-11-01');

INSERT INTO farm_harvest (id,tenant_id,batch_no,crop,plot,weight,grade,operator,harvest_time,created_at) VALUES
  (1,'tenant001','HV20261105001','番茄','1 号温室 A 区',1580,'A','刘娜','2026-11-05 09:20','2026-11-05 09:20'),
  (2,'tenant001','HV20261104002','黄瓜','2 号温室 B 区',1240,'B','张敏','2026-11-04 16:10','2026-11-04 16:10'),
  (3,'tenant001','HV20261104001','辣椒','4 号温室',860,'A','李阳','2026-11-04 10:35','2026-11-04 10:35'),
  (4,'tenant001','HV20261103003','草莓','3 号温室 C 区',320,'A','赵磊','2026-11-03 15:45','2026-11-03 15:45'),
  (5,'tenant001','HV20261103002','生菜','育苗区',680,'B','王芮','2026-11-03 11:20','2026-11-03 11:20'),
  (6,'tenant001','HV20261103001','茄子','5 号温室',940,'A','周雨','2026-11-03 08:50','2026-11-03 08:50'),
  (7,'tenant001','HV20261102002','番茄','1 号温室 B 区',1320,'C','陈浩','2026-11-02 17:00','2026-11-02 17:00'),
  (8,'tenant001','HV20261102001','黄瓜','2 号温室 A 区',1100,'A','孙悦','2026-11-02 09:30','2026-11-02 09:30'),
  (9,'tenant001','HV20261101001','辣椒','4 号温室',720,'B','刘娜','2026-11-01 14:25','2026-11-01 14:25'),
  (10,'tenant001','HV20261031001','草莓','3 号温室 C 区',290,'A','赵磊','2026-10-31 10:10','2026-10-31 10:10');

INSERT INTO trace_batch (tenant_id,batch_no,crop,plot_name,harvest_date,quantity,unit,trace_code_count,status,operator,created_at) VALUES
  ('tenant001','H-20261105-01','番茄','A 区 1 号棚','2026-11-05',120,'kg',24,'active','张大山','2026-11-05 09:00'),
  ('tenant001','H-20261104-02','黄瓜','A 区 2 号棚','2026-11-04',143,'kg',0,'pending','李秀兰','2026-11-04 09:07'),
  ('tenant001','H-20261103-03','草莓','A 区 3 号棚','2026-11-03',166,'kg',28,'closed','赵铁柱','2026-11-03 09:14'),
  ('tenant001','H-20261102-04','生菜','A 区 4 号棚','2026-11-02',189,'kg',38,'active','张大山','2026-11-02 09:21'),
  ('tenant001','H-20261101-05','番茄','A 区 5 号棚','2026-11-01',212,'kg',0,'pending','李秀兰','2026-11-01 09:28'),
  ('tenant001','H-20261031-06','黄瓜','A 区 6 号棚','2026-10-31',235,'kg',39,'closed','赵铁柱','2026-10-31 09:35'),
  ('tenant001','H-20261030-07','草莓','A 区 1 号棚','2026-10-30',258,'kg',52,'active','张大山','2026-10-30 09:42'),
  ('tenant001','H-20261029-08','生菜','A 区 2 号棚','2026-10-29',281,'kg',0,'pending','李秀兰','2026-10-29 09:49'),
  ('tenant001','H-20261028-09','番茄','A 区 3 号棚','2026-10-28',304,'kg',51,'closed','赵铁柱','2026-10-28 09:56'),
  ('tenant001','H-20261027-10','黄瓜','A 区 4 号棚','2026-10-27',327,'kg',65,'active','张大山','2026-10-27 09:03'),
  ('tenant001','H-20261026-11','草莓','A 区 5 号棚','2026-10-26',350,'kg',0,'pending','李秀兰','2026-10-26 09:10'),
  ('tenant001','H-20261025-12','生菜','A 区 6 号棚','2026-10-25',373,'kg',62,'closed','赵铁柱','2026-10-25 09:17'),
  ('tenant001','H-20261024-13','番茄','A 区 1 号棚','2026-10-24',396,'kg',79,'active','张大山','2026-10-24 09:24'),
  ('tenant001','H-20261023-14','黄瓜','A 区 2 号棚','2026-10-23',139,'kg',0,'pending','李秀兰','2026-10-23 09:31'),
  ('tenant001','H-20261022-15','草莓','A 区 3 号棚','2026-10-22',162,'kg',27,'closed','赵铁柱','2026-10-22 09:38'),
  ('tenant001','H-20261021-16','生菜','A 区 4 号棚','2026-10-21',185,'kg',37,'active','张大山','2026-10-21 09:45'),
  ('tenant001','H-20261020-17','番茄','A 区 5 号棚','2026-10-20',208,'kg',0,'pending','李秀兰','2026-10-20 09:52'),
  ('tenant001','H-20261019-18','黄瓜','A 区 6 号棚','2026-10-19',231,'kg',39,'closed','赵铁柱','2026-10-19 09:59');

INSERT INTO trace_report (id,tenant_id,report_no,batch_no,crop,institution,inspector,conclusion,report_date,created_at) VALUES
  (1,'tenant001','R-20261106-001','H-20261105-01','番茄','省农科院检测中心','陈建国','qualified','2026-11-06','2026-11-06'),
  (2,'tenant001','R-20261105-002','H-20261104-02','黄瓜','市农产品质量检测站','周敏','qualified','2026-11-05','2026-11-05'),
  (3,'tenant001','R-20261104-003','H-20261103-03','草莓','绿检第三方检测','周涛','unqualified','2026-11-04','2026-11-04'),
  (4,'tenant001','R-20261103-004','H-20261102-04','生菜','省农科院检测中心','陈建国','pending','2026-11-03','2026-11-03'),
  (5,'tenant001','R-20261102-005','H-20261101-05','番茄','市农产品质量检测站','周敏','qualified','2026-11-02','2026-11-02'),
  (6,'tenant001','R-20261101-006','H-20261031-06','黄瓜','绿检第三方检测','周涛','qualified','2026-11-01','2026-11-01'),
  (7,'tenant001','R-20261031-007','H-20261030-07','草莓','省农科院检测中心','陈建国','unqualified','2026-10-31','2026-10-31'),
  (8,'tenant001','R-20261030-008','H-20261029-08','生菜','市农产品质量检测站','周敏','pending','2026-10-30','2026-10-30'),
  (9,'tenant001','R-20261029-009','H-20261028-09','番茄','绿检第三方检测','周涛','qualified','2026-10-29','2026-10-29'),
  (10,'tenant001','R-20261028-010','H-20261027-10','黄瓜','省农科院检测中心','陈建国','qualified','2026-10-28','2026-10-28'),
  (11,'tenant001','R-20261027-011','H-20261026-11','草莓','市农产品质量检测站','周敏','unqualified','2026-10-27','2026-10-27'),
  (12,'tenant001','R-20261026-012','H-20261025-12','生菜','绿检第三方检测','周涛','pending','2026-10-26','2026-10-26'),
  (13,'tenant001','R-20261025-013','H-20261024-13','番茄','省农科院检测中心','陈建国','qualified','2026-10-25','2026-10-25'),
  (14,'tenant001','R-20261024-014','H-20261023-14','黄瓜','市农产品质量检测站','周敏','qualified','2026-10-24','2026-10-24'),
  (15,'tenant001','R-20261023-015','H-20261022-15','草莓','绿检第三方检测','周涛','unqualified','2026-10-23','2026-10-23');

INSERT INTO trace_report_item (tenant_id,report_id,name,result,limit_value,unit,sort_order) VALUES
  ('tenant001',1,'毒死蜱','0.012','≤ 0.05','mg/kg',1),
  ('tenant001',1,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',1,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',2,'毒死蜱','0.012','≤ 0.05','mg/kg',1),
  ('tenant001',2,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',2,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',3,'毒死蜱','0.086','≤ 0.05','mg/kg',1),
  ('tenant001',3,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',3,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',4,'毒死蜱','0.012','≤ 0.05','mg/kg',1),
  ('tenant001',4,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',4,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',5,'毒死蜱','0.012','≤ 0.05','mg/kg',1),
  ('tenant001',5,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',5,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',6,'毒死蜱','0.012','≤ 0.05','mg/kg',1),
  ('tenant001',6,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',6,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',7,'毒死蜱','0.086','≤ 0.05','mg/kg',1),
  ('tenant001',7,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',7,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',8,'毒死蜱','0.012','≤ 0.05','mg/kg',1),
  ('tenant001',8,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',8,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',9,'毒死蜱','0.012','≤ 0.05','mg/kg',1),
  ('tenant001',9,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',9,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',10,'毒死蜱','0.012','≤ 0.05','mg/kg',1),
  ('tenant001',10,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',10,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',11,'毒死蜱','0.086','≤ 0.05','mg/kg',1),
  ('tenant001',11,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',11,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',12,'毒死蜱','0.012','≤ 0.05','mg/kg',1),
  ('tenant001',12,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',12,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',13,'毒死蜱','0.012','≤ 0.05','mg/kg',1),
  ('tenant001',13,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',13,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',14,'毒死蜱','0.012','≤ 0.05','mg/kg',1),
  ('tenant001',14,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',14,'铅（Pb）','0.021','≤ 0.1','mg/kg',3),
  ('tenant001',15,'毒死蜱','0.086','≤ 0.05','mg/kg',1),
  ('tenant001',15,'克百威','0.008','≤ 0.02','mg/kg',2),
  ('tenant001',15,'铅（Pb）','0.021','≤ 0.1','mg/kg',3);

INSERT INTO iot_metric (metric_key,name,unit,color,min_value,max_value,amplitude,sort) VALUES
  ('temperature','空气温度','℃','#e5484d',18,34,3.2,1),
  ('humidity','空气湿度','%','#1f6feb',45,78,8,2),
  ('soil','土壤湿度','%','#16a75c',28,52,6,3),
  ('light','光照强度','klx','#f59e0b',8,32,7,4),
  ('co2','CO₂ 浓度','ppm','#8a6cf5',380,620,55,5);

INSERT INTO iot_plot (id,tenant_id,name,crop,sort) VALUES
  ('P-tenant001-1','tenant001','A 区1 号棚','番茄',1),
  ('P-tenant001-2','tenant001','A 区2 号棚','黄瓜',2),
  ('P-tenant001-3','tenant001','A 区育苗棚','生菜',3),
  ('P-tenant001-4','tenant001','A 区试验田','水稻',4);

INSERT INTO iot_sensor (id,tenant_id,plot_id,plot_name,metric,metric_name,unit,metric_value,status,updated_at,sort) VALUES
  ('S-tenant001-1-1','tenant001','P-tenant001-1','A 区1 号棚','temperature','空气温度','℃',25.5,'online','2026-11-05 09:23',1),
  ('S-tenant001-1-2','tenant001','P-tenant001-1','A 区1 号棚','humidity','空气湿度','%',60.2,'online','2026-11-05 09:23',2),
  ('S-tenant001-1-3','tenant001','P-tenant001-1','A 区1 号棚','soil','土壤湿度','%',39,'online','2026-11-05 09:23',3),
  ('S-tenant001-1-4','tenant001','P-tenant001-1','A 区1 号棚','light','光照强度','klx',18.8,'online','2026-11-05 09:23',4),
  ('S-tenant001-1-5','tenant001','P-tenant001-1','A 区1 号棚','co2','CO₂ 浓度','ppm',491,'online','2026-11-05 09:23',5),
  ('S-tenant001-2-1','tenant001','P-tenant001-2','A 区2 号棚','temperature','空气温度','℃',29.7,'online','2026-11-05 09:23',6),
  ('S-tenant001-2-2','tenant001','P-tenant001-2','A 区2 号棚','humidity','空气湿度','%',70.7,'online','2026-11-05 09:23',7),
  ('S-tenant001-2-3','tenant001','P-tenant001-2','A 区2 号棚','soil','土壤湿度','%',46.9,'online','2026-11-05 09:23',8),
  ('S-tenant001-2-4','tenant001','P-tenant001-2','A 区2 号棚','light','光照强度','klx',28.1,'online','2026-11-05 09:23',9),
  ('S-tenant001-2-5','tenant001','P-tenant001-2','A 区2 号棚','co2','CO₂ 浓度','ppm',563,'online','2026-11-05 09:23',10),
  ('S-tenant001-3-1','tenant001','P-tenant001-3','A 区育苗棚','temperature','空气温度','℃',25.2,'online','2026-11-05 09:23',11),
  ('S-tenant001-3-2','tenant001','P-tenant001-3','A 区育苗棚','humidity','空气湿度','%',59.6,'online','2026-11-05 09:23',12),
  ('S-tenant001-3-3','tenant001','P-tenant001-3','A 区育苗棚','soil','土壤湿度','%',38.6,'online','2026-11-05 09:23',13),
  ('S-tenant001-3-4','tenant001','P-tenant001-3','A 区育苗棚','light','光照强度','klx',18.3,'online','2026-11-05 09:23',14),
  ('S-tenant001-3-5','tenant001','P-tenant001-3','A 区育苗棚','co2','CO₂ 浓度','ppm',487,'online','2026-11-05 09:23',15),
  ('S-tenant001-4-1','tenant001','P-tenant001-4','A 区试验田','temperature','空气温度','℃',22.4,'online','2026-11-05 09:23',16),
  ('S-tenant001-4-2','tenant001','P-tenant001-4','A 区试验田','humidity','空气湿度','%',52.6,'online','2026-11-05 09:23',17),
  ('S-tenant001-4-3','tenant001','P-tenant001-4','A 区试验田','soil','土壤湿度','%',33.3,'online','2026-11-05 09:23',18),
  ('S-tenant001-4-4','tenant001','P-tenant001-4','A 区试验田','light','光照强度','klx',12.2,'online','2026-11-05 09:23',19),
  ('S-tenant001-4-5','tenant001','P-tenant001-4','A 区试验田','co2','CO₂ 浓度','ppm',439,'offline','2026-11-05 09:23',20);

INSERT INTO iot_sensor_series (tenant_id,metric,metric_name,unit,color,plot_id,plot_name,times,data,sort) VALUES
  ('tenant001','temperature','空气温度','℃','#e5484d','P-tenant001-1','A 区1 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[25.2,26.9,28.1,28.4,27.8,26.4,24.7,23.1,22.2,22.1,22.9,24.5,26.2,27.6,28.4,28.2,27.1,25.4,23.7,22.5,22,22.5,23.8,25.5]',1),
  ('tenant001','temperature','空气温度','℃','#e5484d','P-tenant001-2','A 区2 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[29.7,29.1,27.8,26,24.5,23.5,23.4,24.3,25.8,27.5,29,29.7,29.5,28.4,26.8,25.1,23.8,23.3,23.8,25.1,26.8,28.4,29.5,29.7]',2),
  ('tenant001','temperature','空气温度','℃','#e5484d','P-tenant001-3','A 区育苗棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[25.5,23.9,23,22.9,23.7,25.3,27,28.4,29.2,29,27.9,26.2,24.5,23.3,22.8,23.3,24.6,26.3,27.9,29,29.2,28.4,27,25.2]',3),
  ('tenant001','temperature','空气温度','℃','#e5484d','P-tenant001-4','A 区试验田','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[22.4,23.2,24.7,26.5,27.9,28.6,28.4,27.3,25.7,24,22.7,22.3,22.7,24,25.7,27.4,28.4,28.6,27.9,26.4,24.7,23.2,22.4,22.4]',4),
  ('tenant001','humidity','空气湿度','%','#1f6feb','P-tenant001-1','A 区1 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[59.5,63.7,66.6,67.5,66,62.6,58.2,54.3,51.9,51.7,53.9,57.7,62,65.6,67.4,66.9,64.2,60.1,55.8,52.7,51.5,52.7,55.9,60.2]',1),
  ('tenant001','humidity','空气湿度','%','#1f6feb','P-tenant001-2','A 区2 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[70.8,69.3,65.9,61.6,57.6,55.2,55.1,57.2,61,65.3,68.9,70.7,70.2,67.5,63.4,59.2,56,54.8,56,59.2,63.5,67.6,70.2,70.7]',2),
  ('tenant001','humidity','空气湿度','%','#1f6feb','P-tenant001-3','A 区育苗棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[60.2,56.3,53.9,53.7,55.9,59.7,64,67.6,69.4,68.9,66.2,62.1,57.8,54.7,53.5,54.7,57.9,62.2,66.2,68.9,69.4,67.6,63.9,59.6]',3),
  ('tenant001','humidity','空气湿度','%','#1f6feb','P-tenant001-4','A 区试验田','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[52.4,54.5,58.3,62.7,66.3,68.1,67.5,64.8,60.8,56.5,53.3,52.2,53.4,56.6,60.8,64.9,67.6,68.1,66.2,62.6,58.2,54.5,52.4,52.6]',4),
  ('tenant001','soil','土壤湿度','%','#16a75c','P-tenant001-1','A 区1 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[38.5,41.6,43.8,44.5,43.4,40.8,37.6,34.6,32.8,32.7,34.3,37.1,40.4,43.1,44.4,44,42,38.9,35.8,33.4,32.5,33.4,35.8,39]',1),
  ('tenant001','soil','土壤湿度','%','#16a75c','P-tenant001-2','A 区2 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[47,45.9,43.3,40.1,37.1,35.3,35.2,36.8,39.6,42.9,45.6,46.9,46.5,44.5,41.4,38.3,35.9,35,35.9,38.3,41.5,44.6,46.6,46.9]',2),
  ('tenant001','soil','土壤湿度','%','#16a75c','P-tenant001-3','A 区育苗棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[39.1,36.1,34.3,34.2,35.8,38.6,41.9,44.6,45.9,45.5,43.5,40.4,37.3,34.9,34,34.9,37.3,40.5,43.6,45.6,45.9,44.5,41.8,38.6]',3),
  ('tenant001','soil','土壤湿度','%','#16a75c','P-tenant001-4','A 区试验田','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[33.2,34.8,37.6,40.9,43.6,44.9,44.5,42.5,39.4,36.3,33.9,33,33.9,36.3,39.5,42.6,44.6,44.9,43.5,40.8,37.6,34.7,33.2,33.3]',4),
  ('tenant001','light','光照强度','klx','#f59e0b','P-tenant001-1','A 区1 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[18.3,21.9,24.5,25.2,23.9,20.9,17.1,13.7,11.6,11.4,13.3,16.6,20.4,23.6,25.2,24.7,22.3,18.8,15,12.3,11.3,12.3,15.1,18.8]',1),
  ('tenant001','light','光照强度','klx','#f59e0b','P-tenant001-2','A 区2 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[28.1,26.8,23.8,20.1,16.6,14.5,14.4,16.2,19.5,23.3,26.5,28.1,27.6,25.3,21.7,18,15.2,14.2,15.2,18,21.8,25.3,27.6,28.1]',2),
  ('tenant001','light','光照强度','klx','#f59e0b','P-tenant001-3','A 区育苗棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[18.9,15.4,13.3,13.2,15.1,18.4,22.2,25.3,26.9,26.5,24.1,20.5,16.8,14,13,14,16.9,20.6,24.1,26.5,26.9,25.3,22.1,18.3]',3),
  ('tenant001','light','光照强度','klx','#f59e0b','P-tenant001-4','A 区试验田','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[12,13.9,17.2,21,24.2,25.8,25.3,22.9,19.4,15.6,12.8,11.8,12.9,15.7,19.4,23,25.3,25.7,24.1,21,17.2,13.9,12,12.2]',4),
  ('tenant001','co2','CO₂ 浓度','ppm','#8a6cf5','P-tenant001-1','A 区1 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[486,515,535,541,531,507,478,450,434,433,447,474,503,528,541,537,518,490,461,439,431,439,462,491]',1),
  ('tenant001','co2','CO₂ 浓度','ppm','#8a6cf5','P-tenant001-2','A 区2 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[564,554,530,500,473,457,456,470,496,526,551,564,560,541,513,484,462,454,462,484,514,542,560,563]',2),
  ('tenant001','co2','CO₂ 浓度','ppm','#8a6cf5','P-tenant001-3','A 区育苗棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[491,464,448,447,461,487,517,542,554,551,532,504,475,453,445,453,475,505,533,551,554,542,517,487]',3),
  ('tenant001','co2','CO₂ 浓度','ppm','#8a6cf5','P-tenant001-4','A 区试验田','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[437,452,478,508,533,545,542,523,495,466,444,436,444,466,495,523,542,545,532,508,478,452,437,439]',4);

INSERT INTO iot_camera (id,tenant_id,name,scene,plot_name,status,resolution,fps,online_at,storage_days,sort) VALUES
  ('V-tenant001-1','tenant001','A 区1 号棚-东','greenhouse','A 区1 号棚','online','1920×1080',25,'2026-11-05 08:40',30,1),
  ('V-tenant001-2','tenant001','A 区1 号棚-西','greenhouse','A 区2 号棚','online','1920×1080',25,'2026-11-05 08:40',30,2),
  ('V-tenant001-3','tenant001','A 区育苗棚','seedling','A 区育苗棚','online','2560×1440',30,'2026-11-05 08:40',30,3),
  ('V-tenant001-4','tenant001','A 区水稻田','field','A 区试验田','online','1920×1080',25,'2026-11-05 08:40',30,4),
  ('V-tenant001-5','tenant001','A 区仓储区','storage','A 区1 号棚','offline','1280×720',20,'2026-11-04 17:20',0,5),
  ('V-tenant001-6','tenant001','A 区园区大门','gate','A 区2 号棚','online','1920×1080',25,'2026-11-05 08:40',30,6);

INSERT INTO iot_alarm (id,tenant_id,title,type,level,device,plot,status,description,created_at,handler,handled_at,duration,note) VALUES
  ('A-tenant001-01','tenant001','A 区3 号棚 · 棚内温度达到 35.2℃，超过阈值 30℃','温度异常','critical','3号温湿度传感器','A 区3 号棚','pending','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-30 08:14','','',0,''),
  ('A-tenant001-02','tenant001','A 区2 号棚 · 土壤湿度低于 25%，需要及时灌溉','湿度异常','warning','2号土壤湿度传感器','A 区2 号棚','processing','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-30 06:14','赵铁柱','',0,''),
  ('A-tenant001-03','tenant001','A 区育苗棚 · 设备离线超过 30 分钟','设备离线','warning','1号虫情测报灯','A 区育苗棚','pending','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-30 03:14','','',0,''),
  ('A-tenant001-04','tenant001','A 区育苗棚 · 育苗棚湿度低于 48%，请检查通风与灌溉','湿度异常','warning','5号温湿度传感器','A 区育苗棚','pending','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-30 01:14','','',0,''),
  ('A-tenant001-05','tenant001','A 区1 号棚 · 棚内温度 33.8℃ 接近阈值，已联动风机降温','温度异常','warning','1号温湿度传感器','A 区1 号棚','processing','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-30 00:14','李秀兰','',0,''),
  ('A-tenant001-06','tenant001','A 区3 号棚 · 设备离线超过 45 分钟','设备离线','warning','3号虫情测报灯','A 区3 号棚','processing','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 21:14','赵铁柱','',0,''),
  ('A-tenant001-07','tenant001','A 区2 号棚 · 午间棚温短时冲高至 34.1℃','温度异常','warning','4号温湿度传感器','A 区2 号棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 19:14','赵铁柱','2026-11-29 19:34',1.8,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant001-08','tenant001','A 区试验田 · 土壤湿度 27%，灌溉后恢复正常','湿度异常','info','6号土壤湿度传感器','A 区试验田','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 15:14','刘小梅','2026-11-29 15:34',2.3,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant001-09','tenant001','A 区水肥泵房 · 肥料余量低于安全库存','库存预警','info','4号水肥一体机','A 区水肥泵房','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 13:14','张大山','2026-11-29 13:34',0.8,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant001-10','tenant001','A 区2 号棚 · 棚内温度达到 35.6℃，超过阈值 30℃','温度异常','critical','2号温湿度传感器','A 区2 号棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 07:14','李秀兰','2026-11-29 07:34',1.3,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant001-11','tenant001','A 区2 号棚 · 土壤湿度低于 26%，已提醒灌溉','湿度异常','warning','2号土壤湿度传感器','A 区2 号棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 05:14','赵铁柱','2026-11-29 05:34',1.8,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant001-12','tenant001','A 区育苗棚 · 画面出现遮挡，请检查镜头','其他','info','2号视频监控','A 区育苗棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 03:14','刘小梅','2026-11-29 03:34',2.3,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant001-13','tenant001','A 区3 号棚 · 夜间棚温骤降 5.8℃，请注意保温','温度异常','warning','3号温湿度传感器','A 区3 号棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 01:14','张大山','2026-11-29 01:34',0.8,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant001-14','tenant001','A 区育苗棚 · 设备离线 20 分钟后自动恢复','设备离线','info','2号视频监控','A 区育苗棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-28 21:14','李秀兰','2026-11-28 21:34',1.3,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant001-15','tenant001','A 区仓储区 · 复合肥库存低于安全值 20%','库存预警','info','1号农资仓库','A 区仓储区','pending','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-28 17:14','','',0,''),
  ('A-tenant001-16','tenant001','A 区育苗棚 · 棚内温度短时升至 32.4℃','温度异常','info','5号温湿度传感器','A 区育苗棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-28 12:14','刘小梅','2026-11-28 12:34',2.3,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant001-17','tenant001','A 区试验田 · 土壤湿度低于 25%，需要及时灌溉','湿度异常','warning','4号土壤湿度传感器','A 区试验田','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-28 07:14','张大山','2026-11-28 07:34',0.8,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant001-18','tenant001','A 区试验田 · 棚内温度 33.2℃，请加强通风','温度异常','warning','6号温湿度传感器','A 区试验田','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-28 05:14','李秀兰','2026-11-28 05:34',1.3,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant001-19','tenant001','A 区水肥泵房 · 控制器离线 35 分钟','设备离线','warning','4号水肥一体机','A 区水肥泵房','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-27 21:14','赵铁柱','2026-11-27 21:34',1.8,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant001-20','tenant001','A 区试验田 · 棚内温度 31.9℃，接近阈值','温度异常','info','7号温湿度传感器','A 区试验田','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-27 13:14','刘小梅','2026-11-27 13:34',2.3,'已现场核查并调整阈值，设备恢复正常。');

INSERT INTO iot_device (id,tenant_id,name,type,status,location,temperature,humidity,power,last_update,sort) VALUES
  (1,'tenant001','1 号温室环境监测站','环境监测站','online','1 号温室',24.6,61.8,'正常','2026-11-03 10:20',1),
  (2,'tenant001','1 号温室温控风机','温控风机','online','1 号温室',25.1,60.4,'正常','2026-11-03 10:18',2),
  (3,'tenant001','2 号温室灌溉阀门','灌溉阀门','offline','2 号温室',0,0,'断电','2026-11-03 08:42',3),
  (4,'tenant001','育苗区补光灯 A','补光灯','online','育苗区',23.2,66.5,'正常','2026-11-03 10:21',4),
  (5,'tenant001','水肥一体机 1 号','水肥一体机','online','水肥泵房',21.8,58.1,'正常','2026-11-03 10:15',5),
  (6,'tenant001','3 号温室卷帘机','卷帘机','offline','3 号温室',0,0,'检修','2026-11-02 18:30',6),
  (7,'tenant001','2 号温室环境监测站','环境监测站','online','2 号温室',26.3,57.2,'正常','2026-11-03 10:19',7),
  (8,'tenant001','育苗区补光灯 B','补光灯','online','育苗区',23.5,65.9,'正常','2026-11-03 10:16',8),
  (9,'tenant001','园区 LoRa 网关 1 号','物联网网关','online','园区中控室',0,0,'正常','2026-11-03 10:21',9),
  (10,'tenant001','育苗区 LoRa 网关 2 号','物联网网关','online','育苗区',0,0,'正常','2026-11-03 10:20',10),
  (11,'tenant001','3 号温室边缘网关','物联网网关','offline','3 号温室',0,0,'断电','2026-11-02 19:05',11);

INSERT INTO iot_device_comm_log (tenant_id,device_id,time,type,content,result,cost) VALUES
  ('tenant001',1,'2026-11-05 10:20','数据上报','上报温度 24.6℃、湿度 62%RH','成功','86 ms'),
  ('tenant001',1,'2026-11-05 10:10','心跳检测','MQTT 心跳包正常，连接保持','成功','32 ms'),
  ('tenant001',1,'2026-11-05 10:10','指令下发','下发「启动」控制指令','成功','118 ms'),
  ('tenant001',1,'2026-11-05 09:20','数据上报','上报温度 23.8℃、湿度 65%RH','成功','91 ms'),
  ('tenant001',1,'2026-11-05 08:20','参数配置','同步采集周期为 60 秒','成功','76 ms'),
  ('tenant001',1,'2026-11-05 08:10','数据上报','上报温度 22.4℃、湿度 68%RH','超时重传','1.2 s');

INSERT INTO iot_strategy (id,tenant_id,name,trigger_type,sensor,compare_operator,threshold,schedule_time,target_device,action,enabled) VALUES
  (1,'tenant001','高温自动通风','env','temperature','gt',32,'','fan','on',1),
  (2,'tenant001','夜间补光','timer','temperature','gt',0,'18:00','light','on',0),
  (3,'tenant001','土壤偏干自动灌溉','env','soil','lt',25,NULL,'valve','on',1);

INSERT INTO iot_control_device (id,tenant_id,name,code,type,location,status,running,last_command,sort) VALUES
  (1,'tenant001','1 号温室温控风机','IOT-FAN-001','温控风机','1 号温室','online',1,'2026-11-05 09:40 开启',1),
  (2,'tenant001','2 号温室灌溉阀门','IOT-VAL-002','灌溉阀门','2 号温室','offline',0,'2026-11-05 08:10 停止',2),
  (3,'tenant001','育苗区补光灯 A','IOT-LGT-00A','补光灯','育苗区','online',0,'2026-11-05 07:30 停止',3),
  (4,'tenant001','水肥一体机 1 号','IOT-WFT-001','水肥一体机','水肥泵房','online',1,'2026-11-05 09:00 开启',4),
  (5,'tenant001','3 号温室卷帘机','IOT-CRT-003','卷帘机','3 号温室','offline',0,'2026-11-04 18:30 停止',5),
  (6,'tenant001','1 号温室内遮阳帘','IOT-SHD-001','遮阳设备','1 号温室','online',0,'2026-11-05 10:02 停止',6);

INSERT INTO iot_command_log (tenant_id,device_id,time,device,action) VALUES
  ('tenant001',1,'2026-11-05 10:02','1 号温室内遮阳帘','停止'),
  ('tenant001',2,'2026-11-05 09:40','1 号温室温控风机','开启'),
  ('tenant001',3,'2026-11-05 09:00','水肥一体机 1 号','开启');

INSERT INTO iot_plot (id,tenant_id,name,crop,sort) VALUES
  ('P-tenant002-1','tenant002','绿野1 号棚','番茄',1),
  ('P-tenant002-2','tenant002','绿野2 号棚','黄瓜',2),
  ('P-tenant002-3','tenant002','绿野育苗棚','生菜',3),
  ('P-tenant002-4','tenant002','绿野试验田','水稻',4);

INSERT INTO iot_sensor (id,tenant_id,plot_id,plot_name,metric,metric_name,unit,metric_value,status,updated_at,sort) VALUES
  ('S-tenant002-1-1','tenant002','P-tenant002-1','绿野1 号棚','temperature','空气温度','℃',25.5,'online','2026-11-05 09:23',1),
  ('S-tenant002-1-2','tenant002','P-tenant002-1','绿野1 号棚','humidity','空气湿度','%',60.2,'online','2026-11-05 09:23',2),
  ('S-tenant002-1-3','tenant002','P-tenant002-1','绿野1 号棚','soil','土壤湿度','%',39,'online','2026-11-05 09:23',3),
  ('S-tenant002-1-4','tenant002','P-tenant002-1','绿野1 号棚','light','光照强度','klx',18.8,'online','2026-11-05 09:23',4),
  ('S-tenant002-1-5','tenant002','P-tenant002-1','绿野1 号棚','co2','CO₂ 浓度','ppm',491,'online','2026-11-05 09:23',5),
  ('S-tenant002-2-1','tenant002','P-tenant002-2','绿野2 号棚','temperature','空气温度','℃',29.7,'online','2026-11-05 09:23',6),
  ('S-tenant002-2-2','tenant002','P-tenant002-2','绿野2 号棚','humidity','空气湿度','%',70.7,'online','2026-11-05 09:23',7),
  ('S-tenant002-2-3','tenant002','P-tenant002-2','绿野2 号棚','soil','土壤湿度','%',46.9,'online','2026-11-05 09:23',8),
  ('S-tenant002-2-4','tenant002','P-tenant002-2','绿野2 号棚','light','光照强度','klx',28.1,'online','2026-11-05 09:23',9),
  ('S-tenant002-2-5','tenant002','P-tenant002-2','绿野2 号棚','co2','CO₂ 浓度','ppm',563,'online','2026-11-05 09:23',10),
  ('S-tenant002-3-1','tenant002','P-tenant002-3','绿野育苗棚','temperature','空气温度','℃',25.2,'online','2026-11-05 09:23',11),
  ('S-tenant002-3-2','tenant002','P-tenant002-3','绿野育苗棚','humidity','空气湿度','%',59.6,'online','2026-11-05 09:23',12),
  ('S-tenant002-3-3','tenant002','P-tenant002-3','绿野育苗棚','soil','土壤湿度','%',38.6,'online','2026-11-05 09:23',13),
  ('S-tenant002-3-4','tenant002','P-tenant002-3','绿野育苗棚','light','光照强度','klx',18.3,'online','2026-11-05 09:23',14),
  ('S-tenant002-3-5','tenant002','P-tenant002-3','绿野育苗棚','co2','CO₂ 浓度','ppm',487,'online','2026-11-05 09:23',15),
  ('S-tenant002-4-1','tenant002','P-tenant002-4','绿野试验田','temperature','空气温度','℃',22.4,'online','2026-11-05 09:23',16),
  ('S-tenant002-4-2','tenant002','P-tenant002-4','绿野试验田','humidity','空气湿度','%',52.6,'online','2026-11-05 09:23',17),
  ('S-tenant002-4-3','tenant002','P-tenant002-4','绿野试验田','soil','土壤湿度','%',33.3,'online','2026-11-05 09:23',18),
  ('S-tenant002-4-4','tenant002','P-tenant002-4','绿野试验田','light','光照强度','klx',12.2,'online','2026-11-05 09:23',19),
  ('S-tenant002-4-5','tenant002','P-tenant002-4','绿野试验田','co2','CO₂ 浓度','ppm',439,'offline','2026-11-05 09:23',20);

INSERT INTO iot_sensor_series (tenant_id,metric,metric_name,unit,color,plot_id,plot_name,times,data,sort) VALUES
  ('tenant002','temperature','空气温度','℃','#e5484d','P-tenant002-1','绿野1 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[25.2,26.9,28.1,28.4,27.8,26.4,24.7,23.1,22.2,22.1,22.9,24.5,26.2,27.6,28.4,28.2,27.1,25.4,23.7,22.5,22,22.5,23.8,25.5]',1),
  ('tenant002','temperature','空气温度','℃','#e5484d','P-tenant002-2','绿野2 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[29.7,29.1,27.8,26,24.5,23.5,23.4,24.3,25.8,27.5,29,29.7,29.5,28.4,26.8,25.1,23.8,23.3,23.8,25.1,26.8,28.4,29.5,29.7]',2),
  ('tenant002','temperature','空气温度','℃','#e5484d','P-tenant002-3','绿野育苗棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[25.5,23.9,23,22.9,23.7,25.3,27,28.4,29.2,29,27.9,26.2,24.5,23.3,22.8,23.3,24.6,26.3,27.9,29,29.2,28.4,27,25.2]',3),
  ('tenant002','temperature','空气温度','℃','#e5484d','P-tenant002-4','绿野试验田','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[22.4,23.2,24.7,26.5,27.9,28.6,28.4,27.3,25.7,24,22.7,22.3,22.7,24,25.7,27.4,28.4,28.6,27.9,26.4,24.7,23.2,22.4,22.4]',4),
  ('tenant002','humidity','空气湿度','%','#1f6feb','P-tenant002-1','绿野1 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[59.5,63.7,66.6,67.5,66,62.6,58.2,54.3,51.9,51.7,53.9,57.7,62,65.6,67.4,66.9,64.2,60.1,55.8,52.7,51.5,52.7,55.9,60.2]',1),
  ('tenant002','humidity','空气湿度','%','#1f6feb','P-tenant002-2','绿野2 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[70.8,69.3,65.9,61.6,57.6,55.2,55.1,57.2,61,65.3,68.9,70.7,70.2,67.5,63.4,59.2,56,54.8,56,59.2,63.5,67.6,70.2,70.7]',2),
  ('tenant002','humidity','空气湿度','%','#1f6feb','P-tenant002-3','绿野育苗棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[60.2,56.3,53.9,53.7,55.9,59.7,64,67.6,69.4,68.9,66.2,62.1,57.8,54.7,53.5,54.7,57.9,62.2,66.2,68.9,69.4,67.6,63.9,59.6]',3),
  ('tenant002','humidity','空气湿度','%','#1f6feb','P-tenant002-4','绿野试验田','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[52.4,54.5,58.3,62.7,66.3,68.1,67.5,64.8,60.8,56.5,53.3,52.2,53.4,56.6,60.8,64.9,67.6,68.1,66.2,62.6,58.2,54.5,52.4,52.6]',4),
  ('tenant002','soil','土壤湿度','%','#16a75c','P-tenant002-1','绿野1 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[38.5,41.6,43.8,44.5,43.4,40.8,37.6,34.6,32.8,32.7,34.3,37.1,40.4,43.1,44.4,44,42,38.9,35.8,33.4,32.5,33.4,35.8,39]',1),
  ('tenant002','soil','土壤湿度','%','#16a75c','P-tenant002-2','绿野2 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[47,45.9,43.3,40.1,37.1,35.3,35.2,36.8,39.6,42.9,45.6,46.9,46.5,44.5,41.4,38.3,35.9,35,35.9,38.3,41.5,44.6,46.6,46.9]',2),
  ('tenant002','soil','土壤湿度','%','#16a75c','P-tenant002-3','绿野育苗棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[39.1,36.1,34.3,34.2,35.8,38.6,41.9,44.6,45.9,45.5,43.5,40.4,37.3,34.9,34,34.9,37.3,40.5,43.6,45.6,45.9,44.5,41.8,38.6]',3),
  ('tenant002','soil','土壤湿度','%','#16a75c','P-tenant002-4','绿野试验田','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[33.2,34.8,37.6,40.9,43.6,44.9,44.5,42.5,39.4,36.3,33.9,33,33.9,36.3,39.5,42.6,44.6,44.9,43.5,40.8,37.6,34.7,33.2,33.3]',4),
  ('tenant002','light','光照强度','klx','#f59e0b','P-tenant002-1','绿野1 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[18.3,21.9,24.5,25.2,23.9,20.9,17.1,13.7,11.6,11.4,13.3,16.6,20.4,23.6,25.2,24.7,22.3,18.8,15,12.3,11.3,12.3,15.1,18.8]',1),
  ('tenant002','light','光照强度','klx','#f59e0b','P-tenant002-2','绿野2 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[28.1,26.8,23.8,20.1,16.6,14.5,14.4,16.2,19.5,23.3,26.5,28.1,27.6,25.3,21.7,18,15.2,14.2,15.2,18,21.8,25.3,27.6,28.1]',2),
  ('tenant002','light','光照强度','klx','#f59e0b','P-tenant002-3','绿野育苗棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[18.9,15.4,13.3,13.2,15.1,18.4,22.2,25.3,26.9,26.5,24.1,20.5,16.8,14,13,14,16.9,20.6,24.1,26.5,26.9,25.3,22.1,18.3]',3),
  ('tenant002','light','光照强度','klx','#f59e0b','P-tenant002-4','绿野试验田','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[12,13.9,17.2,21,24.2,25.8,25.3,22.9,19.4,15.6,12.8,11.8,12.9,15.7,19.4,23,25.3,25.7,24.1,21,17.2,13.9,12,12.2]',4),
  ('tenant002','co2','CO₂ 浓度','ppm','#8a6cf5','P-tenant002-1','绿野1 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[486,515,535,541,531,507,478,450,434,433,447,474,503,528,541,537,518,490,461,439,431,439,462,491]',1),
  ('tenant002','co2','CO₂ 浓度','ppm','#8a6cf5','P-tenant002-2','绿野2 号棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[564,554,530,500,473,457,456,470,496,526,551,564,560,541,513,484,462,454,462,484,514,542,560,563]',2),
  ('tenant002','co2','CO₂ 浓度','ppm','#8a6cf5','P-tenant002-3','绿野育苗棚','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[491,464,448,447,461,487,517,542,554,551,532,504,475,453,445,453,475,505,533,551,554,542,517,487]',3),
  ('tenant002','co2','CO₂ 浓度','ppm','#8a6cf5','P-tenant002-4','绿野试验田','["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"]','[437,452,478,508,533,545,542,523,495,466,444,436,444,466,495,523,542,545,532,508,478,452,437,439]',4);

INSERT INTO iot_camera (id,tenant_id,name,scene,plot_name,status,resolution,fps,online_at,storage_days,sort) VALUES
  ('V-tenant002-1','tenant002','绿野1 号棚-东','greenhouse','绿野1 号棚','online','1920×1080',25,'2026-11-05 08:40',30,1),
  ('V-tenant002-2','tenant002','绿野1 号棚-西','greenhouse','绿野2 号棚','online','1920×1080',25,'2026-11-05 08:40',30,2),
  ('V-tenant002-3','tenant002','绿野育苗棚','seedling','绿野育苗棚','online','2560×1440',30,'2026-11-05 08:40',30,3),
  ('V-tenant002-4','tenant002','绿野水稻田','field','绿野试验田','online','1920×1080',25,'2026-11-05 08:40',30,4),
  ('V-tenant002-5','tenant002','绿野仓储区','storage','绿野1 号棚','offline','1280×720',20,'2026-11-04 17:20',0,5),
  ('V-tenant002-6','tenant002','绿野园区大门','gate','绿野2 号棚','online','1920×1080',25,'2026-11-05 08:40',30,6);

INSERT INTO iot_alarm (id,tenant_id,title,type,level,device,plot,status,description,created_at,handler,handled_at,duration,note) VALUES
  ('A-tenant002-01','tenant002','绿野3 号棚 · 棚内温度达到 35.2℃，超过阈值 30℃','温度异常','critical','3号温湿度传感器','绿野3 号棚','pending','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-30 08:14','','',0,''),
  ('A-tenant002-02','tenant002','绿野2 号棚 · 土壤湿度低于 25%，需要及时灌溉','湿度异常','warning','2号土壤湿度传感器','绿野2 号棚','processing','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-30 06:14','赵铁柱','',0,''),
  ('A-tenant002-03','tenant002','绿野育苗棚 · 设备离线超过 30 分钟','设备离线','warning','1号虫情测报灯','绿野育苗棚','pending','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-30 03:14','','',0,''),
  ('A-tenant002-04','tenant002','绿野育苗棚 · 育苗棚湿度低于 48%，请检查通风与灌溉','湿度异常','warning','5号温湿度传感器','绿野育苗棚','pending','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-30 01:14','','',0,''),
  ('A-tenant002-05','tenant002','绿野1 号棚 · 棚内温度 33.8℃ 接近阈值，已联动风机降温','温度异常','warning','1号温湿度传感器','绿野1 号棚','processing','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-30 00:14','李秀兰','',0,''),
  ('A-tenant002-06','tenant002','绿野3 号棚 · 设备离线超过 45 分钟','设备离线','warning','3号虫情测报灯','绿野3 号棚','processing','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 21:14','赵铁柱','',0,''),
  ('A-tenant002-07','tenant002','绿野2 号棚 · 午间棚温短时冲高至 34.1℃','温度异常','warning','4号温湿度传感器','绿野2 号棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 19:14','赵铁柱','2026-11-29 19:34',1.8,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant002-08','tenant002','绿野试验田 · 土壤湿度 27%，灌溉后恢复正常','湿度异常','info','6号土壤湿度传感器','绿野试验田','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 15:14','刘小梅','2026-11-29 15:34',2.3,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant002-09','tenant002','绿野水肥泵房 · 肥料余量低于安全库存','库存预警','info','4号水肥一体机','绿野水肥泵房','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 13:14','张大山','2026-11-29 13:34',0.8,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant002-10','tenant002','绿野2 号棚 · 棚内温度达到 35.6℃，超过阈值 30℃','温度异常','critical','2号温湿度传感器','绿野2 号棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 07:14','李秀兰','2026-11-29 07:34',1.3,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant002-11','tenant002','绿野2 号棚 · 土壤湿度低于 26%，已提醒灌溉','湿度异常','warning','2号土壤湿度传感器','绿野2 号棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 05:14','赵铁柱','2026-11-29 05:34',1.8,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant002-12','tenant002','绿野育苗棚 · 画面出现遮挡，请检查镜头','其他','info','2号视频监控','绿野育苗棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 03:14','刘小梅','2026-11-29 03:34',2.3,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant002-13','tenant002','绿野3 号棚 · 夜间棚温骤降 5.8℃，请注意保温','温度异常','warning','3号温湿度传感器','绿野3 号棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-29 01:14','张大山','2026-11-29 01:34',0.8,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant002-14','tenant002','绿野育苗棚 · 设备离线 20 分钟后自动恢复','设备离线','info','2号视频监控','绿野育苗棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-28 21:14','李秀兰','2026-11-28 21:34',1.3,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant002-15','tenant002','绿野仓储区 · 复合肥库存低于安全值 20%','库存预警','info','1号农资仓库','绿野仓储区','pending','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-28 17:14','','',0,''),
  ('A-tenant002-16','tenant002','绿野育苗棚 · 棚内温度短时升至 32.4℃','温度异常','info','5号温湿度传感器','绿野育苗棚','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-28 12:14','刘小梅','2026-11-28 12:34',2.3,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant002-17','tenant002','绿野试验田 · 土壤湿度低于 25%，需要及时灌溉','湿度异常','warning','4号土壤湿度传感器','绿野试验田','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-28 07:14','张大山','2026-11-28 07:34',0.8,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant002-18','tenant002','绿野试验田 · 棚内温度 33.2℃，请加强通风','温度异常','warning','6号温湿度传感器','绿野试验田','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-28 05:14','李秀兰','2026-11-28 05:34',1.3,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant002-19','tenant002','绿野水肥泵房 · 控制器离线 35 分钟','设备离线','warning','4号水肥一体机','绿野水肥泵房','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-27 21:14','赵铁柱','2026-11-27 21:34',1.8,'已现场核查并调整阈值，设备恢复正常。'),
  ('A-tenant002-20','tenant002','绿野试验田 · 棚内温度 31.9℃，接近阈值','温度异常','info','7号温湿度传感器','绿野试验田','handled','系统按预设阈值自动触发，请结合现场情况核实并处理。','2026-11-27 13:14','刘小梅','2026-11-27 13:34',2.3,'已现场核查并调整阈值，设备恢复正常。');

INSERT INTO trace_batch (tenant_id,batch_no,crop,plot_name,harvest_date,quantity,unit,trace_code_count,status,operator,created_at) VALUES
  ('tenant002','H-20261105-01','黄瓜','绿野 1 号棚','2026-11-05',120,'kg',24,'active','张大山','2026-11-05 09:00'),
  ('tenant002','H-20261104-02','番茄','绿野 2 号棚','2026-11-04',143,'kg',0,'pending','李秀兰','2026-11-04 09:07'),
  ('tenant002','H-20261103-03','辣椒','绿野 3 号棚','2026-11-03',166,'kg',28,'closed','赵铁柱','2026-11-03 09:14'),
  ('tenant002','H-20261102-04','黄瓜','绿野 4 号棚','2026-11-02',189,'kg',38,'active','张大山','2026-11-02 09:21'),
  ('tenant002','H-20261101-05','番茄','绿野 5 号棚','2026-11-01',212,'kg',0,'pending','李秀兰','2026-11-01 09:28'),
  ('tenant002','H-20261031-06','辣椒','绿野 6 号棚','2026-10-31',235,'kg',39,'closed','赵铁柱','2026-10-31 09:35'),
  ('tenant002','H-20261030-07','黄瓜','绿野 1 号棚','2026-10-30',258,'kg',52,'active','张大山','2026-10-30 09:42'),
  ('tenant002','H-20261029-08','番茄','绿野 2 号棚','2026-10-29',281,'kg',0,'pending','李秀兰','2026-10-29 09:49'),
  ('tenant002','H-20261028-09','辣椒','绿野 3 号棚','2026-10-28',304,'kg',51,'closed','赵铁柱','2026-10-28 09:56'),
  ('tenant002','H-20261027-10','黄瓜','绿野 4 号棚','2026-10-27',327,'kg',65,'active','张大山','2026-10-27 09:03'),
  ('tenant002','H-20261026-11','番茄','绿野 5 号棚','2026-10-26',350,'kg',0,'pending','李秀兰','2026-10-26 09:10'),
  ('tenant002','H-20261025-12','辣椒','绿野 6 号棚','2026-10-25',373,'kg',62,'closed','赵铁柱','2026-10-25 09:17'),
  ('tenant002','H-20261024-13','黄瓜','绿野 1 号棚','2026-10-24',396,'kg',79,'active','张大山','2026-10-24 09:24'),
  ('tenant002','H-20261023-14','番茄','绿野 2 号棚','2026-10-23',139,'kg',0,'pending','李秀兰','2026-10-23 09:31'),
  ('tenant002','H-20261022-15','辣椒','绿野 3 号棚','2026-10-22',162,'kg',27,'closed','赵铁柱','2026-10-22 09:38'),
  ('tenant002','H-20261021-16','黄瓜','绿野 4 号棚','2026-10-21',185,'kg',37,'active','张大山','2026-10-21 09:45'),
  ('tenant002','H-20261020-17','番茄','绿野 5 号棚','2026-10-20',208,'kg',0,'pending','李秀兰','2026-10-20 09:52'),
  ('tenant002','H-20261019-18','辣椒','绿野 6 号棚','2026-10-19',231,'kg',39,'closed','赵铁柱','2026-10-19 09:59');

INSERT INTO mobile_alert (id,tenant_id,title,device,plot,content,level,type,alert_time,status) VALUES
  (1,'tenant001','温度异常','3号温湿度传感器','3 号棚','棚内温度达到 35.2℃，超过阈值 30℃','严重','温度异常','2026-11-30 08:14','未处理'),
  (2,'tenant001','湿度异常','2号土壤湿度传感器','2 号棚','土壤湿度低于 25%，需要及时灌溉','警告','湿度异常','2026-11-30 06:14','处理中'),
  (3,'tenant001','设备离线','1号虫情测报灯','育苗棚','设备离线超过 30 分钟','警告','设备离线','2026-11-30 03:14','未处理'),
  (4,'tenant001','湿度异常','5号温湿度传感器','育苗棚','育苗棚湿度低于 48%，请检查通风与灌溉','警告','湿度异常','2026-11-30 01:14','未处理'),
  (5,'tenant001','温度异常','1号温湿度传感器','1 号棚','棚内温度 33.8℃ 接近阈值，已联动风机降温','警告','温度异常','2026-11-30 00:14','处理中'),
  (6,'tenant001','设备离线','3号虫情测报灯','3 号棚','设备离线超过 45 分钟','警告','设备离线','2026-11-29 21:14','处理中'),
  (7,'tenant001','温度异常','4号温湿度传感器','2 号棚','午间棚温短时冲高至 34.1℃','警告','温度异常','2026-11-29 19:14','已处理'),
  (8,'tenant001','湿度异常','6号土壤湿度传感器','试验田','土壤湿度 27%，灌溉后恢复正常','提示','湿度异常','2026-11-29 15:14','已处理'),
  (9,'tenant001','库存预警','4号水肥一体机','水肥泵房','肥料余量低于安全库存','提示','库存预警','2026-11-29 13:14','已处理'),
  (10,'tenant001','温度异常','2号温湿度传感器','2 号棚','棚内温度达到 35.6℃，超过阈值 30℃','严重','温度异常','2026-11-29 07:14','已处理'),
  (11,'tenant001','湿度异常','2号土壤湿度传感器','2 号棚','土壤湿度低于 26%，已提醒灌溉','警告','湿度异常','2026-11-29 05:14','已处理'),
  (12,'tenant001','其他','2号视频监控','育苗棚','画面出现遮挡，请检查镜头','提示','其他','2026-11-29 03:14','已处理'),
  (13,'tenant001','温度异常','3号温湿度传感器','3 号棚','夜间棚温骤降 5.8℃，请注意保温','警告','温度异常','2026-11-29 01:14','已处理'),
  (14,'tenant001','设备离线','2号视频监控','育苗棚','设备离线 20 分钟后自动恢复','提示','设备离线','2026-11-28 21:14','已处理'),
  (15,'tenant001','库存预警','1号农资仓库','仓储区','复合肥库存低于安全值 20%','提示','库存预警','2026-11-28 17:14','未处理'),
  (16,'tenant001','温度异常','5号温湿度传感器','育苗棚','棚内温度短时升至 32.4℃','提示','温度异常','2026-11-28 12:14','已处理'),
  (17,'tenant001','湿度异常','4号土壤湿度传感器','试验田','土壤湿度低于 25%，需要及时灌溉','警告','湿度异常','2026-11-28 07:14','已处理'),
  (18,'tenant001','温度异常','6号温湿度传感器','试验田','棚内温度 33.2℃，请加强通风','警告','温度异常','2026-11-28 05:14','已处理'),
  (19,'tenant001','设备离线','4号水肥一体机','水肥泵房','控制器离线 35 分钟','警告','设备离线','2026-11-27 21:14','已处理'),
  (20,'tenant001','温度异常','7号温湿度传感器','试验田','棚内温度 31.9℃，接近阈值','提示','温度异常','2026-11-27 13:14','已处理');

INSERT INTO mobile_control_device (id,tenant_id,name,location,status,running,updated_at) VALUES
  (1,'tenant001','1 号温室温控风机','1 号温室','online',1,'2026-11-03 10:00'),
  (2,'tenant001','2 号温室灌溉阀门','2 号温室','offline',0,'2026-11-03 10:00'),
  (3,'tenant001','育苗区补光灯 A','育苗区','online',0,'2026-11-03 10:00'),
  (4,'tenant001','水肥一体机 1 号','水肥泵房','online',1,'2026-11-03 10:00'),
  (5,'tenant001','3 号温室卷帘机','3 号温室','online',0,'2026-11-03 10:00');

INSERT INTO mobile_work_log (tenant_id,work_date,start_time,end_time,hours,created_at) VALUES
  ('tenant001','2026-11-03','08:30','12:00',3.5,'2026-11-03 12:00:00');

INSERT INTO h5_trace_record (code,tenant_id,batch_no,crop,verify_code,scan_count,first_scan_at,last_scan_at,conclusion,conclusion_text,detail_json,report_json,verify_records_json,updated_at) VALUES
  ('TRC-20261105-01','tenant001','H-20261105-01','番茄','VF-DJP-UZ6',8,'2026-11-05 08:20','2026-11-05 09:38','qualified','合格','{"code":"TRC-20261105-01","tenantId":"tenant001","farmName":"智慧农业示范园","batchNo":"H-20261105-01","crop":"番茄","cropColor":"#e5484d","plotName":"A 区 1 号棚","harvestDate":"2026-11-05","quantity":120,"unit":"kg","traceCodeCount":24,"status":"active","product":{"crop":"番茄","variety":"粉果 8 号","origin":"智慧农业示范园 A 区 1 号棚","grade":"一级","spec":"5 kg/箱","package":"食品级纸箱 + 保鲜膜","storage":"0~4℃ 冷藏","shelfLife":"7 天","harvestDate":"2026-11-05","quantity":"120 kg"},"timeline":[{"title":"播种育苗","date":"2026-08-01","operator":"吴桂芳","desc":"在 智慧农业示范园 育苗中心完成播种，种子批次与基质来源同步留档。"},{"title":"移栽定植","date":"2026-08-27","operator":"张大山","desc":"移栽至 A 区 1 号棚，记录定植密度、滴灌管网与底肥方案。"},{"title":"田间管理","date":"2026-09-26","operator":"李秀兰","desc":"按绿色种植规程进行水肥一体化管理，采用黄板与生物防治控制虫害。"},{"title":"采收分拣","date":"2026-11-05","operator":"张大山","desc":"完成采收 120kg，现场分拣、称重并生成批次溯源码。"},{"title":"农残检测","date":"2026-11-06","operator":"陈建国","desc":"质检室按批次抽样送检，检测结论与项目明细同步公示到溯源平台。"},{"title":"包装出库","date":"2026-11-07","operator":"孙志强","desc":"按订单完成包装贴码，冷链发往商超与社区门店，扫码即可查询全程记录。"}],"environment":{"plotName":"A 区 1 号棚","updatedAt":"2026-11-05 09:30","metrics":[{"key":"temperature","name":"空气温度","unit":"℃","color":"#e5484d","value":25.7,"status":"normal","range":"18~32℃"},{"key":"humidity","name":"空气湿度","unit":"%","color":"#1f6feb","value":60.8,"status":"normal","range":"45~80%"},{"key":"soil","name":"土壤湿度","unit":"%","color":"#16a75c","value":39.5,"status":"normal","range":"30~55%"},{"key":"light","name":"光照强度","unit":"klx","color":"#f59e0b","value":19.4,"status":"normal","range":"10~35klx"}]},"report":{"code":"TRC-20261105-01","reportNo":"R-20261106-001","batchNo":"H-20261105-01","crop":"番茄","institution":"省农科院检测中心","inspector":"陈建国","reportDate":"2026-11-06","conclusion":"qualified","conclusionText":"合格","standard":"GB 2763-2021","sampleName":"番茄（A 区 1 号棚）","sampleNo":"H-20261105-01","origin":"浙江省杭州市临安区智慧农业示范园 A 区","items":[{"name":"毒死蜱","result":"0.012","limit":"≤ 0.05","unit":"mg/kg","judge":"qualified"},{"name":"克百威","result":"0.008","limit":"≤ 0.02","unit":"mg/kg","judge":"qualified"},{"name":"铅（Pb）","result":"0.021","limit":"≤ 0.1","unit":"mg/kg","judge":"qualified"},{"name":"敌敌畏","result":"未检出","limit":"≤ 0.2","unit":"mg/kg","judge":"qualified"},{"name":"镉（Cd）","result":"0.032","limit":"≤ 0.2","unit":"mg/kg","judge":"qualified"}],"qualifiedCount":5,"totalCount":5,"conclusionNote":"样品所检项目均符合 GB 2763-2021 限量要求，判定为合格。","notes":["本报告仅对本次送检样品负责。","检测依据 GB 2763-2021《食品安全国家标准 食品中农药最大残留限量》。","消费者可通过溯源码在线查询本报告，如需纸质盖章件请联系生产企业。"]},"company":{"name":"示范园农业发展有限公司","farmName":"智慧农业示范园","creditCode":"91330100MA2F3K7X21","contact":"王芮","phone":"0571-8866 2188","address":"浙江省杭州市临安区智慧农业示范园 A 区","certifications":["绿色食品认证","GAP 良好农业规范","省级农产品质量安全追溯示范点"]},"verify":{"verifyCode":"VF-DJP-UZ6","scanCount":8,"firstScanAt":"2026-11-05 08:20","lastScanAt":"2026-11-05 09:38","records":[{"time":"2026-11-05 09:38","city":"浙江杭州","channel":"微信扫码","result":"valid"},{"time":"2026-11-05 08:50","city":"江苏苏州","channel":"包装喷码查询","result":"valid"},{"time":"2026-11-05 08:20","city":"上海徐汇","channel":"小程序扫码","result":"valid"}]},"updatedAt":"2026-11-05 09:30"}','{"code":"TRC-20261105-01","reportNo":"R-20261106-001","batchNo":"H-20261105-01","crop":"番茄","institution":"省农科院检测中心","inspector":"陈建国","reportDate":"2026-11-06","conclusion":"qualified","conclusionText":"合格","standard":"GB 2763-2021","sampleName":"番茄（A 区 1 号棚）","sampleNo":"H-20261105-01","origin":"浙江省杭州市临安区智慧农业示范园 A 区","items":[{"name":"毒死蜱","result":"0.012","limit":"≤ 0.05","unit":"mg/kg","judge":"qualified"},{"name":"克百威","result":"0.008","limit":"≤ 0.02","unit":"mg/kg","judge":"qualified"},{"name":"铅（Pb）","result":"0.021","limit":"≤ 0.1","unit":"mg/kg","judge":"qualified"},{"name":"敌敌畏","result":"未检出","limit":"≤ 0.2","unit":"mg/kg","judge":"qualified"},{"name":"镉（Cd）","result":"0.032","limit":"≤ 0.2","unit":"mg/kg","judge":"qualified"}],"qualifiedCount":5,"totalCount":5,"conclusionNote":"样品所检项目均符合 GB 2763-2021 限量要求，判定为合格。","notes":["本报告仅对本次送检样品负责。","检测依据 GB 2763-2021《食品安全国家标准 食品中农药最大残留限量》。","消费者可通过溯源码在线查询本报告，如需纸质盖章件请联系生产企业。"]}','[{"time":"2026-11-05 09:38","city":"浙江杭州","channel":"微信扫码","result":"valid"},{"time":"2026-11-05 08:50","city":"江苏苏州","channel":"包装喷码查询","result":"valid"},{"time":"2026-11-05 08:20","city":"上海徐汇","channel":"小程序扫码","result":"valid"}]','2026-11-05 09:30');

INSERT INTO h5_scan_record (tenant_id,trace_code,verify_code,scan_time,city,channel,result,created_at) VALUES
  ('tenant001','TRC-20261105-01','VF-DJP-UZ6','2026-11-05 09:38','浙江杭州','微信扫码','valid','2026-11-05 09:38'),
  ('tenant001','TRC-20261105-01','VF-DJP-UZ6','2026-11-05 08:50','江苏苏州','包装喷码查询','valid','2026-11-05 08:50'),
  ('tenant001','TRC-20261105-01','VF-DJP-UZ6','2026-11-05 08:20','上海徐汇','小程序扫码','valid','2026-11-05 08:20');

INSERT INTO gis_plot (id,tenant_id,name,crop,crop_color,status,soil,owner,planted_at,yield_value,points_json,area,updated_at) VALUES
  ('G-tenant001-01','tenant001','A 区1 号棚','番茄','#e5484d','normal','壤土','张大山','2026-08-12',3.2,'[[12,15],[30,12],[34,26],[15,30]]',1.7,'2026-11-05 09:30'),
  ('G-tenant001-02','tenant001','A 区2 号棚','黄瓜','#16a75c','normal','沙壤土','李秀兰','2026-08-20',4.1,'[[36,12],[56,15],[52,29],[34,26]]',1.6,'2026-11-05 09:30'),
  ('G-tenant001-03','tenant001','A 区3 号棚','草莓','#f06292','warning','壤土','赵铁柱','2026-09-02',2.6,'[[58,13],[78,16],[74,30],[56,28]]',1.7,'2026-11-05 09:30'),
  ('G-tenant001-04','tenant001','A 区4 号棚','生菜','#84cc16','normal','黏壤土','刘小梅','2026-09-10',2.2,'[[14,38],[32,34],[36,48],[18,52]]',1.6,'2026-11-05 09:30'),
  ('G-tenant001-05','tenant001','A 区5 号棚','辣椒','#f59e0b','normal','壤土','陈建国','2026-09-18',3.8,'[[40,34],[58,37],[54,51],[38,49]]',1.5,'2026-11-05 09:30'),
  ('G-tenant001-06','tenant001','A 区试验棚','番茄','#e5484d','warning','沙壤土','周春梅','2026-09-25',2.9,'[[62,35],[80,38],[76,52],[60,49]]',1.5,'2026-11-05 09:30'),
  ('G-tenant001-07','tenant001','A 区水稻田','水稻','#17b8c9','normal','水稻土','孙志强','2026-06-15',6.4,'[[18,60],[40,56],[44,76],[22,80]]',2.7,'2026-11-05 09:30'),
  ('G-tenant001-08','tenant001','A 区育苗区','生菜','#84cc16','fallow','基质土','吴桂芳','2026-10-02',0,'[[50,60],[70,57],[74,75],[54,78]]',2.2,'2026-11-05 09:30'),
  ('G-tenant002-01','tenant002','绿野1 号棚','草莓','#f06292','normal','壤土','张大山','2026-08-12',3.2,'[[12,15],[30,12],[34,26],[15,30]]',1.7,'2026-11-05 09:30'),
  ('G-tenant002-02','tenant002','绿野2 号棚','生菜','#84cc16','normal','沙壤土','李秀兰','2026-08-20',4.1,'[[36,12],[56,15],[52,29],[34,26]]',1.6,'2026-11-05 09:30'),
  ('G-tenant002-03','tenant002','绿野3 号棚','辣椒','#f59e0b','warning','壤土','赵铁柱','2026-09-02',2.6,'[[58,13],[78,16],[74,30],[56,28]]',1.7,'2026-11-05 09:30'),
  ('G-tenant002-04','tenant002','绿野4 号棚','水稻','#17b8c9','normal','黏壤土','刘小梅','2026-09-10',2.2,'[[14,38],[32,34],[36,48],[18,52]]',1.6,'2026-11-05 09:30'),
  ('G-tenant002-05','tenant002','绿野5 号棚','小麦','#ca8a04','normal','壤土','陈建国','2026-09-18',3.8,'[[40,34],[58,37],[54,51],[38,49]]',1.5,'2026-11-05 09:30'),
  ('G-tenant002-06','tenant002','绿野试验棚','草莓','#f06292','warning','沙壤土','周春梅','2026-09-25',2.9,'[[62,35],[80,38],[76,52],[60,49]]',1.5,'2026-11-05 09:30'),
  ('G-tenant002-07','tenant002','绿野水稻田','菠菜','#0f8a4c','normal','水稻土','孙志强','2026-06-15',6.4,'[[18,60],[40,56],[44,76],[22,80]]',2.7,'2026-11-05 09:30'),
  ('G-tenant002-08','tenant002','绿野育苗区','水稻','#17b8c9','fallow','基质土','吴桂芳','2026-10-02',0,'[[50,60],[70,57],[74,75],[54,78]]',2.2,'2026-11-05 09:30');

INSERT INTO gis_layer (id,tenant_id,name,type,color,opacity,visible,sort) VALUES
  ('layer-boundary','tenant001','地块边界','边界','#1f6feb',1,1,1),
  ('layer-crop','tenant001','作物分布','业务','#16a75c',0.45,1,2),
  ('layer-irrigation','tenant001','灌溉分区','设施','#17b8c9',0.25,1,3),
  ('layer-sensor','tenant001','传感器点位','物联','#f59e0b',1,1,4),
  ('layer-poi','tenant001','设施 POI','设施','#8a6cf5',1,1,5),
  ('layer-path','tenant001','道路网络','底图','#8a99ad',0.7,0,6),
  ('layer-ndvi','tenant001','NDVI 长势指数','遥感','#4ade80',0.6,0,7),
  ('layer-rs','tenant001','遥感影像','遥感','#64748b',0.85,0,8),
  ('tenant002-layer-boundary','tenant002','地块边界','边界','#1f6feb',1,1,1),
  ('tenant002-layer-crop','tenant002','作物分布','业务','#16a75c',0.45,1,2),
  ('tenant002-layer-irrigation','tenant002','灌溉分区','设施','#17b8c9',0.25,1,3),
  ('tenant002-layer-sensor','tenant002','传感器点位','物联','#f59e0b',1,1,4),
  ('tenant002-layer-poi','tenant002','设施 POI','设施','#8a6cf5',1,1,5),
  ('tenant002-layer-path','tenant002','道路网络','底图','#8a99ad',0.7,0,6),
  ('tenant002-layer-ndvi','tenant002','NDVI 长势指数','遥感','#4ade80',0.6,0,7),
  ('tenant002-layer-rs','tenant002','遥感影像','遥感','#64748b',0.85,0,8);

INSERT INTO gis_poi (id,tenant_id,name,type,x,y,icon,online) VALUES
  ('poi-pump','tenant001','水泵房','facility',7,7,'水',1),
  ('poi-gate','tenant001','园区大门','gate',90,8,'门',1),
  ('poi-cold','tenant001','冷库','facility',88,90,'冷',1),
  ('poi-machine','tenant001','农机站','facility',7,88,'机',1),
  ('poi-seed','tenant001','育苗中心','facility',48,90,'苗',1),
  ('sensor-01','tenant001','温湿度 01','sensor',22,20,'传',1),
  ('sensor-02','tenant001','温湿度 02','sensor',46,21,'传',1),
  ('sensor-03','tenant001','光照 03','sensor',66,21,'传',1),
  ('sensor-04','tenant001','土壤墒情 04','sensor',26,43,'传',1),
  ('sensor-05','tenant001','土壤墒情 05','sensor',46,42,'传',0),
  ('sensor-06','tenant001','CO₂ 06','sensor',68,44,'传',1),
  ('sensor-07','tenant001','水位 07','sensor',32,68,'传',1),
  ('sensor-08','tenant001','水位 08','sensor',62,68,'传',1),
  ('tenant002-poi-pump','tenant002','水泵房','facility',7,7,'水',1),
  ('tenant002-poi-gate','tenant002','园区大门','gate',90,8,'门',1),
  ('tenant002-poi-cold','tenant002','冷库','facility',88,90,'冷',1),
  ('tenant002-poi-machine','tenant002','农机站','facility',7,88,'机',1),
  ('tenant002-poi-seed','tenant002','育苗中心','facility',48,90,'苗',1),
  ('tenant002-sensor-01','tenant002','温湿度 01','sensor',22,20,'传',1),
  ('tenant002-sensor-02','tenant002','温湿度 02','sensor',46,21,'传',1),
  ('tenant002-sensor-03','tenant002','光照 03','sensor',66,21,'传',1),
  ('tenant002-sensor-04','tenant002','土壤墒情 04','sensor',26,43,'传',1),
  ('tenant002-sensor-05','tenant002','土壤墒情 05','sensor',46,42,'传',0),
  ('tenant002-sensor-06','tenant002','CO₂ 06','sensor',68,44,'传',1),
  ('tenant002-sensor-07','tenant002','水位 07','sensor',32,68,'传',1),
  ('tenant002-sensor-08','tenant002','水位 08','sensor',62,68,'传',1);

INSERT INTO gis_irrigation_zone (id,tenant_id,name,x,y,width,height) VALUES
  ('zone-east','tenant001','东区灌溉',36,8,60,48),
  ('zone-west','tenant001','西区灌溉',8,32,28,50),
  ('tenant002-zone-east','tenant002','东区灌溉',36,8,60,48),
  ('tenant002-zone-west','tenant002','西区灌溉',8,32,28,50);

INSERT INTO gis_road (id,tenant_id,x1,y1,x2,y2) VALUES
  ('road-h','tenant001',0,82,100,82),
  ('road-v','tenant001',48,0,48,100),
  ('tenant002-road-h','tenant002',0,82,100,82),
  ('tenant002-road-v','tenant002',48,0,48,100);

INSERT INTO pest_warning (id,tenant_id,pest_name,type,level,crop,plot_name,status,handler,warn_time,advice) VALUES
  ('P-tenant001-01','tenant001','蚜虫','虫害','high','番茄','A 区 1 号棚','pending','—','2026-11-05 08:00','立即隔离并施药，24 小时内复查'),
  ('P-tenant001-02','tenant001','白粉病','病害','mid','黄瓜','A 区 2 号棚','handled','李秀兰','2026-11-03 08:11','加密监测，按绿色防控方案处理'),
  ('P-tenant001-03','tenant001','红蜘蛛','虫害','low','草莓','A 区 3 号棚','handled','—','2026-11-01 08:22','加密监测，按绿色防控方案处理'),
  ('P-tenant001-04','tenant001','灰霉病','病害','high','生菜','A 区 4 号棚','pending','—','2026-10-30 08:33','立即隔离并施药，24 小时内复查'),
  ('P-tenant001-05','tenant001','蓟马','虫害','mid','番茄','A 区 1 号棚','pending','—','2026-10-28 08:44','加密监测，按绿色防控方案处理'),
  ('P-tenant001-06','tenant001','霜霉病','病害','low','黄瓜','A 区 2 号棚','handled','李秀兰','2026-10-26 08:55','加密监测，按绿色防控方案处理'),
  ('P-tenant001-07','tenant001','蚜虫','虫害','high','草莓','A 区 3 号棚','handled','—','2026-10-24 08:06','立即隔离并施药，24 小时内复查'),
  ('P-tenant001-08','tenant001','白粉病','病害','mid','生菜','A 区 4 号棚','pending','—','2026-10-22 08:17','加密监测，按绿色防控方案处理'),
  ('P-tenant001-09','tenant001','红蜘蛛','虫害','low','番茄','A 区 1 号棚','pending','—','2026-10-20 08:28','加密监测，按绿色防控方案处理'),
  ('P-tenant001-10','tenant001','灰霉病','病害','high','黄瓜','A 区 2 号棚','handled','李秀兰','2026-10-18 08:39','立即隔离并施药，24 小时内复查'),
  ('P-tenant001-11','tenant001','蓟马','虫害','mid','草莓','A 区 3 号棚','handled','—','2026-10-16 08:50','加密监测，按绿色防控方案处理'),
  ('P-tenant001-12','tenant001','霜霉病','病害','low','生菜','A 区 4 号棚','pending','—','2026-10-14 08:01','加密监测，按绿色防控方案处理'),
  ('P-tenant002-01','tenant002','蚜虫','虫害','high','黄瓜','绿野 1 号棚','pending','—','2026-11-05 08:00','立即隔离并施药，24 小时内复查'),
  ('P-tenant002-02','tenant002','白粉病','病害','mid','番茄','绿野 2 号棚','handled','李秀兰','2026-11-03 08:11','加密监测，按绿色防控方案处理'),
  ('P-tenant002-03','tenant002','红蜘蛛','虫害','low','辣椒','绿野 3 号棚','handled','—','2026-11-01 08:22','加密监测，按绿色防控方案处理'),
  ('P-tenant002-04','tenant002','灰霉病','病害','high','黄瓜','绿野 4 号棚','pending','—','2026-10-30 08:33','立即隔离并施药，24 小时内复查'),
  ('P-tenant002-05','tenant002','蓟马','虫害','mid','番茄','绿野 1 号棚','pending','—','2026-10-28 08:44','加密监测，按绿色防控方案处理'),
  ('P-tenant002-06','tenant002','霜霉病','病害','low','辣椒','绿野 2 号棚','handled','李秀兰','2026-10-26 08:55','加密监测，按绿色防控方案处理'),
  ('P-tenant002-07','tenant002','蚜虫','虫害','high','黄瓜','绿野 3 号棚','handled','—','2026-10-24 08:06','立即隔离并施药，24 小时内复查'),
  ('P-tenant002-08','tenant002','白粉病','病害','mid','番茄','绿野 4 号棚','pending','—','2026-10-22 08:17','加密监测，按绿色防控方案处理'),
  ('P-tenant002-09','tenant002','红蜘蛛','虫害','low','辣椒','绿野 1 号棚','pending','—','2026-10-20 08:28','加密监测，按绿色防控方案处理'),
  ('P-tenant002-10','tenant002','灰霉病','病害','high','黄瓜','绿野 2 号棚','handled','李秀兰','2026-10-18 08:39','立即隔离并施药，24 小时内复查'),
  ('P-tenant002-11','tenant002','蓟马','虫害','mid','番茄','绿野 3 号棚','handled','—','2026-10-16 08:50','加密监测，按绿色防控方案处理'),
  ('P-tenant002-12','tenant002','霜霉病','病害','low','辣椒','绿野 4 号棚','pending','—','2026-10-14 08:01','加密监测，按绿色防控方案处理');

INSERT INTO report_catalog (id,tenant_id,type_key,name,description,icon,color,last_generated,total) VALUES
  ('tenant001-env','tenant001','env','环境监测日报','温湿度、光照、土壤墒情按日汇总','DataLine','#1f6feb','2026-11-05',16),
  ('tenant001-growth','tenant001','growth','作物长势周报','株高、叶绿素与长势指数周度对比','TrendCharts','#16a75c','2026-11-04',19),
  ('tenant001-pest','tenant001','pest','病虫害预警月报','预警等级、处置率与高发区域','WarningFilled','#f59e0b','2026-11-03',22),
  ('tenant001-trace','tenant001','trace','农残检测汇总','检测批次、合格率与不合格明细','DocumentChecked','#17b8c9','2026-11-02',7),
  ('tenant001-device','tenant001','device','设备运行报表','在线率、离线时长与故障分布','Monitor','#8a6cf5','2026-11-05',10),
  ('tenant001-query','tenant001','query','溯源查询分析','扫码量、地区分布与查询渠道','Share','#e5484d','2026-11-04',13),
  ('tenant001-water-fert','tenant001','water-fert','水肥利用报表','灌溉用水、用肥量与水肥利用效率','Pouring','#0ea5b7','2026-11-03',16),
  ('tenant001-farm','tenant001','farm','农事作业报表','工单完成量、工时投入与作业类型分布','Tools','#b7791f','2026-11-02',19),
  ('tenant001-harvest','tenant001','harvest','采收统计报表','采收批次、产量与商品果率趋势','Grape','#7cb305','2026-11-05',22),
  ('tenant002-env','tenant002','env','环境监测日报','温湿度、光照、土壤墒情按日汇总','DataLine','#1f6feb','2026-11-05',15),
  ('tenant002-growth','tenant002','growth','作物长势周报','株高、叶绿素与长势指数周度对比','TrendCharts','#16a75c','2026-11-04',18),
  ('tenant002-pest','tenant002','pest','病虫害预警月报','预警等级、处置率与高发区域','WarningFilled','#f59e0b','2026-11-03',21),
  ('tenant002-trace','tenant002','trace','农残检测汇总','检测批次、合格率与不合格明细','DocumentChecked','#17b8c9','2026-11-02',6),
  ('tenant002-device','tenant002','device','设备运行报表','在线率、离线时长与故障分布','Monitor','#8a6cf5','2026-11-05',9),
  ('tenant002-query','tenant002','query','溯源查询分析','扫码量、地区分布与查询渠道','Share','#e5484d','2026-11-04',12),
  ('tenant002-water-fert','tenant002','water-fert','水肥利用报表','灌溉用水、用肥量与水肥利用效率','Pouring','#0ea5b7','2026-11-03',15),
  ('tenant002-farm','tenant002','farm','农事作业报表','工单完成量、工时投入与作业类型分布','Tools','#b7791f','2026-11-02',18),
  ('tenant002-harvest','tenant002','harvest','采收统计报表','采收批次、产量与商品果率趋势','Grape','#7cb305','2026-11-05',21);

INSERT INTO report_record (id,tenant_id,name,type,type_key,date_range,file_format,creator,status,generated_at) VALUES
  ('RC-tenant001-01','tenant001','环境监测日报（10-30 至 11-05）','环境监测日报','env','2026-10-30 ~ 2026-11-05','PDF','王芮','generating','2026-11-05 10:00'),
  ('RC-tenant001-02','tenant001','作物长势周报（10-29 至 11-04）','作物长势周报','growth','2026-10-29 ~ 2026-11-04','XLSX','徐紫怡','done','2026-11-04 10:07'),
  ('RC-tenant001-03','tenant001','病虫害预警月报（10-28 至 11-03）','病虫害预警月报','pest','2026-10-28 ~ 2026-11-03','XLSX','李明','done','2026-11-03 10:14'),
  ('RC-tenant001-04','tenant001','农残检测汇总（10-27 至 11-02）','农残检测汇总','trace','2026-10-27 ~ 2026-11-02','PDF','王芮','done','2026-11-02 10:21'),
  ('RC-tenant001-05','tenant001','设备运行报表（10-26 至 11-01）','设备运行报表','device','2026-10-26 ~ 2026-11-01','XLSX','徐紫怡','done','2026-11-01 10:28'),
  ('RC-tenant001-06','tenant001','溯源查询分析（10-25 至 10-31）','溯源查询分析','query','2026-10-25 ~ 2026-10-31','XLSX','李明','done','2026-10-31 10:35'),
  ('RC-tenant001-07','tenant001','水肥利用报表（10-24 至 10-30）','水肥利用报表','water-fert','2026-10-24 ~ 2026-10-30','PDF','王芮','done','2026-10-30 10:42'),
  ('RC-tenant001-08','tenant001','农事作业报表（10-23 至 10-29）','农事作业报表','farm','2026-10-23 ~ 2026-10-29','XLSX','徐紫怡','done','2026-10-29 10:49'),
  ('RC-tenant001-09','tenant001','采收统计报表（10-22 至 10-28）','采收统计报表','harvest','2026-10-22 ~ 2026-10-28','XLSX','李明','done','2026-10-28 10:56'),
  ('RC-tenant001-10','tenant001','环境监测日报（10-21 至 10-27）','环境监测日报','env','2026-10-21 ~ 2026-10-27','PDF','王芮','done','2026-10-27 10:03'),
  ('RC-tenant001-11','tenant001','作物长势周报（10-20 至 10-26）','作物长势周报','growth','2026-10-20 ~ 2026-10-26','XLSX','徐紫怡','done','2026-10-26 10:10'),
  ('RC-tenant001-12','tenant001','病虫害预警月报（10-19 至 10-25）','病虫害预警月报','pest','2026-10-19 ~ 2026-10-25','XLSX','李明','done','2026-10-25 10:17'),
  ('RC-tenant001-13','tenant001','农残检测汇总（10-18 至 10-24）','农残检测汇总','trace','2026-10-18 ~ 2026-10-24','PDF','王芮','done','2026-10-24 10:24'),
  ('RC-tenant001-14','tenant001','设备运行报表（10-17 至 10-23）','设备运行报表','device','2026-10-17 ~ 2026-10-23','XLSX','徐紫怡','done','2026-10-23 10:31'),
  ('RC-tenant002-01','tenant002','环境监测日报（10-30 至 11-05）','环境监测日报','env','2026-10-30 ~ 2026-11-05','PDF','王芮','generating','2026-11-05 10:00'),
  ('RC-tenant002-02','tenant002','作物长势周报（10-29 至 11-04）','作物长势周报','growth','2026-10-29 ~ 2026-11-04','XLSX','徐紫怡','done','2026-11-04 10:07'),
  ('RC-tenant002-03','tenant002','病虫害预警月报（10-28 至 11-03）','病虫害预警月报','pest','2026-10-28 ~ 2026-11-03','XLSX','李明','done','2026-11-03 10:14'),
  ('RC-tenant002-04','tenant002','农残检测汇总（10-27 至 11-02）','农残检测汇总','trace','2026-10-27 ~ 2026-11-02','PDF','王芮','done','2026-11-02 10:21'),
  ('RC-tenant002-05','tenant002','设备运行报表（10-26 至 11-01）','设备运行报表','device','2026-10-26 ~ 2026-11-01','XLSX','徐紫怡','done','2026-11-01 10:28'),
  ('RC-tenant002-06','tenant002','溯源查询分析（10-25 至 10-31）','溯源查询分析','query','2026-10-25 ~ 2026-10-31','XLSX','李明','done','2026-10-31 10:35'),
  ('RC-tenant002-07','tenant002','水肥利用报表（10-24 至 10-30）','水肥利用报表','water-fert','2026-10-24 ~ 2026-10-30','PDF','王芮','done','2026-10-30 10:42'),
  ('RC-tenant002-08','tenant002','农事作业报表（10-23 至 10-29）','农事作业报表','farm','2026-10-23 ~ 2026-10-29','XLSX','徐紫怡','done','2026-10-29 10:49'),
  ('RC-tenant002-09','tenant002','采收统计报表（10-22 至 10-28）','采收统计报表','harvest','2026-10-22 ~ 2026-10-28','XLSX','李明','done','2026-10-28 10:56'),
  ('RC-tenant002-10','tenant002','环境监测日报（10-21 至 10-27）','环境监测日报','env','2026-10-21 ~ 2026-10-27','PDF','王芮','done','2026-10-27 10:03'),
  ('RC-tenant002-11','tenant002','作物长势周报（10-20 至 10-26）','作物长势周报','growth','2026-10-20 ~ 2026-10-26','XLSX','徐紫怡','done','2026-10-26 10:10'),
  ('RC-tenant002-12','tenant002','病虫害预警月报（10-19 至 10-25）','病虫害预警月报','pest','2026-10-19 ~ 2026-10-25','XLSX','李明','done','2026-10-25 10:17'),
  ('RC-tenant002-13','tenant002','农残检测汇总（10-18 至 10-24）','农残检测汇总','trace','2026-10-18 ~ 2026-10-24','PDF','王芮','done','2026-10-24 10:24'),
  ('RC-tenant002-14','tenant002','设备运行报表（10-17 至 10-23）','设备运行报表','device','2026-10-17 ~ 2026-10-23','XLSX','徐紫怡','done','2026-10-23 10:31');

INSERT INTO stat_snapshot (tenant_id,snapshot_key,payload,updated_at) VALUES
  ('tenant001','board:home','{"stats":{"onlineDevices":126,"todayAlerts":5,"todoCount":5,"todayHarvest":"1.8"},"todos":[{"id":1,"title":"1 号温室番茄整枝打杈","time":"今天 18:00 前","owner":"李阳","level":"紧急"},{"id":2,"title":"3 号温室水肥一体机补水","time":"今天 20:00 前","owner":"王芮","level":"普通"},{"id":3,"title":"2 号地块病虫害巡棚","time":"明天 09:00","owner":"周雨","level":"普通"},{"id":4,"title":"5 号温室棚膜清洁除尘","time":"11 月 11 日","owner":"孙悦","level":"普通"},{"id":5,"title":"4 号温室土壤墒情复测","time":"11 月 12 日","owner":"陈晨","level":"普通"}],"alerts":[{"id":1,"time":"2026-11-30 08:14","device":"3号温湿度传感器","plot":"3 号棚","content":"棚内温度达到 35.2℃，超过阈值 30℃","level":"严重","status":"未处理","type":"温度异常"},{"id":2,"time":"2026-11-30 06:14","device":"2号土壤湿度传感器","plot":"2 号棚","content":"土壤湿度低于 25%，需要及时灌溉","level":"警告","status":"处理中","type":"湿度异常"},{"id":3,"time":"2026-11-30 03:14","device":"1号虫情测报灯","plot":"育苗棚","content":"设备离线超过 30 分钟","level":"警告","status":"未处理","type":"设备离线"},{"id":4,"time":"2026-11-30 01:14","device":"5号温湿度传感器","plot":"育苗棚","content":"育苗棚湿度低于 48%，请检查通风与灌溉","level":"警告","status":"未处理","type":"湿度异常"},{"id":5,"time":"2026-11-30 00:14","device":"1号温湿度传感器","plot":"1 号棚","content":"棚内温度 33.8℃ 接近阈值，已联动风机降温","level":"警告","status":"处理中","type":"温度异常"}],"trend":{"categories":["00:00","04:00","08:00","12:00","16:00","20:00","24:00"],"temperature":[18.5,17.8,21.6,28.4,33.2,24.8,20.6],"humidity":[72,76,68,55,48,60,70]},"alertTypes":[{"name":"温度异常","value":8},{"name":"湿度异常","value":5},{"name":"设备离线","value":4},{"name":"库存预警","value":2},{"name":"其他","value":1}]}','2026-11-30 10:00:00'),
  ('tenant001','board:overview','{"tenant":{"id":"tenant001","name":"智慧农业示范园","code":"SX-JK-2026-11-02"},"kpis":[{"key":"area","label":"园区总面积","value":1260,"unit":"亩","icon":"MapLocation","trend":4.2,"color":"blue"},{"key":"device","label":"在线设备","value":119,"unit":"台","icon":"Cpu","trend":2.8,"color":"green"},{"key":"workorder","label":"待办工单","value":12,"unit":"单","icon":"Tickets","trend":-6.5,"color":"orange"},{"key":"trace","label":"溯源批次","value":36,"unit":"批","icon":"Postcard","trend":12.5,"color":"purple"}],"envTrend":{"times":["00:00","02:00","04:00","06:00","08:00","10:00","12:00","14:00","16:00","18:00","20:00","22:00"],"temperature":[25.4,26.6,26.7,25.9,24.2,22.4,20.9,20.4,20.9,22.4,24.2,25.8],"humidity":[74.4,72.6,69.3,65.5,62.6,61.5,62.6,65.5,69.2,72.6,74.4,74],"soil":[32.9,31.5,30.4,30,30.4,31.5,32.8,34.1,34.7,34.6,33.8,32.4]},"devicePie":[{"name":"环境监测","value":46},{"name":"智能灌溉","value":32},{"name":"卷膜控制","value":24},{"name":"视频监控","value":18},{"name":"其他设备","value":8}],"resourceUse":{"dates":["11-04","11-05","11-06","11-07","11-08","11-09","11-10"],"water":[126,134,121,139,130,118,132],"fertilizer":[42,48,39,51,46,38,45],"todayWater":132,"todayFertilizer":45,"waterTrend":-3.6,"fertilizerTrend":4.8},"weather":{"text":"多云转晴","temp":23.6,"humidity":68,"wind":"东南风 2 级","quality":"优"},"todos":[{"id":"T1","title":"3 号大棚温度超阈值，请及时处置","tag":"告警","level":"danger","time":"10 分钟前"},{"id":"T2","title":"B 区 12 号工单待派发至农户","tag":"工单","level":"warning","time":"28 分钟前"},{"id":"T3","title":"采收批次 H-20261105-01 待溯源赋码","tag":"溯源","level":"info","time":"1 小时前"},{"id":"T4","title":"农资仓库复合肥库存不足 20%","tag":"库存","level":"warning","time":"2 小时前"}],"alarms":[{"id":"A1","level":"high","title":"3 号棚温度超过 35℃ 阈值","device":"SN-TH-003","time":"10 分钟前"},{"id":"A2","level":"medium","title":"B 区土壤含水率低于 18%","device":"SN-SO-012","time":"38 分钟前"},{"id":"A3","level":"low","title":"5 号摄像头画面抖动","device":"SN-CAM-005","time":"2 小时前"}],"devices":[{"id":"D1","name":"1 号棚温湿度传感器","code":"SN-TH-001","plotName":"A 区 1 号棚","status":"online","value":"23.6℃ / 68%","lastReportTime":"刚刚"},{"id":"D2","name":"智能灌溉主阀","code":"SN-VV-002","plotName":"B 区灌溉站","status":"online","value":"运行中","lastReportTime":"1 分钟前"},{"id":"D3","name":"2 号棚土壤墒情仪","code":"SN-SO-003","plotName":"A 区 2 号棚","status":"online","value":"32.4%","lastReportTime":"2 分钟前"},{"id":"D4","name":"3 号棚卷膜控制柜","code":"SN-RL-004","plotName":"A 区 3 号棚","status":"offline","value":"离线待检修","lastReportTime":"3 小时前"},{"id":"D5","name":"南侧高清摄像头","code":"SN-CAM-005","plotName":"园区南门","status":"online","value":"画面正常","lastReportTime":"刚刚"}]}','2026-11-30 10:00:00'),
  ('tenant001','board:growth','{"farmName":"智慧农业示范园","plots":["A 区 1 号棚","A 区 2 号棚","B 区 3 号棚","C 区 1 号棚"],"crops":["番茄","黄瓜","草莓","生菜"],"metrics":[{"label":"平均株高","value":85,"unit":"cm","trend":6.8,"icon":"TrendCharts","color":"#1f6feb"},{"label":"叶绿素均值","value":45,"unit":"SPAD","trend":3.1,"icon":"Sunny","color":"#16a75c"},{"label":"长势指数","value":89,"unit":"","trend":4.2,"icon":"DataLine","color":"#17b8c9"},{"label":"覆盖地块","value":4,"unit":"个","trend":0,"icon":"MapLocation","color":"#f59e0b"}],"trend":{"weeks":["第1周","第2周","第3周","第4周","第5周","第6周","第7周","第8周"],"weekDates":["09-11 ~ 09-17","09-18 ~ 09-24","09-25 ~ 10-01","10-02 ~ 10-08","10-09 ~ 10-15","10-16 ~ 10-22","10-23 ~ 10-29","10-30 ~ 11-05"],"series":[{"name":"株高 (cm)","data":[12,19,27,38,49,62,74,85]},{"name":"叶绿素 (SPAD)","data":[31,34,37,39,41,43,44,45]},{"name":"长势指数","data":[62,66,70,74,79,83,86,89]}]},"forecast":{"maturityDate":"2026-11-18","daysLeft":13,"stage":"膨果期","yieldPerMu":3850,"totalYield":24640,"confidence":87,"advices":["未来一周昼夜温差加大，建议夜间保温并控制氮肥用量","膨果期需水量上升，建议将灌溉频次调整为每日 2 次","预计 11 月中旬进入采收窗口，请提前安排采收与分拣人力"]},"images":[{"stage":"幼苗期","date":"2026-10-15","desc":"定植后 10 天，株型紧凑，叶片浓绿","url":"/images/growth/seedling.jpg"},{"stage":"生长期","date":"2026-10-25","desc":"植株快速拔高，叶面积显著增加","url":"/images/growth/growing.jpg"},{"stage":"成熟期","date":"2026-11-04","desc":"果穗饱满，长势指数达到本周期峰值","url":"/images/growth/mature.jpg"}]}','2026-11-30 10:00:00'),
  ('tenant001','board:pest','{"stats":{"total":12,"high":4,"pending":6,"handledRate":50},"trend":{"dates":["2026-10-30","2026-10-31","2026-11-01","2026-11-02","2026-11-03","2026-11-04","2026-11-05"],"data":[4,9,5,10,6,11,7]},"distribution":[{"name":"蚜虫","value":2},{"name":"白粉病","value":2},{"name":"红蜘蛛","value":2},{"name":"灰霉病","value":2},{"name":"蓟马","value":2},{"name":"霜霉病","value":2}],"list":[{"id":"P-tenant001-01","tenantId":"tenant001","pestName":"蚜虫","type":"虫害","level":"high","crop":"番茄","plotName":"A 区 1 号棚","status":"pending","handler":"—","time":"2026-11-05 08:00","advice":"立即隔离并施药，24 小时内复查"},{"id":"P-tenant001-02","tenantId":"tenant001","pestName":"白粉病","type":"病害","level":"mid","crop":"黄瓜","plotName":"A 区 2 号棚","status":"handled","handler":"李秀兰","time":"2026-11-03 08:11","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant001-03","tenantId":"tenant001","pestName":"红蜘蛛","type":"虫害","level":"low","crop":"草莓","plotName":"A 区 3 号棚","status":"handled","handler":"—","time":"2026-11-01 08:22","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant001-04","tenantId":"tenant001","pestName":"灰霉病","type":"病害","level":"high","crop":"生菜","plotName":"A 区 4 号棚","status":"pending","handler":"—","time":"2026-10-30 08:33","advice":"立即隔离并施药，24 小时内复查"},{"id":"P-tenant001-05","tenantId":"tenant001","pestName":"蓟马","type":"虫害","level":"mid","crop":"番茄","plotName":"A 区 1 号棚","status":"pending","handler":"—","time":"2026-10-28 08:44","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant001-06","tenantId":"tenant001","pestName":"霜霉病","type":"病害","level":"low","crop":"黄瓜","plotName":"A 区 2 号棚","status":"handled","handler":"李秀兰","time":"2026-10-26 08:55","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant001-07","tenantId":"tenant001","pestName":"蚜虫","type":"虫害","level":"high","crop":"草莓","plotName":"A 区 3 号棚","status":"handled","handler":"—","time":"2026-10-24 08:06","advice":"立即隔离并施药，24 小时内复查"},{"id":"P-tenant001-08","tenantId":"tenant001","pestName":"白粉病","type":"病害","level":"mid","crop":"生菜","plotName":"A 区 4 号棚","status":"pending","handler":"—","time":"2026-10-22 08:17","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant001-09","tenantId":"tenant001","pestName":"红蜘蛛","type":"虫害","level":"low","crop":"番茄","plotName":"A 区 1 号棚","status":"pending","handler":"—","time":"2026-10-20 08:28","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant001-10","tenantId":"tenant001","pestName":"灰霉病","type":"病害","level":"high","crop":"黄瓜","plotName":"A 区 2 号棚","status":"handled","handler":"李秀兰","time":"2026-10-18 08:39","advice":"立即隔离并施药，24 小时内复查"},{"id":"P-tenant001-11","tenantId":"tenant001","pestName":"蓟马","type":"虫害","level":"mid","crop":"草莓","plotName":"A 区 3 号棚","status":"handled","handler":"—","time":"2026-10-16 08:50","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant001-12","tenantId":"tenant001","pestName":"霜霉病","type":"病害","level":"low","crop":"生菜","plotName":"A 区 4 号棚","status":"pending","handler":"—","time":"2026-10-14 08:01","advice":"加密监测，按绿色防控方案处理"}],"total":12,"page":1,"pageSize":100}','2026-11-30 10:00:00'),
  ('tenant001','screen:overview','{"tenantId":"tenant001","farmName":"智慧农业示范园","updatedAt":"2026-11-05 09:32","kpis":[{"label":"园区总面积","value":1260,"unit":"亩","trend":4.2,"color":"cyan","icon":"MapLocation"},{"label":"在线设备","value":119,"unit":"台","trend":2.8,"color":"blue","icon":"Cpu"},{"label":"今日产量","value":6.2,"unit":"吨","trend":6.8,"color":"green","icon":"Goods"},{"label":"待处理告警","value":4,"unit":"条","trend":-8.4,"color":"orange","icon":"Bell"},{"label":"溯源批次","value":36,"unit":"批","trend":12.5,"color":"purple","icon":"Postcard"}],"weather":{"text":"多云转晴","temp":23.6,"humidity":68,"wind":"东南风 2 级","quality":"优","sunrise":"06:24","sunset":"17:16","rainfall":"0 mm","forecast":"未来 3 天以晴为主，适宜田间作业"},"envTrend":{"times":["00:00","02:00","04:00","06:00","08:00","10:00","12:00","14:00","16:00","18:00","20:00","22:00"],"temperature":[25.4,26.6,26.7,25.9,24.2,22.4,20.9,20.4,20.9,22.4,24.2,25.8],"humidity":[74.4,72.6,69.3,65.5,62.6,61.5,62.6,65.5,69.2,72.6,74.4,74],"soil":[32.9,31.5,30.4,30,30.4,31.5,32.8,34.1,34.7,34.6,33.8,32.4],"units":{"temperature":"℃","humidity":"%","soil":"%"}},"yieldTrend":{"months":["6 月","7 月","8 月","9 月","10 月","11 月"],"series":[{"name":"番茄","data":[92,105,118,124,110,98]},{"name":"黄瓜","data":[76,84,96,102,108,94]},{"name":"叶菜","data":[54,62,68,74,71,66]}]},"cropDistribution":[{"name":"番茄","value":315},{"name":"黄瓜","value":157.5},{"name":"草莓","value":157.5},{"name":"生菜","value":315},{"name":"辣椒","value":157.5},{"name":"水稻","value":157.5}],"devicePie":[{"name":"环境监测","value":46},{"name":"智能灌溉","value":32},{"name":"卷膜控制","value":24},{"name":"视频监控","value":18},{"name":"其他设备","value":8}],"alarmFeed":[{"id":"A-tenant001-01","title":"A 区3 号棚 · 棚内温度达到 35.2℃，超过阈值 30℃","level":"critical","status":"pending","plot":"A 区3 号棚","time":"08:14"},{"id":"A-tenant001-02","title":"A 区2 号棚 · 土壤湿度低于 25%，需要及时灌溉","level":"warning","status":"processing","plot":"A 区2 号棚","time":"06:14"},{"id":"A-tenant001-03","title":"A 区育苗棚 · 设备离线超过 30 分钟","level":"warning","status":"pending","plot":"A 区育苗棚","time":"03:14"},{"id":"A-tenant001-04","title":"A 区育苗棚 · 育苗棚湿度低于 48%，请检查通风与灌溉","level":"warning","status":"pending","plot":"A 区育苗棚","time":"01:14"},{"id":"A-tenant001-05","title":"A 区1 号棚 · 棚内温度 33.8℃ 接近阈值，已联动风机降温","level":"warning","status":"processing","plot":"A 区1 号棚","time":"00:14"},{"id":"A-tenant001-06","title":"A 区3 号棚 · 设备离线超过 45 分钟","level":"warning","status":"processing","plot":"A 区3 号棚","time":"21:14"},{"id":"A-tenant001-07","title":"A 区2 号棚 · 午间棚温短时冲高至 34.1℃","level":"warning","status":"handled","plot":"A 区2 号棚","time":"19:14"},{"id":"A-tenant001-08","title":"A 区试验田 · 土壤湿度 27%，灌溉后恢复正常","level":"info","status":"handled","plot":"A 区试验田","time":"15:14"}],"pendingAlarms":4}','2026-11-30 10:00:00'),
  ('tenant001','screen:environment','{"tenantId":"tenant001","farmName":"智慧农业示范园","updatedAt":"2026-11-05 09:32","weather":{"text":"多云转晴","temp":23.6,"humidity":68,"wind":"东南风 2 级","quality":"优","rainfall":"0 mm","forecast":"昼夜温差较大，建议夜间开启保温措施"},"metrics":[{"key":"temperature","name":"空气温度","unit":"℃","color":"#e5484d","value":25.7,"min":18,"max":34,"status":"normal","trend":-0.1},{"key":"humidity","name":"空气湿度","unit":"%","color":"#1f6feb","value":60.8,"min":45,"max":78,"status":"normal","trend":-0.4},{"key":"soil","name":"土壤湿度","unit":"%","color":"#16a75c","value":39.5,"min":28,"max":52,"status":"normal","trend":-0.3},{"key":"light","name":"光照强度","unit":"klx","color":"#f59e0b","value":19.4,"min":8,"max":32,"status":"normal","trend":-0.3},{"key":"co2","name":"CO₂ 浓度","unit":"ppm","color":"#8a6cf5","value":514,"min":380,"max":620,"status":"normal","trend":6.8}],"temperatureTrend":{"times":["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"],"series":[{"plotId":"P-tenant001-1","plotName":"A 区1 号棚","data":[25.2,26.9,28.1,28.4,27.8,26.4,24.7,23.1,22.2,22.1,22.9,24.5,26.2,27.6,28.4,28.2,27.1,25.4,23.7,22.5,22,22.5,23.8,25.5]},{"plotId":"P-tenant001-2","plotName":"A 区2 号棚","data":[29.7,29.1,27.8,26,24.5,23.5,23.4,24.3,25.8,27.5,29,29.7,29.5,28.4,26.8,25.1,23.8,23.3,23.8,25.1,26.8,28.4,29.5,29.7]},{"plotId":"P-tenant001-3","plotName":"A 区育苗棚","data":[25.5,23.9,23,22.9,23.7,25.3,27,28.4,29.2,29,27.9,26.2,24.5,23.3,22.8,23.3,24.6,26.3,27.9,29,29.2,28.4,27,25.2]},{"plotId":"P-tenant001-4","plotName":"A 区试验田","data":[22.4,23.2,24.7,26.5,27.9,28.6,28.4,27.3,25.7,24,22.7,22.3,22.7,24,25.7,27.4,28.4,28.6,27.9,26.4,24.7,23.2,22.4,22.4]}]},"humidityTrend":{"times":["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"],"series":[{"plotId":"P-tenant001-1","plotName":"A 区1 号棚","data":[59.5,63.7,66.6,67.5,66,62.6,58.2,54.3,51.9,51.7,53.9,57.7,62,65.6,67.4,66.9,64.2,60.1,55.8,52.7,51.5,52.7,55.9,60.2]},{"plotId":"P-tenant001-2","plotName":"A 区2 号棚","data":[70.8,69.3,65.9,61.6,57.6,55.2,55.1,57.2,61,65.3,68.9,70.7,70.2,67.5,63.4,59.2,56,54.8,56,59.2,63.5,67.6,70.2,70.7]},{"plotId":"P-tenant001-3","plotName":"A 区育苗棚","data":[60.2,56.3,53.9,53.7,55.9,59.7,64,67.6,69.4,68.9,66.2,62.1,57.8,54.7,53.5,54.7,57.9,62.2,66.2,68.9,69.4,67.6,63.9,59.6]},{"plotId":"P-tenant001-4","plotName":"A 区试验田","data":[52.4,54.5,58.3,62.7,66.3,68.1,67.5,64.8,60.8,56.5,53.3,52.2,53.4,56.6,60.8,64.9,67.6,68.1,66.2,62.6,58.2,54.5,52.4,52.6]}]},"lightTrend":{"times":["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"],"series":[{"plotId":"P-tenant001-1","plotName":"A 区1 号棚","data":[18.3,21.9,24.5,25.2,23.9,20.9,17.1,13.7,11.6,11.4,13.3,16.6,20.4,23.6,25.2,24.7,22.3,18.8,15,12.3,11.3,12.3,15.1,18.8]},{"plotId":"P-tenant001-2","plotName":"A 区2 号棚","data":[28.1,26.8,23.8,20.1,16.6,14.5,14.4,16.2,19.5,23.3,26.5,28.1,27.6,25.3,21.7,18,15.2,14.2,15.2,18,21.8,25.3,27.6,28.1]}]},"plotBars":[{"name":"A 区1 号棚","value":25.5,"crop":"番茄"},{"name":"A 区2 号棚","value":29.7,"crop":"黄瓜"},{"name":"A 区育苗棚","value":25.2,"crop":"生菜"},{"name":"A 区试验田","value":22.4,"crop":"水稻"}],"sensorStats":{"total":20,"online":19,"offline":1},"offlineSensors":[{"id":"S-tenant001-4-5","plotName":"A 区试验田","metricName":"CO₂ 浓度","updatedAt":"2026-11-05 09:23"}],"forecast":[{"day":"周一","weather":"晴","high":25,"low":15,"humidity":63},{"day":"周二","weather":"晴","high":26,"low":15,"humidity":67},{"day":"周三","weather":"多云","high":27,"low":16,"humidity":71},{"day":"周四","weather":"晴","high":27,"low":16,"humidity":63},{"day":"周五","weather":"晴","high":28,"low":17,"humidity":67}],"alarms":[{"id":"A-tenant001-01","title":"A 区3 号棚 · 棚内温度达到 35.2℃，超过阈值 30℃","level":"critical","status":"pending","plot":"A 区3 号棚","time":"08:14"},{"id":"A-tenant001-02","title":"A 区2 号棚 · 土壤湿度低于 25%，需要及时灌溉","level":"warning","status":"processing","plot":"A 区2 号棚","time":"06:14"},{"id":"A-tenant001-04","title":"A 区育苗棚 · 育苗棚湿度低于 48%，请检查通风与灌溉","level":"warning","status":"pending","plot":"A 区育苗棚","time":"01:14"},{"id":"A-tenant001-05","title":"A 区1 号棚 · 棚内温度 33.8℃ 接近阈值，已联动风机降温","level":"warning","status":"processing","plot":"A 区1 号棚","time":"00:14"},{"id":"A-tenant001-07","title":"A 区2 号棚 · 午间棚温短时冲高至 34.1℃","level":"warning","status":"handled","plot":"A 区2 号棚","time":"19:14"},{"id":"A-tenant001-08","title":"A 区试验田 · 土壤湿度 27%，灌溉后恢复正常","level":"info","status":"handled","plot":"A 区试验田","time":"15:14"}]}','2026-11-30 10:00:00'),
  ('tenant001','screen:farm','{"tenantId":"tenant001","farmName":"智慧农业示范园","updatedAt":"2026-11-05 09:32","kpis":[{"label":"种植面积","value":1260,"unit":"亩","trend":4.2,"color":"cyan","icon":"MapLocation"},{"label":"采收完成率","value":86,"unit":"%","trend":5.6,"color":"green","icon":"Goods"},{"label":"今日农事任务","value":15,"unit":"项","trend":-3.1,"color":"blue","icon":"Tickets"},{"label":"本月用工","value":486,"unit":"工时","trend":2.4,"color":"orange","icon":"Clock"}],"harvestTrend":{"months":["6 月","7 月","8 月","9 月","10 月","11 月"],"series":[{"name":"采收量","data":[62,74,86,94,102,96]},{"name":"目标量","data":[70,80,90,100,110,104]}]},"cropProgress":[{"name":"A 区1 号棚","crop":"番茄","value":72,"area":1.7,"status":"normal"},{"name":"A 区2 号棚","crop":"黄瓜","value":78,"area":1.6,"status":"normal"},{"name":"A 区3 号棚","crop":"草莓","value":84,"area":1.7,"status":"warning"},{"name":"A 区4 号棚","crop":"生菜","value":90,"area":1.6,"status":"normal"},{"name":"A 区5 号棚","crop":"辣椒","value":96,"area":1.5,"status":"normal"},{"name":"A 区试验棚","crop":"番茄","value":100,"area":1.5,"status":"warning"},{"name":"A 区水稻田","crop":"水稻","value":100,"area":2.7,"status":"normal"},{"name":"A 区育苗区","crop":"生菜","value":100,"area":2.2,"status":"fallow"}],"cropDistribution":[{"name":"番茄","value":315},{"name":"黄瓜","value":157.5},{"name":"草莓","value":157.5},{"name":"生菜","value":315},{"name":"辣椒","value":157.5},{"name":"水稻","value":157.5}],"operationTypes":[{"name":"灌溉","value":28},{"name":"施肥","value":22},{"name":"植保","value":16},{"name":"整枝","value":14},{"name":"采收","value":32}],"harvestRecords":[{"batch":"H-20261105-01","crop":"番茄","plot":"A 区1 号棚","weight":1.2,"time":"11-05 08:20","status":"qualified"},{"batch":"H-20261105-02","crop":"黄瓜","plot":"A 区2 号棚","weight":1.5,"time":"11-05 09:20","status":"qualified"},{"batch":"H-20261105-03","crop":"草莓","plot":"A 区3 号棚","weight":1.9,"time":"11-05 10:20","status":"qualified"},{"batch":"H-20261105-04","crop":"生菜","plot":"A 区4 号棚","weight":2.3,"time":"11-05 11:20","status":"qualified"},{"batch":"H-20261105-05","crop":"辣椒","plot":"A 区5 号棚","weight":2.6,"time":"11-05 12:20","status":"pending"},{"batch":"H-20261105-06","crop":"番茄","plot":"A 区试验棚","weight":3,"time":"11-05 13:20","status":"pending"}],"tasks":[{"id":"T1","title":"1 号棚番茄整枝与绑蔓","plot":"A 区1 号棚","owner":"张大山","status":"processing","deadline":"今日 16:00"},{"id":"T2","title":"2 号棚黄瓜水肥一体化","plot":"A 区2 号棚","owner":"李秀兰","status":"pending","deadline":"今日 18:00"},{"id":"T3","title":"育苗棚生菜间苗","plot":"A 区3 号棚","owner":"赵铁柱","status":"processing","deadline":"明日 10:00"},{"id":"T4","title":"试验田水稻虫情巡查","plot":"A 区4 号棚","owner":"刘小梅","status":"pending","deadline":"明日 14:00"},{"id":"T5","title":"仓储区采收筐消毒","plot":"仓储区","owner":"王芳","status":"handled","deadline":"已完成"}],"laborRanking":[{"name":"张大山","hours":82,"tasks":24,"efficiency":96},{"name":"李秀兰","hours":74.5,"tasks":21,"efficiency":92},{"name":"赵铁柱","hours":67,"tasks":18,"efficiency":88},{"name":"刘小梅","hours":59.5,"tasks":15,"efficiency":84},{"name":"王芳","hours":52,"tasks":12,"efficiency":80},{"name":"陈强","hours":44.5,"tasks":9,"efficiency":76}],"recentAlarms":[{"id":"A-tenant001-01","title":"A 区3 号棚 · 棚内温度达到 35.2℃，超过阈值 30℃","level":"critical","time":"08:14"},{"id":"A-tenant001-02","title":"A 区2 号棚 · 土壤湿度低于 25%，需要及时灌溉","level":"warning","time":"06:14"},{"id":"A-tenant001-03","title":"A 区育苗棚 · 设备离线超过 30 分钟","level":"warning","time":"03:14"},{"id":"A-tenant001-04","title":"A 区育苗棚 · 育苗棚湿度低于 48%，请检查通风与灌溉","level":"warning","time":"01:14"}]}','2026-11-30 10:00:00'),
  ('tenant001','screen:device','{"tenantId":"tenant001","farmName":"智慧农业示范园","updatedAt":"2026-11-05 09:32","kpis":[{"label":"接入设备","value":26,"unit":"台","trend":3.2,"color":"cyan","icon":"Cpu"},{"label":"设备在线率","value":92.3,"unit":"%","trend":1.6,"color":"green","icon":"Connection"},{"label":"异常告警","value":4,"unit":"条","trend":-6.4,"color":"orange","icon":"Warning"},{"label":"平均无故障","value":168,"unit":"小时","trend":8.5,"color":"purple","icon":"Timer"}],"onlineTrend":{"days":["周一","周二","周三","周四","周五","周六","周日"],"data":[96.2,97.5,95.8,98.1,97.2,98.6,92.3]},"typeDistribution":[{"name":"空气温度","value":4},{"name":"空气湿度","value":4},{"name":"土壤湿度","value":4},{"name":"光照强度","value":4},{"name":"CO₂ 浓度","value":4},{"name":"视频监控","value":6}],"faultTypes":[{"name":"设备离线","value":4}],"deviceList":[{"id":"S-tenant001-1-1","name":"空气温度传感器","type":"环境监测","plot":"A 区1 号棚","status":"online","lastReport":"09:23","uptime":99.2},{"id":"S-tenant001-1-2","name":"空气湿度传感器","type":"环境监测","plot":"A 区1 号棚","status":"online","lastReport":"09:23","uptime":99.2},{"id":"S-tenant001-1-3","name":"土壤湿度传感器","type":"环境监测","plot":"A 区1 号棚","status":"online","lastReport":"09:23","uptime":99.2},{"id":"S-tenant001-1-4","name":"光照强度传感器","type":"环境监测","plot":"A 区1 号棚","status":"online","lastReport":"09:23","uptime":99.2},{"id":"S-tenant001-1-5","name":"CO₂ 浓度传感器","type":"环境监测","plot":"A 区1 号棚","status":"online","lastReport":"09:23","uptime":99.2},{"id":"S-tenant001-2-1","name":"空气温度传感器","type":"环境监测","plot":"A 区2 号棚","status":"online","lastReport":"09:23","uptime":99.2},{"id":"CAM-tenant001-1","name":"A 区1 号棚-东","type":"视频监控","plot":"A 区1 号棚","status":"online","lastReport":"08:40","uptime":98.6},{"id":"CAM-tenant001-2","name":"A 区1 号棚-西","type":"视频监控","plot":"A 区2 号棚","status":"online","lastReport":"08:40","uptime":98.6},{"id":"CAM-tenant001-3","name":"A 区育苗棚","type":"视频监控","plot":"A 区育苗棚","status":"online","lastReport":"08:40","uptime":98.6},{"id":"CAM-tenant001-4","name":"A 区水稻田","type":"视频监控","plot":"A 区试验田","status":"online","lastReport":"08:40","uptime":98.6}],"maintenance":[{"device":"1 号棚温湿度传感器","planDate":"2026-11-08","owner":"李秀兰","status":"pending"},{"device":"智能灌溉主阀","planDate":"2026-11-12","owner":"张大山","status":"pending"},{"device":"育苗棚摄像头","planDate":"2026-11-15","owner":"赵铁柱","status":"pending"},{"device":"3 号棚卷膜控制柜","planDate":"2026-11-06","owner":"刘小梅","status":"warning"},{"device":"仓储区采集终端","planDate":"2026-11-20","owner":"王芳","status":"done"}],"deviceAlarms":[{"id":"A-tenant001-03","title":"A 区育苗棚 · 设备离线超过 30 分钟","level":"warning","status":"pending","device":"1号虫情测报灯","time":"03:14"},{"id":"A-tenant001-06","title":"A 区3 号棚 · 设备离线超过 45 分钟","level":"warning","status":"processing","device":"3号虫情测报灯","time":"21:14"},{"id":"A-tenant001-14","title":"A 区育苗棚 · 设备离线 20 分钟后自动恢复","level":"info","status":"handled","device":"2号视频监控","time":"21:14"},{"id":"A-tenant001-19","title":"A 区水肥泵房 · 控制器离线 35 分钟","level":"warning","status":"handled","device":"4号水肥一体机","time":"21:14"}],"overviewDevices":[{"id":"D1","name":"1 号棚温湿度传感器","code":"SN-TH-001","plotName":"A 区 1 号棚","status":"online","value":"23.6℃ / 68%","lastReportTime":"刚刚"},{"id":"D2","name":"智能灌溉主阀","code":"SN-VV-002","plotName":"B 区灌溉站","status":"online","value":"运行中","lastReportTime":"1 分钟前"},{"id":"D3","name":"2 号棚土壤墒情仪","code":"SN-SO-003","plotName":"A 区 2 号棚","status":"online","value":"32.4%","lastReportTime":"2 分钟前"},{"id":"D4","name":"3 号棚卷膜控制柜","code":"SN-RL-004","plotName":"A 区 3 号棚","status":"offline","value":"离线待检修","lastReportTime":"3 小时前"}],"maintenanceRate":92}','2026-11-30 10:00:00'),
  ('tenant001','mobile:dashboard','{"stats":[{"label":"在线设备","value":"126 台"},{"label":"今日告警","value":"5 条"},{"label":"待办工单","value":"12 个"},{"label":"今日采收","value":"2,380 kg"}],"todos":[{"id":1,"title":"10:30 前完成番茄整枝工单复核","label":"负责人：李阳"},{"id":2,"title":"2 号温室灌溉阀门离线排查","label":"优先级：高"},{"id":3,"title":"上传今日采收品级照片","label":"负责人：王芮"}],"alerts":[{"id":1,"time":"2026-11-30 08:14","device":"3号温湿度传感器","plot":"3 号棚","content":"棚内温度达到 35.2℃，超过阈值 30℃","level":"严重","status":"未处理","type":"温度异常"},{"id":2,"time":"2026-11-30 06:14","device":"2号土壤湿度传感器","plot":"2 号棚","content":"土壤湿度低于 25%，需要及时灌溉","level":"警告","status":"处理中","type":"湿度异常"},{"id":3,"time":"2026-11-30 03:14","device":"1号虫情测报灯","plot":"育苗棚","content":"设备离线超过 30 分钟","level":"警告","status":"未处理","type":"设备离线"},{"id":4,"time":"2026-11-30 01:14","device":"5号温湿度传感器","plot":"育苗棚","content":"育苗棚湿度低于 48%，请检查通风与灌溉","level":"警告","status":"未处理","type":"湿度异常"},{"id":5,"time":"2026-11-30 00:14","device":"1号温湿度传感器","plot":"1 号棚","content":"棚内温度 33.8℃ 接近阈值，已联动风机降温","level":"警告","status":"处理中","type":"温度异常"}],"todayAlertCount":5}','2026-11-30 10:00:00'),
  ('tenant001','mobile:env','{"updateTime":"2026-11-03 10:30","metrics":[{"name":"空气温度","value":24.6,"precision":1,"unit":"℃","status":"正常","type":"success"},{"name":"空气湿度","value":61.8,"precision":1,"unit":"%RH","status":"正常","type":"success"},{"name":"土壤温度","value":19.8,"precision":1,"unit":"℃","status":"正常","type":"success"},{"name":"土壤湿度","value":42.5,"precision":1,"unit":"%","status":"偏低","type":"warning"},{"name":"光照强度","value":38.6,"precision":1,"unit":"klux","status":"正常","type":"success"},{"name":"CO₂ 浓度","value":986,"precision":0,"unit":"ppm","status":"偏高","type":"danger"},{"name":"大气压力","value":101.3,"precision":1,"unit":"kPa","status":"正常","type":"success"},{"name":"风速","value":2.4,"precision":1,"unit":"m/s","status":"正常","type":"success"},{"name":"水体温度","value":20.4,"precision":1,"unit":"℃","status":"正常","type":"success"},{"name":"水体 pH","value":6.8,"precision":1,"unit":"","status":"正常","type":"success"},{"name":"水体 EC","value":1.62,"precision":2,"unit":"mS/cm","status":"正常","type":"success"}]}','2026-11-30 10:00:00'),
  ('tenant001','mobile:videos','{"cameras":["1 号温室全景","育苗区通道","水肥泵房"],"snapshotImage":"/images/mobile/greenhouse-cam.jpg"}','2026-11-30 10:00:00'),
  ('tenant001','mobile:task','{"task":{"no":"WO20261103002","name":"番茄整枝打杈","plot":"1 号温室","owner":"李阳","deadline":"2026-11-05 18:00","content":"摘除病弱侧枝，保留健壮结果枝，完成后拍照上传。"},"steps":[{"title":"工单已派发","time":"2026-11-03 08:30"},{"title":"现场作业中","time":"2026-11-03 09:00"},{"title":"完成验收","time":"待执行"}],"workLogs":[{"id":1,"date":"2026-11-03","start":"08:30","end":"12:00","hours":3.5}]}','2026-11-30 10:00:00'),
  ('tenant001','mobile:parcels','{"list":[{"id":1,"name":"1 号温室","area":"2.5 亩","crop":"番茄","soil":"壤土","manager":"李阳","irrigation":"滴灌","status":"生产中"},{"id":2,"name":"2 号温室","area":"2.0 亩","crop":"黄瓜","soil":"沙壤土","manager":"张敏","irrigation":"滴灌","status":"生产中"},{"id":3,"name":"3 号温室","area":"1.8 亩","crop":"草莓","soil":"基质栽培","manager":"赵磊","irrigation":"微喷","status":"休耕"},{"id":4,"name":"育苗区","area":"0.8 亩","crop":"生菜","soil":"育苗基质","manager":"王芮","irrigation":"潮汐灌溉","status":"育苗中"}],"envByParcel":{"1":[{"name":"空气温度","value":"24.6","unit":"℃"},{"name":"空气湿度","value":"61.8","unit":"%RH"},{"name":"土壤湿度","value":"42.5","unit":"%"},{"name":"光照强度","value":"38.6","unit":"klux"}],"2":[{"name":"空气温度","value":"23.8","unit":"℃"},{"name":"空气湿度","value":"65.2","unit":"%RH"},{"name":"土壤湿度","value":"48.3","unit":"%"},{"name":"光照强度","value":"35.2","unit":"klux"}],"3":[{"name":"空气温度","value":"22.4","unit":"℃"},{"name":"空气湿度","value":"68.5","unit":"%RH"},{"name":"土壤湿度","value":"51.2","unit":"%"},{"name":"光照强度","value":"31.6","unit":"klux"}],"4":[{"name":"空气温度","value":"25.1","unit":"℃"},{"name":"空气湿度","value":"70.4","unit":"%RH"},{"name":"土壤湿度","value":"56.8","unit":"%"},{"name":"光照强度","value":"42.3","unit":"klux"}]}}','2026-11-30 10:00:00'),
  ('tenant001','mobile:profile','{"workorder":"12 个待办","alert":"3 条待处理","harvest":"本月 26 批"}','2026-11-30 10:00:00'),
  ('tenant001','h5:start','{"defaultCode":"TRC-20261105-01","samples":[{"code":"TRC-20261105-01","batchNo":"H-20261105-01","crop":"番茄","cropColor":"#e5484d","plotName":"A 区 1 号棚","harvestDate":"2026-11-05","quantity":"120 kg","conclusion":"qualified","conclusionText":"合格","scanCount":8},{"code":"TRC-20261104-02","batchNo":"H-20261104-02","crop":"黄瓜","cropColor":"#16a75c","plotName":"A 区 2 号棚","harvestDate":"2026-11-04","quantity":"143 kg","conclusion":"qualified","conclusionText":"合格","scanCount":11},{"code":"TRC-20261103-03","batchNo":"H-20261103-03","crop":"草莓","cropColor":"#f06292","plotName":"A 区 3 号棚","harvestDate":"2026-11-03","quantity":"166 kg","conclusion":"unqualified","conclusionText":"不合格","scanCount":14},{"code":"TRC-20261102-04","batchNo":"H-20261102-04","crop":"生菜","cropColor":"#84cc16","plotName":"A 区 4 号棚","harvestDate":"2026-11-02","quantity":"189 kg","conclusion":"pending","conclusionText":"检测中","scanCount":17}],"stats":{"totalScans":443,"todayScans":326,"qualifiedRate":61.1,"batchCount":18,"cropCount":4},"guide":[{"title":"扫描包装码","desc":"使用微信或相机扫描包装上的溯源二维码"},{"title":"查看生产档案","desc":"了解产地、批次与田间管理全过程"},{"title":"核对检测报告","desc":"查看农残检测结论与限量指标明细"},{"title":"验证防伪码","desc":"输入包装防伪码，确认产品为正品"}]}','2026-11-30 10:00:00'),
  ('tenant001','report:alarm','{"kpis":{"total":120,"critical":25,"handledRate":91.6,"avgDuration":3.4},"trend":{"dates":["2026-10-30","2026-10-31","2026-11-01","2026-11-02","2026-11-03","2026-11-04","2026-11-05"],"total":[23,30,23,30,23,30,23],"critical":[3,6,3,6,3,6,3]},"types":[{"name":"温度异常","value":16},{"name":"湿度异常","value":21},{"name":"土壤缺水","value":26},{"name":"设备离线","value":31},{"name":"虫害预警","value":36}],"duration":[{"name":"0-1 小时","value":32},{"name":"1-2 小时","value":26},{"name":"2-4 小时","value":18},{"name":"4-8 小时","value":9},{"name":">8 小时","value":4}],"list":[{"id":"A-tenant001-01","tenantId":"tenant001","level":"critical","type":"温度异常","title":"A 区 1 号棚 温度异常","plotName":"A 区 1 号棚","status":"pending","duration":0.5,"handler":"—","time":"2026-11-05 08:00"},{"id":"A-tenant001-02","tenantId":"tenant001","level":"warning","type":"湿度异常","title":"A 区 2 号棚 湿度异常","plotName":"A 区 2 号棚","status":"processing","duration":2,"handler":"—","time":"2026-11-04 09:13"},{"id":"A-tenant001-03","tenantId":"tenant001","level":"info","type":"土壤缺水","title":"B 区 3 号棚 土壤缺水","plotName":"B 区 3 号棚","status":"handled","duration":3.5,"handler":"张大山","time":"2026-11-03 10:26"},{"id":"A-tenant001-04","tenantId":"tenant001","level":"critical","type":"设备离线","title":"C 区 1 号棚 设备离线","plotName":"C 区 1 号棚","status":"pending","duration":0.5,"handler":"—","time":"2026-11-02 11:39"},{"id":"A-tenant001-05","tenantId":"tenant001","level":"warning","type":"虫害预警","title":"A 区 1 号棚 虫害预警","plotName":"A 区 1 号棚","status":"processing","duration":2,"handler":"—","time":"2026-11-01 12:52"},{"id":"A-tenant001-06","tenantId":"tenant001","level":"info","type":"温度异常","title":"A 区 2 号棚 温度异常","plotName":"A 区 2 号棚","status":"handled","duration":3.5,"handler":"张大山","time":"2026-10-31 13:05"},{"id":"A-tenant001-07","tenantId":"tenant001","level":"critical","type":"湿度异常","title":"B 区 3 号棚 湿度异常","plotName":"B 区 3 号棚","status":"pending","duration":0.5,"handler":"—","time":"2026-10-30 14:18"},{"id":"A-tenant001-08","tenantId":"tenant001","level":"warning","type":"土壤缺水","title":"C 区 1 号棚 土壤缺水","plotName":"C 区 1 号棚","status":"processing","duration":2,"handler":"—","time":"2026-10-29 15:31"},{"id":"A-tenant001-09","tenantId":"tenant001","level":"info","type":"设备离线","title":"A 区 1 号棚 设备离线","plotName":"A 区 1 号棚","status":"handled","duration":3.5,"handler":"张大山","time":"2026-10-28 16:44"},{"id":"A-tenant001-10","tenantId":"tenant001","level":"critical","type":"虫害预警","title":"A 区 2 号棚 虫害预警","plotName":"A 区 2 号棚","status":"pending","duration":0.5,"handler":"—","time":"2026-10-27 17:57"},{"id":"A-tenant001-11","tenantId":"tenant001","level":"warning","type":"温度异常","title":"B 区 3 号棚 温度异常","plotName":"B 区 3 号棚","status":"processing","duration":2,"handler":"—","time":"2026-10-26 08:10"},{"id":"A-tenant001-12","tenantId":"tenant001","level":"info","type":"湿度异常","title":"C 区 1 号棚 湿度异常","plotName":"C 区 1 号棚","status":"handled","duration":3.5,"handler":"张大山","time":"2026-10-25 09:23"},{"id":"A-tenant001-13","tenantId":"tenant001","level":"critical","type":"土壤缺水","title":"A 区 1 号棚 土壤缺水","plotName":"A 区 1 号棚","status":"pending","duration":0.5,"handler":"—","time":"2026-10-24 10:36"},{"id":"A-tenant001-14","tenantId":"tenant001","level":"warning","type":"设备离线","title":"A 区 2 号棚 设备离线","plotName":"A 区 2 号棚","status":"processing","duration":2,"handler":"—","time":"2026-10-23 11:49"},{"id":"A-tenant001-15","tenantId":"tenant001","level":"info","type":"虫害预警","title":"B 区 3 号棚 虫害预警","plotName":"B 区 3 号棚","status":"handled","duration":3.5,"handler":"张大山","time":"2026-10-22 12:02"}],"total":15,"page":1,"pageSize":100}','2026-11-30 10:00:00'),
  ('tenant001','report:trace','{"kpis":{"scans":12860,"validRate":98.2,"invalid":34,"coverage":92.5},"trend":{"dates":["2026-10-23","2026-10-24","2026-10-25","2026-10-26","2026-10-27","2026-10-28","2026-10-29","2026-10-30","2026-10-31","2026-11-01","2026-11-02","2026-11-03","2026-11-04","2026-11-05"],"scans":[640,713,786,859,672,745,818,891,704,777,850,663,736,809],"valid":[620,691,762,833,654,725,796,867,688,759,830,651,722,793]},"regions":[{"name":"杭州","value":2800},{"name":"上海","value":2420},{"name":"南京","value":2040},{"name":"苏州","value":1660},{"name":"北京","value":1280},{"name":"其他","value":900}],"channels":[{"name":"微信扫码","value":4200},{"name":"小程序","value":3440},{"name":"网页查询","value":2680},{"name":"监管抽查","value":1920}],"list":[{"id":"T-tenant001-01","tenantId":"tenant001","code":"SX2026110101","product":"番茄","batchNo":"H-20261100-01","region":"杭州","channel":"微信扫码","result":"valid","time":"2026-11-05 09:00"},{"id":"T-tenant001-02","tenantId":"tenant001","code":"SX2026110202","product":"黄瓜","batchNo":"H-20261101-02","region":"上海","channel":"小程序","result":"valid","time":"2026-11-04 10:17"},{"id":"T-tenant001-03","tenantId":"tenant001","code":"SX2026110303","product":"草莓","batchNo":"H-20261102-03","region":"南京","channel":"网页查询","result":"valid","time":"2026-11-03 11:34"},{"id":"T-tenant001-04","tenantId":"tenant001","code":"SX2026110404","product":"生菜","batchNo":"H-20261103-04","region":"苏州","channel":"监管抽查","result":"valid","time":"2026-11-02 12:51"},{"id":"T-tenant001-05","tenantId":"tenant001","code":"SX2026110505","product":"番茄","batchNo":"H-20261104-05","region":"北京","channel":"微信扫码","result":"valid","time":"2026-11-01 13:08"},{"id":"T-tenant001-06","tenantId":"tenant001","code":"SX2026110606","product":"黄瓜","batchNo":"H-20261100-06","region":"其他","channel":"小程序","result":"valid","time":"2026-10-31 14:25"},{"id":"T-tenant001-07","tenantId":"tenant001","code":"SX2026110707","product":"草莓","batchNo":"H-20261101-07","region":"杭州","channel":"网页查询","result":"valid","time":"2026-10-30 15:42"},{"id":"T-tenant001-08","tenantId":"tenant001","code":"SX2026110808","product":"生菜","batchNo":"H-20261102-08","region":"上海","channel":"监管抽查","result":"valid","time":"2026-10-29 16:59"},{"id":"T-tenant001-09","tenantId":"tenant001","code":"SX2026110909","product":"番茄","batchNo":"H-20261103-09","region":"南京","channel":"微信扫码","result":"invalid","time":"2026-10-28 09:16"},{"id":"T-tenant001-10","tenantId":"tenant001","code":"SX2026111010","product":"黄瓜","batchNo":"H-20261104-01","region":"苏州","channel":"小程序","result":"valid","time":"2026-10-27 10:33"},{"id":"T-tenant001-11","tenantId":"tenant001","code":"SX2026111111","product":"草莓","batchNo":"H-20261100-02","region":"北京","channel":"网页查询","result":"valid","time":"2026-10-26 11:50"},{"id":"T-tenant001-12","tenantId":"tenant001","code":"SX2026111212","product":"生菜","batchNo":"H-20261101-03","region":"其他","channel":"监管抽查","result":"valid","time":"2026-10-25 12:07"},{"id":"T-tenant001-13","tenantId":"tenant001","code":"SX2026111313","product":"番茄","batchNo":"H-20261102-04","region":"杭州","channel":"微信扫码","result":"valid","time":"2026-10-24 13:24"},{"id":"T-tenant001-14","tenantId":"tenant001","code":"SX2026111414","product":"黄瓜","batchNo":"H-20261103-05","region":"上海","channel":"小程序","result":"valid","time":"2026-10-23 14:41"},{"id":"T-tenant001-15","tenantId":"tenant001","code":"SX2026111515","product":"草莓","batchNo":"H-20261104-06","region":"南京","channel":"网页查询","result":"valid","time":"2026-10-22 15:58"},{"id":"T-tenant001-16","tenantId":"tenant001","code":"SX2026111616","product":"生菜","batchNo":"H-20261100-07","region":"苏州","channel":"监管抽查","result":"valid","time":"2026-10-21 16:15"}],"total":16,"page":1,"pageSize":100}','2026-11-30 10:00:00'),
  ('tenant002','board:home','{"stats":{"onlineDevices":126,"todayAlerts":5,"todoCount":5,"todayHarvest":"1.8"},"todos":[{"id":1,"title":"1 号温室番茄整枝打杈","time":"今天 18:00 前","owner":"李阳","level":"紧急"},{"id":2,"title":"3 号温室水肥一体机补水","time":"今天 20:00 前","owner":"王芮","level":"普通"},{"id":3,"title":"2 号地块病虫害巡棚","time":"明天 09:00","owner":"周雨","level":"普通"},{"id":4,"title":"5 号温室棚膜清洁除尘","time":"11 月 11 日","owner":"孙悦","level":"普通"},{"id":5,"title":"4 号温室土壤墒情复测","time":"11 月 12 日","owner":"陈晨","level":"普通"}],"alerts":[{"id":1,"time":"2026-11-30 08:14","device":"3号温湿度传感器","plot":"3 号棚","content":"棚内温度达到 35.2℃，超过阈值 30℃","level":"严重","status":"未处理","type":"温度异常"},{"id":2,"time":"2026-11-30 06:14","device":"2号土壤湿度传感器","plot":"2 号棚","content":"土壤湿度低于 25%，需要及时灌溉","level":"警告","status":"处理中","type":"湿度异常"},{"id":3,"time":"2026-11-30 03:14","device":"1号虫情测报灯","plot":"育苗棚","content":"设备离线超过 30 分钟","level":"警告","status":"未处理","type":"设备离线"},{"id":4,"time":"2026-11-30 01:14","device":"5号温湿度传感器","plot":"育苗棚","content":"育苗棚湿度低于 48%，请检查通风与灌溉","level":"警告","status":"未处理","type":"湿度异常"},{"id":5,"time":"2026-11-30 00:14","device":"1号温湿度传感器","plot":"1 号棚","content":"棚内温度 33.8℃ 接近阈值，已联动风机降温","level":"警告","status":"处理中","type":"温度异常"}],"trend":{"categories":["00:00","04:00","08:00","12:00","16:00","20:00","24:00"],"temperature":[18.5,17.8,21.6,28.4,33.2,24.8,20.6],"humidity":[72,76,68,55,48,60,70]},"alertTypes":[{"name":"温度异常","value":8},{"name":"湿度异常","value":5},{"name":"设备离线","value":4},{"name":"库存预警","value":2},{"name":"其他","value":1}]}','2026-11-30 10:00:00'),
  ('tenant002','board:overview','{"tenant":{"id":"tenant002","name":"绿野生态农场","code":"TENANT-002"},"kpis":[{"key":"area","label":"园区总面积","value":860,"unit":"亩","icon":"MapLocation","trend":4.2,"color":"blue"},{"key":"device","label":"在线设备","value":68,"unit":"台","icon":"Cpu","trend":2.8,"color":"green"},{"key":"workorder","label":"待办工单","value":8,"unit":"单","icon":"Tickets","trend":-6.5,"color":"orange"},{"key":"trace","label":"溯源批次","value":21,"unit":"批","icon":"Postcard","trend":12.5,"color":"purple"}],"envTrend":{"times":["00:00","02:00","04:00","06:00","08:00","10:00","12:00","14:00","16:00","18:00","20:00","22:00"],"temperature":[23.9,25.1,25.2,24.4,22.7,20.9,19.4,18.9,19.4,20.9,22.7,24.3],"humidity":[77.4,75.6,72.3,68.5,65.6,64.5,65.6,68.5,72.2,75.6,77.4,77],"soil":[35.7,34.3,33.2,32.8,33.2,34.3,35.6,36.9,37.5,37.4,36.6,35.2]},"devicePie":[{"name":"环境监测","value":38},{"name":"智能灌溉","value":26},{"name":"卷膜控制","value":20},{"name":"视频监控","value":15},{"name":"其他设备","value":7}],"resourceUse":{"dates":["11-04","11-05","11-06","11-07","11-08","11-09","11-10"],"water":[103,110,99,114,107,97,108],"fertilizer":[34,39,32,42,38,31,37],"todayWater":108,"todayFertilizer":37,"waterTrend":-3.6,"fertilizerTrend":4.8},"weather":{"text":"晴","temp":22.1,"humidity":71,"wind":"东南风 2 级","quality":"优"},"todos":[{"id":"T1","title":"B 区 2 号棚湿度偏低，请核查灌溉策略","tag":"告警","level":"warning","time":"12 分钟前"},{"id":"T2","title":"工单 WO-20261105-08 待派发","tag":"工单","level":"warning","time":"36 分钟前"},{"id":"T3","title":"采收批次 H-20261105-02 待溯源赋码","tag":"溯源","level":"info","time":"1 小时前"}],"alarms":[{"id":"A1","level":"medium","title":"2 号棚空气湿度低于 55%","device":"SN-TH-021","time":"12 分钟前"},{"id":"A2","level":"low","title":"灌溉泵电流轻微波动","device":"SN-PUMP-004","time":"45 分钟前"}],"devices":[{"id":"D1","name":"1 号棚温湿度传感器","code":"SN-TH-001","plotName":"绿野 1 号地块","status":"online","value":"23.6℃ / 68%","lastReportTime":"刚刚"},{"id":"D2","name":"智能灌溉主阀","code":"SN-VV-002","plotName":"绿野 2 号地块","status":"online","value":"运行中","lastReportTime":"1 分钟前"},{"id":"D3","name":"2 号棚土壤墒情仪","code":"SN-SO-003","plotName":"绿野 3 号地块","status":"online","value":"32.4%","lastReportTime":"2 分钟前"},{"id":"D4","name":"3 号棚卷膜控制柜","code":"SN-RL-004","plotName":"绿野 4 号地块","status":"offline","value":"离线待检修","lastReportTime":"3 小时前"}]}','2026-11-30 10:00:00'),
  ('tenant002','board:growth','{"farmName":"绿野生态农场","plots":["1 号棚","2 号棚","3 号棚","4 号棚"],"crops":["黄瓜","番茄","辣椒"],"metrics":[{"label":"平均株高","value":78.2,"unit":"cm","trend":6.8,"icon":"TrendCharts","color":"#1f6feb"},{"label":"叶绿素均值","value":44.6,"unit":"SPAD","trend":3.1,"icon":"Sunny","color":"#16a75c"},{"label":"长势指数","value":81.9,"unit":"","trend":4.2,"icon":"DataLine","color":"#17b8c9"},{"label":"覆盖地块","value":4,"unit":"个","trend":0,"icon":"MapLocation","color":"#f59e0b"}],"trend":{"weeks":["第1周","第2周","第3周","第4周","第5周","第6周","第7周","第8周"],"weekDates":["09-11 ~ 09-17","09-18 ~ 09-24","09-25 ~ 10-01","10-02 ~ 10-08","10-09 ~ 10-15","10-16 ~ 10-22","10-23 ~ 10-29","10-30 ~ 11-05"],"series":[{"name":"株高 (cm)","data":[11,17.5,24.8,35,45.1,57,68.1,78.2]},{"name":"叶绿素 (SPAD)","data":[30.8,33.7,36.7,38.7,40.7,42.7,43.6,44.6]},{"name":"长势指数","data":[57,60.7,64.4,68.1,72.7,76.4,79.1,81.9]}]},"forecast":{"maturityDate":"2026-11-18","daysLeft":13,"stage":"膨果期","yieldPerMu":3542,"totalYield":22669,"confidence":87,"advices":["未来一周昼夜温差加大，建议夜间保温并控制氮肥用量","膨果期需水量上升，建议将灌溉频次调整为每日 2 次","预计 11 月中旬进入采收窗口，请提前安排采收与分拣人力"]},"images":[{"stage":"幼苗期","date":"2026-10-15","desc":"定植后 10 天，株型紧凑，叶片浓绿","url":"/images/growth/seedling.jpg"},{"stage":"生长期","date":"2026-10-25","desc":"植株快速拔高，叶面积显著增加","url":"/images/growth/growing.jpg"},{"stage":"成熟期","date":"2026-11-04","desc":"果穗饱满，长势指数达到本周期峰值","url":"/images/growth/mature.jpg"}]}','2026-11-30 10:00:00'),
  ('tenant002','board:pest','{"stats":{"total":12,"high":4,"pending":6,"handledRate":50},"trend":{"dates":["2026-10-30","2026-10-31","2026-11-01","2026-11-02","2026-11-03","2026-11-04","2026-11-05"],"data":[3.200000000000001,8.200000000000001,4.200000000000003,9.200000000000003,5.200000000000003,10.200000000000003,6.200000000000003]},"distribution":[{"name":"蚜虫","value":2},{"name":"白粉病","value":2},{"name":"红蜘蛛","value":2},{"name":"灰霉病","value":2},{"name":"蓟马","value":2},{"name":"霜霉病","value":2}],"list":[{"id":"P-tenant002-01","tenantId":"tenant002","pestName":"蚜虫","type":"虫害","level":"high","crop":"黄瓜","plotName":"绿野 1 号棚","status":"pending","handler":"—","time":"2026-11-05 08:00","advice":"立即隔离并施药，24 小时内复查"},{"id":"P-tenant002-02","tenantId":"tenant002","pestName":"白粉病","type":"病害","level":"mid","crop":"番茄","plotName":"绿野 2 号棚","status":"handled","handler":"李秀兰","time":"2026-11-03 08:11","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant002-03","tenantId":"tenant002","pestName":"红蜘蛛","type":"虫害","level":"low","crop":"辣椒","plotName":"绿野 3 号棚","status":"handled","handler":"—","time":"2026-11-01 08:22","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant002-04","tenantId":"tenant002","pestName":"灰霉病","type":"病害","level":"high","crop":"黄瓜","plotName":"绿野 4 号棚","status":"pending","handler":"—","time":"2026-10-30 08:33","advice":"立即隔离并施药，24 小时内复查"},{"id":"P-tenant002-05","tenantId":"tenant002","pestName":"蓟马","type":"虫害","level":"mid","crop":"番茄","plotName":"绿野 1 号棚","status":"pending","handler":"—","time":"2026-10-28 08:44","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant002-06","tenantId":"tenant002","pestName":"霜霉病","type":"病害","level":"low","crop":"辣椒","plotName":"绿野 2 号棚","status":"handled","handler":"李秀兰","time":"2026-10-26 08:55","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant002-07","tenantId":"tenant002","pestName":"蚜虫","type":"虫害","level":"high","crop":"黄瓜","plotName":"绿野 3 号棚","status":"handled","handler":"—","time":"2026-10-24 08:06","advice":"立即隔离并施药，24 小时内复查"},{"id":"P-tenant002-08","tenantId":"tenant002","pestName":"白粉病","type":"病害","level":"mid","crop":"番茄","plotName":"绿野 4 号棚","status":"pending","handler":"—","time":"2026-10-22 08:17","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant002-09","tenantId":"tenant002","pestName":"红蜘蛛","type":"虫害","level":"low","crop":"辣椒","plotName":"绿野 1 号棚","status":"pending","handler":"—","time":"2026-10-20 08:28","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant002-10","tenantId":"tenant002","pestName":"灰霉病","type":"病害","level":"high","crop":"黄瓜","plotName":"绿野 2 号棚","status":"handled","handler":"李秀兰","time":"2026-10-18 08:39","advice":"立即隔离并施药，24 小时内复查"},{"id":"P-tenant002-11","tenantId":"tenant002","pestName":"蓟马","type":"虫害","level":"mid","crop":"番茄","plotName":"绿野 3 号棚","status":"handled","handler":"—","time":"2026-10-16 08:50","advice":"加密监测，按绿色防控方案处理"},{"id":"P-tenant002-12","tenantId":"tenant002","pestName":"霜霉病","type":"病害","level":"low","crop":"辣椒","plotName":"绿野 4 号棚","status":"pending","handler":"—","time":"2026-10-14 08:01","advice":"加密监测，按绿色防控方案处理"}],"total":12,"page":1,"pageSize":100}','2026-11-30 10:00:00'),
  ('tenant002','screen:overview','{"tenantId":"tenant002","farmName":"绿野生态农场","updatedAt":"2026-11-05 09:32","kpis":[{"label":"园区总面积","value":860,"unit":"亩","trend":4.2,"color":"cyan","icon":"MapLocation"},{"label":"在线设备","value":68,"unit":"台","trend":2.8,"color":"blue","icon":"Cpu"},{"label":"今日产量","value":5.1,"unit":"吨","trend":6.8,"color":"green","icon":"Goods"},{"label":"待处理告警","value":4,"unit":"条","trend":-8.4,"color":"orange","icon":"Bell"},{"label":"溯源批次","value":21,"unit":"批","trend":12.5,"color":"purple","icon":"Postcard"}],"weather":{"text":"晴","temp":22.1,"humidity":71,"wind":"东南风 2 级","quality":"优","sunrise":"06:24","sunset":"17:16","rainfall":"0 mm","forecast":"未来 3 天以晴为主，适宜田间作业"},"envTrend":{"times":["00:00","02:00","04:00","06:00","08:00","10:00","12:00","14:00","16:00","18:00","20:00","22:00"],"temperature":[23.9,25.1,25.2,24.4,22.7,20.9,19.4,18.9,19.4,20.9,22.7,24.3],"humidity":[77.4,75.6,72.3,68.5,65.6,64.5,65.6,68.5,72.2,75.6,77.4,77],"soil":[35.7,34.3,33.2,32.8,33.2,34.3,35.6,36.9,37.5,37.4,36.6,35.2],"units":{"temperature":"℃","humidity":"%","soil":"%"}},"yieldTrend":{"months":["6 月","7 月","8 月","9 月","10 月","11 月"],"series":[{"name":"番茄","data":[75,86,97,102,90,80]},{"name":"黄瓜","data":[62,69,79,84,89,77]},{"name":"叶菜","data":[44,51,56,61,58,54]}]},"cropDistribution":[{"name":"草莓","value":215},{"name":"生菜","value":107.5},{"name":"辣椒","value":107.5},{"name":"水稻","value":215},{"name":"小麦","value":107.5},{"name":"菠菜","value":107.5}],"devicePie":[{"name":"环境监测","value":38},{"name":"智能灌溉","value":26},{"name":"卷膜控制","value":20},{"name":"视频监控","value":15},{"name":"其他设备","value":7}],"alarmFeed":[{"id":"A-tenant002-01","title":"绿野3 号棚 · 棚内温度达到 35.2℃，超过阈值 30℃","level":"critical","status":"pending","plot":"绿野3 号棚","time":"08:14"},{"id":"A-tenant002-02","title":"绿野2 号棚 · 土壤湿度低于 25%，需要及时灌溉","level":"warning","status":"processing","plot":"绿野2 号棚","time":"06:14"},{"id":"A-tenant002-03","title":"绿野育苗棚 · 设备离线超过 30 分钟","level":"warning","status":"pending","plot":"绿野育苗棚","time":"03:14"},{"id":"A-tenant002-04","title":"绿野育苗棚 · 育苗棚湿度低于 48%，请检查通风与灌溉","level":"warning","status":"pending","plot":"绿野育苗棚","time":"01:14"},{"id":"A-tenant002-05","title":"绿野1 号棚 · 棚内温度 33.8℃ 接近阈值，已联动风机降温","level":"warning","status":"processing","plot":"绿野1 号棚","time":"00:14"},{"id":"A-tenant002-06","title":"绿野3 号棚 · 设备离线超过 45 分钟","level":"warning","status":"processing","plot":"绿野3 号棚","time":"21:14"},{"id":"A-tenant002-07","title":"绿野2 号棚 · 午间棚温短时冲高至 34.1℃","level":"warning","status":"handled","plot":"绿野2 号棚","time":"19:14"},{"id":"A-tenant002-08","title":"绿野试验田 · 土壤湿度 27%，灌溉后恢复正常","level":"info","status":"handled","plot":"绿野试验田","time":"15:14"}],"pendingAlarms":4}','2026-11-30 10:00:00'),
  ('tenant002','screen:environment','{"tenantId":"tenant002","farmName":"绿野生态农场","updatedAt":"2026-11-05 09:32","weather":{"text":"晴","temp":22.1,"humidity":71,"wind":"东南风 2 级","quality":"优","rainfall":"0 mm","forecast":"昼夜温差较大，建议夜间开启保温措施"},"metrics":[{"key":"temperature","name":"空气温度","unit":"℃","color":"#e5484d","value":25.7,"min":18,"max":34,"status":"normal","trend":-0.1},{"key":"humidity","name":"空气湿度","unit":"%","color":"#1f6feb","value":60.8,"min":45,"max":78,"status":"normal","trend":-0.4},{"key":"soil","name":"土壤湿度","unit":"%","color":"#16a75c","value":39.5,"min":28,"max":52,"status":"normal","trend":-0.3},{"key":"light","name":"光照强度","unit":"klx","color":"#f59e0b","value":19.4,"min":8,"max":32,"status":"normal","trend":-0.3},{"key":"co2","name":"CO₂ 浓度","unit":"ppm","color":"#8a6cf5","value":514,"min":380,"max":620,"status":"normal","trend":6.8}],"temperatureTrend":{"times":["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"],"series":[{"plotId":"P-tenant002-1","plotName":"绿野1 号棚","data":[25.2,26.9,28.1,28.4,27.8,26.4,24.7,23.1,22.2,22.1,22.9,24.5,26.2,27.6,28.4,28.2,27.1,25.4,23.7,22.5,22,22.5,23.8,25.5]},{"plotId":"P-tenant002-2","plotName":"绿野2 号棚","data":[29.7,29.1,27.8,26,24.5,23.5,23.4,24.3,25.8,27.5,29,29.7,29.5,28.4,26.8,25.1,23.8,23.3,23.8,25.1,26.8,28.4,29.5,29.7]},{"plotId":"P-tenant002-3","plotName":"绿野育苗棚","data":[25.5,23.9,23,22.9,23.7,25.3,27,28.4,29.2,29,27.9,26.2,24.5,23.3,22.8,23.3,24.6,26.3,27.9,29,29.2,28.4,27,25.2]},{"plotId":"P-tenant002-4","plotName":"绿野试验田","data":[22.4,23.2,24.7,26.5,27.9,28.6,28.4,27.3,25.7,24,22.7,22.3,22.7,24,25.7,27.4,28.4,28.6,27.9,26.4,24.7,23.2,22.4,22.4]}]},"humidityTrend":{"times":["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"],"series":[{"plotId":"P-tenant002-1","plotName":"绿野1 号棚","data":[59.5,63.7,66.6,67.5,66,62.6,58.2,54.3,51.9,51.7,53.9,57.7,62,65.6,67.4,66.9,64.2,60.1,55.8,52.7,51.5,52.7,55.9,60.2]},{"plotId":"P-tenant002-2","plotName":"绿野2 号棚","data":[70.8,69.3,65.9,61.6,57.6,55.2,55.1,57.2,61,65.3,68.9,70.7,70.2,67.5,63.4,59.2,56,54.8,56,59.2,63.5,67.6,70.2,70.7]},{"plotId":"P-tenant002-3","plotName":"绿野育苗棚","data":[60.2,56.3,53.9,53.7,55.9,59.7,64,67.6,69.4,68.9,66.2,62.1,57.8,54.7,53.5,54.7,57.9,62.2,66.2,68.9,69.4,67.6,63.9,59.6]},{"plotId":"P-tenant002-4","plotName":"绿野试验田","data":[52.4,54.5,58.3,62.7,66.3,68.1,67.5,64.8,60.8,56.5,53.3,52.2,53.4,56.6,60.8,64.9,67.6,68.1,66.2,62.6,58.2,54.5,52.4,52.6]}]},"lightTrend":{"times":["09:00","09:01","09:02","09:03","09:04","09:05","09:06","09:07","09:08","09:09","09:10","09:11","09:12","09:13","09:14","09:15","09:16","09:17","09:18","09:19","09:20","09:21","09:22","09:23"],"series":[{"plotId":"P-tenant002-1","plotName":"绿野1 号棚","data":[18.3,21.9,24.5,25.2,23.9,20.9,17.1,13.7,11.6,11.4,13.3,16.6,20.4,23.6,25.2,24.7,22.3,18.8,15,12.3,11.3,12.3,15.1,18.8]},{"plotId":"P-tenant002-2","plotName":"绿野2 号棚","data":[28.1,26.8,23.8,20.1,16.6,14.5,14.4,16.2,19.5,23.3,26.5,28.1,27.6,25.3,21.7,18,15.2,14.2,15.2,18,21.8,25.3,27.6,28.1]}]},"plotBars":[{"name":"绿野1 号棚","value":25.5,"crop":"番茄"},{"name":"绿野2 号棚","value":29.7,"crop":"黄瓜"},{"name":"绿野育苗棚","value":25.2,"crop":"生菜"},{"name":"绿野试验田","value":22.4,"crop":"水稻"}],"sensorStats":{"total":20,"online":19,"offline":1},"offlineSensors":[{"id":"S-tenant002-4-5","plotName":"绿野试验田","metricName":"CO₂ 浓度","updatedAt":"2026-11-05 09:23"}],"forecast":[{"day":"周一","weather":"晴","high":25,"low":15,"humidity":62},{"day":"周二","weather":"晴","high":26,"low":15,"humidity":66},{"day":"周三","weather":"多云","high":26,"low":16,"humidity":70},{"day":"周四","weather":"晴","high":27,"low":16,"humidity":62},{"day":"周五","weather":"晴","high":28,"low":16,"humidity":66}],"alarms":[{"id":"A-tenant002-01","title":"绿野3 号棚 · 棚内温度达到 35.2℃，超过阈值 30℃","level":"critical","status":"pending","plot":"绿野3 号棚","time":"08:14"},{"id":"A-tenant002-02","title":"绿野2 号棚 · 土壤湿度低于 25%，需要及时灌溉","level":"warning","status":"processing","plot":"绿野2 号棚","time":"06:14"},{"id":"A-tenant002-04","title":"绿野育苗棚 · 育苗棚湿度低于 48%，请检查通风与灌溉","level":"warning","status":"pending","plot":"绿野育苗棚","time":"01:14"},{"id":"A-tenant002-05","title":"绿野1 号棚 · 棚内温度 33.8℃ 接近阈值，已联动风机降温","level":"warning","status":"processing","plot":"绿野1 号棚","time":"00:14"},{"id":"A-tenant002-07","title":"绿野2 号棚 · 午间棚温短时冲高至 34.1℃","level":"warning","status":"handled","plot":"绿野2 号棚","time":"19:14"},{"id":"A-tenant002-08","title":"绿野试验田 · 土壤湿度 27%，灌溉后恢复正常","level":"info","status":"handled","plot":"绿野试验田","time":"15:14"}]}','2026-11-30 10:00:00'),
  ('tenant002','screen:farm','{"tenantId":"tenant002","farmName":"绿野生态农场","updatedAt":"2026-11-05 09:32","kpis":[{"label":"种植面积","value":860,"unit":"亩","trend":4.2,"color":"cyan","icon":"MapLocation"},{"label":"采收完成率","value":86,"unit":"%","trend":5.6,"color":"green","icon":"Goods"},{"label":"今日农事任务","value":14,"unit":"项","trend":-3.1,"color":"blue","icon":"Tickets"},{"label":"本月用工","value":399,"unit":"工时","trend":2.4,"color":"orange","icon":"Clock"}],"harvestTrend":{"months":["6 月","7 月","8 月","9 月","10 月","11 月"],"series":[{"name":"采收量","data":[51,61,71,77,84,79]},{"name":"目标量","data":[57,66,74,82,90,85]}]},"cropProgress":[{"name":"绿野1 号棚","crop":"草莓","value":72,"area":1.7,"status":"normal"},{"name":"绿野2 号棚","crop":"生菜","value":78,"area":1.6,"status":"normal"},{"name":"绿野3 号棚","crop":"辣椒","value":84,"area":1.7,"status":"warning"},{"name":"绿野4 号棚","crop":"水稻","value":90,"area":1.6,"status":"normal"},{"name":"绿野5 号棚","crop":"小麦","value":96,"area":1.5,"status":"normal"},{"name":"绿野试验棚","crop":"草莓","value":100,"area":1.5,"status":"warning"},{"name":"绿野水稻田","crop":"菠菜","value":100,"area":2.7,"status":"normal"},{"name":"绿野育苗区","crop":"水稻","value":100,"area":2.2,"status":"fallow"}],"cropDistribution":[{"name":"草莓","value":215},{"name":"生菜","value":107.5},{"name":"辣椒","value":107.5},{"name":"水稻","value":215},{"name":"小麦","value":107.5},{"name":"菠菜","value":107.5}],"operationTypes":[{"name":"灌溉","value":23},{"name":"施肥","value":18},{"name":"植保","value":13},{"name":"整枝","value":11},{"name":"采收","value":26}],"harvestRecords":[{"batch":"H-20261105-01","crop":"草莓","plot":"绿野1 号棚","weight":1,"time":"11-05 08:20","status":"qualified"},{"batch":"H-20261105-02","crop":"生菜","plot":"绿野2 号棚","weight":1.3,"time":"11-05 09:20","status":"qualified"},{"batch":"H-20261105-03","crop":"辣椒","plot":"绿野3 号棚","weight":1.7,"time":"11-05 10:20","status":"qualified"},{"batch":"H-20261105-04","crop":"水稻","plot":"绿野4 号棚","weight":2,"time":"11-05 11:20","status":"qualified"},{"batch":"H-20261105-05","crop":"小麦","plot":"绿野5 号棚","weight":2.4,"time":"11-05 12:20","status":"pending"},{"batch":"H-20261105-06","crop":"草莓","plot":"绿野试验棚","weight":2.7,"time":"11-05 13:20","status":"pending"}],"tasks":[{"id":"T1","title":"1 号棚番茄整枝与绑蔓","plot":"绿野1 号棚","owner":"张大山","status":"processing","deadline":"今日 16:00"},{"id":"T2","title":"2 号棚黄瓜水肥一体化","plot":"绿野2 号棚","owner":"李秀兰","status":"pending","deadline":"今日 18:00"},{"id":"T3","title":"育苗棚生菜间苗","plot":"绿野3 号棚","owner":"赵铁柱","status":"processing","deadline":"明日 10:00"},{"id":"T4","title":"试验田水稻虫情巡查","plot":"绿野4 号棚","owner":"刘小梅","status":"pending","deadline":"明日 14:00"},{"id":"T5","title":"仓储区采收筐消毒","plot":"仓储区","owner":"王芳","status":"handled","deadline":"已完成"}],"laborRanking":[{"name":"张大山","hours":67.2,"tasks":24,"efficiency":96},{"name":"李秀兰","hours":61.1,"tasks":21,"efficiency":92},{"name":"赵铁柱","hours":54.9,"tasks":18,"efficiency":88},{"name":"刘小梅","hours":48.8,"tasks":15,"efficiency":84},{"name":"王芳","hours":42.6,"tasks":12,"efficiency":80},{"name":"陈强","hours":36.5,"tasks":9,"efficiency":76}],"recentAlarms":[{"id":"A-tenant002-01","title":"绿野3 号棚 · 棚内温度达到 35.2℃，超过阈值 30℃","level":"critical","time":"08:14"},{"id":"A-tenant002-02","title":"绿野2 号棚 · 土壤湿度低于 25%，需要及时灌溉","level":"warning","time":"06:14"},{"id":"A-tenant002-03","title":"绿野育苗棚 · 设备离线超过 30 分钟","level":"warning","time":"03:14"},{"id":"A-tenant002-04","title":"绿野育苗棚 · 育苗棚湿度低于 48%，请检查通风与灌溉","level":"warning","time":"01:14"}]}','2026-11-30 10:00:00'),
  ('tenant002','screen:device','{"tenantId":"tenant002","farmName":"绿野生态农场","updatedAt":"2026-11-05 09:32","kpis":[{"label":"接入设备","value":26,"unit":"台","trend":3.2,"color":"cyan","icon":"Cpu"},{"label":"设备在线率","value":92.3,"unit":"%","trend":1.6,"color":"green","icon":"Connection"},{"label":"异常告警","value":4,"unit":"条","trend":-6.4,"color":"orange","icon":"Warning"},{"label":"平均无故障","value":168,"unit":"小时","trend":8.5,"color":"purple","icon":"Timer"}],"onlineTrend":{"days":["周一","周二","周三","周四","周五","周六","周日"],"data":[96.2,97.5,95.8,98.1,97.2,98.6,92.3]},"typeDistribution":[{"name":"空气温度","value":4},{"name":"空气湿度","value":4},{"name":"土壤湿度","value":4},{"name":"光照强度","value":4},{"name":"CO₂ 浓度","value":4},{"name":"视频监控","value":6}],"faultTypes":[{"name":"设备离线","value":4}],"deviceList":[{"id":"S-tenant002-1-1","name":"空气温度传感器","type":"环境监测","plot":"绿野1 号棚","status":"online","lastReport":"09:23","uptime":99.2},{"id":"S-tenant002-1-2","name":"空气湿度传感器","type":"环境监测","plot":"绿野1 号棚","status":"online","lastReport":"09:23","uptime":99.2},{"id":"S-tenant002-1-3","name":"土壤湿度传感器","type":"环境监测","plot":"绿野1 号棚","status":"online","lastReport":"09:23","uptime":99.2},{"id":"S-tenant002-1-4","name":"光照强度传感器","type":"环境监测","plot":"绿野1 号棚","status":"online","lastReport":"09:23","uptime":99.2},{"id":"S-tenant002-1-5","name":"CO₂ 浓度传感器","type":"环境监测","plot":"绿野1 号棚","status":"online","lastReport":"09:23","uptime":99.2},{"id":"S-tenant002-2-1","name":"空气温度传感器","type":"环境监测","plot":"绿野2 号棚","status":"online","lastReport":"09:23","uptime":99.2},{"id":"CAM-tenant002-1","name":"绿野1 号棚-东","type":"视频监控","plot":"绿野1 号棚","status":"online","lastReport":"08:40","uptime":98.6},{"id":"CAM-tenant002-2","name":"绿野1 号棚-西","type":"视频监控","plot":"绿野2 号棚","status":"online","lastReport":"08:40","uptime":98.6},{"id":"CAM-tenant002-3","name":"绿野育苗棚","type":"视频监控","plot":"绿野育苗棚","status":"online","lastReport":"08:40","uptime":98.6},{"id":"CAM-tenant002-4","name":"绿野水稻田","type":"视频监控","plot":"绿野试验田","status":"online","lastReport":"08:40","uptime":98.6}],"maintenance":[{"device":"1 号棚温湿度传感器","planDate":"2026-11-08","owner":"李秀兰","status":"pending"},{"device":"智能灌溉主阀","planDate":"2026-11-12","owner":"张大山","status":"pending"},{"device":"育苗棚摄像头","planDate":"2026-11-15","owner":"赵铁柱","status":"pending"},{"device":"3 号棚卷膜控制柜","planDate":"2026-11-06","owner":"刘小梅","status":"warning"},{"device":"仓储区采集终端","planDate":"2026-11-20","owner":"王芳","status":"done"}],"deviceAlarms":[{"id":"A-tenant002-03","title":"绿野育苗棚 · 设备离线超过 30 分钟","level":"warning","status":"pending","device":"1号虫情测报灯","time":"03:14"},{"id":"A-tenant002-06","title":"绿野3 号棚 · 设备离线超过 45 分钟","level":"warning","status":"processing","device":"3号虫情测报灯","time":"21:14"},{"id":"A-tenant002-14","title":"绿野育苗棚 · 设备离线 20 分钟后自动恢复","level":"info","status":"handled","device":"2号视频监控","time":"21:14"},{"id":"A-tenant002-19","title":"绿野水肥泵房 · 控制器离线 35 分钟","level":"warning","status":"handled","device":"4号水肥一体机","time":"21:14"}],"overviewDevices":[{"id":"D1","name":"1 号棚温湿度传感器","code":"SN-TH-001","plotName":"绿野 1 号地块","status":"online","value":"23.6℃ / 68%","lastReportTime":"刚刚"},{"id":"D2","name":"智能灌溉主阀","code":"SN-VV-002","plotName":"绿野 2 号地块","status":"online","value":"运行中","lastReportTime":"1 分钟前"},{"id":"D3","name":"2 号棚土壤墒情仪","code":"SN-SO-003","plotName":"绿野 3 号地块","status":"online","value":"32.4%","lastReportTime":"2 分钟前"},{"id":"D4","name":"3 号棚卷膜控制柜","code":"SN-RL-004","plotName":"绿野 4 号地块","status":"offline","value":"离线待检修","lastReportTime":"3 小时前"}],"maintenanceRate":75}','2026-11-30 10:00:00'),
  ('tenant002','report:alarm','{"kpis":{"total":120,"critical":25,"handledRate":91.6,"avgDuration":3.4},"trend":{"dates":["2026-10-30","2026-10-31","2026-11-01","2026-11-02","2026-11-03","2026-11-04","2026-11-05"],"total":[23,30,23,30,23,30,23],"critical":[3,6,3,6,3,6,3]},"types":[{"name":"温度异常","value":16},{"name":"湿度异常","value":21},{"name":"土壤缺水","value":26},{"name":"设备离线","value":31},{"name":"虫害预警","value":36}],"duration":[{"name":"0-1 小时","value":32},{"name":"1-2 小时","value":26},{"name":"2-4 小时","value":18},{"name":"4-8 小时","value":9},{"name":">8 小时","value":4}],"list":[{"id":"A-tenant002-01","tenantId":"tenant002","level":"critical","type":"温度异常","title":"1 号棚 温度异常","plotName":"1 号棚","status":"pending","duration":0.5,"handler":"—","time":"2026-11-05 08:00"},{"id":"A-tenant002-02","tenantId":"tenant002","level":"warning","type":"湿度异常","title":"2 号棚 湿度异常","plotName":"2 号棚","status":"processing","duration":2,"handler":"—","time":"2026-11-04 09:13"},{"id":"A-tenant002-03","tenantId":"tenant002","level":"info","type":"土壤缺水","title":"3 号棚 土壤缺水","plotName":"3 号棚","status":"handled","duration":3.5,"handler":"张大山","time":"2026-11-03 10:26"},{"id":"A-tenant002-04","tenantId":"tenant002","level":"critical","type":"设备离线","title":"4 号棚 设备离线","plotName":"4 号棚","status":"pending","duration":0.5,"handler":"—","time":"2026-11-02 11:39"},{"id":"A-tenant002-05","tenantId":"tenant002","level":"warning","type":"虫害预警","title":"1 号棚 虫害预警","plotName":"1 号棚","status":"processing","duration":2,"handler":"—","time":"2026-11-01 12:52"},{"id":"A-tenant002-06","tenantId":"tenant002","level":"info","type":"温度异常","title":"2 号棚 温度异常","plotName":"2 号棚","status":"handled","duration":3.5,"handler":"张大山","time":"2026-10-31 13:05"},{"id":"A-tenant002-07","tenantId":"tenant002","level":"critical","type":"湿度异常","title":"3 号棚 湿度异常","plotName":"3 号棚","status":"pending","duration":0.5,"handler":"—","time":"2026-10-30 14:18"},{"id":"A-tenant002-08","tenantId":"tenant002","level":"warning","type":"土壤缺水","title":"4 号棚 土壤缺水","plotName":"4 号棚","status":"processing","duration":2,"handler":"—","time":"2026-10-29 15:31"},{"id":"A-tenant002-09","tenantId":"tenant002","level":"info","type":"设备离线","title":"1 号棚 设备离线","plotName":"1 号棚","status":"handled","duration":3.5,"handler":"张大山","time":"2026-10-28 16:44"},{"id":"A-tenant002-10","tenantId":"tenant002","level":"critical","type":"虫害预警","title":"2 号棚 虫害预警","plotName":"2 号棚","status":"pending","duration":0.5,"handler":"—","time":"2026-10-27 17:57"},{"id":"A-tenant002-11","tenantId":"tenant002","level":"warning","type":"温度异常","title":"3 号棚 温度异常","plotName":"3 号棚","status":"processing","duration":2,"handler":"—","time":"2026-10-26 08:10"},{"id":"A-tenant002-12","tenantId":"tenant002","level":"info","type":"湿度异常","title":"4 号棚 湿度异常","plotName":"4 号棚","status":"handled","duration":3.5,"handler":"张大山","time":"2026-10-25 09:23"},{"id":"A-tenant002-13","tenantId":"tenant002","level":"critical","type":"土壤缺水","title":"1 号棚 土壤缺水","plotName":"1 号棚","status":"pending","duration":0.5,"handler":"—","time":"2026-10-24 10:36"},{"id":"A-tenant002-14","tenantId":"tenant002","level":"warning","type":"设备离线","title":"2 号棚 设备离线","plotName":"2 号棚","status":"processing","duration":2,"handler":"—","time":"2026-10-23 11:49"},{"id":"A-tenant002-15","tenantId":"tenant002","level":"info","type":"虫害预警","title":"3 号棚 虫害预警","plotName":"3 号棚","status":"handled","duration":3.5,"handler":"张大山","time":"2026-10-22 12:02"}],"total":15,"page":1,"pageSize":100}','2026-11-30 10:00:00'),
  ('tenant002','report:trace','{"kpis":{"scans":11831,"validRate":98.2,"invalid":33,"coverage":92.5},"trend":{"dates":["2026-10-23","2026-10-24","2026-10-25","2026-10-26","2026-10-27","2026-10-28","2026-10-29","2026-10-30","2026-10-31","2026-11-01","2026-11-02","2026-11-03","2026-11-04","2026-11-05"],"scans":[589,656,723,790,618,685,753,820,648,715,782,610,677,744],"valid":[570,636,701,766,602,667,732,798,633,698,764,599,664,730]},"regions":[{"name":"杭州","value":2576},{"name":"上海","value":2226},{"name":"南京","value":1877},{"name":"苏州","value":1527},{"name":"北京","value":1178},{"name":"其他","value":828}],"channels":[{"name":"微信扫码","value":3864},{"name":"小程序","value":3165},{"name":"网页查询","value":2466},{"name":"监管抽查","value":1766}],"list":[{"id":"T-tenant002-01","tenantId":"tenant002","code":"SX2026110101","product":"黄瓜","batchNo":"H-20261100-01","region":"杭州","channel":"微信扫码","result":"valid","time":"2026-11-05 09:00"},{"id":"T-tenant002-02","tenantId":"tenant002","code":"SX2026110202","product":"番茄","batchNo":"H-20261101-02","region":"上海","channel":"小程序","result":"valid","time":"2026-11-04 10:17"},{"id":"T-tenant002-03","tenantId":"tenant002","code":"SX2026110303","product":"辣椒","batchNo":"H-20261102-03","region":"南京","channel":"网页查询","result":"valid","time":"2026-11-03 11:34"},{"id":"T-tenant002-04","tenantId":"tenant002","code":"SX2026110404","product":"黄瓜","batchNo":"H-20261103-04","region":"苏州","channel":"监管抽查","result":"valid","time":"2026-11-02 12:51"},{"id":"T-tenant002-05","tenantId":"tenant002","code":"SX2026110505","product":"番茄","batchNo":"H-20261104-05","region":"北京","channel":"微信扫码","result":"valid","time":"2026-11-01 13:08"},{"id":"T-tenant002-06","tenantId":"tenant002","code":"SX2026110606","product":"辣椒","batchNo":"H-20261100-06","region":"其他","channel":"小程序","result":"valid","time":"2026-10-31 14:25"},{"id":"T-tenant002-07","tenantId":"tenant002","code":"SX2026110707","product":"黄瓜","batchNo":"H-20261101-07","region":"杭州","channel":"网页查询","result":"valid","time":"2026-10-30 15:42"},{"id":"T-tenant002-08","tenantId":"tenant002","code":"SX2026110808","product":"番茄","batchNo":"H-20261102-08","region":"上海","channel":"监管抽查","result":"valid","time":"2026-10-29 16:59"},{"id":"T-tenant002-09","tenantId":"tenant002","code":"SX2026110909","product":"辣椒","batchNo":"H-20261103-09","region":"南京","channel":"微信扫码","result":"invalid","time":"2026-10-28 09:16"},{"id":"T-tenant002-10","tenantId":"tenant002","code":"SX2026111010","product":"黄瓜","batchNo":"H-20261104-01","region":"苏州","channel":"小程序","result":"valid","time":"2026-10-27 10:33"},{"id":"T-tenant002-11","tenantId":"tenant002","code":"SX2026111111","product":"番茄","batchNo":"H-20261100-02","region":"北京","channel":"网页查询","result":"valid","time":"2026-10-26 11:50"},{"id":"T-tenant002-12","tenantId":"tenant002","code":"SX2026111212","product":"辣椒","batchNo":"H-20261101-03","region":"其他","channel":"监管抽查","result":"valid","time":"2026-10-25 12:07"},{"id":"T-tenant002-13","tenantId":"tenant002","code":"SX2026111313","product":"黄瓜","batchNo":"H-20261102-04","region":"杭州","channel":"微信扫码","result":"valid","time":"2026-10-24 13:24"},{"id":"T-tenant002-14","tenantId":"tenant002","code":"SX2026111414","product":"番茄","batchNo":"H-20261103-05","region":"上海","channel":"小程序","result":"valid","time":"2026-10-23 14:41"},{"id":"T-tenant002-15","tenantId":"tenant002","code":"SX2026111515","product":"辣椒","batchNo":"H-20261104-06","region":"南京","channel":"网页查询","result":"valid","time":"2026-10-22 15:58"},{"id":"T-tenant002-16","tenantId":"tenant002","code":"SX2026111616","product":"黄瓜","batchNo":"H-20261100-07","region":"苏州","channel":"监管抽查","result":"valid","time":"2026-10-21 16:15"}],"total":16,"page":1,"pageSize":100}','2026-11-30 10:00:00');
