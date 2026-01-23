-- 设备命令定义表
CREATE TABLE IF NOT EXISTS `device_cmd_def` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `card_type` varchar(32) NOT NULL COMMENT '板卡类型(TFB-BGPS等)',
  `card_type_name` varchar(64) NOT NULL COMMENT '板卡名称',
  `cmd_code` varchar(64) NOT NULL COMMENT '命令代码',
  `cmd_name` varchar(128) NOT NULL COMMENT '命令名称',
  `cmd_template` varchar(512) NOT NULL COMMENT '命令模板',
  `param_defs` json DEFAULT NULL COMMENT '参数定义JSON',
  `description` varchar(512) DEFAULT NULL COMMENT '描述',
  `enabled` tinyint(1) DEFAULT 1 COMMENT '是否启用',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `ctag` char(6) NOT NULL COMMENT '命令标识(6位,如L00001)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_card_cmd` (`card_type`, `cmd_code`),
  UNIQUE KEY `uk_ctag` (`ctag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备命令定义表';

-- 如果表已存在，添加ctag字段
-- ALTER TABLE `device_cmd_def` ADD COLUMN `ctag` char(6) NOT NULL COMMENT '命令标识(6位,如L00001)' AFTER `sort_order`;
-- ALTER TABLE `device_cmd_def` ADD UNIQUE KEY `uk_ctag` (`ctag`);

-- 设备命令日志表
CREATE TABLE IF NOT EXISTS `device_cmd_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `device_id` bigint NOT NULL COMMENT '设备ID',
  `slot_code` varchar(8) DEFAULT NULL COMMENT '槽位编号',
  `card_type` varchar(32) DEFAULT NULL COMMENT '板卡类型',
  `cmd_code` varchar(64) NOT NULL COMMENT '命令代码',
  `ctag` varchar(32) NOT NULL COMMENT '关联标签',
  `cmd_content` text NOT NULL COMMENT '命令内容',
  `params` json DEFAULT NULL COMMENT '命令参数JSON',
  `status` tinyint DEFAULT 0 COMMENT '状态:0-发送中,1-成功,2-失败,3-超时',
  `response_code` varchar(32) DEFAULT NULL COMMENT '响应代码',
  `response_data` text DEFAULT NULL COMMENT '响应数据',
  `error_message` varchar(512) DEFAULT NULL COMMENT '错误信息',
  `send_time` datetime NOT NULL COMMENT '发送时间',
  `response_time` datetime DEFAULT NULL COMMENT '响应时间',
  `operator` varchar(64) DEFAULT NULL COMMENT '操作人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_ctag` (`ctag`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_send_time` (`send_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备命令日志表';

-- 插入命令定义初始数据

-- TFB-BGPS 卫星盘命令
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`) VALUES
('TFB-BGPS', '卫星盘', 'SET-GN-MODE', '设置工作模式', 'SET-GN-MODE:{tid}:{aid}:{ctag}::MODE={mode};', '[{"name":"mode","label":"工作模式","type":"select","required":true,"options":[{"value":"AUTO","label":"自动"},{"value":"GPS","label":"GPS"},{"value":"BDS","label":"北斗"},{"value":"GLO","label":"GLONASS"},{"value":"GAL","label":"Galileo"}]}]', '设置卫星接收机工作模式', 1),
('TFB-BGPS', '卫星盘', 'SET-GN-EN', '设置卫星使能', 'SET-GN-EN:{tid}:{aid}:{ctag}::EN={enable};', '[{"name":"enable","label":"使能状态","type":"select","required":true,"options":[{"value":"Y","label":"启用"},{"value":"N","label":"禁用"}]}]', '设置卫星接收机使能状态', 2),
('TFB-BGPS', '卫星盘', 'SET-PPS-DLY', '设置延时补偿', 'SET-PPS-DLY:{tid}:{aid}:{ctag}::DLY={delay};', '[{"name":"delay","label":"延时补偿(ns)","type":"number","required":true,"min":-999999,"max":999999}]', '设置1PPS延时补偿值', 3);

-- TFB-MCP 主控盘命令
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`) VALUES
('TFB-MCP', '主控盘', 'SET-SYS-TID', '设置TID', 'SET-SYS-TID:{tid}:{aid}:{ctag}::TID={newtid};', '[{"name":"newtid","label":"新TID","type":"text","required":true,"maxLength":20}]', '设置设备TID标识', 1),
('TFB-MCP', '主控盘', 'SET-SYS-DATE', '设置日期时间', 'SET-SYS-DATE:{tid}:{aid}:{ctag}::DATE={date},TIME={time};', '[{"name":"date","label":"日期","type":"date","required":true,"format":"YYYY-MM-DD"},{"name":"time","label":"时间","type":"time","required":true,"format":"HH:mm:ss"}]', '设置系统日期和时间', 2),
('TFB-MCP', '主控盘', 'SET-SYS-IP', '设置IP地址', 'SET-SYS-IP:{tid}:{aid}:{ctag}::IP={ip},MASK={mask},GW={gateway};', '[{"name":"ip","label":"IP地址","type":"text","required":true,"pattern":"^\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}$"},{"name":"mask","label":"子网掩码","type":"text","required":true,"pattern":"^\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}$"},{"name":"gateway","label":"网关","type":"text","required":true,"pattern":"^\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}$"}]', '设置主控盘网络配置', 3),
('TFB-MCP', '主控盘', 'SET-SYS-RST', '系统复位', 'SET-SYS-RST:{tid}:{aid}:{ctag}::;', '[]', '系统复位重启', 4),
('TFB-MCP', '主控盘', 'SET-LEAP-NUM', '设置闰秒', 'SET-LEAP-NUM:{tid}:{aid}:{ctag}::NUM={leapSeconds};', '[{"name":"leapSeconds","label":"闰秒数","type":"number","required":true,"min":0,"max":100}]', '设置当前闰秒数', 5);

