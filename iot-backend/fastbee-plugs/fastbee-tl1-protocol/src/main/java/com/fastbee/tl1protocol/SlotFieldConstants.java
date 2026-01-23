package com.fastbee.tl1protocol;

import java.util.HashMap;
import java.util.Map;

/**
 * 槽位字段常量定义
 * 根据CJ-TF21-B600网管通信协议v1.0.0定义各盘类型的字段信息
 *
 * @author fastbee
 */
public class SlotFieldConstants {

    private SlotFieldConstants() {
    }

    // ==================== 板卡类型编码 ====================
    /** TFB-BGPS盘（卫星盘）类型编码 */
    public static final String CARD_TYPE_BGPS = "v";
    /** TFB-MCP盘（管理盘）类型编码 */
    public static final String CARD_TYPE_MCP = "N";
    /** TFB-RBP盘（锁钟/铷钟盘）类型编码 */
    public static final String CARD_TYPE_RBP = "K";
    /** TFB-PTP盘类型编码 */
    public static final String CARD_TYPE_PTP = "C";
    /** TFB-OUT盘（频率盘）类型编码 */
    public static final String CARD_TYPE_OUT = "u";
    /** TFB-PPST盘（时码盘）类型编码 */
    public static final String CARD_TYPE_PPST = "I";
    /** TFB-REFIN盘（参考输入盘）类型编码 */
    public static final String CARD_TYPE_REFIN = "S";
    /** TFB-NTP盘类型编码 */
    public static final String CARD_TYPE_NTP = "Z";
    /** TFB-PTPIN盘（PTP输入盘）类型编码 */
    public static final String CARD_TYPE_PTPIN = "s";
    /** TFB-PWRD盘（电源盘）类型编码 */
    public static final String CARD_TYPE_PWRD = "M";

    // ==================== 板卡类型名称映射 ====================
    public static final Map<String, String> CARD_TYPE_NAMES = new HashMap<>();
    static {
        CARD_TYPE_NAMES.put(CARD_TYPE_BGPS, "卫星");
        CARD_TYPE_NAMES.put(CARD_TYPE_MCP, "管理");
        CARD_TYPE_NAMES.put(CARD_TYPE_RBP, "锁钟");
        CARD_TYPE_NAMES.put(CARD_TYPE_PTP, "PTP");
        CARD_TYPE_NAMES.put(CARD_TYPE_OUT, "频率");
        CARD_TYPE_NAMES.put(CARD_TYPE_PPST, "时码");
        CARD_TYPE_NAMES.put(CARD_TYPE_REFIN, "参考输入");
        CARD_TYPE_NAMES.put(CARD_TYPE_NTP, "NTP");
        CARD_TYPE_NAMES.put(CARD_TYPE_PTPIN, "PTP输入");
        CARD_TYPE_NAMES.put(CARD_TYPE_PWRD, "电源");
    }

    // ==================== 板卡型号映射 ====================
    public static final Map<String, String> CARD_MODEL_NAMES = new HashMap<>();
    static {
        CARD_MODEL_NAMES.put(CARD_TYPE_BGPS, "TFB-BGPS");
        CARD_MODEL_NAMES.put(CARD_TYPE_MCP, "TFB-MCP");
        CARD_MODEL_NAMES.put(CARD_TYPE_RBP, "TFB-RBP");
        CARD_MODEL_NAMES.put(CARD_TYPE_PTP, "TFB-PTP");
        CARD_MODEL_NAMES.put(CARD_TYPE_OUT, "TFB-OUT");
        CARD_MODEL_NAMES.put(CARD_TYPE_PPST, "TFB-PPST");
        CARD_MODEL_NAMES.put(CARD_TYPE_REFIN, "TFB-REFIN");
        CARD_MODEL_NAMES.put(CARD_TYPE_NTP, "TFB-NTP");
        CARD_MODEL_NAMES.put(CARD_TYPE_PTPIN, "TFB-PTPIN");
        CARD_MODEL_NAMES.put(CARD_TYPE_PWRD, "TFB-PWRD");
    }

