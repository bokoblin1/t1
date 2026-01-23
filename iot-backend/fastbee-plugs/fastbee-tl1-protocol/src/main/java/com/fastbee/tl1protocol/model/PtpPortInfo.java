package com.fastbee.tl1protocol.model;

import java.io.Serializable;

/**
 * PTP端口信息
 * 用于存储TFB-PTP盘的端口详细数据
 *
 * @author fastbee
 */
public class PtpPortInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 端口序号 */
    private Integer index;

    /** 端口号 */
    private String portNum;

    /** IP地址 */
    private String ipAddress;

    /** MAC地址 */
    private String macAddress;

    /** 网关地址 */
    private String gateway;

    /** 子网掩码 */
    private String netmask;

    /** 主用DNS */
    private String dns1;

    /** 备用DNS */
    private String dns2;

    /** 端口使能 (启用/禁用) */
    private String portEnable;

    /** 时延类型 (P2P/E2E) */
    private String delayType;

    /** 单播/多播 */
    private String multicast;

    /** 单播自协商 (启用/禁用) */
    private String uniNego;

    /** 封装类型 (二层/三层) */
    private String encapType;

    /** 时戳发送模式 (One Step/Two Step) */
    private String stepMode;

    /** Sync发包频率 */
    private String syncRate;

    /** Announce发包频率 */
    private String announceRate;

    /** DelayReq发包频率 */
    private String delayReqRate;

    /** PDelayReq发包频率 */
    private String pdelayReqRate;

    /** 接口延时补偿 */
    private String delayCompensation;

    /** 连接模式 (自适应/GE) */
    private String linkMode;

    /** 输出协议类型 (PTP/NTP) */
    private String outType;

    /** 优先级1 */
    private String priority1;

    /** 优先级2 */
    private String priority2;

    // ========== 原始值字段 ==========
    private String ipAddressRaw;
    private String macAddressRaw;
    private String gatewayRaw;
    private String netmaskRaw;
    private String portEnableRaw;
    private String delayTypeRaw;
    private String multicastRaw;
    private String uniNegoRaw;
    private String encapTypeRaw;
    private String stepModeRaw;
    private String linkModeRaw;
    private String outTypeRaw;

    public PtpPortInfo() {
    }

    // Getters and Setters
    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public String getPortNum() {
        return portNum;
    }

    public void setPortNum(String portNum) {
        this.portNum = portNum;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public String getGateway() {
        return gateway;
    }

    public void setGateway(String gateway) {
        this.gateway = gateway;
    }

    public String getNetmask() {
        return netmask;
    }

    public void setNetmask(String netmask) {
        this.netmask = netmask;
    }

    public String getDns1() {
        return dns1;
    }

    public void setDns1(String dns1) {
        this.dns1 = dns1;
    }

    public String getDns2() {
        return dns2;
    }

    public void setDns2(String dns2) {
        this.dns2 = dns2;
    }

    public String getPortEnable() {
        return portEnable;
    }

    public void setPortEnable(String portEnable) {
        this.portEnable = portEnable;
    }

    public String getDelayType() {
        return delayType;
    }

    public void setDelayType(String delayType) {
        this.delayType = delayType;
    }

    public String getMulticast() {
        return multicast;
    }

    public void setMulticast(String multicast) {
        this.multicast = multicast;
    }

    public String getUniNego() {
        return uniNego;
    }

    public void setUniNego(String uniNego) {
        this.uniNego = uniNego;
    }

    public String getEncapType() {
        return encapType;
    }

    public void setEncapType(String encapType) {
        this.encapType = encapType;
    }

    public String getStepMode() {
        return stepMode;
    }

    public void setStepMode(String stepMode) {
        this.stepMode = stepMode;
    }

    public String getSyncRate() {
        return syncRate;
    }

    public void setSyncRate(String syncRate) {
        this.syncRate = syncRate;
    }

    public String getAnnounceRate() {
        return announceRate;
    }

    public void setAnnounceRate(String announceRate) {
        this.announceRate = announceRate;
    }

    public String getDelayReqRate() {
        return delayReqRate;
    }

    public void setDelayReqRate(String delayReqRate) {
        this.delayReqRate = delayReqRate;
    }

    public String getPdelayReqRate() {
        return pdelayReqRate;
    }

    public void setPdelayReqRate(String pdelayReqRate) {
        this.pdelayReqRate = pdelayReqRate;
    }

    public String getDelayCompensation() {
        return delayCompensation;
    }

    public void setDelayCompensation(String delayCompensation) {
        this.delayCompensation = delayCompensation;
    }

    public String getLinkMode() {
        return linkMode;
    }

    public void setLinkMode(String linkMode) {
        this.linkMode = linkMode;
    }

    public String getOutType() {
        return outType;
    }

    public void setOutType(String outType) {
        this.outType = outType;
    }

    public String getPriority1() {
        return priority1;
    }

    public void setPriority1(String priority1) {
        this.priority1 = priority1;
    }

    public String getPriority2() {
        return priority2;
    }

    public void setPriority2(String priority2) {
        this.priority2 = priority2;
    }

    // ========== 原始值 Getters and Setters ==========
    public String getIpAddressRaw() { return ipAddressRaw; }
    public void setIpAddressRaw(String ipAddressRaw) { this.ipAddressRaw = ipAddressRaw; }
    public String getMacAddressRaw() { return macAddressRaw; }
    public void setMacAddressRaw(String macAddressRaw) { this.macAddressRaw = macAddressRaw; }
    public String getGatewayRaw() { return gatewayRaw; }
    public void setGatewayRaw(String gatewayRaw) { this.gatewayRaw = gatewayRaw; }
    public String getNetmaskRaw() { return netmaskRaw; }
    public void setNetmaskRaw(String netmaskRaw) { this.netmaskRaw = netmaskRaw; }
    public String getPortEnableRaw() { return portEnableRaw; }
    public void setPortEnableRaw(String portEnableRaw) { this.portEnableRaw = portEnableRaw; }
    public String getDelayTypeRaw() { return delayTypeRaw; }
    public void setDelayTypeRaw(String delayTypeRaw) { this.delayTypeRaw = delayTypeRaw; }
    public String getMulticastRaw() { return multicastRaw; }
    public void setMulticastRaw(String multicastRaw) { this.multicastRaw = multicastRaw; }
    public String getUniNegoRaw() { return uniNegoRaw; }
    public void setUniNegoRaw(String uniNegoRaw) { this.uniNegoRaw = uniNegoRaw; }
    public String getEncapTypeRaw() { return encapTypeRaw; }
    public void setEncapTypeRaw(String encapTypeRaw) { this.encapTypeRaw = encapTypeRaw; }
    public String getStepModeRaw() { return stepModeRaw; }
    public void setStepModeRaw(String stepModeRaw) { this.stepModeRaw = stepModeRaw; }
    public String getLinkModeRaw() { return linkModeRaw; }
    public void setLinkModeRaw(String linkModeRaw) { this.linkModeRaw = linkModeRaw; }
    public String getOutTypeRaw() { return outTypeRaw; }
    public void setOutTypeRaw(String outTypeRaw) { this.outTypeRaw = outTypeRaw; }

    @Override
    public String toString() {
        return "PtpPortInfo{" +
                "index=" + index +
                ", portNum='" + portNum + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                ", portEnable='" + portEnable + '\'' +
                ", outType='" + outType + '\'' +
                '}';
    }
}
