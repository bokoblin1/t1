package com.fastbee.tl1protocol.model;

import java.io.Serializable;

/**
 * NTP端口信息
 * 用于存储TFB-NTP盘的端口详细数据
 *
 * @author fastbee
 */
public class NtpPortInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 端口序号 (1-12) */
    private Integer index;

    /** 端口号 */
    private String portNo;

    /** MAC地址 */
    private String macAddress;

    /** IP地址 */
    private String ipAddress;

    /** 网关地址 */
    private String gateway;

    /** 子网掩码 */
    private String netmask;

    /** 端口使能状态 (启用/禁用) */
    private String portEnable;

    /** 物理连接状态 (Link Up/Link Down) */
    private String linkStatus;

    // ========== 原始值字段 ==========
    private String ipAddressRaw;
    private String macAddressRaw;
    private String gatewayRaw;
    private String netmaskRaw;
    private String portEnableRaw;
    private String linkStatusRaw;

    public NtpPortInfo() {
    }

    public NtpPortInfo(Integer index) {
        this.index = index;
    }

    // Getters and Setters
    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public String getPortNo() {
        return portNo;
    }

    public void setPortNo(String portNo) {
        this.portNo = portNo;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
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

    public String getPortEnable() {
        return portEnable;
    }

    public void setPortEnable(String portEnable) {
        this.portEnable = portEnable;
    }

    public String getLinkStatus() {
        return linkStatus;
    }

    public void setLinkStatus(String linkStatus) {
        this.linkStatus = linkStatus;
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
    public String getLinkStatusRaw() { return linkStatusRaw; }
    public void setLinkStatusRaw(String linkStatusRaw) { this.linkStatusRaw = linkStatusRaw; }

    @Override
    public String toString() {
        return "NtpPortInfo{" +
                "index=" + index +
                ", portNo='" + portNo + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                ", linkStatus='" + linkStatus + '\'' +
                '}';
    }
}
