-- 完整的设备命令定义 (基于sptmservice项目参考，共83个命令)
-- 生成时间: 2024
-- ctag规划: L00001-L00083(用户命令), L10000(系统查询所有槽位), L20000(系统查询单槽详情), L30000(设置后自动查询)

-- 清空旧数据
DELETE FROM `device_cmd_def`;

-- =====================================================
-- TFB-BGPS 卫星盘命令 (5个) L00001-L00005
-- =====================================================
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`, `ctag`) VALUES
('TFB-BGPS', '卫星盘', 'SET-GN-MODE', '设置工作模式', 'SET-GN-MODE:{tid}:{aid}:{ctag}::{acmode};', '[{"name":"acmode","label":"工作模式","type":"select","required":true,"options":[{"value":"GPS","label":"单GPS"},{"value":"BD","label":"单BD"},{"value":"GLO","label":"单GLO"},{"value":"GAL","label":"单GAL"},{"value":"MIX","label":"GPS+BD+GLO+GAL混合"},{"value":"GMIX","label":"GPS优先混合"},{"value":"BMIX","label":"BD优先混合"}]}]', '设置卫星接收机工作模式', 1, 'L00001'),
('TFB-BGPS', '卫星盘', 'SET-GN-EN', '设置卫星使能', 'SET-GN-EN:{tid}:{aid}:{ctag}::{en};', '[{"name":"en","label":"使能状态","type":"select","required":true,"options":[{"value":"0","label":"不使能"},{"value":"1","label":"使能"}]}]', '设置参考源卫星使能状态', 2, 'L00002'),
('TFB-BGPS', '卫星盘', 'SET-PPS-DLY', '设置延时补偿', 'SET-PPS-DLY:{tid}:{aid}:{ctag}::{delay};', '[{"name":"delay","label":"延时补偿(ns)","type":"number","required":true,"min":-999999,"max":999999}]', '设置输出1PPS信号时延补偿', 3, 'L00003'),
('TFB-BGPS', '卫星盘', 'RTRV-EQPT', '查询状态', 'RTRV-EQPT:{tid}:{aid}:{ctag}::;', '[]', '查询卫星盘状态', 4, 'L00004'),
('TFB-BGPS', '卫星盘', 'RTRV-ALRMS', '查询告警', 'RTRV-ALRMS:{tid}:{aid}:{ctag}::;', '[]', '查询卫星盘告警', 5, 'L00005');

-- =====================================================
-- TFB-MCP 主控盘命令 (24个) L00006-L00029
-- =====================================================
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`, `ctag`) VALUES
('TFB-MCP', '主控盘', 'SET-TID', '设置TID', 'SET-TID:{tid}::{ctag}::{newtid};', '[{"name":"newtid","label":"新TID","type":"text","required":true,"maxLength":20}]', '设置设备TID标识', 1, 'L00006'),
('TFB-MCP', '主控盘', 'HAND-SHAKE', '通信握手', 'HAND-SHAKE:{tid}::{ctag}::;', '[]', '通信定时握手', 2, 'L00007'),
('TFB-MCP', '主控盘', 'SET-SSM-OEN', '设置SSM告警使能', 'SET-SSM-OEN:{tid}:{aid}:{ctag}::{en};', '[{"name":"en","label":"SSM告警使能","type":"select","required":true,"options":[{"value":"0","label":"关闭"},{"value":"1","label":"打开"}]}]', '设置2048kbit/s输入SSM门限告警开关', 3, 'L00008'),
('TFB-MCP', '主控盘', 'SET-SSM-OTH', '设置SSM告警门限', 'SET-SSM-OTH:{tid}:{aid}:{ctag}::{X};', '[{"name":"X","label":"门限值","type":"number","required":true,"min":0,"max":15}]', '设置2048kbit/s输入SSM告警门限', 4, 'L00009'),
('TFB-MCP', '主控盘', 'SET-DAT', '设置日期时间', 'SET-DAT:{tid}::{ctag}::{datetime};', '[{"name":"datetime","label":"日期时间","type":"text","required":true,"placeholder":"YYYY-MM-DD HH:MM:SS"}]', '设置系统日期和时间', 5, 'L00010'),
('TFB-MCP', '主控盘', 'SET-DAT_S', '设置时间源', 'SET-DAT_S:{tid}::{ctag}::{source};', '[{"name":"source","label":"时间源","type":"select","required":true,"options":[{"value":"0","label":"手动"},{"value":"1","label":"自动"}]}]', '设置时间源', 6, 'L00011'),
('TFB-MCP', '主控盘', 'SET-NET-EN', '设置IPv6使能', 'SET-NET-EN:{tid}::{ctag}::{ipv6en};', '[{"name":"ipv6en","label":"IPv6使能","type":"select","required":true,"options":[{"value":"0","label":"禁用"},{"value":"1","label":"启用"}]}]', '设置IPv6地址使能', 7, 'L00012'),
('TFB-MCP', '主控盘', 'SET-NET', '设置IPv4地址', 'SET-NET:{tid}::{ctag}::{ip},{gateway},{netmask},{dns1},{dns2};', '[{"name":"ip","label":"IP地址","type":"text","required":true},{"name":"gateway","label":"网关","type":"text","required":true},{"name":"netmask","label":"子网掩码","type":"text","required":true},{"name":"dns1","label":"DNS1","type":"text","required":false},{"name":"dns2","label":"DNS2","type":"text","required":false}]', '设置主控盘IPv4网络配置', 8, 'L00013'),
('TFB-MCP', '主控盘', 'SET-NET-IPV6', '设置IPv6地址', 'SET-NET-IPV6:{tid}::{ctag}::{ipv6},{gateway6},{prefixlen};', '[{"name":"ipv6","label":"IPv6地址","type":"text","required":true},{"name":"gateway6","label":"IPv6网关","type":"text","required":true},{"name":"prefixlen","label":"前缀长度","type":"number","required":true,"min":1,"max":128}]', '设置主控盘IPv6网络配置', 9, 'L00014'),
('TFB-MCP', '主控盘', 'SET-MAC', '设置MAC地址', 'SET-MAC:{tid}:{aid}:{ctag}::{MAC};', '[{"name":"MAC","label":"MAC地址","type":"text","required":true,"placeholder":"XX:XX:XX:XX:XX:XX"}]', '设置主控盘MAC地址', 10, 'L00015'),
('TFB-MCP', '主控盘', 'ED-USER-SECU', '修改密码', 'ED-USER-SECU:{tid}::{ctag}::{newpd};', '[{"name":"newpd","label":"新密码","type":"text","required":true}]', '设置设备命令密码', 11, 'L00016'),
('TFB-MCP', '主控盘', 'SET-RESET', '单盘复位', 'SET-RESET:{tid}:{aid}:{ctag}::;', '[]', '设置单盘复位', 12, 'L00017'),
('TFB-MCP', '主控盘', 'SET-ARLM-MASK', '设置告警屏蔽', 'SET-ARLM-MASK:{tid}::{ctag}::{type}={mask};', '[{"name":"type","label":"告警类型","type":"text","required":true},{"name":"mask","label":"屏蔽信息","type":"text","required":true}]', '设置屏蔽告警', 13, 'L00018'),
('TFB-MCP', '主控盘', 'SET-LEAP-NUM', '设置闰秒数', 'SET-LEAP-NUM:{tid}:{aid}:{ctag}::{leapnum};', '[{"name":"leapnum","label":"闰秒数","type":"number","required":true,"min":0,"max":100}]', '设置当前闰秒数', 14, 'L00019'),
('TFB-MCP', '主控盘', 'SET-LEAP-MOD', '设置闰秒模式', 'SET-LEAP-MOD:{tid}:{aid}:{ctag}::{mod};', '[{"name":"mod","label":"闰秒模式","type":"select","required":true,"options":[{"value":"0","label":"手动"},{"value":"1","label":"自动"}]}]', '设置闰秒接收模式', 15, 'L00020'),
('TFB-MCP', '主控盘', 'SET-CONFIG', '下发配置', 'SET-CONFIG:{tid}:{aid}:{ctag}::;', '[]', '下发配置到设备', 16, 'L00021'),
('TFB-MCP', '主控盘', 'SET-PROTOCOL', '设置协议类型', 'SET-PROTOCOL:{tid}:{aid}:{ctag}::{pro};', '[{"name":"pro","label":"协议类型","type":"select","required":true,"options":[{"value":"0","label":"PTP"},{"value":"1","label":"1PPS+TOD"}]}]', '设置PTP/1PPS+TOD协议类型', 17, 'L00022'),
('TFB-MCP', '主控盘', 'RTRV-EQPT', '查询状态', 'RTRV-EQPT:{tid}:{aid}:{ctag}::;', '[]', '查询主控盘状态', 18, 'L00023'),
('TFB-MCP', '主控盘', 'RTRV-ALRMS', '查询告警', 'RTRV-ALRMS:{tid}:{aid}:{ctag}::;', '[]', '查询主控盘告警', 19, 'L00024'),
('TFB-MCP', '主控盘', 'RTRV-LEAP-MOD', '查询闰秒模式', 'RTRV-LEAP-MOD:{tid}:{aid}:{ctag}::;', '[]', '查询闰秒设置模式', 20, 'L00025'),
('TFB-MCP', '主控盘', 'SYS-CPU', '查询CPU占用', 'SYS-CPU:{tid}:{aid}:{ctag}::;', '[]', '查询CPU内存占用率', 21, 'L00026'),
('TFB-MCP', '主控盘', 'RTRV-PM-MSG', '查询告警记录', 'RTRV-PM-MSG:{tid}::{ctag}::;', '[]', '采集最近50条告警信息', 22, 'L00027'),
('TFB-MCP', '主控盘', 'RTRV-RALM-MASK', '查询屏蔽告警', 'RTRV-RALM-MASK:{tid}::{ctag}::;', '[]', '查询屏蔽的告警信息', 23, 'L00028'),
('TFB-MCP', '主控盘', 'RTRV-PROTOCOL', '查询协议类型', 'RTRV-PROTOCOL:{tid}:{aid}:{ctag}::;', '[]', '查询PTP/1PPS+TOD协议类型', 24, 'L00029');

