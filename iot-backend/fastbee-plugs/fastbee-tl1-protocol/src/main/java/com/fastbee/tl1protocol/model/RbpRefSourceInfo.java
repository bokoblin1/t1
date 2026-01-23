package com.fastbee.tl1protocol.model;

import java.io.Serializable;

/**
 * RBP盘参考源信息
 * 用于存储TFB-RBP盘（锁钟/铷钟盘）的每个参考源详细数据
 *
 * @author fastbee
 */
public class RbpRefSourceInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 参考源序号 (1-8) */
    private Integer index;

    /** 参考源名称 (如：卫星盘-3时间输入) */
    private String name;

    /** 优先级 (1-8, 0表示不设置) */
    private String priority;

    /** 屏蔽状态 (屏蔽/正常) */
    private String maskStatus;

    /** 时延补偿 (ns) */
    private String delay;

    /** 闰秒屏蔽 (屏蔽/正常) */
    private String leapMask;

    /** SSM等级 */
    private String ssmLevel;

    // ========== 原始值字段 ==========
    private String maskStatusRaw;
    private String leapMaskRaw;
    private String ssmLevelRaw;

    public RbpRefSourceInfo() {
    }

    public RbpRefSourceInfo(Integer index) {
        this.index = index;
    }

    // Getters and Setters
    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getMaskStatus() {
        return maskStatus;
    }

    public void setMaskStatus(String maskStatus) {
        this.maskStatus = maskStatus;
    }

    public String getDelay() {
        return delay;
    }

    public void setDelay(String delay) {
        this.delay = delay;
    }

    public String getLeapMask() {
        return leapMask;
    }

    public void setLeapMask(String leapMask) {
        this.leapMask = leapMask;
    }

    public String getSsmLevel() {
        return ssmLevel;
    }

    public void setSsmLevel(String ssmLevel) {
        this.ssmLevel = ssmLevel;
    }

    // ========== 原始值 Getters and Setters ==========
    public String getMaskStatusRaw() { return maskStatusRaw; }
    public void setMaskStatusRaw(String maskStatusRaw) { this.maskStatusRaw = maskStatusRaw; }
    public String getLeapMaskRaw() { return leapMaskRaw; }
    public void setLeapMaskRaw(String leapMaskRaw) { this.leapMaskRaw = leapMaskRaw; }
    public String getSsmLevelRaw() { return ssmLevelRaw; }
    public void setSsmLevelRaw(String ssmLevelRaw) { this.ssmLevelRaw = ssmLevelRaw; }

    @Override
    public String toString() {
        return "RbpRefSourceInfo{" +
                "index=" + index +
                ", name='" + name + '\'' +
                ", priority='" + priority + '\'' +
                ", maskStatus='" + maskStatus + '\'' +
                ", delay='" + delay + '\'' +
                '}';
    }
}
