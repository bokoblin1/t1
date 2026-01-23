package com.fastbee.tl1protocol;

import com.fastbee.tl1protocol.model.NtpKeyInfo;
import com.fastbee.tl1protocol.model.NtpPortInfo;
import com.fastbee.tl1protocol.model.OutPortInfo;
import com.fastbee.tl1protocol.model.PtpPortInfo;
import com.fastbee.tl1protocol.model.RbpRefSourceInfo;
import com.fastbee.tl1protocol.model.RefInPortInfo;
import com.fastbee.tl1protocol.model.SatelliteInfo;
import com.fastbee.tl1protocol.model.SlotFieldInfo;
import com.fastbee.tl1protocol.model.SlotInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static com.fastbee.tl1protocol.SlotFieldConstants.*;

/**
 * TL1协议槽位数据解析器
 * 根据CJ-TF21-B600网管通信协议v1.0.0解析各盘类型的详细数据
 *
 * @author fastbee
 */
@Slf4j
@Component
public class TL1SlotParser {

    /**
     * 解析槽位详细数据（自动识别板卡类型）
     *
     * @param data 原始数据，格式如: c,v,V01.01,V01.00,,V1.0,1,1,POST,BD,...
     * @return 解析后的槽位信息
     */
    public SlotInfo parseSlotData(String data) {
        if (data == null || data.isEmpty()) {
            return null;
        }

        String[] parts = data.split(",");
        if (parts.length < 2) {
            log.warn("槽位数据格式不完整: {}", data);
            return null;
        }

        String slotCode = parts[0].trim();
        String typeCode = parts[1].trim();

        // 根据板卡类型调用对应的解析方法
        // switch (typeCode.toLowerCase()) {
        switch (typeCode) {
            case "v": // TFB-BGPS卫星盘
                return parseBGPSSlot(parts);
            case "N": // TFB-MCP管理盘
                return parseMCPSlot(parts);
            case "K": // TFB-RBP锁钟盘
                return parseRBPSlot(parts);
            case "C": // TFB-PTP盘
                return parsePTPSlot(parts);
            case "u": // TFB-OUT频率盘
                return parseOUTSlot(parts);
            case "I": // TFB-PPST时码盘
                return parsePPSTSlot(parts);
            case "S": // TFB-REFIN参考输入盘
                return parseREFINSlot(parts);
            case "Z": // TFB-NTP盘
                return parseNTPSlot(parts);
            case "s": // TFB-PTPIN盘
                return parsePTPINSlot(parts);
            case "M": // TFB-PWRD电源盘
                return parsePWRDSlot(parts);
            default:
                log.warn("未知板卡类型: {}", typeCode);
                return parseGenericSlot(parts);
        }
    }

    /**
     * 解析TFB-BGPS盘（卫星盘）数据
     * 格式: aid,type,versionMCU,versionFPGA,versionCPLD,versionPCB,sta,en,pos_sta,acmode,
     *       delay,pps_delay,ppssta,leap-alm,leap,qq-fix,YYYY,MM,DD,hhmmss.ss,
     *       ddmm.mmmmm,ns,dddmm.mmmmm,we,saaaaa.aa,tttttttttt,vvvv[,sat,qq,[pp,cnr,h,angle]*]+
     */
    public SlotInfo parseBGPSSlot(String[] parts) {
        SlotInfo slot = new SlotInfo();
        slot.setSlotCode(getValueSafe(parts, 0));
        slot.setCardTypeCode(getValueSafe(parts, 1));
        slot.setCardModel(getCardModelName(getValueSafe(parts, 1)));
        slot.setCardTypeName("卫星");
        slot.setStatus("normal");

        // 基础版本信息
        slot.addField("versionMcu", "MCU版本号", getValueSafe(parts, 2));
        slot.addField("versionFpga", "FPGA版本号", getValueSafe(parts, 3));
        slot.addField("versionCpld", "CPLD版本号", getValueSafe(parts, 4));
        slot.addField("versionPcb", "PCB版本号", getValueSafe(parts, 5));

        // 天馈线状态
        String antennaStatus = getValueSafe(parts, 6);
        String antennaStatusText = getMappedValue(ANTENNA_STATUS_MAP, antennaStatus, antennaStatus);
        slot.addTagField("antennaStatus", "天馈线状态", antennaStatusText, antennaStatus, getTagType(antennaStatusText));

        // 卫星使能
        String satEnable = getValueSafe(parts, 7);
        String satEnableText = getMappedValue(ENABLE_STATUS_MAP, satEnable, satEnable);
        slot.addTagField("satEnable", "卫星使能", satEnableText, satEnable, getTagType(satEnableText));

        // 定位状态
        String posStatus = getValueSafe(parts, 8);
        String posStatusText = getMappedValue(POSITION_STATUS_MAP, posStatus, posStatus);
        slot.addTagField("positionStatus", "卫星定位状态", posStatusText, posStatus, getTagType(posStatusText));

        // 跟踪模式
        String trackMode = getValueSafe(parts, 9);
        String trackModeText = getMappedValue(TRACK_MODE_MAP, trackMode, trackMode);
        slot.addField("trackMode", "卫星跟踪模式", trackModeText, trackMode, true);

        // 时延补偿
        // slot.addField("signalDelay", "信号时延补偿", getValueSafe(parts, 10), "ns");
        // slot.addField("ppsDelay", "1PPS时延补偿", getValueSafe(parts, 11), "ns");

        // 1PPS状态
        String ppsStatus = getValueSafe(parts, 10);
        String ppsStatusText = getMappedValue(PPS_STATUS_MAP, ppsStatus, ppsStatus);
        slot.addTagField("ppsStatus", "1PPS状态", ppsStatusText, ppsStatus, getTagType(ppsStatusText));

        // 闰秒信息
        String leapAlarm = getValueSafe(parts, 11);
        String leapAlarmText = getMappedValue(LEAP_ALARM_MAP, leapAlarm, leapAlarm);
        slot.addField("leapAlarm", "闰秒预告", leapAlarmText, leapAlarm, true);
        slot.addField("leapSeconds", "闰秒数", getValueSafe(parts, 12), "秒");

        // 定位信息
        slot.addField("satCount", "定位星数", getValueSafe(parts, 13), "颗");

        // UTC时间
        String utcYear = getValueSafe(parts, 14);
        String utcMonth = getValueSafe(parts, 15);
        String utcDay = getValueSafe(parts, 16);
        String utcTime = getValueSafe(parts, 17);
        String utcDateTime = String.format("%s-%s-%s %s", utcYear, utcMonth, utcDay, utcTime);
        slot.addField("utcTime", "UTC时间", utcDateTime);

        // 经纬度
        String latitude = getValueSafe(parts, 18);
        String latDir = getValueSafe(parts, 19);
        String latitudeText = formatCoordinate(latitude, latDir, true);
        slot.addField("latitude", "纬度", latitudeText);

        String longitude = getValueSafe(parts, 20);
        String lonDir = getValueSafe(parts, 21);
        String longitudeText = formatCoordinate(longitude, lonDir, false);
        slot.addField("longitude", "经度", longitudeText);

        // 海拔
        slot.addField("altitude", "海拔高度", getValueSafe(parts, 22), "m");

        // 接收机信息
        slot.addField("receiverModel", "接收机型号", getValueSafe(parts, 23));
        slot.addField("receiverVersion", "接收机版本", getValueSafe(parts, 24));

        // 可见卫星信息（如果有）
        // 格式: [,sat,qq,[pp,cnr,h,angle]*]+
        // sat: 卫星类型(GPS/BD/GLO/GAL等)
        // qq: 该类型卫星数量
        // pp: 卫星号, cnr: 载噪比, h: 可用状态(0/1), angle: 仰角
        int totalVisibleSatCount = 0; // 可见卫星总数
        if (parts.length > 25) {
            StringBuilder satInfo = new StringBuilder();
            int satIndex = 25;
            int globalIndex = 1; // 全局卫星序号（从1开始）

            while (satIndex < parts.length) {
                String satType = getValueSafe(parts, satIndex);
                String satCountStr = getValueSafe(parts, satIndex + 1);
                if (satType.isEmpty() || satCountStr.isEmpty()) {
                    break;
                }

                String satTypeName = getMappedValue(TRACK_MODE_MAP, satType, satType);
                if (satInfo.length() > 0) {
                    satInfo.append(", ");
                }
                satInfo.append(satTypeName).append(": ").append(satCountStr).append("颗");

                // 解析卫星详细信息
                satIndex += 2;
                try {
                    int satCount = Integer.parseInt(satCountStr);
                    totalVisibleSatCount += satCount; // 累计可见卫星数
                    for (int i = 0; i < satCount && satIndex + 3 < parts.length; i++) {
                        String satelliteId = getValueSafe(parts, satIndex);
                        String cnrStr = getValueSafe(parts, satIndex + 1);
                        String availableStr = getValueSafe(parts, satIndex + 2);
                        String elevationStr = getValueSafe(parts, satIndex + 3);

                        SatelliteInfo satellite = new SatelliteInfo();
                        satellite.setIndex(globalIndex++);
                        satellite.setSatelliteId(satelliteId);
                        satellite.setSatelliteType(satType);
                        satellite.setSatelliteTypeName(satTypeName);

                        // 解析载噪比
                        try {
                            satellite.setCnr(Integer.parseInt(cnrStr));
                        } catch (NumberFormatException e) {
                            satellite.setCnr(0);
                        }

                        // 解析可用状态
                        try {
                            satellite.setAvailable(Integer.parseInt(availableStr));
                        } catch (NumberFormatException e) {
                            satellite.setAvailable(0);
                        }

                        // 解析仰角
                        try {
                            satellite.setElevation(Integer.parseInt(elevationStr));
                        } catch (NumberFormatException e) {
                            satellite.setElevation(0);
                        }

                        slot.addSatellite(satellite);
                        satIndex += 4;
                    }
                } catch (NumberFormatException e) {
                    log.warn("解析卫星数量失败: {}", satCountStr);
                    break;
                }
            }
            if (satInfo.length() > 0) {
                slot.addField("visibleSats", "可见卫星", satInfo.toString());
            }
        }

        // 设置简要参数（用于槽位图显示）
        String satTypeName = getMappedValue(TRACK_MODE_MAP, trackMode, trackMode);
        String paramSummary = String.format("卫星时间 [[%s]]; %s卫星数 [[%d]];", utcDateTime, satTypeName, totalVisibleSatCount);
        slot.setParams(paramSummary);

        return slot;
    }

