package com.fastbee.tl1protocol.model;

import java.io.Serializable;

/**
 * 卫星详细信息
 * 用于存储解析后的卫星数据
 *
 * @author fastbee
 */
public class SatelliteInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 序号（从1开始） */
    private Integer index;

    /** 卫星号 */
    private String satelliteId;

    /** 载噪比 (dB-Hz) */
    private Integer cnr;

    /** 可用状态: 0-不可用, 1-可用 */
    private Integer available;

    /** 可用状态描述 */
    private String availableText;

    /** 卫星仰角 (度) */
    private Integer elevation;

    /** 卫星类型: GPS, BD, GLO, GAL等 */
    private String satelliteType;

    /** 卫星类型名称 */
    private String satelliteTypeName;

    public SatelliteInfo() {
    }

    public SatelliteInfo(Integer index, String satelliteId, Integer cnr, Integer available, Integer elevation) {
        this.index = index;
        this.satelliteId = satelliteId;
        this.cnr = cnr;
        this.available = available;
        this.availableText = available == 1 ? "可用" : "不可用";
        this.elevation = elevation;
    }

    // Getters and Setters
    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public String getSatelliteId() {
        return satelliteId;
    }

    public void setSatelliteId(String satelliteId) {
        this.satelliteId = satelliteId;
    }

    public Integer getCnr() {
        return cnr;
    }

    public void setCnr(Integer cnr) {
        this.cnr = cnr;
    }

    public Integer getAvailable() {
        return available;
    }

    public void setAvailable(Integer available) {
        this.available = available;
        this.availableText = available == 1 ? "可用" : "不可用";
    }

    public String getAvailableText() {
        return availableText;
    }

    public void setAvailableText(String availableText) {
        this.availableText = availableText;
    }

    public Integer getElevation() {
        return elevation;
    }

    public void setElevation(Integer elevation) {
        this.elevation = elevation;
    }

    public String getSatelliteType() {
        return satelliteType;
    }

    public void setSatelliteType(String satelliteType) {
        this.satelliteType = satelliteType;
    }

    public String getSatelliteTypeName() {
        return satelliteTypeName;
    }

    public void setSatelliteTypeName(String satelliteTypeName) {
        this.satelliteTypeName = satelliteTypeName;
    }

    @Override
    public String toString() {
        return "SatelliteInfo{" +
                "index=" + index +
                ", satelliteId='" + satelliteId + '\'' +
                ", cnr=" + cnr +
                ", availableText='" + availableText + '\'' +
                ", elevation=" + elevation +
                ", satelliteType='" + satelliteType + '\'' +
                '}';
    }
}