    /**
     * 获取板卡型号
     */
    public static String getCardModelName(String typeCode) {
        return CARD_MODEL_NAMES.getOrDefault(typeCode, "未知");
    }

    // ==================== TFB-BGPS盘（卫星盘）字段定义 ====================
    public static final String[][] BGPS_FIELDS = {
        // {英文字段名, 中文字段名, 字段类型, 默认单位}
        {"aid", "槽位号", "text", ""},
        {"type", "板卡类型", "text", ""},
        {"versionMcu", "MCU版本号", "text", ""},
        {"versionFpga", "FPGA版本号", "text", ""},
        {"versionCpld", "CPLD版本号", "text", ""},
        {"versionPcb", "PCB版本号", "text", ""},
        {"antennaStatus", "天馈线状态", "tag", ""},
        {"satEnable", "卫星使能", "tag", ""},
        {"positionStatus", "定位状态", "tag", ""},
        {"trackMode", "跟踪模式", "text", ""},
        {"signalDelay", "信号时延补偿", "text", "ns"},
        {"ppsDelay", "1PPS时延补偿", "text", "ns"},
        {"ppsStatus", "1PPS状态", "tag", ""},
        {"leapAlarm", "闰秒预告", "text", ""},
        {"leapSeconds", "闰秒数", "text", "秒"},
        {"satCount", "定位星数", "text", "颗"},
        {"utcYear", "UTC年", "text", ""},
        {"utcMonth", "UTC月", "text", ""},
        {"utcDay", "UTC日", "text", ""},
        {"utcTime", "UTC时间", "text", ""},
        {"latitude", "纬度", "text", ""},
        {"latitudeDir", "纬度方向", "text", ""},
        {"longitude", "经度", "text", ""},
        {"longitudeDir", "经度方向", "text", ""},
        {"altitude", "海拔高度", "text", "m"},
        {"receiverModel", "接收机型号", "text", ""},
        {"receiverVersion", "接收机版本", "text", ""},
    };

    // ==================== TFB-MCP盘（管理盘）字段定义 ====================
    public static final String[][] MCP_FIELDS = {
        {"aid", "槽位号", "text", ""},
        {"type", "板卡类型", "text", ""},
        {"versionMcu", "MCU版本号", "text", ""},
        {"versionFpga", "FPGA版本号", "text", ""},
        {"versionCpld", "CPLD版本号", "text", ""},
        {"versionPcb", "PCB版本号", "text", ""},
        {"ipv6Enable", "IPv6使能", "tag", ""},
        {"ipAddress", "IP地址", "text", ""},
        {"gateway", "网关地址", "text", ""},
        {"netmask", "子网掩码", "text", ""},
        {"dns1", "DNS服务器", "text", ""},
        {"dns2", "备用DNS", "text", ""},
        {"macAddress", "MAC地址", "text", ""},
        {"timeSource", "时间源", "text", ""},
        {"leapSeconds", "闰秒数", "text", "秒"},
        {"inputPanel", "输入面板", "text", ""},
        {"localClockLevel", "本地时钟等级", "text", ""},
        {"ssmAlarmEnable", "SSM告警使能", "tag", ""},
        {"ssmThreshold", "SSM门限", "text", ""},
        {"protocolType", "协议类型", "text", ""},
        {"datetime", "系统时间", "text", ""},
    };