    /**
     * 解析TFB-MCP盘（管理盘）数据
     */
    public SlotInfo parseMCPSlot(String[] parts) {
        SlotInfo slot = new SlotInfo();
        slot.setSlotCode(getValueSafe(parts, 0));
        slot.setCardTypeCode(getValueSafe(parts, 1));
        slot.setCardModel(getCardModelName(getValueSafe(parts, 1)));
        slot.setCardTypeName("管理");
        slot.setSpan(3);
        slot.setStatus("normal");

        // 基础版本信息
        slot.addField("versionMcu", "MCU版本号", getValueSafe(parts, 2));
        slot.addField("versionFpga", "FPGA版本号", getValueSafe(parts, 3));
        slot.addField("versionCpld", "CPLD版本号", getValueSafe(parts, 4));
        slot.addField("versionPcb", "PCB版本号", getValueSafe(parts, 5));

        // IPv6使能
        String ipv6Enable = getValueSafe(parts, 6);
        String ipv6EnableText = getMappedValue(ENABLE_STATUS_MAP, ipv6Enable, ipv6Enable);
        slot.addTagField("ipv6Enable", "IPv6使能", ipv6EnableText, ipv6Enable, getTagType(ipv6EnableText));

        // 网络信息
        slot.addField("ipAddress", "IP地址", getValueSafe(parts, 7));
        slot.addField("gateway", "网关地址", getValueSafe(parts, 8));
        slot.addField("netmask", "子网掩码", getValueSafe(parts, 9));
        slot.addField("dns1", "DNS服务器", getValueSafe(parts, 10));
        slot.addField("dns2", "备用DNS", getValueSafe(parts, 11));
        slot.addField("macAddress", "MAC地址", getValueSafe(parts, 12));

        // 时间源
        String timeSource = getValueSafe(parts, 13);
        String timeSourceText = getMappedValue(TIME_SOURCE_MAP, timeSource, timeSource);
        slot.addField("timeSource", "时间源", timeSourceText, timeSource, true);

        // 闰秒数
        slot.addField("leapSeconds", "闰秒数", getValueSafe(parts, 14), "秒");

        // 输入面板
        String inputPanel = getValueSafe(parts, 15);
        String inputPanelText = "0".equals(inputPanel) ? "前面板" : "后面板";
        slot.addField("inputPanel", "输入面板", inputPanelText, inputPanel, true);

        // 本地时钟等级
        String clockLevel = getValueSafe(parts, 16);
        String clockLevelText = getMappedValue(SIGNAL_LEVEL_MAP, clockLevel, clockLevel);
        slot.addField("localClockLevel", "本地时钟等级", clockLevelText, clockLevel, true);

        // SSM告警
        String ssmEnable = getValueSafe(parts, 17);
        String ssmEnableText = getMappedValue(ENABLE_STATUS_MAP, ssmEnable, ssmEnable);
        slot.addTagField("ssmAlarmEnable", "SSM告警使能", ssmEnableText, ssmEnable, getTagType(ssmEnableText));

        // SSM门限
        String ssmThreshold = getValueSafe(parts, 18);
        String ssmThresholdText = getMappedValue(SIGNAL_LEVEL_MAP, ssmThreshold, ssmThreshold);
        slot.addField("ssmThreshold", "SSM门限", ssmThresholdText, ssmThreshold, true);

        // // 协议类型
        // String protocolType = getValueSafe(parts, 19);
        // String protocolTypeText = getMappedValue(PROTOCOL_TYPE_MAP, protocolType, protocolType);
        // slot.addField("protocolType", "协议类型", protocolTypeText);

        // // 系统时间
        // slot.addField("datetime", "系统时间", getValueSafe(parts, 20));

        // 设置简要参数
        String paramSummary = String.format("ip地址 [[%s]]; 网关地址 [[%s]];",
                getValueSafe(parts, 7), getValueSafe(parts, 8));
        slot.setParams(paramSummary);

        return slot;
    }