-- =====================================================
-- TFB-RBP 铷钟盘命令 (14个) L00030-L00043
-- =====================================================
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`, `ctag`) VALUES
('TFB-RBP', '铷钟盘', 'SET-MAIN', '设置主备状态', 'SET-MAIN:{tid}:{aid}:{ctag}::{msmode};', '[{"name":"msmode","label":"主备状态","type":"select","required":true,"options":[{"value":"M","label":"主用"},{"value":"S","label":"备用"}]}]', '设置板卡主备用状态', 1, 'L00030'),
('TFB-RBP', '铷钟盘', 'SET-SYS-REF', '设置系统参考源', 'SET-SYS-REF:{tid}:{aid}:{ctag}::{goe};', '[{"name":"goe","label":"参考源","type":"select","required":true,"options":[{"value":"G","label":"GPS"},{"value":"B","label":"北斗"},{"value":"O","label":"外部参考"},{"value":"E","label":"E1"}]}]', '设置当前系统参考源', 2, 'L00031'),
('TFB-RBP', '铷钟盘', 'SET-DELY', '设置延时补偿', 'SET-DELY:{tid}:{aid}:{ctag}::{x},{delay};', '[{"name":"x","label":"参考源","type":"select","required":true,"options":[{"value":"G","label":"GPS"},{"value":"B","label":"北斗"},{"value":"O","label":"外部参考"},{"value":"E","label":"E1"}]},{"name":"delay","label":"延时补偿(ns)","type":"number","required":true,"min":-999999,"max":999999}]', '设置参考源延时补偿', 3, 'L00032'),
('TFB-RBP', '铷钟盘', 'SET-PRIO-INP', '设置输入优先级', 'SET-PRIO-INP:{tid}:{aid}:{ctag}::{priority};', '[{"name":"priority","label":"优先级","type":"text","required":true,"placeholder":"如:GBOE表示GPS>北斗>外部>E1"}]', '设置输入信号倒换优先级', 4, 'L00033'),
('TFB-RBP', '铷钟盘', 'SET-MASK-E1', '设置参考源屏蔽', 'SET-MASK-E1:{tid}:{aid}:{ctag}::{mask};', '[{"name":"mask","label":"屏蔽状态","type":"text","required":true,"placeholder":"如:0000","exactLength":4,"pattern":"^[01]{4}$","patternMessage":"必须为4位数字(0或1)，0不屏蔽1屏蔽"}]', '设置参考源屏蔽状态', 5, 'L00034'),
('TFB-RBP', '铷钟盘', 'SET-RB-TLM', '设置TLM源', 'SET-RB-TLM:{tid}:{aid}:{ctag}::{src};', '[{"name":"src","label":"TLM源","type":"select","required":true,"options":[{"value":"0","label":"2048kbit/s"},{"value":"1","label":"其他"}]}]', '设置RB盘2048kbit/s输入信号级别来源', 6, 'L00035'),
('TFB-RBP', '铷钟盘', 'SET-RB-SA', '设置SA字节', 'SET-RB-SA:{tid}:{aid}:{ctag}::{sa};', '[{"name":"sa","label":"SA字节","type":"text","required":true,"placeholder":"如:4"}]', '设置RB盘2048kbit/s输入的sa字节', 7, 'L00036'),
('TFB-RBP', '铷钟盘', 'SET-RB-TLB', '设置TLB级别', 'SET-RB-TLB:{tid}:{aid}:{ctag}::{tl};', '[{"name":"tl","label":"信号级别","type":"text","required":true}]', '设置RB盘2048kbit/s输入信号级别', 8, 'L00037'),
('TFB-RBP', '铷钟盘', 'SET-RB-TL', '设置TL级别', 'SET-RB-TL:{tid}:{aid}:{ctag}::{tl};', '[{"name":"tl","label":"信号级别","type":"text","required":true}]', '设置RB盘2048kHz输入预设信号级别', 9, 'L00038'),
('TFB-RBP', '铷钟盘', 'SET-RB-TH', '设置告警阈值', 'SET-RB-TH:{tid}:{aid}:{ctag}::{ch},{th};', '[{"name":"ch","label":"通道","type":"number","required":true,"min":1,"max":4},{"name":"th","label":"阈值","type":"number","required":true}]', '设置地面时间参考超限告警阈值', 10, 'L00039'),
('TFB-RBP', '铷钟盘', 'SET-PPS-SEL', '设置1PPS参考源', 'SET-PPS-SEL:{tid}:{aid}:{ctag}::{ref};', '[{"name":"ref","label":"参考源","type":"select","required":true,"options":[{"value":"G","label":"GPS"},{"value":"B","label":"北斗"},{"value":"O","label":"外部"},{"value":"E","label":"E1"}]}]', '调试命令-设置产生1PPS的参考源', 11, 'L00040'),
('TFB-RBP', '铷钟盘', 'RTRV-EQPT', '查询状态', 'RTRV-EQPT:{tid}:{aid}:{ctag}::;', '[]', '查询铷钟盘状态', 12, 'L00041'),
('TFB-RBP', '铷钟盘', 'RTRV-ALRMS', '查询告警', 'RTRV-ALRMS:{tid}:{aid}:{ctag}::;', '[]', '查询铷钟盘告警', 13, 'L00042'),
('TFB-RBP', '铷钟盘', 'RTRV-PM-INP', '查询参考源性能', 'RTRV-PM-INP:{tid}:{aid}:{ctag}::;', '[]', '查询设备参考源性能数据', 14, 'L00043');

-- =====================================================
-- TFB-PTP PTP盘命令 (5个) L00044-L00048
-- =====================================================
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`, `ctag`) VALUES
('TFB-PTP', 'PTP盘', 'SET-PTP-NET', '设置网络参数', 'SET-PTP-NET:{tid}:{aid}:{ctag}::{type},{num},{ip},{mac},{gateway},{netmask},{dns1},{dns2};', '[{"name":"type","label":"类型","type":"select","required":true,"options":[{"value":"I","label":"IPv4"},{"value":"V","label":"IPv6"}]},{"name":"num","label":"端口号","type":"number","required":true,"min":1,"max":8},{"name":"ip","label":"IP地址","type":"text","required":true},{"name":"mac","label":"MAC地址","type":"text","required":false},{"name":"gateway","label":"网关","type":"text","required":true},{"name":"netmask","label":"子网掩码","type":"text","required":true},{"name":"dns1","label":"DNS1","type":"text","required":false},{"name":"dns2","label":"DNS2","type":"text","required":false}]', '设置PTP盘网络参数', 1, 'L00044'),
('TFB-PTP', 'PTP盘', 'SET-PTP-MOD', '设置端口模式', 'SET-PTP-MOD:{tid}:{aid}:{ctag}::{type},{num},{enable},{delaytype},{multicast},{enp},{step},{sync},{announce},{delayreq},{pdelayreq},{delaycom},{linkmode},{outtype},{prio};', '[{"name":"type","label":"类型","type":"select","required":true,"options":[{"value":"I","label":"IPv4"},{"value":"V","label":"IPv6"}]},{"name":"num","label":"端口号","type":"number","required":true,"min":1,"max":8},{"name":"enable","label":"使能","type":"select","required":true,"options":[{"value":"0","label":"禁用"},{"value":"1","label":"启用"}]},{"name":"delaytype","label":"延时机制","type":"select","required":true,"options":[{"value":"0","label":"E2E"},{"value":"1","label":"P2P"}]},{"name":"multicast","label":"组播模式","type":"select","required":true,"options":[{"value":"0","label":"单播"},{"value":"1","label":"组播"}]},{"name":"enp","label":"ENP","type":"number","required":true,"min":0,"max":1},{"name":"step","label":"步进","type":"select","required":true,"options":[{"value":"1","label":"一步"},{"value":"2","label":"两步"}]},{"name":"sync","label":"Sync间隔","type":"number","required":true},{"name":"announce","label":"Announce间隔","type":"number","required":true},{"name":"delayreq","label":"DelayReq间隔","type":"number","required":true},{"name":"pdelayreq","label":"PDelayReq间隔","type":"number","required":true},{"name":"delaycom","label":"延时补偿","type":"number","required":true},{"name":"linkmode","label":"链路模式","type":"number","required":true},{"name":"outtype","label":"输出类型","type":"number","required":true},{"name":"prio","label":"优先级","type":"number","required":true}]', '设置PTP盘端口工作模式', 2, 'L00045'),
('TFB-PTP', 'PTP盘', 'RTRV-EQPT', '查询状态', 'RTRV-EQPT:{tid}:{aid}:{ctag}::;', '[]', '查询PTP盘状态', 3, 'L00046'),
('TFB-PTP', 'PTP盘', 'RTRV-ALRMS', '查询告警', 'RTRV-ALRMS:{tid}:{aid}:{ctag}::;', '[]', '查询PTP盘告警', 4, 'L00047'),
('TFB-PTP', 'PTP盘', 'RTRV-MTC-IP', '查询单播IP', 'RTRV-MTC-IP:{tid}:{aid}:{ctag}::;', '[]', '查询单播IP', 5, 'L00048');