    // ==================== TFB-RBP盘（锁钟/铷钟盘）字段定义 ====================
    public static final String[][] RBP_FIELDS = {
        {"aid", "槽位号", "text", ""},
        {"type", "板卡类型", "text", ""},
        {"versionMcu", "MCU版本号", "text", ""},
        {"versionFpga", "FPGA版本号", "text", ""},
        {"versionCpld", "CPLD版本号", "text", ""},
        {"versionPcb", "PCB版本号", "text", ""},
        {"currentRef", "当前参考源", "text", ""},
        {"priority", "参考源优先级", "text", ""},
        {"mask", "参考源屏蔽状态", "text", ""},
        {"leapMask", "闰秒屏蔽", "text", ""},
        {"leapSeconds", "闰秒数", "text", "秒"},
        {"leapTag", "闰秒标记", "text", ""},
        {"delay1", "参考源1时延", "text", "ns"},
        {"delay2", "参考源2时延", "text", "ns"},
        {"delay3", "参考源3时延", "text", "ns"},
        {"delay4", "参考源4时延", "text", "ns"},
        {"delay5", "参考源5时延", "text", "ns"},
        {"delay6", "参考源6时延", "text", "ns"},
        {"delay7", "参考源7时延", "text", "ns"},
        {"delay8", "参考源8时延", "text", "ns"},
        {"timeZoneDir", "时区方向", "text", ""},
        {"timeZone", "时区编码", "text", ""},
        {"clockType", "钟盘类型", "text", ""},
        {"masterSlave", "主备状态", "tag", ""},
        {"trackMode", "跟踪模式", "tag", ""},
        {"inputPanel", "输入面板", "text", ""},
        {"saPosition", "SA字节位置", "text", ""},
        {"level2mb", "2048kbit/s信号等级", "text", ""},
        {"level2048khz", "2048kHz信号等级", "text", ""},
        {"threshold1", "参考1超限阈值", "text", "ns"},
        {"threshold2", "参考2超限阈值", "text", "ns"},
        {"phase1", "参考1相位差", "text", "ns"},
        {"phase2", "参考2相位差", "text", "ns"},
        {"refMode", "参考源模式", "text", ""},
        {"levelMode", "信号等级来源", "text", ""},
        {"refLevels", "参考源SSM等级", "text", ""},
    };

    // ==================== TFB-PTP盘字段定义 ====================
    // 注意：端口信息可重复，多端口时字段名加后缀 _1, _2, ... _N
    // 例如：portNum_1, ipAddress_1, portNum_2, ipAddress_2 等
    public static final String[][] PTP_FIELDS = {
        {"aid", "槽位号", "text", ""},
        {"type", "板卡类型", "text", ""},
        {"versionMcu", "MCU版本号", "text", ""},
        {"versionFpga", "FPGA版本号", "text", ""},
        {"versionCpld", "CPLD版本号", "text", ""},
        {"versionPcb", "PCB版本号", "text", ""},
        {"portCount", "端口数量", "text", "个"},
        {"leapSeconds", "闰秒数", "text", "秒"},
        // 以下为每端口字段（单端口无后缀，多端口加 _1, _2 等后缀）
        {"portNum", "端口号", "text", ""},
        {"ipAddress", "IP地址", "text", ""},
        {"macAddress", "MAC地址", "text", ""},
        {"gateway", "网关地址", "text", ""},
        {"netmask", "子网掩码", "text", ""},
        {"dns1", "主用DNS", "text", ""},
        {"dns2", "备用DNS", "text", ""},
        {"portEnable", "端口使能", "tag", ""},
        {"delayType", "时延类型", "text", ""},
        {"multicast", "单播/多播", "text", ""},
        {"uniNego", "单播自协商", "tag", ""},
        {"encapType", "封装类型", "text", ""},
        {"stepMode", "时戳发送模式", "text", ""},
        {"syncRate", "Sync发包频率", "text", ""},
        {"announceRate", "Announce发包频率", "text", ""},
        {"delayReqRate", "DelayReq发包频率", "text", ""},
        {"pdelayReqRate", "PDelayReq发包频率", "text", ""},
        {"delayCompensation", "接口延时补偿", "text", "ns"},
        {"linkMode", "连接模式", "text", ""},
        {"outType", "输出协议类型", "text", ""},
        {"priority1", "优先级1", "text", ""},
        {"priority2", "优先级2", "text", ""},
    };