    /**
     * 解析TFB-RBP盘（锁钟/铷钟盘）数据
     */
    public SlotInfo parseRBPSlot(String[] parts) {
        SlotInfo slot = new SlotInfo();
        slot.setSlotCode(getValueSafe(parts, 0));
        slot.setCardTypeCode(getValueSafe(parts, 1));
        slot.setCardModel(getCardModelName(getValueSafe(parts, 1)));
        slot.setCardTypeName("铷钟");
        slot.setSpan(3);
        slot.setStatus("normal");

        // 基础版本信息
        slot.addField("versionMcu", "MCU版本号", getValueSafe(parts, 2));
        slot.addField("versionFpga", "FPGA版本号", getValueSafe(parts, 3));
        slot.addField("versionCpld", "CPLD版本号", getValueSafe(parts, 4));
        slot.addField("versionPcb", "PCB版本号", getValueSafe(parts, 5));

        // 当前参考源
        String currentRef = getValueSafe(parts, 6);
        String currentRefText = getMappedValue(REF_SOURCE_MAP, currentRef, "参考源" + currentRef);
        slot.addField("currentRef", "当前参考源", currentRefText, currentRef, true);

        // 闰秒相关
        String leapMask = getValueSafe(parts, 9);
        slot.addField("leapMask", "闰秒屏蔽", leapMask);
        slot.addField("leapSeconds", "闰秒数", getValueSafe(parts, 10), "秒");
        String leapTag = getValueSafe(parts, 11);
        String leapTagText = "0".equals(leapTag) ? "无闰秒" : ("1".equals(leapTag) ? "正闰秒" : "负闰秒");
        slot.addField("leapTag", "闰秒标记", leapTagText);

        // 时区
        String tzDir = getValueSafe(parts, 20);
        String tzDirText = "0".equals(tzDir) ? "东" : "西";
        slot.addField("timeZoneDir", "时区方向", tzDirText, tzDir, true);
        String tzCode = getValueSafe(parts, 21);
        String tzCodeText = getMappedValue(TIMEZONE_MAP, tzCode, tzCode);
        slot.addField("timeZone", "时区编码", tzCodeText, tzCode, true);

        // 钟盘类型
        slot.addField("clockType", "钟盘类型", getValueSafe(parts, 22));

        // 主备状态
        String masterSlave = getValueSafe(parts, 23);
        String masterSlaveText = getMappedValue(MASTER_SLAVE_MAP, masterSlave, masterSlave);
        slot.addTagField("masterSlave", "主备状态", masterSlaveText, masterSlave, getTagType(masterSlaveText));

        // 跟踪模式
        String trackMode = getValueSafe(parts, 24);
        String trackModeText = getMappedValue(RBP_TRACK_MODE_MAP, trackMode, trackMode);
        slot.addTagField("trackMode", "跟踪模式", trackModeText, trackMode, getTagType(trackModeText));

        // 输入面板
        String inputPanel = getValueSafe(parts, 25);
        String inputPanelText = "0".equals(inputPanel) ? "前面板" : "后面板";
        slot.addField("inputPanel", "输入面板", inputPanelText, inputPanel, true);

        // SA字节位置（单字节: @-E）
        String sa = getValueSafe(parts, 26);
        String saText = getMappedValue(SA_MAP, sa, sa);
        slot.addField("saPosition", "当前SA", saText, sa, true);

        // 信号等级（单字节: a-g）
        String level2mb = getValueSafe(parts, 27);
        String level2mbText = getMappedValue(SIGNAL_LEVEL_MAP, level2mb, level2mb);
        slot.addField("level2mb", "2048kbit/s当前端口信号级别", level2mbText, level2mb, true);

        String level2048khz = getValueSafe(parts, 28);
        String level2048khzText = getMappedValue(SIGNAL_LEVEL_MAP, level2048khz, level2048khz);
        slot.addField("level2048khz", "2048kHz当前端口信号预设级别", level2048khzText, level2048khz, true);

        // 超限阈值
        slot.addField("threshold1", "地面参考-1性能超限告警阀值", getValueSafe(parts, 29), "ns");
        slot.addField("threshold2", "地面参考-2性能超限告警阀值", getValueSafe(parts, 30), "ns");

        // 相位差
        slot.addField("phase1", "地面参考-1性能值", getValueSafe(parts, 31), "ns");
        slot.addField("phase2", "地面参考-2性能值", getValueSafe(parts, 32), "ns");

        // 参考源模式
        String refMode = getValueSafe(parts, 33);
        String refModeText = "0".equals(refMode) ? "自动选源" : "强制选源";
        slot.addField("refMode", "选择参考源模式", refModeText, refMode, true);

        // 信号等级来源
        String levelMode = getValueSafe(parts, 34);
        String levelModeText = "0".equals(levelMode) ? "码流获取" : "网管预设";
        slot.addField("levelMode", "获取信号级别来源", levelModeText, levelMode, true);

        // 获取用于表格的数据
        String priority = getValueSafe(parts, 7);      // 参考源优先级（8位）
        String mask = getValueSafe(parts, 8);          // 参考源屏蔽状态（8位）
        String refLevels = getValueSafe(parts, 35);    // 参考源SSM等级（8位）

        // 创建8个参考源信息对象
        for (int i = 0; i < 8; i++) {
            RbpRefSourceInfo refSource = new RbpRefSourceInfo(i + 1);

            // 参考源名称
            String refName = getMappedValue(REF_SOURCE_MAP, String.valueOf(i + 1), "参考源" + (i + 1));
            refSource.setName(refName);

            // 优先级 - 在priority字符串中查找该参考源编号的位置
            // priority字符串表示按优先级排序的参考源列表，如"31245678"表示：
            // 优先级1是INP-3，优先级2是INP-1，优先级3是INP-2，...
            char refChar = (char) ('0' + (i + 1));  // 参考源编号字符：'1' 到 '8'
            int pos = priority.indexOf(refChar);
            if (pos >= 0) {
                refSource.setPriority(String.valueOf(pos + 1));  // 位置+1就是优先级值
            } else {
                // 该参考源不在优先级列表中（对应位置可能是'0'表示不设置）
                refSource.setPriority("不设置");
            }

            // 屏蔽状态 (0=不屏蔽, 1=屏蔽)
            if (mask.length() > i) {
                char c = mask.charAt(i);
                refSource.setMaskStatus(c == '0' ? "不屏蔽" : "屏蔽");
                refSource.setMaskStatusRaw(String.valueOf(c));
            } else {
                refSource.setMaskStatus("-");
            }

            // 时延补偿 (parts[12-19])
            String delay = getValueSafe(parts, 12 + i);
            refSource.setDelay(delay.isEmpty() ? "-" : delay + " ns");

            // 闰秒屏蔽 (仅前5个参考源有闰秒屏蔽设置)
            if (i < 5 && leapMask.length() > i) {
                char c = leapMask.charAt(i);
                refSource.setLeapMask(c == '0' ? "不屏蔽" : "屏蔽");
                refSource.setLeapMaskRaw(String.valueOf(c));
            } else {
                refSource.setLeapMask("-");
            }

            // SSM等级
            if (refLevels.length() > i) {
                String levelChar = String.valueOf(refLevels.charAt(i));
                refSource.setSsmLevel(getMappedValue(SIGNAL_LEVEL_MAP, levelChar, levelChar));
                refSource.setSsmLevelRaw(levelChar);
            } else {
                refSource.setSsmLevel("-");
            }

            slot.addRbpRefSource(refSource);
        }

        // 设置简要参数
        String paramSummary = String.format("当前参考源 [[%s]]; 主备状态 [[%s]]; 跟踪模式 [[%s]];",
                currentRefText, masterSlaveText, trackModeText);
        slot.setParams(paramSummary);

        return slot;
    }