-- TFB-RBP 铷钟盘命令
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`) VALUES
('TFB-RBP', '铷钟盘', 'SET-RBP-MSTA', '设置主备状态', 'SET-RBP-MSTA:{tid}:{aid}:{ctag}::MSTA={status};', '[{"name":"status","label":"主备状态","type":"select","required":true,"options":[{"value":"M","label":"主用"},{"value":"S","label":"备用"}]}]', '设置铷钟主备状态', 1),
('TFB-RBP', '铷钟盘', 'SET-REF-CUR', '设置当前参考源', 'SET-REF-CUR:{tid}:{aid}:{ctag}::REF={refSource};', '[{"name":"refSource","label":"参考源","type":"select","required":true,"options":[{"value":"GPS","label":"GPS"},{"value":"BDS","label":"北斗"},{"value":"PTP","label":"PTP"},{"value":"EXT","label":"外部输入"}]}]', '设置当前使用的参考源', 2),
('TFB-RBP', '铷钟盘', 'SET-REF-DLY', '设置参考源延时', 'SET-REF-DLY:{tid}:{aid}:{ctag}::REF={refSource},DLY={delay};', '[{"name":"refSource","label":"参考源","type":"select","required":true,"options":[{"value":"GPS","label":"GPS"},{"value":"BDS","label":"北斗"},{"value":"PTP","label":"PTP"},{"value":"EXT","label":"外部输入"}]},{"name":"delay","label":"延时补偿(ns)","type":"number","required":true,"min":-999999,"max":999999}]', '设置参考源延时补偿', 3),
('TFB-RBP', '铷钟盘', 'SET-REF-PRI', '设置参考源优先级', 'SET-REF-PRI:{tid}:{aid}:{ctag}::REF={refSource},PRI={priority};', '[{"name":"refSource","label":"参考源","type":"select","required":true,"options":[{"value":"GPS","label":"GPS"},{"value":"BDS","label":"北斗"},{"value":"PTP","label":"PTP"},{"value":"EXT","label":"外部输入"}]},{"name":"priority","label":"优先级","type":"number","required":true,"min":1,"max":10}]', '设置参考源优先级', 4),
('TFB-RBP', '铷钟盘', 'SET-REF-MASK', '设置参考源屏蔽', 'SET-REF-MASK:{tid}:{aid}:{ctag}::REF={refSource},MASK={mask};', '[{"name":"refSource","label":"参考源","type":"select","required":true,"options":[{"value":"GPS","label":"GPS"},{"value":"BDS","label":"北斗"},{"value":"PTP","label":"PTP"},{"value":"EXT","label":"外部输入"}]},{"name":"mask","label":"屏蔽状态","type":"select","required":true,"options":[{"value":"Y","label":"屏蔽"},{"value":"N","label":"不屏蔽"}]}]', '设置参考源屏蔽状态', 5);

-- TFB-PTP PTP盘命令
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`) VALUES
('TFB-PTP', 'PTP盘', 'SET-PTP-IP', '设置PTP端口IP', 'SET-PTP-IP:{tid}:{aid}:{ctag}::PORT={port},IP={ip},MASK={mask},GW={gateway};', '[{"name":"port","label":"端口号","type":"number","required":true,"min":1,"max":8},{"name":"ip","label":"IP地址","type":"text","required":true,"pattern":"^\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}$"},{"name":"mask","label":"子网掩码","type":"text","required":true,"pattern":"^\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}$"},{"name":"gateway","label":"网关","type":"text","required":true,"pattern":"^\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}$"}]', '设置PTP端口网络配置', 1),
('TFB-PTP', 'PTP盘', 'SET-PTP-EN', '设置PTP使能', 'SET-PTP-EN:{tid}:{aid}:{ctag}::PORT={port},EN={enable};', '[{"name":"port","label":"端口号","type":"number","required":true,"min":1,"max":8},{"name":"enable","label":"使能状态","type":"select","required":true,"options":[{"value":"Y","label":"启用"},{"value":"N","label":"禁用"}]}]', '设置PTP端口使能状态', 2),
('TFB-PTP', 'PTP盘', 'SET-PTP-STEP', '设置步进模式', 'SET-PTP-STEP:{tid}:{aid}:{ctag}::PORT={port},STEP={stepMode};', '[{"name":"port","label":"端口号","type":"number","required":true,"min":1,"max":8},{"name":"stepMode","label":"步进模式","type":"select","required":true,"options":[{"value":"1STEP","label":"一步"},{"value":"2STEP","label":"两步"}]}]', '设置PTP时戳模式', 3),
('TFB-PTP', 'PTP盘', 'SET-PTP-PRI', '设置优先级', 'SET-PTP-PRI:{tid}:{aid}:{ctag}::PORT={port},PRI1={priority1},PRI2={priority2};', '[{"name":"port","label":"端口号","type":"number","required":true,"min":1,"max":8},{"name":"priority1","label":"优先级1","type":"number","required":true,"min":0,"max":255},{"name":"priority2","label":"优先级2","type":"number","required":true,"min":0,"max":255}]', '设置PTP优先级', 4);