    // ==================== TFB-OUT盘（频率盘）字段定义 ====================
    public static final String[][] OUT_FIELDS = {
        {"aid", "槽位号", "text", ""},
        {"type", "板卡类型", "text", ""},
        {"versionMcu", "MCU版本号", "text", ""},
        {"versionFpga", "FPGA版本号", "text", ""},
        {"versionCpld", "CPLD版本号", "text", ""},
        {"versionPcb", "PCB版本号", "text", ""},
        {"signalLevel", "输出信号级别", "text", ""},
        {"outputType", "输出信号类型", "text", ""},
        {"outputTypeDetail1_16", "1-16路输出类型", "text", ""},
        {"outputTypeDetail17_18", "17-18路输出类型", "text", ""},
        {"workMode", "工作模式", "text", ""},
        {"outputStatus", "输出状态", "tag", ""},
    };

    // ==================== TFB-PPST盘（时码盘）字段定义 ====================
    public static final String[][] PPST_FIELDS = {
        {"aid", "槽位号", "text", ""},
        {"type", "板卡类型", "text", ""},
        {"versionMcu", "MCU版本号", "text", ""},
        {"versionFpga", "FPGA版本号", "text", ""},
        {"versionCpld", "CPLD版本号", "text", ""},
        {"versionPcb", "PCB版本号", "text", ""},
        {"outputEnable", "输出使能", "tag", ""},
    };

    // ==================== TFB-REFIN盘（参考输入盘）字段定义 ====================
    public static final String[][] REFIN_FIELDS = {
        {"aid", "槽位号", "text", ""},
        {"type", "板卡类型", "text", ""},
        {"versionMcu", "MCU版本号", "text", ""},
        {"versionFpga", "FPGA版本号", "text", ""},
        {"versionCpld", "CPLD版本号", "text", ""},
        {"versionPcb", "PCB版本号", "text", ""},
        {"e1Priority", "E1信号优先级", "text", ""},
        {"timePriority", "时间输入优先级", "text", ""},
        {"e1Mode", "E1选择模式", "text", ""},
        {"e1CurrentPort", "E1当前参考源", "text", ""},
        {"timeMode", "时间输入选择模式", "text", ""},
        {"timeCurrentPort", "时间输入当前参考源", "text", ""},
        {"e1InputType", "E1端口输入类型", "text", ""},
        {"timeInputType", "时间端口输入类型", "text", ""},
        {"saStatus", "SA字节状态", "text", ""},
        {"signalLevel", "端口信号级别", "text", ""},
        {"phaseEnable", "鉴相使能", "text", ""},
        {"phase1", "端口1鉴相值", "text", "ns"},
        {"phase2", "端口2鉴相值", "text", "ns"},
        {"phase3", "端口3鉴相值", "text", "ns"},
        {"phase4", "端口4鉴相值", "text", "ns"},
        {"phase5", "端口5鉴相值", "text", "ns"},
        {"phase6", "端口6鉴相值", "text", "ns"},
        {"phase7", "端口7鉴相值", "text", "ns"},
        {"phase8", "端口8鉴相值", "text", "ns"},
        {"ssmEnable", "SSM使能", "text", ""},
        {"levelSource", "信号级别来源", "text", ""},
    };

    // ==================== TFB-NTP盘字段定义 ====================
    public static final String[][] NTP_FIELDS = {
        {"aid", "槽位号", "text", ""},
        {"type", "板卡类型", "text", ""},
        {"versionMcu", "MCU版本号", "text", ""},
        {"versionFpga", "FPGA版本号", "text", ""},
        {"versionCpld", "CPLD版本号", "text", ""},
        {"versionPcb", "PCB版本号", "text", ""},
        {"broadcastEnable", "广播使能", "tag", ""},
        {"broadcastInterval", "广播间隔", "text", "秒"},
        {"md5Enable", "MD5验证使能", "tag", ""},
        {"portEnable", "端口使能", "text", ""},
        {"ipAddress", "IP地址", "text", ""},
        {"gateway", "网关地址", "text", ""},
        {"netmask", "子网掩码", "text", ""},
    };