    /**
     * 解析TFB-PTP盘数据
     * 格式: aid,type,[versionMCU],[versionFPGA],[versionCPLD],[versionPCB]
     *       [,num,ip,mac,gateway,netmask,dns1,dns2,enable,delaytype,multicast,
     *       uninego,enp,step,sync,announce,delayreq,pdelayreq,delaycom,
     *       linkmode,outtype,[prio1,prio2]]*,leapnum
     * 注意：端口信息块可重复多次（最多8个端口），第7到倒数第2个参数
     * 端口详细信息存储在ports列表中，供前端表格显示
     */
    public SlotInfo parsePTPSlot(String[] parts) {
        SlotInfo slot = new SlotInfo();
        slot.setSlotCode(getValueSafe(parts, 0));
        slot.setCardTypeCode(getValueSafe(parts, 1));
        slot.setCardModel(getCardModelName(getValueSafe(parts, 1)));
        slot.setCardTypeName("PTP");
        slot.setStatus("normal");

        // 基础版本信息
        slot.addField("versionMcu", "MCU版本号", getValueSafe(parts, 2));
        slot.addField("versionFpga", "FPGA版本号", getValueSafe(parts, 3));
        slot.addField("versionCpld", "CPLD版本号", getValueSafe(parts, 4));
        slot.addField("versionPcb", "PCB版本号", getValueSafe(parts, 5));

        // 闰秒数总是最后一个字段
        int leapIndex = parts.length - 1;
        slot.addField("leapSeconds", "闰秒数", getValueSafe(parts, leapIndex), "秒");

        // 判断是否有端口信息（第7到倒数第2个参数）
        // 无端口信息时：parts.length = 7 (6个基础字段 + 1个闰秒数)
        // 有端口信息时：parts.length > 7
        // 端口信息字段数 = parts.length - 7
        int portDataLength = parts.length - 7;

        if (portDataLength > 0) {
            // 动态检测端口块大小：通过找第二个端口的起始位置（值为"2"的num字段）
            // 端口块可能是20、21或22个字段
            int portBlockSize = detectPortBlockSize(parts, 6, portDataLength);
            boolean hasPriority = portBlockSize > 20;

            int portCount = portDataLength / portBlockSize;
            slot.addField("portCount", "端口数量", String.valueOf(portCount), "个");

            // 用于简要参数
            String firstPortIp = "";
            String firstOutType = "";

            // 循环解析每个端口信息块，端口详细信息只存储在PtpPortInfo对象中
            for (int p = 0; p < portCount; p++) {
                int baseIndex = 6 + p * portBlockSize;

                // 创建端口信息对象
                PtpPortInfo portInfo = new PtpPortInfo();
                portInfo.setIndex(p + 1);

                // 端口号
                String portNum = getValueSafe(parts, baseIndex);
                portInfo.setPortNum(portNum);

                // 网络信息（需要进行地址转换）
                String ipRaw = getValueSafe(parts, baseIndex + 1);
                String ip = string8ToIP(ipRaw);
                portInfo.setIpAddress(ip);
                portInfo.setIpAddressRaw(ipRaw);
                if (p == 0) firstPortIp = ip;

                // MAC地址转换（12位编码 -> XX:XX:XX:XX:XX:XX）
                String macRaw = getValueSafe(parts, baseIndex + 2);
                portInfo.setMacAddress(string12ToMAC(macRaw));
                portInfo.setMacAddressRaw(macRaw);

                // 网关、子网掩码、DNS转换（8位编码 -> IP地址格式）
                String gatewayRaw = getValueSafe(parts, baseIndex + 3);
                String netmaskRaw = getValueSafe(parts, baseIndex + 4);
                portInfo.setGateway(string8ToIP(gatewayRaw));
                portInfo.setGatewayRaw(gatewayRaw);
                portInfo.setNetmask(string8ToIP(netmaskRaw));
                portInfo.setNetmaskRaw(netmaskRaw);
                portInfo.setDns1(string8ToIP(getValueSafe(parts, baseIndex + 5)));
                portInfo.setDns2(string8ToIP(getValueSafe(parts, baseIndex + 6)));

                // 端口使能
                String portEnable = getValueSafe(parts, baseIndex + 7);
                String portEnableText = getMappedValue(ENABLE_STATUS_MAP, portEnable, portEnable);
                portInfo.setPortEnable(portEnableText);
                portInfo.setPortEnableRaw(portEnable);

                // 时延类型 0:P2P 1:E2E
                String delayType = getValueSafe(parts, baseIndex + 8);
                String delayTypeText = "0".equals(delayType) ? "P2P" : ("1".equals(delayType) ? "E2E" : delayType);
                portInfo.setDelayType(delayTypeText);
                portInfo.setDelayTypeRaw(delayType);

                // 单播多播类型 0:单播 1:组播
                String multicast = getValueSafe(parts, baseIndex + 9);
                String multicastText = "0".equals(multicast) ? "单播" : ("1".equals(multicast) ? "组播" : multicast);
                portInfo.setMulticast(multicastText);
                portInfo.setMulticastRaw(multicast);

                // 单播自协商使能
                String uniNego = getValueSafe(parts, baseIndex + 10);
                String uniNegoText = getMappedValue(ENABLE_STATUS_MAP, uniNego, uniNego);
                portInfo.setUniNego(uniNegoText);
                portInfo.setUniNegoRaw(uniNego);

                // 封装类型 0:二层 1:三层
                String encapType = getValueSafe(parts, baseIndex + 11);
                String encapTypeText = "0".equals(encapType) ? "二层" : ("1".equals(encapType) ? "三层" : encapType);
                portInfo.setEncapType(encapTypeText);
                portInfo.setEncapTypeRaw(encapType);

                // 时戳发送模式 0:one step 1:two step
                String stepMode = getValueSafe(parts, baseIndex + 12);
                String stepModeText = "0".equals(stepMode) ? "One Step" : ("1".equals(stepMode) ? "Two Step" : stepMode);
                portInfo.setStepMode(stepModeText);
                portInfo.setStepModeRaw(stepMode);

                // 发包频率
                portInfo.setSyncRate(getValueSafe(parts, baseIndex + 13));
                portInfo.setAnnounceRate(getValueSafe(parts, baseIndex + 14));
                portInfo.setDelayReqRate(getValueSafe(parts, baseIndex + 15));

                // 根据端口块大小确定后续字段的偏移
                // 21字段块：缺少pdelayReqRate，delayCompensation在偏移16
                // 22字段块：pdelayReqRate在偏移16，delayCompensation在偏移17
                int delayCompOffset, linkModeOffset, outTypeOffset, prio1Offset, prio2Offset;
                if (portBlockSize == 21) {
                    // 21字段块：无pdelayReqRate
                    delayCompOffset = 16;
                    linkModeOffset = 17;
                    outTypeOffset = 18;
                    prio1Offset = 19;
                    prio2Offset = 20;
                } else {
                    // 22字段块（或其他）：有pdelayReqRate
                    portInfo.setPdelayReqRate(getValueSafe(parts, baseIndex + 16));
                    delayCompOffset = 17;
                    linkModeOffset = 18;
                    outTypeOffset = 19;
                    prio1Offset = 20;
                    prio2Offset = 21;
                }

                // 接口延时补偿
                portInfo.setDelayCompensation(getValueSafe(parts, baseIndex + delayCompOffset));

                // 连接状态 0:自适应 1:GE
                String linkMode = getValueSafe(parts, baseIndex + linkModeOffset);
                String linkModeText = "0".equals(linkMode) ? "自适应" : ("1".equals(linkMode) ? "GE" : linkMode);
                portInfo.setLinkMode(linkModeText);
                portInfo.setLinkModeRaw(linkMode);

                // 输出协议类型 0:PTP 1:NTP
                String outType = getValueSafe(parts, baseIndex + outTypeOffset);
                String outTypeText = "0".equals(outType) ? "PTP" : ("1".equals(outType) ? "NTP" : outType);
                portInfo.setOutType(outTypeText);
                portInfo.setOutTypeRaw(outType);
                if (p == 0) firstOutType = outTypeText;

                // 优先级（可选）
                if (hasPriority) {
                    String prio1 = getValueSafe(parts, baseIndex + prio1Offset);
                    if (!prio1.isEmpty()) {
                        portInfo.setPriority1(prio1);
                    }
                    String prio2 = getValueSafe(parts, baseIndex + prio2Offset);
                    if (!prio2.isEmpty()) {
                        portInfo.setPriority2(prio2);
                    }
                }

                // 添加端口信息到列表
                slot.addPort(portInfo);
            }

            // 设置简要参数
            String paramSummary = String.format("端口数 [[%d]];", portCount);
            slot.setParams(paramSummary);
        } else {
            // 无端口信息时的简要参数
            slot.setParams("");
        }

        return slot;
    }

    /**
     * 解析TFB-OUT盘（频率盘）数据
     * 格式: aid,type,[version-MCU],[version-FPGA],[version-CPLD],[version-PCB],level,out-type,mode,out-sta
     */
    public SlotInfo parseOUTSlot(String[] parts) {
        SlotInfo slot = new SlotInfo();
        slot.setSlotCode(getValueSafe(parts, 0));
        slot.setCardTypeCode(getValueSafe(parts, 1));
        slot.setCardModel(getCardModelName(getValueSafe(parts, 1)));
        slot.setCardTypeName("频率");
        slot.setStatus("normal");

        // 基础版本信息
        slot.addField("versionMcu", "MCU版本号", getValueSafe(parts, 2));
        slot.addField("versionFpga", "FPGA版本号", getValueSafe(parts, 3));
        slot.addField("versionCpld", "CPLD版本号", getValueSafe(parts, 4));
        slot.addField("versionPcb", "PCB版本号", getValueSafe(parts, 5));

        // 输出信号级别 (00|02|04|08|0B|0F)
        String level = getValueSafe(parts, 6);
        String levelText = getMappedValue(SIGNAL_LEVEL_MAP, level, level);
        slot.addField("signalLevel", "输出信号级别", levelText, level, true);

        // 输出信号类型 (xxxxxxxxxxxxxxxxyy: 1～18路)
        // 前16位x: 0=2.048MHz, 1=2.048Mbit/s, 2=无输出
        // 后2位y: 0=1MHz, 1=5MHz, 2=10MHz, 3=无输出
        String outType = getValueSafe(parts, 7);

        // 解析输出类型为端口列表
        if (outType.length() >= 18) {
            // 解析1-16路 (2.048MHz/2.048Mbit/s/无输出)
            for (int i = 0; i < 16 && i < outType.length(); i++) {
                OutPortInfo portInfo = new OutPortInfo(i + 1);
                char c = outType.charAt(i);
                portInfo.setOutputTypeCode(String.valueOf(c));
                String typeText;
                switch (c) {
                    case '0': typeText = "2.048MHz"; break;
                    case '1': typeText = "2.048Mbit/s"; break;
                    case '2': typeText = "无输出"; break;
                    default: typeText = String.valueOf(c);
                }
                portInfo.setOutputType(typeText);
                slot.addOutPort(portInfo);
            }
            // 解析17-18路 (1MHz/5MHz/10MHz/无输出)
            for (int i = 16; i < 18 && i < outType.length(); i++) {
                OutPortInfo portInfo = new OutPortInfo(i + 1);
                char c = outType.charAt(i);
                portInfo.setOutputTypeCode(String.valueOf(c));
                String typeText;
                switch (c) {
                    case '0': typeText = "1MHz"; break;
                    case '1': typeText = "5MHz"; break;
                    case '2': typeText = "10MHz"; break;
                    case '3': typeText = "无输出"; break;
                    default: typeText = String.valueOf(c);
                }
                portInfo.setOutputType(typeText);
                slot.addOutPort(portInfo);
            }
        }

        // 主备模式 (0=普通模式, 1=主备模式)
        String mode = getValueSafe(parts, 8);
        String modeText = getMappedValue(OUT_WORK_MODE_MAP, mode, mode);
        slot.addField("workMode", "工作模式", modeText, mode, true);

        // 输出主备状态 (0=主用, 1=备用)
        // 当工作模式为普通模式时，不显示主备状态
        String outSta = getValueSafe(parts, 9);
        String outStaText = getMappedValue(OUT_STATUS_MAP, outSta, outSta);

        // 设置简要参数：普通模式只显示"输出 普通"，主备模式显示主备状态
        String paramSummary;
        if ("0".equals(mode)) {
            // 普通模式
            paramSummary = "输出 [[普通]];";
        } else {
            // 主备模式，显示主备状态
            slot.addTagField("outputStatus", "输出状态", outStaText, outSta, getTagType(outStaText));
            paramSummary = String.format("输出 [[%s]];", outStaText);
        }
        slot.setParams(paramSummary);

        return slot;
    }