-- =====================================================
-- TFB-PTPIN PTP输入盘命令 (4个) L00049-L00052
-- =====================================================
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`, `ctag`) VALUES
('TFB-PTPIN', 'PTP输入盘', 'SET-TFB-PTPIN-NET', '设置网络参数', 'SET-TFB-PTPIN-NET:{tid}:{aid}:{ctag}::{type},{num},{ip},{gateway},{netmask};', '[{"name":"type","label":"类型","type":"select","required":true,"options":[{"value":"I","label":"IPv4"},{"value":"V","label":"IPv6"}]},{"name":"num","label":"端口号","type":"number","required":true,"min":1,"max":4},{"name":"ip","label":"IP地址","type":"text","required":true},{"name":"gateway","label":"网关","type":"text","required":true},{"name":"netmask","label":"子网掩码","type":"text","required":true}]', '设置PTP输入盘网络参数', 1, 'L00049'),
('TFB-PTPIN', 'PTP输入盘', 'SET-TFB-PTPIN-MOD', '设置端口模式', 'SET-TFB-PTPIN-MOD:{tid}:{aid}:{ctag}::{type},{num},{delaytype},{multicast},{uninego},{enp},{step},{delayreq},{pdelayreq};', '[{"name":"type","label":"类型","type":"select","required":true,"options":[{"value":"I","label":"IPv4"},{"value":"V","label":"IPv6"}]},{"name":"num","label":"端口号","type":"number","required":true,"min":1,"max":4},{"name":"delaytype","label":"延时机制","type":"select","required":true,"options":[{"value":"0","label":"E2E"},{"value":"1","label":"P2P"}]},{"name":"multicast","label":"组播模式","type":"select","required":true,"options":[{"value":"0","label":"单播"},{"value":"1","label":"组播"}]},{"name":"uninego","label":"单播协商","type":"select","required":true,"options":[{"value":"0","label":"禁用"},{"value":"1","label":"启用"}]},{"name":"enp","label":"ENP","type":"number","required":true},{"name":"step","label":"步进","type":"select","required":true,"options":[{"value":"1","label":"一步"},{"value":"2","label":"两步"}]},{"name":"delayreq","label":"DelayReq间隔","type":"number","required":true},{"name":"pdelayreq","label":"PDelayReq间隔","type":"number","required":true}]', '设置PTP输入盘端口工作模式', 2, 'L00050'),
('TFB-PTPIN', 'PTP输入盘', 'RTRV-EQPT', '查询状态', 'RTRV-EQPT:{tid}:{aid}:{ctag}::;', '[]', '查询PTP输入盘状态', 3, 'L00051'),
('TFB-PTPIN', 'PTP输入盘', 'RTRV-ALRMS', '查询告警', 'RTRV-ALRMS:{tid}:{aid}:{ctag}::;', '[]', '查询PTP输入盘告警', 4, 'L00052');

-- =====================================================
-- TFB-OUT 频率盘命令 (6个) L00053-L00058
-- =====================================================
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`, `ctag`) VALUES
('TFB-OUT', '频率盘', 'SET-OUT-PRR', '软倒换', 'SET-OUT-PRR:{tid}:{aid}:{ctag}::;', '[]', '设置频率盘软倒换', 1, 'L00053'),
('TFB-OUT', '频率盘', 'SET-OUT-TYP', '设置输出类型', 'SET-OUT-TYP:{tid}:{aid}:{ctag}::{out};', '[{"name":"out","label":"输出类型","type":"text","required":true,"placeholder":"如:1111111111111111","exactLength":16,"pattern":"^[01]{16}$","patternMessage":"必须为16位数字(0或1)，每位表示一个端口"}]', '设置频率盘输出信号类型', 2, 'L00054'),
('TFB-OUT', '频率盘', 'SET-OUT-MOD', '设置主备模式', 'SET-OUT-MOD:{tid}:{aid}:{ctag}::{mode};', '[{"name":"mode","label":"主备模式","type":"select","required":true,"options":[{"value":"M","label":"主用"},{"value":"S","label":"备用"},{"value":"A","label":"自动"}]}]', '设置频率盘主备模式', 3, 'L00055'),
('TFB-OUT', '频率盘', 'RTRV-EQPT', '查询状态', 'RTRV-EQPT:{tid}:{aid}:{ctag}::;', '[]', '查询频率盘状态', 4, 'L00056'),
('TFB-OUT', '频率盘', 'RTRV-ALRMS', '查询告警', 'RTRV-ALRMS:{tid}:{aid}:{ctag}::;', '[]', '查询频率盘告警', 5, 'L00057'),
('TFB-OUT', '频率盘', 'RTRV-OUT', '查询主备信息', 'RTRV-OUT:{tid}:{aid}:{ctag}::;', '[]', '查询所有频率盘的主备信息', 6, 'L00058');