    // ==================== TFB-PTPIN盘（PTP输入盘）字段定义 ====================
    public static final String[][] PTPIN_FIELDS = {
        {"aid", "槽位号", "text", ""},
        {"type", "板卡类型", "text", ""},
        {"versionMcu", "MCU版本号", "text", ""},
        {"versionFpga", "FPGA版本号", "text", ""},
        {"versionCpld", "CPLD版本号", "text", ""},
        {"versionPcb", "PCB版本号", "text", ""},
        {"ipAddress", "IP地址", "text", ""},
        {"gateway", "网关地址", "text", ""},
        {"netmask", "子网掩码", "text", ""},
        {"portMode", "端口工作模式", "text", ""},
    };

    // ==================== TFB-PWRD盘（电源盘）字段定义 ====================
    public static final String[][] PWRD_FIELDS = {
        {"aid", "槽位号", "text", ""},
        {"type", "板卡类型", "text", ""},
        {"versionMcu", "MCU版本号", "text", ""},
        {"versionFpga", "FPGA版本号", "text", ""},
        {"versionCpld", "CPLD版本号", "text", ""},
        {"versionPcb", "PCB版本号", "text", ""},
        {"powerStatus", "电源状态", "tag", ""},
    };

    // ==================== 状态值映射 ====================

    /** 天馈线状态映射 */
    public static final Map<String, String> ANTENNA_STATUS_MAP = new HashMap<>();
    static {
        ANTENNA_STATUS_MAP.put("0", "正常");
        ANTENNA_STATUS_MAP.put("1", "短路");
        ANTENNA_STATUS_MAP.put("2", "开路");
    }

    /** 使能状态映射 */
    public static final Map<String, String> ENABLE_STATUS_MAP = new HashMap<>();
    static {
        ENABLE_STATUS_MAP.put("0", "禁用");
        ENABLE_STATUS_MAP.put("1", "启用");
    }

    /** 定位状态映射 */
    public static final Map<String, String> POSITION_STATUS_MAP = new HashMap<>();
    static {
        POSITION_STATUS_MAP.put("POST", "定位");
        POSITION_STATUS_MAP.put("HOLD", "保持");
    }

    /** 跟踪模式映射 */
    public static final Map<String, String> TRACK_MODE_MAP = new HashMap<>();
    static {
        TRACK_MODE_MAP.put("GPS", "GPS");
        TRACK_MODE_MAP.put("BD", "北斗");
        TRACK_MODE_MAP.put("GLO", "GLONASS");
        TRACK_MODE_MAP.put("GAL", "Galileo");
        TRACK_MODE_MAP.put("MIX", "混合模式");
        TRACK_MODE_MAP.put("GMIX", "GPS优先混合");
        TRACK_MODE_MAP.put("BMIX", "北斗优先混合");
    }

    /** 1PPS状态映射 */
    public static final Map<String, String> PPS_STATUS_MAP = new HashMap<>();
    static {
        PPS_STATUS_MAP.put("1", "正常");
        PPS_STATUS_MAP.put("2", "异常");
        PPS_STATUS_MAP.put("3", "不可用");
        PPS_STATUS_MAP.put("4", "未知");
    }

    /** 闰秒预告映射 */
    public static final Map<String, String> LEAP_ALARM_MAP = new HashMap<>();
    static {
        LEAP_ALARM_MAP.put("00", "无闰秒预告");
        LEAP_ALARM_MAP.put("01", "正闰秒预告");
        LEAP_ALARM_MAP.put("02", "负闰秒预告");
    }

    /** 主备状态映射 */
    public static final Map<String, String> MASTER_SLAVE_MAP = new HashMap<>();
    static {
        MASTER_SLAVE_MAP.put("MAIN", "主用");
        MASTER_SLAVE_MAP.put("STBY", "备用");
    }

    /** 锁钟跟踪模式映射 */
    public static final Map<String, String> RBP_TRACK_MODE_MAP = new HashMap<>();
    static {
        RBP_TRACK_MODE_MAP.put("TRCK", "跟踪");
        RBP_TRACK_MODE_MAP.put("HOLD", "保持");
        RBP_TRACK_MODE_MAP.put("FATR", "快捕");
        RBP_TRACK_MODE_MAP.put("TEST", "判源");
        RBP_TRACK_MODE_MAP.put("FREE", "自由运行");
    }