    /**
     * 解析TFB-PPST盘（时码盘/TP16盘）数据
     * 格式: aid,type,[version-MCU],[version-FPGA],[version-CPLD],[version-PCB],ppssta,sourcetype,en,leapnum
     */
    public SlotInfo parsePPSTSlot(String[] parts) {
        SlotInfo slot = new SlotInfo();
        slot.setSlotCode(getValueSafe(parts, 0));
        slot.setCardTypeCode(getValueSafe(parts, 1));
        slot.setCardModel(getCardModelName(getValueSafe(parts, 1)));
        slot.setCardTypeName("时码");
        slot.setStatus("normal");

        // 基础版本信息
        slot.addField("versionMcu", "MCU版本号", getValueSafe(parts, 2));
        slot.addField("versionFpga", "FPGA版本号", getValueSafe(parts, 3));
        slot.addField("versionCpld", "CPLD版本号", getValueSafe(parts, 4));
        slot.addField("versionPcb", "PCB版本号", getValueSafe(parts, 5));

        // 1PPS状态 (1=正常, 2=原子钟保持, 3=不可用, 4=高稳晶振保持)
        String ppsStatus = getValueSafe(parts, 6);
        String ppsStatusText = getMappedValue(PPST_PPS_STATUS_MAP, ppsStatus, ppsStatus);
        slot.addTagField("ppsStatus", "1PPS状态", ppsStatusText, ppsStatus, getTagType(ppsStatusText));

        // 时钟源类型 (1=北斗, 2=GPS, 3=PTP, 4=1PPS+TOD)
        String sourceType = getValueSafe(parts, 7);
        String sourceTypeText = getMappedValue(PPST_SOURCE_TYPE_MAP, sourceType, sourceType);
        slot.addField("sourceType", "时钟源类型", sourceTypeText, sourceType, true);

        // 1-8路输出使能 (xxxxxxxx, 0=正常输出, 1=无输出)
        String outputEnable = getValueSafe(parts, 8);
        slot.addField("outputEnable", "输出使能", outputEnable);
        // 解析各路输出状态
        if (outputEnable.length() == 8) {
            StringBuilder enableDetail = new StringBuilder();
            int enabledCount = 0;
            for (int i = 0; i < 8; i++) {
                char c = outputEnable.charAt(i);
                if (c == '0') {
                    enabledCount++;
                    if (enableDetail.length() > 0) enableDetail.append(",");
                    enableDetail.append(i + 1);
                }
            }
            slot.addField("outputEnableDetail", "正常输出路数", enabledCount + "路 (" + enableDetail + ")");
        }

        // 闰秒数
        slot.addField("leapSeconds", "闰秒数", getValueSafe(parts, 9), "秒");

        // 设置简要参数
        String paramSummary = String.format("1PPS状态 [[%s]]; 时钟源 [[%s]];", ppsStatusText, sourceTypeText);
        slot.setParams(paramSummary);

        return slot;
    }

    /**
     * 解析TFB-REFIN盘（参考输入盘）数据
     * 格式: aid,type,[version-MCU],[version-FPGA],[version-CPLD],[version-PCB],
     *       priority1,priority2,mode1,port1,mode2,port2,typ1,typ2,sa,tl,en,
     *       ph1,ph2,ph3,ph4,ph5,ph6,ph7,ph8,ssm_en,tlm
     */
    public SlotInfo parseREFINSlot(String[] parts) {
        SlotInfo slot = new SlotInfo();
        slot.setSlotCode(getValueSafe(parts, 0));
        slot.setCardTypeCode(getValueSafe(parts, 1));
        slot.setCardModel(getCardModelName(getValueSafe(parts, 1)));
        slot.setCardTypeName("参考输入");
        slot.setStatus("normal");

        // 基础版本信息
        slot.addField("versionMcu", "MCU版本号", getValueSafe(parts, 2));
        slot.addField("versionFpga", "FPGA版本号", getValueSafe(parts, 3));
        slot.addField("versionCpld", "CPLD版本号", getValueSafe(parts, 4));
        slot.addField("versionPcb", "PCB版本号", getValueSafe(parts, 5));

        // E1信号选择模式 (0=自由模式, 1=强制模式)
        String e1Mode = getValueSafe(parts, 8);
        String e1ModeText = getMappedValue(REFIN_MODE_MAP, e1Mode, e1Mode);
        slot.addField("e1Mode", "E1选择模式", e1ModeText, e1Mode, true);

        // E1当前选择的参考源 (0-8, 0=无参考源可用)
        String e1CurrentPort = getValueSafe(parts, 9);
        String e1CurrentPortText = "0".equals(e1CurrentPort) ? "无参考源可用" : "端口" + e1CurrentPort;
        slot.addField("e1CurrentPort", "E1当前参考源", e1CurrentPortText, e1CurrentPort, true);

        // 时间输入信号选择模式
        String timeMode = getValueSafe(parts, 10);
        String timeModeText = getMappedValue(REFIN_MODE_MAP, timeMode, timeMode);
        slot.addField("timeMode", "时间输入选择模式", timeModeText, timeMode, true);

        // 时间输入当前选择的参考源 (0-8, 0=无参考源可用)
        String timeCurrentPort = getValueSafe(parts, 11);
        String timeCurrentPortText = "0".equals(timeCurrentPort) ? "无参考源可用" : "端口" + timeCurrentPort;
        slot.addField("timeCurrentPort", "时间输入当前参考源", timeCurrentPortText, timeCurrentPort, true);

        // 获取8字节字符串数据
        String e1Priority = getValueSafe(parts, 6);      // E1信号优先级
        String timePriority = getValueSafe(parts, 7);    // 时间输入优先级
        String e1Type = getValueSafe(parts, 12);         // E1端口输入类型
        String timeType = getValueSafe(parts, 13);       // 时间端口输入类型
        String saStatus = getValueSafe(parts, 14);       // SA字节状态
        String signalLevel = getValueSafe(parts, 15);    // 信号级别
        String phaseEnable = getValueSafe(parts, 16);    // 鉴相使能
        String ssmEnable = getValueSafe(parts, 25);      // SSM使能

        // 创建8个端口信息对象
        for (int i = 0; i < 8; i++) {
            RefInPortInfo portInfo = new RefInPortInfo(i + 1);

            // E1信号优先级 (0不设置, 1最高, 8最低)
            if (e1Priority.length() > i) {
                String prio = String.valueOf(e1Priority.charAt(i));
                portInfo.setE1Priority("0".equals(prio) ? "不设置" : prio);
            }

            // 时间输入优先级
            if (timePriority.length() > i) {
                String prio = String.valueOf(timePriority.charAt(i));
                portInfo.setTimePriority("0".equals(prio) ? "不设置" : prio);
            }

            // E1端口输入类型 (0=无输入, 1=2048kbit/s, 2=2048kHz)
            if (e1Type.length() > i) {
                char c = e1Type.charAt(i);
                portInfo.setE1InputTypeRaw(String.valueOf(c));
                String typeText;
                switch (c) {
                    case '0': typeText = "无输入"; break;
                    case '1': typeText = "2048kbit/s"; break;
                    case '2': typeText = "2048kHz"; break;
                    default: typeText = String.valueOf(c);
                }
                portInfo.setE1InputType(typeText);
            }

            // 时间端口输入类型 (0=无输入, 1=有输入)
            if (timeType.length() > i) {
                char c = timeType.charAt(i);
                portInfo.setTimeInputTypeRaw(String.valueOf(c));
                portInfo.setTimeInputType(c == '0' ? "无输入" : "有输入");
            }

            // SA字节状态
            if (saStatus.length() > i) {
                String saChar = String.valueOf(saStatus.charAt(i));
                portInfo.setSaStatusRaw(saChar);
                portInfo.setSaStatus(getMappedValue(SA_MAP, saChar, saChar));
            }

            // 信号级别
            if (signalLevel.length() > i) {
                String levelChar = String.valueOf(signalLevel.charAt(i));
                portInfo.setSignalLevelRaw(levelChar);
                portInfo.setSignalLevel(getMappedValue(SIGNAL_LEVEL_MAP, levelChar, levelChar));
            }

            // 鉴相使能 (0=关断, 1=打开)
            if (phaseEnable.length() > i) {
                char c = phaseEnable.charAt(i);
                portInfo.setPhaseEnableRaw(String.valueOf(c));
                portInfo.setPhaseEnable(c == '0' ? "关断" : "打开");
            }

            // 鉴相值 (parts[17-24])
            String phaseValue = getValueSafe(parts, 17 + i);
            portInfo.setPhaseValue(phaseValue.isEmpty() ? "-" : phaseValue + " ns");

            // SSM使能 (0=关断, 1=打开, 2=默认)
            if (ssmEnable.length() > i) {
                char c = ssmEnable.charAt(i);
                portInfo.setSsmEnableRaw(String.valueOf(c));
                String ssmText;
                switch (c) {
                    case '0': ssmText = "关断"; break;
                    case '1': ssmText = "打开"; break;
                    case '2': ssmText = "默认"; break;
                    default: ssmText = String.valueOf(c);
                }
                portInfo.setSsmEnable(ssmText);
            }

            slot.addRefInPort(portInfo);
        }

        // 设置简要参数
        String paramSummary = String.format("E1模式 [[%s]]; 时间输入模式 [[%s]];",
                e1ModeText, timeModeText);
        slot.setParams(paramSummary);

        return slot;
    }