-- =====================================================
-- TFB-PPST 1PPS输出盘命令 (3个) L00059-L00061
-- =====================================================
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`, `ctag`) VALUES
('TFB-PPST', '1PPS输出盘', 'SET-TP16-EN', '设置端口使能', 'SET-TP16-EN:{tid}:{aid}:{ctag}::{en};', '[{"name":"en","label":"端口使能","type":"text","required":true,"placeholder":"如:1111111111111111","exactLength":16,"pattern":"^[01]{16}$","patternMessage":"必须为16位数字(0或1)，0禁用1启用"}]', '设置1PPS输出端口使能', 1, 'L00059'),
('TFB-PPST', '1PPS输出盘', 'RTRV-EQPT', '查询状态', 'RTRV-EQPT:{tid}:{aid}:{ctag}::;', '[]', '查询1PPS输出盘状态', 2, 'L00060'),
('TFB-PPST', '1PPS输出盘', 'RTRV-ALRMS', '查询告警', 'RTRV-ALRMS:{tid}:{aid}:{ctag}::;', '[]', '查询1PPS输出盘告警', 3, 'L00061');

-- =====================================================
-- TFB-REFIN 参考输入盘命令 (10个) L00062-L00071
-- =====================================================
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`, `ctag`) VALUES
('TFB-REFIN', '参考输入盘', 'SET-REF-PRIO', '设置优先级', 'SET-REF-PRIO:{tid}:{aid}:{ctag}::{priority1},{priority2};', '[{"name":"priority1","label":"E1信号优先级","type":"text","required":true,"placeholder":"如:12345678","exactLength":8,"pattern":"^[0-8]{8}$","patternMessage":"必须为8位数字(0-8)","description":"8路参考输入(INP-1~INP-8)优先级，0=屏蔽，1=最高优先级，8=最低优先级","fieldMapping":"ref_priority1"},{"name":"priority2","label":"时间输入信号优先级","type":"text","required":true,"placeholder":"如:12345678","exactLength":8,"pattern":"^[0-8]{8}$","patternMessage":"必须为8位数字(0-8)","description":"8路时间输入(INP-1~INP-8)优先级，0=屏蔽，1=最高优先级，8=最低优先级","fieldMapping":"ref_priority2"}]', '设置8个端口的E1和时间输入信号优先级', 1, 'L00062'),
('TFB-REFIN', '参考输入盘', 'SET-REF-MOD', '设置工作模式', 'SET-REF-MOD:{tid}:{aid}:{ctag}::{mode1},{port1},{mode2},{port2};', '[{"name":"mode1","label":"E1信号工作模式","type":"select","required":true,"options":[{"value":"0","label":"自由模式"},{"value":"1","label":"强制模式"}],"fieldMapping":"ref_mode1"},{"name":"port1","label":"E1信号工作端口","type":"select","required":true,"options":[{"value":"0","label":"自动"},{"value":"1","label":"端口1"},{"value":"2","label":"端口2"},{"value":"3","label":"端口3"},{"value":"4","label":"端口4"},{"value":"5","label":"端口5"},{"value":"6","label":"端口6"},{"value":"7","label":"端口7"},{"value":"8","label":"端口8"}],"fieldMapping":"ref_port1","dependsOn":"mode1","disabledWhen":[{"field":"mode1","value":"0"}],"lockedValue":{"when":[{"field":"mode1","value":"0"}],"value":"0"},"invalidWhen":[{"field":"mode1","value":"1","invalidValues":["0"],"message":"强制模式下必须选择具体端口(1-8)"}]},{"name":"mode2","label":"时间输入信号工作模式","type":"select","required":true,"options":[{"value":"0","label":"自由模式"},{"value":"1","label":"强制模式"}],"fieldMapping":"ref_mode2"},{"name":"port2","label":"时间输入信号工作端口","type":"select","required":true,"options":[{"value":"0","label":"自动"},{"value":"1","label":"端口1"},{"value":"2","label":"端口2"},{"value":"3","label":"端口3"},{"value":"4","label":"端口4"},{"value":"5","label":"端口5"},{"value":"6","label":"端口6"},{"value":"7","label":"端口7"},{"value":"8","label":"端口8"}],"fieldMapping":"ref_port2","dependsOn":"mode2","disabledWhen":[{"field":"mode2","value":"0"}],"lockedValue":{"when":[{"field":"mode2","value":"0"}],"value":"0"},"invalidWhen":[{"field":"mode2","value":"1","invalidValues":["0"],"message":"强制模式下必须选择具体端口(1-8)"}]}]', '设置E1信号和时间输入信号的工作模式(自由/强制)及端口', 2, 'L00063'),
('TFB-REFIN', '参考输入盘', 'SET-REF-SA', '设置SA字节', 'SET-REF-SA:{tid}:{aid}:{ctag}::{sa};', '[{"name":"sa","label":"SA字节位置","type":"text","required":true,"placeholder":"如:@@@@@@@@","exactLength":8,"pattern":"^[@A-E]{8}$","patternMessage":"必须为8位字符(@/A/B/C/D/E)","description":"1-8号端口的SA字节位置: @=不设置/2048kHz输入, A=sa8, B=sa7, C=sa6, D=sa5, E=sa4","fieldMapping":"ref_sa"}]', '设置8个E1端口的2048kbit/s输入SA字节位置', 3, 'L00064'),
('TFB-REFIN', '参考输入盘', 'SET-REF-TL', '设置2048kHz信号级别', 'SET-REF-TL:{tid}:{aid}:{ctag}::{tl};', '[{"name":"tl","label":"信号级别","type":"text","required":true,"placeholder":"如:aaaaaaaa","exactLength":8,"pattern":"^[a-g]{8}$","patternMessage":"必须为8位字符(a-g)","description":"1-8号端口信号级别: a=G.811时钟(02), b=G.812转接局(04), c=G.812本地(08), d=同步设备定时源(0B), e=不应用作同步(0F), f=质量未知(00), g=不设置","fieldMapping":"ref_tl"}]', '设置8个端口的2048kHz输入预设信号级别', 4, 'L00065'),
('TFB-REFIN', '参考输入盘', 'SET-REF-TLM', '设置信号级别来源', 'SET-REF-TLM:{tid}:{aid}:{ctag}::{src};', '[{"name":"src","label":"2048kbit/s信号级别来源","type":"select","required":true,"options":[{"value":"0","label":"2048kbit/s码流中获取"},{"value":"1","label":"网管预设值"}],"fieldMapping":"ref_tlm"}]', '设置2048kbit/s输入信号级别的获取来源', 5, 'L00066'),
('TFB-REFIN', '参考输入盘', 'SET-REF-TLB', '设置2048kbit/s信号级别', 'SET-REF-TLB:{tid}:{aid}:{ctag}::{tl};', '[{"name":"tl","label":"信号级别","type":"text","required":true,"placeholder":"如:aaaaaaaa","exactLength":8,"pattern":"^[a-g]{8}$","patternMessage":"必须为8位字符(a-g)","description":"1-8号端口信号级别: a=G.811时钟(02), b=G.812转接局(04), c=G.812本地(08), d=同步设备定时源(0B), e=不应用作同步(0F), f=质量未知(00), g=不设置"}]', '设置8个端口的2048kbit/s输入网管预设信号级别', 6, 'L00067'),
('TFB-REFIN', '参考输入盘', 'SET-REF-PH', '设置鉴相使能', 'SET-REF-PH:{tid}:{aid}:{ctag}::{en};', '[{"name":"en","label":"鉴相使能","type":"text","required":true,"placeholder":"如:11111111","exactLength":8,"pattern":"^[01]{8}$","patternMessage":"必须为8位数字(0或1)","description":"1-8号时间输入信号端口的鉴相使能，0=关断，1=打开","fieldMapping":"ref_en"}]', '设置8个时间输入信号端口的鉴相使能开关', 7, 'L00068'),
('TFB-REFIN', '参考输入盘', 'SET-REF-IEN', '设置SSM使能', 'SET-REF-IEN:{tid}:{aid}:{ctag}::{en};', '[{"name":"en","label":"SSM使能","type":"text","required":true,"placeholder":"如:11111111","exactLength":8,"pattern":"^[012]{8}$","patternMessage":"必须为8位数字(0/1/2)","description":"1-8号端口SSM使能，0=关闭，1=打开，2=2048kHz输入或无输入","fieldMapping":"ref_ssm_en"}]', '设置8个端口的SSM输入打开或闭塞', 8, 'L00069'),
('TFB-REFIN', '参考输入盘', 'RTRV-EQPT', '查询状态', 'RTRV-EQPT:{tid}:{aid}:{ctag}::;', '[]', '查询参考输入盘状态(版本、优先级、模式、端口、SA、TL等)', 9, 'L00070'),
('TFB-REFIN', '参考输入盘', 'RTRV-ALRMS', '查询告警', 'RTRV-ALRMS:{tid}:{aid}:{ctag}::;', '[]', '查询参考输入盘告警(LOF/LOS/CRC/BPV/AIS等)', 10, 'L00071');

