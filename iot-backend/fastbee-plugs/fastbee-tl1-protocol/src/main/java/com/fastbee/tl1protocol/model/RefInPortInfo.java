package com.fastbee.tl1protocol.model;

import java.io.Serializable;

/**
 * REFIN端口信息
 * 用于存储TFB-REFIN盘的端口详细数据
 *
 * @author fastbee
 */
public class RefInPortInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 端口序号 (1-8) */
    private Integer index;

    /** E1信号优先级 (0-8, 0不设置) */
    private String e1Priority;

    /** 时间输入信号优先级 (0-8, 0不设置) */
    private String timePriority;

    /** E1端口输入类型 (无输入/2048kbit/s/2048kHz) */
    private String e1InputType;

    /** 时间端口输入类型 (无输入/有输入) */
    private String timeInputType;

    /** SA字节状态 (sa4-sa8/默认值) */
    private String saStatus;

    /** 信号级别 */
    private String signalLevel;

    /** 鉴相使能 (关断/打开) */
    private String phaseEnable;

    /** 鉴相值 (ns) */
    private String phaseValue;

    /** SSM使能 (关断/打开/默认) */
    private String ssmEnable;

    // ========== 原始值字段 ==========
    /** E1端口输入类型原始值 */
    private String e1InputTypeRaw;

    /** 时间端口输入类型原始值 */
    private String timeInputTypeRaw;

    /** SA字节状态原始值 */
    private String saStatusRaw;

    /** 信号级别原始值 */
    private String signalLevelRaw;

    /** 鉴相使能原始值 */
    private String phaseEnableRaw;

    /** SSM使能原始值 */
    private String ssmEnableRaw;

    public RefInPortInfo() {
    }

    public RefInPortInfo(Integer index) {
        this.index = index;
    }

    // Getters and Setters
    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public String getE1Priority() {
        return e1Priority;
    }

    public void setE1Priority(String e1Priority) {
        this.e1Priority = e1Priority;
    }

    public String getTimePriority() {
        return timePriority;
    }

    public void setTimePriority(String timePriority) {
        this.timePriority = timePriority;
    }

    public String getE1InputType() {
        return e1InputType;
    }

    public void setE1InputType(String e1InputType) {
        this.e1InputType = e1InputType;
    }

    public String getTimeInputType() {
        return timeInputType;
    }

    public void setTimeInputType(String timeInputType) {
        this.timeInputType = timeInputType;
    }

    public String getSaStatus() {
        return saStatus;
    }

    public void setSaStatus(String saStatus) {
        this.saStatus = saStatus;
    }

    public String getSignalLevel() {
        return signalLevel;
    }

    public void setSignalLevel(String signalLevel) {
        this.signalLevel = signalLevel;
    }

    public String getPhaseEnable() {
        return phaseEnable;
    }

    public void setPhaseEnable(String phaseEnable) {
        this.phaseEnable = phaseEnable;
    }

    public String getPhaseValue() {
        return phaseValue;
    }

    public void setPhaseValue(String phaseValue) {
        this.phaseValue = phaseValue;
    }

    public String getSsmEnable() {
        return ssmEnable;
    }

    public void setSsmEnable(String ssmEnable) {
        this.ssmEnable = ssmEnable;
    }

    // ========== 原始值 Getters and Setters ==========
    public String getE1InputTypeRaw() {
        return e1InputTypeRaw;
    }

    public void setE1InputTypeRaw(String e1InputTypeRaw) {
        this.e1InputTypeRaw = e1InputTypeRaw;
    }

    public String getTimeInputTypeRaw() {
        return timeInputTypeRaw;
    }

    public void setTimeInputTypeRaw(String timeInputTypeRaw) {
        this.timeInputTypeRaw = timeInputTypeRaw;
    }

    public String getSaStatusRaw() {
        return saStatusRaw;
    }

    public void setSaStatusRaw(String saStatusRaw) {
        this.saStatusRaw = saStatusRaw;
    }

    public String getSignalLevelRaw() {
        return signalLevelRaw;
    }

    public void setSignalLevelRaw(String signalLevelRaw) {
        this.signalLevelRaw = signalLevelRaw;
    }

    public String getPhaseEnableRaw() {
        return phaseEnableRaw;
    }

    public void setPhaseEnableRaw(String phaseEnableRaw) {
        this.phaseEnableRaw = phaseEnableRaw;
    }

    public String getSsmEnableRaw() {
        return ssmEnableRaw;
    }

    public void setSsmEnableRaw(String ssmEnableRaw) {
        this.ssmEnableRaw = ssmEnableRaw;
    }

    @Override
    public String toString() {
        return "RefInPortInfo{" +
                "index=" + index +
                ", e1Priority='" + e1Priority + '\'' +
                ", signalLevel='" + signalLevel + '\'' +
                '}';
    }
}