    /**
     * 解析TFB-NTP盘数据
     * 格式: aid,type,[version-MCU],[version-FPGA],[version-CPLD],[version-PCB],
     *       bcast_en,interval,tpv_en,md5_en,leapsecond,mcu_type,
     *       portEn,PortStatus,[port,mac,ipv6en,ip,netgateway,netmask]+,[keyid,md5key]+
     */
    public SlotInfo parseNTPSlot(String[] parts) {
        SlotInfo slot = new SlotInfo();
        slot.setSlotCode(getValueSafe(parts, 0));
        slot.setCardTypeCode(getValueSafe(parts, 1));
        slot.setCardModel(getCardModelName(getValueSafe(parts, 1)));
        slot.setCardTypeName("NTP");
        slot.setStatus("normal");

        // 基础版本信息
        slot.addField("versionMcu", "MCU版本号", getValueSafe(parts, 2));
        slot.addField("versionFpga", "FPGA版本号", getValueSafe(parts, 3));
        slot.addField("versionCpld", "CPLD版本号", getValueSafe(parts, 4));
        slot.addField("versionPcb", "PCB版本号", getValueSafe(parts, 5));

        // 广播使能 (0=关闭, 1=打开)
        String broadcastEnable = getValueSafe(parts, 6);
        String broadcastEnableText = "0".equals(broadcastEnable) ? "关闭广播" : "开启广播";
        slot.addTagField("broadcastEnable", "广播使能", broadcastEnableText, broadcastEnable, getTagType(broadcastEnableText));

        // 广播间隔 (64-1024秒)
        slot.addField("broadcastInterval", "广播间隔", getValueSafe(parts, 7), "秒");

        // NTP版本使能
        slot.addField("ntpVersionEnable", "NTP版本使能", getValueSafe(parts, 8));

        // MD5验证使能 (0=关闭, 1=打开)
        String md5Enable = getValueSafe(parts, 9);
        String md5EnableText = "0".equals(md5Enable) ? "关闭" : "开启";
        slot.addTagField("md5Enable", "MD5验证", md5EnableText, md5Enable, getTagType(md5EnableText));

        // 闰秒数
        slot.addField("leapSecond", "闰秒数", getValueSafe(parts, 10));

        // 处理器类型 (8=ARM A8)
        String mcuType = getValueSafe(parts, 11);
        String mcuTypeText = "8".equals(mcuType) ? "ARM A8" : mcuType;
        slot.addField("mcuType", "处理器类型", mcuTypeText, mcuType, true);

        // 端口使能状态 (4字节) - 转换为二进制字符串用于提取各端口状态
        String portEnableRaw = getValueSafe(parts, 12);
        String portEnableBits = s4Tostat_1swap2(portEnableRaw, 12);

        // 端口物理状态 (1=Link Up, 0=Link Down) - 转换为二进制字符串
        String portStatusRaw = getValueSafe(parts, 13);
        String portStatusBits = s4Tostat_1swap2(portStatusRaw, 12);

        // 端口信息 (重复字段: port,mac,ip,netgateway,netmask)
        // 从索引14开始，每5个字段为一组端口信息
        int portStartIndex = 14;
        int portFieldCount = 5;
        int portNum = 1;

        // 最多解析12个端口
        while (portStartIndex + portFieldCount <= parts.length && portNum <= 12) {
            String portNo = getValueSafe(parts, portStartIndex);
            if (portNo.isEmpty()) break;

            String macRaw = getValueSafe(parts, portStartIndex + 1);
            String ipRaw = getValueSafe(parts, portStartIndex + 2);
            String gatewayRaw = getValueSafe(parts, portStartIndex + 3);
            String netmaskRaw = getValueSafe(parts, portStartIndex + 4);

            // 使用转换方法转换地址格式
            String mac = string12ToMAC(macRaw);
            String ip = string8ToIP(ipRaw);
            String gateway = string8ToIP(gatewayRaw);
            String netmask = string8ToIP(netmaskRaw);

            // 创建NTP端口信息对象
            NtpPortInfo portInfo = new NtpPortInfo(portNum);
            portInfo.setPortNo(portNo);
            portInfo.setMacAddress(mac);
            portInfo.setMacAddressRaw(macRaw);
            portInfo.setIpAddress(ip);
            portInfo.setIpAddressRaw(ipRaw);
            portInfo.setGateway(gateway);
            portInfo.setGatewayRaw(gatewayRaw);
            portInfo.setNetmask(netmask);
            portInfo.setNetmaskRaw(netmaskRaw);

            // 从二进制字符串中提取端口使能状态 (1=启用, 0=禁用)
            if (portEnableBits.length() >= portNum) {
                char enableBit = portEnableBits.charAt(portNum - 1);
                portInfo.setPortEnable(enableBit == '1' ? "启用" : "禁用");
                portInfo.setPortEnableRaw(String.valueOf(enableBit));
            } else {
                portInfo.setPortEnable("-");
            }

            // 从二进制字符串中提取物理连接状态 (1=Link Up, 0=Link Down)
            if (portStatusBits.length() >= portNum) {
                char statusBit = portStatusBits.charAt(portNum - 1);
                portInfo.setLinkStatus(statusBit == '1' ? "Link Up" : "Link Down");
                portInfo.setLinkStatusRaw(String.valueOf(statusBit));
            } else {
                portInfo.setLinkStatus("-");
            }

            slot.addNtpPort(portInfo);

            portStartIndex += portFieldCount;
            portNum++;
        }

        // MD5密钥信息 (4组: keyid,md5key)
        // keyid: 4字节十进制数字符串，md5key: 16字节密钥
        int keyStartIndex = portStartIndex;
        for (int i = 1; i <= 4; i++) {
            String keyId = getValueSafe(parts, keyStartIndex);
            String md5Key = getValueSafe(parts, keyStartIndex + 1);

            // 创建NTP密钥信息对象
            NtpKeyInfo keyInfo = new NtpKeyInfo(i);
            keyInfo.setKeyId(keyId.isEmpty() ? "-" : keyId);
            keyInfo.setMd5Key(md5Key.isEmpty() ? "-" : md5Key);
            slot.addNtpKey(keyInfo);

            keyStartIndex += 2;
        }

        // 设置简要参数
        String paramSummary = String.format("广播使能 [[%s]]; 广播间隔 [[%s]]; MD5验证使能 [[%s]];",
                broadcastEnableText, getValueSafe(parts, 7), md5EnableText);
        slot.setParams(paramSummary);

        return slot;
    }