    /** 参考源名称映射 */
    public static final Map<String, String> REF_SOURCE_MAP = new HashMap<>();
    static {
        REF_SOURCE_MAP.put("1", "卫星盘-3时间输入");
        REF_SOURCE_MAP.put("2", "卫星盘-4时间输入");
        REF_SOURCE_MAP.put("3", "地面参考-1时间输入");
        REF_SOURCE_MAP.put("4", "地面参考-2时间输入");
        REF_SOURCE_MAP.put("5", "钟盘2048kHz输入");
        REF_SOURCE_MAP.put("6", "钟盘2048kbit/s输入");
        REF_SOURCE_MAP.put("7", "地面参考-1频率输入");
        REF_SOURCE_MAP.put("8", "地面参考-2频率输入");
        REF_SOURCE_MAP.put("F", "无参考源");
        REF_SOURCE_MAP.put("0", "自动倒换");
    }

    /** 信号等级映射 */
    /** 信号级别映射 (a-g为8位字符串格式，02/04/08/0B/0F/00为16进制格式) */
    public static final Map<String, String> SIGNAL_LEVEL_MAP = new HashMap<>();
    static {
        SIGNAL_LEVEL_MAP.put("a", "G.811时钟");
        SIGNAL_LEVEL_MAP.put("b", "G.812转接局时钟");
        SIGNAL_LEVEL_MAP.put("c", "G.812本地时钟");
        SIGNAL_LEVEL_MAP.put("d", "同步设备定时源");
        SIGNAL_LEVEL_MAP.put("e", "不应用作同步");
        SIGNAL_LEVEL_MAP.put("f", "质量情况未知");
        SIGNAL_LEVEL_MAP.put("g", "默认值");
        SIGNAL_LEVEL_MAP.put("02", "G.811时钟");
        SIGNAL_LEVEL_MAP.put("04", "G.812转接局时钟");
        SIGNAL_LEVEL_MAP.put("08", "G.812本地时钟");
        SIGNAL_LEVEL_MAP.put("0B", "同步设备定时源");
        SIGNAL_LEVEL_MAP.put("0F", "不应用作同步");
        SIGNAL_LEVEL_MAP.put("00", "质量情况未知");
    }

    /** 协议类型映射 */
    public static final Map<String, String> PROTOCOL_TYPE_MAP = new HashMap<>();
    static {
        PROTOCOL_TYPE_MAP.put("0", "移动规范");
        PROTOCOL_TYPE_MAP.put("1", "联通标准");
        PROTOCOL_TYPE_MAP.put("2", "工信部标准");
    }

    /** 时间源映射 */
    public static final Map<String, String> TIME_SOURCE_MAP = new HashMap<>();
    static {
        TIME_SOURCE_MAP.put("0", "主铷钟盘");
        TIME_SOURCE_MAP.put("1", "网管设置");
    }

    /** 时区编码映射 (ASCII字符: @=0x40, A=0x41, ..., L=0x4c) */
    public static final Map<String, String> TIMEZONE_MAP = new HashMap<>();
    static {
        TIMEZONE_MAP.put("@", "UTC时间");
        TIMEZONE_MAP.put("A", "时区1");
        TIMEZONE_MAP.put("B", "时区2");
        TIMEZONE_MAP.put("C", "时区3");
        TIMEZONE_MAP.put("D", "时区4");
        TIMEZONE_MAP.put("E", "时区5");
        TIMEZONE_MAP.put("F", "时区6");
        TIMEZONE_MAP.put("G", "时区7");
        TIMEZONE_MAP.put("H", "时区8");
        TIMEZONE_MAP.put("I", "时区9");
        TIMEZONE_MAP.put("J", "时区10");
        TIMEZONE_MAP.put("K", "时区11");
        TIMEZONE_MAP.put("L", "时区12");
    }

