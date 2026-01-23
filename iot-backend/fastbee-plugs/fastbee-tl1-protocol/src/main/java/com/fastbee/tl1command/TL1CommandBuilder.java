package com.fastbee.tl1command;

import org.springframework.stereotype.Component;

import com.fastbee.tl1protocol.TL1Message;

@Component
public class TL1CommandBuilder {

    // ========== 系统命令 ==========

    /**
     * 心跳保活命令
     * 格式: HAND-SHAKE:[TID]:[AID]:CTAG::;
     */
    public TL1Message handShake(String tid, String ctag) {
        return TL1Message.createCommand("HAND-SHAKE", tid, "", ctag);
    }

    /**
     * 获取设备头信息
     */
    public TL1Message rtrvHeader(String tid, String ctag) {
        return TL1Message.createCommand("RTRV-HDR", tid, "", ctag);
    }

    /**
     * 获取设备版本信息
     */
    public TL1Message rtrvSoftwareVersion(String tid, String ctag) {
        return TL1Message.createCommand("RTRV-SW-VER", tid, "", ctag);
    }

    /**
     * 获取设备时间
     */
    public TL1Message rtrvTime(String tid, String ctag) {
        return TL1Message.createCommand("RTRV-TOD", tid, "", ctag);
    }

    /**
     * 设置设备时间
     */
    public TL1Message setTime(String tid, String ctag, String date, String time) {
        TL1Message msg = TL1Message.createCommand("SET-TOD", tid, "", ctag);
        msg.addParameter("DATE", date);
        msg.addParameter("TIME", time);
        return msg;
    }

    // ========== 设备信息命令 ==========

    /**
     * 获取设备信息
     */
    public TL1Message rtrvEquipment(String tid, String aid, String ctag) {
        return TL1Message.createCommand("RTRV-EQPT", tid, aid, ctag);
    }

    /**
     * 获取所有槽位信息
     */
    public TL1Message rtrvAllSlots(String tid, String ctag) {
        return TL1Message.createCommand("RTRV-EQPT", tid, "", ctag);
    }

    /**
     * 获取指定槽位信息
     */
    public TL1Message rtrvSlot(String tid, String slotCode, String ctag) {
        return TL1Message.createCommand("RTRV-EQPT", tid, slotCode, ctag);
    }

    // ========== 告警命令 ==========

    /**
     * 获取当前告警
     * 格式: RTRV-ALRMS:[TID]:[AID]:CTAG::;
     */
    public TL1Message rtrvAlarmAll(String tid, String ctag) {
        return TL1Message.createCommand("RTRV-ALRMS", tid, "", ctag);
    }

    /**
     * 获取指定槽位告警
     */
    public TL1Message rtrvAlarmBySlot(String tid, String slotCode, String ctag) {
        return TL1Message.createCommand("RTRV-ALRMS", tid, slotCode, ctag);
    }

    /**
     * 获取告警条件
     */
    public TL1Message rtrvCondition(String tid, String aid, String ctag) {
        return TL1Message.createCommand("RTRV-COND", tid, aid, ctag);
    }

    /**
     * 清除告警
     */
    public TL1Message clearAlarm(String tid, String aid, String ctag, String alarmCode) {
        TL1Message msg = TL1Message.createCommand("CLR-ALM", tid, aid, ctag);
        msg.addParameter("ALMCODE", alarmCode);
        return msg;
    }

    // ========== 性能命令 ==========

    /**
     * 获取性能数据
     */
    public TL1Message rtrvPerformance(String tid, String aid, String ctag) {
        return TL1Message.createCommand("RTRV-PM", tid, aid, ctag);
    }

    /**
     * 初始化性能计数器
     */
    public TL1Message initPerformance(String tid, String aid, String ctag) {
        return TL1Message.createCommand("INIT-PM", tid, aid, ctag);
    }

    // ========== 配置命令 ==========

    /**
     * 获取配置参数
     */
    public TL1Message rtrvConfig(String tid, String aid, String ctag, String paramName) {
        TL1Message msg = TL1Message.createCommand("RTRV-CFG", tid, aid, ctag);
        if (paramName != null && !paramName.isEmpty()) {
            msg.addParameter("PARAM", paramName);
        }
        return msg;
    }

    /**
     * 设置配置参数
     */
    public TL1Message setConfig(String tid, String aid, String ctag, String paramName, String paramValue) {
        TL1Message msg = TL1Message.createCommand("SET-CFG", tid, aid, ctag);
        msg.addParameter(paramName, paramValue);
        return msg;
    }

    /**
     * 保存配置
     */
    public TL1Message saveConfig(String tid, String ctag) {
        return TL1Message.createCommand("SAVE-CFG", tid, "", ctag);
    }

    /**
     * 备份配置
     */
    public TL1Message backupConfig(String tid, String ctag, String filename) {
        TL1Message msg = TL1Message.createCommand("BACKUP-CFG", tid, "", ctag);
        msg.addParameter("FILE", filename);
        return msg;
    }

    /**
     * 恢复配置
     */
    public TL1Message restoreConfig(String tid, String ctag, String filename) {
        TL1Message msg = TL1Message.createCommand("RSTR-CFG", tid, "", ctag);
        msg.addParameter("FILE", filename);
        return msg;
    }

    // ========== 时频同步专用命令 ==========

    /**
     * 获取时钟源状态
     */
    public TL1Message rtrvClockSource(String tid, String ctag) {
        return TL1Message.createCommand("RTRV-CLKSRC", tid, "", ctag);
    }

    /**
     * 设置时钟源优先级
     */
    public TL1Message setClockPriority(String tid, String aid, String ctag, int priority) {
        TL1Message msg = TL1Message.createCommand("SET-CLKSRC", tid, aid, ctag);
        msg.addParameter("PRIORITY", String.valueOf(priority));
        return msg;
    }

    /**
     * 获取同步状态
     */
    public TL1Message rtrvSyncStatus(String tid, String ctag) {
        return TL1Message.createCommand("RTRV-SYNC", tid, "", ctag);
    }

    /**
     * 获取频率偏差
     */
    public TL1Message rtrvFrequencyOffset(String tid, String ctag) {
        return TL1Message.createCommand("RTRV-FREQ", tid, "", ctag);
    }

    /**
     * 获取相位偏差
     */
    public TL1Message rtrvPhaseOffset(String tid, String ctag) {
        return TL1Message.createCommand("RTRV-PHASE", tid, "", ctag);
    }

    /**
     * 获取PTP状态
     */
    public TL1Message rtrvPtpStatus(String tid, String ctag) {
        return TL1Message.createCommand("RTRV-PTP", tid, "", ctag);
    }

    /**
     * 获取GPS状态
     */
    public TL1Message rtrvGpsStatus(String tid, String ctag) {
        return TL1Message.createCommand("RTRV-GPS", tid, "", ctag);
    }

    // ========== 通用命令 ==========

    /**
     * 构建自定义命令
     */
    public TL1Message customCommand(String command, String tid, String aid, String ctag) {
        return TL1Message.createCommand(command, tid, aid, ctag);
    }
}