-- TFB-OUT 频率盘命令
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`) VALUES
('TFB-OUT', '频率盘', 'SET-OUT-TYP', '设置输出类型', 'SET-OUT-TYP:{tid}:{aid}:{ctag}::PORT={port},TYP={outputType};', '[{"name":"port","label":"端口号","type":"number","required":true,"min":1,"max":16},{"name":"outputType","label":"输出类型","type":"select","required":true,"options":[{"value":"1PPS","label":"1PPS"},{"value":"10M","label":"10MHz"},{"value":"1M","label":"1MHz"},{"value":"2M","label":"2.048MHz"},{"value":"5M","label":"5MHz"}]}]', '设置频率输出端口类型', 1),
('TFB-OUT', '频率盘', 'SET-OUT-MOD', '设置主备模式', 'SET-OUT-MOD:{tid}:{aid}:{ctag}::MOD={mode};', '[{"name":"mode","label":"主备模式","type":"select","required":true,"options":[{"value":"M","label":"主用"},{"value":"S","label":"备用"},{"value":"AUTO","label":"自动"}]}]', '设置频率输出盘主备模式', 2);

-- TFB-NTP NTP盘命令
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`) VALUES
('TFB-NTP', 'NTP盘', 'SET-NTP-IP', '设置NTP端口IP', 'SET-NTP-IP:{tid}:{aid}:{ctag}::PORT={port},IP={ip},MASK={mask},GW={gateway};', '[{"name":"port","label":"端口号","type":"number","required":true,"min":1,"max":4},{"name":"ip","label":"IP地址","type":"text","required":true,"pattern":"^\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}$"},{"name":"mask","label":"子网掩码","type":"text","required":true,"pattern":"^\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}$"},{"name":"gateway","label":"网关","type":"text","required":true,"pattern":"^\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}\\\\.\\\\d{1,3}$"}]', '设置NTP端口网络配置', 1),
('TFB-NTP', 'NTP盘', 'SET-NTP-EN', '设置NTP使能', 'SET-NTP-EN:{tid}:{aid}:{ctag}::PORT={port},EN={enable};', '[{"name":"port","label":"端口号","type":"number","required":true,"min":1,"max":4},{"name":"enable","label":"使能状态","type":"select","required":true,"options":[{"value":"Y","label":"启用"},{"value":"N","label":"禁用"}]}]', '设置NTP端口使能状态', 2),
('TFB-NTP', 'NTP盘', 'SET-NTP-MD5', '设置MD5密钥', 'SET-NTP-MD5:{tid}:{aid}:{ctag}::KEYID={keyId},KEY={key};', '[{"name":"keyId","label":"密钥ID","type":"number","required":true,"min":1,"max":65535},{"name":"key","label":"密钥","type":"text","required":true,"maxLength":32}]', '设置NTP MD5认证密钥', 3);