    /**
     * 解析TFB-PTPIN盘（PTP输入盘）数据
     * 格式: aid,type,[version-MCU],[version-FPGA],[version-CPLD],[version-PCB],
     *       num,ip,gateway,netmask,delaytype,multicast,uninego,enp,step,
     *       delayreq,pdelayreq,[status],leapnum
     */
    public SlotInfo parsePTPINSlot(String[] parts) {
        SlotInfo slot = new SlotInfo();
        slot.setSlotCode(getValueSafe(parts, 0));
        slot.setCardTypeCode(getValueSafe(parts, 1));
        slot.setCardModel(getCardModelName(getValueSafe(parts, 1)));
        slot.setCardTypeName("PTP输入");
        slot.setStatus("normal");

        // 基础版本信息
        slot.addField("versionMcu", "MCU版本号", getValueSafe(parts, 2));
        slot.addField("versionFpga", "FPGA版本号", getValueSafe(parts, 3));
        slot.addField("versionCpld", "CPLD版本号", getValueSafe(parts, 4));
        slot.addField("versionPcb", "PCB版本号", getValueSafe(parts, 5));

        // 端口号
        slot.addField("portNum", "端口号", getValueSafe(parts, 6));

        // 网络信息（8位编码转IP地址格式）
        String ip = string8ToIP(getValueSafe(parts, 7));
        slot.addField("ipAddress", "IP地址", ip);
        slot.addField("gateway", "网关地址", string8ToIP(getValueSafe(parts, 8)));
        slot.addField("netmask", "子网掩码", string8ToIP(getValueSafe(parts, 9)));

        // 时延类型 0:P2P 1:E2E
        String delayType = getValueSafe(parts, 10);
        String delayTypeText = "0".equals(delayType) ? "P2P" : ("1".equals(delayType) ? "E2E" : delayType);
        slot.addField("delayType", "时延类型", delayTypeText, delayType, true);

        // 单播多播类型 0:单播 1:组播
        String multicast = getValueSafe(parts, 11);
        String multicastText = "0".equals(multicast) ? "单播" : ("1".equals(multicast) ? "组播" : multicast);
        slot.addField("multicast", "单播多播类型", multicastText, multicast, true);

        // 单播自协商使能 0:disable 1:enable
        String uniNego = getValueSafe(parts, 12);
        String uniNegoText = getMappedValue(ENABLE_STATUS_MAP, uniNego, uniNego);
        slot.addTagField("uniNego", "单播自协商使能", uniNegoText, uniNego, getTagType(uniNegoText));

        // 封装类型 0:二层 1:三层
        String encapType = getValueSafe(parts, 13);
        String encapTypeText = "0".equals(encapType) ? "二层" : ("1".equals(encapType) ? "三层" : encapType);
        slot.addField("encapType", "封装类型", encapTypeText, encapType, true);

        // 时戳发送模式 0:one step 1:two step
        String stepMode = getValueSafe(parts, 14);
        String stepModeText = "0".equals(stepMode) ? "One Step" : ("1".equals(stepMode) ? "Two Step" : stepMode);
        slot.addField("stepMode", "时戳发送模式", stepModeText, stepMode, true);

        // 发包频率
        slot.addField("delayReqRate", "DelayReq发包频率", getValueSafe(parts, 15));
        slot.addField("pdelayReqRate", "PDelayReq发包频率", getValueSafe(parts, 16));

        // 授时状态 (取前2字节作为key)
        String status = getValueSafe(parts, 17);
        String statusKey = status.length() >= 2 ? status.substring(0, 2) : status;
        String statusText = getMappedValue(PTPIN_STATUS_MAP, statusKey, status);
        slot.addTagField("ptpStatus", "授时状态", statusText, status, getTagType(statusText));

        // 闰秒数
        slot.addField("leapSeconds", "闰秒数", getValueSafe(parts, 18), "秒");

        // 设置简要参数
        String paramSummary = String.format("IP [[%s]]; 时延类型 [[%s]]; 状态 [[%s]];",
                ip, delayTypeText, statusText);
        slot.setParams(paramSummary);

        return slot;
    }

    /**
     * 解析TFB-PWRD盘（电源盘）数据
     */
    public SlotInfo parsePWRDSlot(String[] parts) {
        SlotInfo slot = new SlotInfo();
        slot.setSlotCode(getValueSafe(parts, 0));
        slot.setCardTypeCode(getValueSafe(parts, 1));
        slot.setCardModel(getCardModelName(getValueSafe(parts, 1)));
        slot.setCardTypeName("电源");
        slot.setStatus("normal");

        slot.setParams("");

        return slot;
    }

    /**
     * 解析通用槽位数据（未知类型）
     */
    public SlotInfo parseGenericSlot(String[] parts) {
        SlotInfo slot = new SlotInfo();
        slot.setSlotCode(getValueSafe(parts, 0));
        slot.setCardTypeCode(getValueSafe(parts, 1));
        slot.setCardModel(getCardModelName(getValueSafe(parts, 1)));
        slot.setCardTypeName(getCardTypeName(getValueSafe(parts, 1)));
        slot.setStatus("normal");

        // 基础版本信息
        slot.addField("versionMcu", "MCU版本号", getValueSafe(parts, 2));
        slot.addField("versionFpga", "FPGA版本号", getValueSafe(parts, 3));
        slot.addField("versionCpld", "CPLD版本号", getValueSafe(parts, 4));
        slot.addField("versionPcb", "PCB版本号", getValueSafe(parts, 5));

        // 其他数据作为通用字段
        for (int i = 6; i < parts.length; i++) {
            String value = parts[i].trim();
            if (!value.isEmpty()) {
                slot.addField("field" + (i - 5), "字段" + (i - 5), value);
            }
        }

        return slot;
    }

    /**
     * 批量解析多个槽位数据
     *
     * @param multiSlotData 多个槽位数据，用冒号分隔
     * @return 槽位信息列表
     */
    public List<SlotInfo> parseAllSlotData(String multiSlotData) {
        List<SlotInfo> slots = new ArrayList<>();
        if (multiSlotData == null || multiSlotData.isEmpty()) {
            return slots;
        }

        String[] slotDataArray = multiSlotData.split(":");
        for (String slotData : slotDataArray) {
            if (!slotData.trim().isEmpty()) {
                SlotInfo slot = parseSlotData(slotData.trim());
                if (slot != null) {
                    slots.add(slot);
                }
            }
        }
        return slots;
    }

    // ==================== 辅助方法 ====================

    /**
     * 动态检测PTP端口块大小
     * 通过查找第二个端口的起始位置（值为"2"的num字段）来确定端口块大小
     *
     * @param parts 数据数组
     * @param startIndex 第一个端口的起始索引
     * @param portDataLength 端口数据总长度
     * @return 端口块大小
     */
    private int detectPortBlockSize(String[] parts, int startIndex, int portDataLength) {
        // 优先尝试找第二个端口的起始位置
        // 第二个端口的num值应该是"2"
        for (int i = startIndex + 19; i < startIndex + 25 && i < parts.length - 1; i++) {
            String value = getValueSafe(parts, i);
            if ("2".equals(value)) {
                int blockSize = i - startIndex;
                // 验证：检查该块大小是否能整除端口数据长度
                if (portDataLength % blockSize == 0) {
                    // log.debug("检测到PTP端口块大小: {}", blockSize);
                    return blockSize;
                }
            }
        }

        // 如果找不到第二个端口，尝试常见的块大小：21、22、20
        int[] commonSizes = {21, 22, 20};
        for (int size : commonSizes) {
            if (portDataLength % size == 0) {
                // log.debug("使用默认PTP端口块大小: {}", size);
                return size;
            }
        }

        // 无法确定，按单端口处理
        log.warn("PTP端口数据长度异常: {}, 无法确定端口数量，按单端口处理", portDataLength);
        return portDataLength;
    }

    /**
     * 安全获取数组值
     */
    private String getValueSafe(String[] parts, int index) {
        if (parts == null || index < 0 || index >= parts.length) {
            return "";
        }
        String value = parts[index];
        return value == null ? "" : value.trim();
    }

    /**
     * ASCII字符转16进制字符串
     * 例如: '@' -> "40", 'A' -> "41"
     * @param c ASCII字符
     * @return 16进制字符串（2位，大写）
     */
    private String asciiToHex(char c) {
        return String.format("%02X", (int) c);
    }

    /**
     * ASCII字符串转16进制字符串
     * 例如: "@A" -> "4041"
     * @param str ASCII字符串
     * @return 16进制字符串
     */
    private String asciiToHex(String str) {
        if (str == null || str.isEmpty()) {
            return "";
        }
        StringBuilder hex = new StringBuilder();
        for (char c : str.toCharArray()) {
            hex.append(String.format("%02X", (int) c));
        }
        return hex.toString();
    }