-- =====================================================
-- TFB-NTP NTP盘命令 (12个) L00072-L00083
-- =====================================================
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`, `ctag`) VALUES
('TFB-NTP', 'NTP盘', 'SET-NTP-IPV6', '设置IPv6使能', 'SET-NTP-IPV6:{tid}:{aid}:{ctag}::{ipv6_en};', '[{"name":"ipv6_en","label":"IPv6使能","type":"select","required":true,"options":[{"value":"0","label":"禁用"},{"value":"1","label":"启用"}]}]', '设置NTP盘IPv6使能', 1, 'L00072'),
('TFB-NTP', 'NTP盘', 'SET-NTP-PNET', '设置端口网络', 'SET-NTP-PNET:{tid}:{aid}:{ctag}::{port},{ip},{gateway},{netmask};', '[{"name":"port","label":"端口号","type":"number","required":true,"min":1,"max":12},{"name":"ip","label":"IP地址","type":"text","required":true},{"name":"gateway","label":"网关","type":"text","required":true},{"name":"netmask","label":"子网掩码","type":"text","required":true}]', '设置NTP端口IPv4网络配置', 2, 'L00073'),
('TFB-NTP', 'NTP盘', 'SET-NTP-PNET6', '设置端口IPv6', 'SET-NTP-PNET6:{tid}:{aid}:{ctag}::{port},{ipv6},{gateway6},{prefix_len};', '[{"name":"port","label":"端口号","type":"number","required":true,"min":1,"max":12},{"name":"ipv6","label":"IPv6地址","type":"text","required":true},{"name":"gateway6","label":"IPv6网关","type":"text","required":true},{"name":"prefix_len","label":"前缀长度","type":"number","required":true,"min":1,"max":128}]', '设置NTP端口IPv6网络配置', 3, 'L00074'),
('TFB-NTP', 'NTP盘', 'SET-NTP-PMAC', '设置端口MAC', 'SET-NTP-PMAC:{tid}:{aid}:{ctag}::{port},{mac};', '[{"name":"port","label":"端口号","type":"number","required":true,"min":1,"max":12},{"name":"mac","label":"MAC地址","type":"text","required":true,"placeholder":"XX:XX:XX:XX:XX:XX"}]', '设置NTP端口MAC地址', 4, 'L00075'),
('TFB-NTP', 'NTP盘', 'SET-NTP-PEN', '设置端口使能', 'SET-NTP-PEN:{tid}:{aid}:{ctag}::{portEn};', '[{"name":"portEn","label":"端口使能","type":"text","required":true,"placeholder":"如:111111111111","exactLength":12,"pattern":"^[01]{12}$","patternMessage":"必须为12位数字(0或1)，0禁用1启用"}]', '设置NTP端口使能状态', 5, 'L00076'),
('TFB-NTP', 'NTP盘', 'SET-NTP-EN', '设置NTP使能', 'SET-NTP-EN:{tid}:{aid}:{ctag}::{bcast_en},{interval},{tpv_en},{md5_en};', '[{"name":"bcast_en","label":"广播使能","type":"select","required":true,"options":[{"value":"0","label":"禁用"},{"value":"1","label":"启用"}]},{"name":"interval","label":"广播间隔(秒)","type":"number","required":true,"min":1,"max":1024},{"name":"tpv_en","label":"TPV使能","type":"select","required":true,"options":[{"value":"0","label":"禁用"},{"value":"1","label":"启用"}]},{"name":"md5_en","label":"MD5使能","type":"select","required":true,"options":[{"value":"0","label":"禁用"},{"value":"1","label":"启用"}]}]', '设置NTP广播和协议使能', 6, 'L00077'),
('TFB-NTP', 'NTP盘', 'SET-NTP-THR', '设置校时门限', 'SET-NTP-THR:{tid}:{aid}:{ctag}::{threshold};', '[{"name":"threshold","label":"门限值(ms)","type":"number","required":true,"min":0,"max":10000}]', '设置NTP校时门限', 7, 'L00078'),
('TFB-NTP', 'NTP盘', 'SET-NTP-KEY', '设置MD5密钥', 'SET-NTP-KEY:{tid}:{aid}:{ctag}::{op},{keyid},{md5key};', '[{"name":"op","label":"操作","type":"select","required":true,"options":[{"value":"0","label":"删除"},{"value":"1","label":"添加"}]},{"name":"keyid","label":"密钥ID","type":"number","required":true,"min":1,"max":65535},{"name":"md5key","label":"MD5密钥","type":"text","required":true,"maxLength":32}]', '设置NTP MD5认证密钥', 8, 'L00079'),
('TFB-NTP', 'NTP盘', 'RTRV-EQPT', '查询状态', 'RTRV-EQPT:{tid}:{aid}:{ctag}::;', '[]', '查询NTP盘状态', 9, 'L00080'),
('TFB-NTP', 'NTP盘', 'RTRV-ALRMS', '查询告警', 'RTRV-ALRMS:{tid}:{aid}:{ctag}::;', '[]', '查询NTP盘告警', 10, 'L00081'),
('TFB-NTP', 'NTP盘', 'RTRV-CLIENT', '查询校时客户端', 'RTRV-CLIENT:{tid}:{aid}:{ctag}::;', '[]', '查询校时客户端超限列表', 11, 'L00082'),
('TFB-NTP', 'NTP盘', 'RTRV-CPU', '查询处理器信息', 'RTRV-CPU:{tid}:{aid}:{ctag}::;', '[]', '查询处理器信息', 12, 'L00083');