-- TFB-REFIN 参考输入盘命令 (根据协议文档)
INSERT INTO `device_cmd_def` (`card_type`, `card_type_name`, `cmd_code`, `cmd_name`, `cmd_template`, `param_defs`, `description`, `sort_order`) VALUES
('TFB-REFIN', '参考输入盘', 'SET-REF-PRIO', '设置E1优先级', 'SET-REF-PRIO:{tid}:{aid}:{ctag}::{priority1},{priority2};', '[{"name":"priority1","label":"E1优先级(8位)","type":"text","required":true,"placeholder":"如:12345678"},{"name":"priority2","label":"时间优先级(8位)","type":"text","required":true,"placeholder":"如:12345678"}]', '设置8个端口的E1和时间输入优先级', 1),
('TFB-REFIN', '参考输入盘', 'SET-REF-MOD', '设置工作模式', 'SET-REF-MOD:{tid}:{aid}:{ctag}::{mode1},{port1},{mode2},{port2};', '[{"name":"mode1","label":"模式1","type":"select","required":true,"options":[{"value":"1","label":"启用"},{"value":"0","label":"禁用"}]},{"name":"port1","label":"端口1","type":"number","required":true,"min":0,"max":8},{"name":"mode2","label":"模式2","type":"select","required":true,"options":[{"value":"1","label":"启用"},{"value":"0","label":"禁用"}]},{"name":"port2","label":"端口2","type":"number","required":true,"min":0,"max":8}]', '设置参考输入工作模式', 2),
('TFB-REFIN', '参考输入盘', 'SET-REF-SA', '设置SA字节', 'SET-REF-SA:{tid}:{aid}:{ctag}::{sa};', '[{"name":"sa","label":"SA字节(8位)","type":"text","required":true,"placeholder":"如:44444444"}]', '设置8个端口的SA字节(2048kbit/s)', 3),
('TFB-REFIN', '参考输入盘', 'SET-REF-TL', '设置信号级别', 'SET-REF-TL:{tid}:{aid}:{ctag}::{tl};', '[{"name":"tl","label":"信号级别(8位)","type":"text","required":true,"placeholder":"如:11111111"}]', '设置8个端口的信号级别(2048kHz)', 4),
('TFB-REFIN', '参考输入盘', 'SET-REF-TLM', '设置TLM源', 'SET-REF-TLM:{tid}:{aid}:{ctag}::{src};', '[{"name":"src","label":"TLM源","type":"select","required":true,"options":[{"value":"0","label":"2048kbit/s"},{"value":"1","label":"其他"}]}]', '设置TLM信号源类型', 5),
('TFB-REFIN', '参考输入盘', 'SET-REF-TLB', '设置TLB级别', 'SET-REF-TLB:{tid}:{aid}:{ctag}::{tl};', '[{"name":"tl","label":"TLB级别(8位)","type":"text","required":true,"placeholder":"如:11111111"}]', '设置8个端口的TLB级别(2048kbit/s)', 6),
('TFB-REFIN', '参考输入盘', 'SET-REF-PH', '设置相位使能', 'SET-REF-PH:{tid}:{aid}:{ctag}::{en};', '[{"name":"en","label":"相位使能(8位)","type":"text","required":true,"placeholder":"如:11111111,0禁用1启用"}]', '设置8个端口的鉴相使能', 7),
('TFB-REFIN', '参考输入盘', 'SET-REF-IEN', '设置输入使能', 'SET-REF-IEN:{tid}:{aid}:{ctag}::{en};', '[{"name":"en","label":"输入使能(8位)","type":"text","required":true,"placeholder":"如:00000000,0无/1有/2=2048kHz"}]', '设置8个端口的输入使能状态', 8);