    /**
     * 格式化经纬度坐标
     */
    private String formatCoordinate(String coord, String direction, boolean isLatitude) {
        if (coord == null || coord.isEmpty()) {
            return "";
        }
        try {
            // 格式: ddmm.mmmmm 或 dddmm.mmmmm
            double value = Double.parseDouble(coord);
            int degrees = (int) (value / 100);
            double minutes = value % 100;
            String dirText = "";
            if (direction != null) {
                if (isLatitude) {
                    dirText = "N".equalsIgnoreCase(direction) ? "北纬" : "南纬";
                } else {
                    dirText = "E".equalsIgnoreCase(direction) ? "东经" : "西经";
                }
            }
            return String.format("%s %d°%.4f'", dirText, degrees, minutes);
        } catch (NumberFormatException e) {
            return coord + " " + (direction != null ? direction : "");
        }
    }

    // ==================== 地址转换方法 ====================

    /**
     * int转byte（取最低字节）
     */
    private static byte intToByte(int value) {
        byte[] src = new byte[4];
        src[0] = (byte) (value >> 24 & 0xFF);
        src[1] = (byte) (value >> 16 & 0xFF);
        src[2] = (byte) (value >> 8 & 0xFF);
        src[3] = (byte) (value & 0xFF);
        return src[3];
    }

    /**
     * 字节位移提取（用于地址解码）
     */
    private static byte byteMoveL4(byte b) {
        return intToByte((b << 4 & 0xF0) >> 4);
    }

    /**
     * 8位编码字符串转IP地址
     * 例如: "JLABAE@C" -> "10.161.14.3"
     */
    public static String string8ToIP(String value) {
        if (value == null || value.length() != 8) {
            return value;
        }
        try {
            byte[] dst = new byte[8];
            byte[] out = new byte[4];
            dst[0] = byteMoveL4((byte) value.charAt(0));
            dst[1] = byteMoveL4((byte) value.charAt(1));
            dst[2] = byteMoveL4((byte) value.charAt(2));
            dst[3] = byteMoveL4((byte) value.charAt(3));
            dst[4] = byteMoveL4((byte) value.charAt(4));
            dst[5] = byteMoveL4((byte) value.charAt(5));
            dst[6] = byteMoveL4((byte) value.charAt(6));
            dst[7] = byteMoveL4((byte) value.charAt(7));
            out[0] = (byte) ((dst[0] << 4) + dst[1]);
            out[1] = (byte) ((dst[2] << 4) + dst[3]);
            out[2] = (byte) ((dst[4] << 4) + dst[5]);
            out[3] = (byte) ((dst[6] << 4) + dst[7]);
            return Byte.toUnsignedInt(out[0]) + "." +
                   Byte.toUnsignedInt(out[1]) + "." +
                   Byte.toUnsignedInt(out[2]) + "." +
                   Byte.toUnsignedInt(out[3]);
        } catch (Exception e) {
            return value;
        }
    }

    /**
     * IP地址转8位编码字符串
     * 例如: "10.161.14.3" -> "JLABAE@C"
     */
    public static String stringIPTo8(String value) {
        if (value == null) {
            return value;
        }
        String[] nes = value.split("\\.");
        if (nes.length != 4) {
            return value;
        }
        try {
            int[] src = new int[4];
            byte[] out = new byte[8];
            src[0] = Integer.parseInt(nes[0]);
            src[1] = Integer.parseInt(nes[1]);
            src[2] = Integer.parseInt(nes[2]);
            src[3] = Integer.parseInt(nes[3]);
            out[0] = (byte) (src[0] >> 4 | 0x40);
            out[1] = (byte) (src[0] & 0xF | 0x40);
            out[2] = (byte) (src[1] >> 4 | 0x40);
            out[3] = (byte) (src[1] & 0xF | 0x40);
            out[4] = (byte) (src[2] >> 4 | 0x40);
            out[5] = (byte) (src[2] & 0xF | 0x40);
            out[6] = (byte) (src[3] >> 4 | 0x40);
            out[7] = (byte) (src[3] & 0xF | 0x40);
            return new String(new char[]{
                (char) out[0], (char) out[1], (char) out[2], (char) out[3],
                (char) out[4], (char) out[5], (char) out[6], (char) out[7]
            });
        } catch (Exception e) {
            return value;
        }
    }

    /**
     * 12位编码字符串转MAC地址
     * 例如: "CMHK@BDE@ABC" -> "C7:8A:0B:DE:0A:BC"
     */
    public static String string12ToMAC(String value) {
        if (value == null || value.length() != 12) {
            return value;
        }
        try {
            byte[] dst = new byte[12];
            byte[] out = new byte[6];
            for (int i = 0; i < 12; i++) {
                dst[i] = byteMoveL4((byte) value.charAt(i));
            }
            out[0] = (byte) ((dst[0] << 4) + dst[1]);
            out[1] = (byte) ((dst[2] << 4) + dst[3]);
            out[2] = (byte) ((dst[4] << 4) + dst[5]);
            out[3] = (byte) ((dst[6] << 4) + dst[7]);
            out[4] = (byte) ((dst[8] << 4) + dst[9]);
            out[5] = (byte) ((dst[10] << 4) + dst[11]);
            return String.format("%02X:%02X:%02X:%02X:%02X:%02X",
                    out[0] & 0xFF, out[1] & 0xFF, out[2] & 0xFF,
                    out[3] & 0xFF, out[4] & 0xFF, out[5] & 0xFF);
        } catch (Exception e) {
            return value;
        }
    }

    /**
     * MAC地址转12位编码字符串
     * 例如: "C7:8A:0B:DE:0A:BC" -> "CMHK@BDE@ABC"
     */
    public static String stringMACTo12(String value) {
        if (value == null || value.length() != 17) {
            return value;
        }
        try {
            String[] nes = value.split(":");
            if (nes.length != 6) {
                return value;
            }
            int[] src = new int[6];
            byte[] out = new byte[12];
            for (int i = 0; i < 6; i++) {
                src[i] = Integer.parseInt(nes[i], 16);
            }
            out[0] = (byte) (src[0] >> 4 | 0x40);
            out[1] = (byte) (src[0] & 0xF | 0x40);
            out[2] = (byte) (src[1] >> 4 | 0x40);
            out[3] = (byte) (src[1] & 0xF | 0x40);
            out[4] = (byte) (src[2] >> 4 | 0x40);
            out[5] = (byte) (src[2] & 0xF | 0x40);
            out[6] = (byte) (src[3] >> 4 | 0x40);
            out[7] = (byte) (src[3] & 0xF | 0x40);
            out[8] = (byte) (src[4] >> 4 | 0x40);
            out[9] = (byte) (src[4] & 0xF | 0x40);
            out[10] = (byte) (src[5] >> 4 | 0x40);
            out[11] = (byte) (src[5] & 0xF | 0x40);
            StringBuilder sb = new StringBuilder(12);
            for (byte b : out) {
                sb.append((char) b);
            }
            return sb.toString();
        } catch (Exception e) {
            return value;
        }
    }

    public static String reverseString(String str)
    {
        if(str.isEmpty())
            return str;
        else
            return (new StringBuilder(String.valueOf(reverseString(str.substring(1))))).append(str.charAt(0)).toString();
    }

    public static String s4Tostat_1swap2(String value, int MaxLen)
    {
        int L = value.length();
        byte src[] = new byte[L];
        byte dst[] = new byte[L];
        byte out[] = new byte[L / 2];
        for(int i = 0; i < L; i++)
            src[i] = byteMoveL4((byte)value.charAt(i));

        for(int i = 0; i < L / 2; i++)
            dst[i + L / 2] = src[i];

        for(int i = L / 2; i < L; i++)
            dst[i - L / 2] = src[i];

        String s = "";
        for(int i = 0; i < L / 2; i++)
        {
            out[i] = (byte)((dst[i * 2] << 4) + dst[i * 2 + 1]);
            s = (new StringBuilder(String.valueOf(s))).append(String.format("%8s", new Object[] {
                Integer.toBinaryString(Byte.toUnsignedInt(out[i]))
            }).replace(' ', '0')).toString();
        }

        s = reverseString(s);
        if(MaxLen == 0 || MaxLen > (L / 2) * 8)
            return s;
        else
            return s.substring(0, MaxLen);
    }
}