    /** SA字节状态映射 (8位字符串，每个字符对应一个参考源的SA状态) */
    public static final Map<String, String> SA_MAP = new HashMap<>();
    static {
        SA_MAP.put("A", "sa8");
        SA_MAP.put("B", "sa7");
        SA_MAP.put("C", "sa6");
        SA_MAP.put("D", "sa5");
        SA_MAP.put("E", "sa4");
        SA_MAP.put("@", "默认值");
    }

    /** PPST盘1PPS状态映射 */
    public static final Map<String, String> PPST_PPS_STATUS_MAP = new HashMap<>();
    static {
        PPST_PPS_STATUS_MAP.put("1", "正常");
        PPST_PPS_STATUS_MAP.put("2", "原子钟保持");
        PPST_PPS_STATUS_MAP.put("3", "不可用");
        PPST_PPS_STATUS_MAP.put("4", "高稳晶振保持");
    }

    /** PPST盘时钟源类型映射 */
    public static final Map<String, String> PPST_SOURCE_TYPE_MAP = new HashMap<>();
    static {
        PPST_SOURCE_TYPE_MAP.put("1", "北斗");
        PPST_SOURCE_TYPE_MAP.put("2", "GPS");
        PPST_SOURCE_TYPE_MAP.put("3", "PTP");
        PPST_SOURCE_TYPE_MAP.put("4", "1PPS+TOD");
    }

    /** OUT盘工作模式映射 */
    public static final Map<String, String> OUT_WORK_MODE_MAP = new HashMap<>();
    static {
        OUT_WORK_MODE_MAP.put("0", "普通模式");
        OUT_WORK_MODE_MAP.put("1", "主备模式");
    }

    /** OUT盘输出状态映射 */
    public static final Map<String, String> OUT_STATUS_MAP = new HashMap<>();
    static {
        OUT_STATUS_MAP.put("0", "主用");
        OUT_STATUS_MAP.put("1", "备用");
        OUT_STATUS_MAP.put("2", "普通模式");
    }

    /** REFIN盘选择模式映射 */
    public static final Map<String, String> REFIN_MODE_MAP = new HashMap<>();
    static {
        REFIN_MODE_MAP.put("0", "自由模式");
        REFIN_MODE_MAP.put("1", "强制模式");
    }

    /** REFIN盘信号级别来源映射 */
    public static final Map<String, String> REFIN_LEVEL_SOURCE_MAP = new HashMap<>();
    static {
        REFIN_LEVEL_SOURCE_MAP.put("0", "码流获取");
        REFIN_LEVEL_SOURCE_MAP.put("1", "网管预设");
    }

    /** PTPIN盘授时状态映射 */
    public static final Map<String, String> PTPIN_STATUS_MAP = new HashMap<>();
    static {
        PTPIN_STATUS_MAP.put("00", "正常");
        PTPIN_STATUS_MAP.put("01", "原子钟保持");
        PTPIN_STATUS_MAP.put("02", "不可用");
        PTPIN_STATUS_MAP.put("03", "高稳晶振保持");
        PTPIN_STATUS_MAP.put("04", "传输承载设备保持");
    }

    /**
     * 获取板卡类型名称
     */
    public static String getCardTypeName(String typeCode) {
        return CARD_TYPE_NAMES.getOrDefault(typeCode, "未知");
    }

    /**
     * 获取映射值，带默认值
     */
    public static String getMappedValue(Map<String, String> map, String key, String defaultValue) {
        if (key == null || key.isEmpty()) {
            return defaultValue;
        }
        return map.getOrDefault(key, defaultValue);
    }

    /**
     * 获取标签类型（用于前端显示）
     */
    public static String getTagType(String status) {
        if (status == null) {
            return "info";
        }
        switch (status.toLowerCase()) {
            case "正常":
            case "启用":
            case "主用":
            case "定位":
            case "跟踪":
                return "success";
            case "告警":
            case "异常":
            case "保持":
                return "warning";
            case "故障":
            case "短路":
            case "开路":
            case "不可用":
                return "danger";
            case "禁用":
            case "备用":
                return "info";
            default:
                return "info";
        }
    }
}
