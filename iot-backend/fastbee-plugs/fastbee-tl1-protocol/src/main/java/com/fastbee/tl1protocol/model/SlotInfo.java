package com.fastbee.tl1protocol.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 槽位信息
 * 用于存储解析后的设备槽位详细数据
 *
 * @author fastbee
 */
public class SlotInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 槽位号 (1-24) */
    private Integer slotNumber;

    /** 槽位编码 (a-x) */
    private String slotCode;

    /** 板卡类型编码 (如：v=TFB-BGPS, K=TFB-RBP等) */
    private String cardTypeCode;

    /** 板卡型号 (如：TFB-BGPS, TFB-RBP等) */
    private String cardModel;

    /** 板卡类型名称 (如：卫星、锁钟等) */
    private String cardTypeName;

    /** 板卡状态: normal-正常, warning-告警, fault-故障, empty-空 */
    private String status;

    /** 占用高度（跨行数） */
    private Integer span;

    /** 简要参数描述（用于槽位图显示） */
    private String params;

    /** 详细字段列表 */
    private List<SlotFieldInfo> fields;

    /** 卫星详细信息列表（仅用于卫星盘） */
    private List<SatelliteInfo> satellites;

    /** PTP端口详细信息列表（仅用于PTP盘） */
    private List<PtpPortInfo> ports;

    /** REFIN端口详细信息列表（仅用于REFIN盘） */
    private List<RefInPortInfo> refInPorts;

    /** RBP参考源详细信息列表（仅用于RBP盘） */
    private List<RbpRefSourceInfo> rbpRefSources;

    /** NTP端口详细信息列表（仅用于NTP盘） */
    private List<NtpPortInfo> ntpPorts;

    /** NTP密钥详细信息列表（仅用于NTP盘） */
    private List<NtpKeyInfo> ntpKeys;

    /** OUT输出端口详细信息列表（仅用于OUT盘） */
    private List<OutPortInfo> outPorts;

    public SlotInfo() {
        this.fields = new ArrayList<>();
        this.satellites = new ArrayList<>();
        this.ports = new ArrayList<>();
        this.refInPorts = new ArrayList<>();
        this.rbpRefSources = new ArrayList<>();
        this.ntpPorts = new ArrayList<>();
        this.ntpKeys = new ArrayList<>();
        this.outPorts = new ArrayList<>();
        this.span = 1;
        this.status = "normal";
    }

    public SlotInfo(Integer slotNumber, String cardTypeName) {
        this();
        this.slotNumber = slotNumber;
        this.cardTypeName = cardTypeName;
    }

    /**
     * 添加字段信息（空值显示为"-"）
     */
    public void addField(SlotFieldInfo field) {
        if (field == null) {
            return;
        }
        // 过滤掉没有label的字段
        String label = field.getFieldLabel();
        if (label == null || label.trim().isEmpty()) {
            return;
        }
        // 空值显示为"-"
        String value = field.getFieldValue();
        if (value == null || value.trim().isEmpty()) {
            field.setFieldValue("-");
        }
        if (this.fields == null) {
            this.fields = new ArrayList<>();
        }
        field.setSortOrder(this.fields.size());
        this.fields.add(field);
    }

    /**
     * 添加字段信息（简便方法）
     */
    public void addField(String fieldName, String fieldLabel, String fieldValue) {
        addField(new SlotFieldInfo(fieldName, fieldLabel, fieldValue));
    }

    /**
     * 添加字段信息（带原始值）
     */
    public void addField(String fieldName, String fieldLabel, String fieldValue, String rawValue, boolean hasRawValue) {
        SlotFieldInfo field = new SlotFieldInfo(fieldName, fieldLabel, fieldValue);
        if (hasRawValue) {
            field.setRawValue(rawValue);
        }
        addField(field);
    }

    /**
     * 添加带单位的字段信息
     */
    public void addField(String fieldName, String fieldLabel, String fieldValue, String unit) {
        addField(new SlotFieldInfo(fieldName, fieldLabel, fieldValue, unit));
    }

    /**
     * 添加标签类型字段
     */
    public void addTagField(String fieldName, String fieldLabel, String fieldValue, String tagType) {
        addField(new SlotFieldInfo(fieldName, fieldLabel, fieldValue, "tag", tagType));
    }

    /**
     * 添加标签类型字段（带原始值）
     */
    public void addTagField(String fieldName, String fieldLabel, String fieldValue, String rawValue, String tagType) {
        SlotFieldInfo field = new SlotFieldInfo(fieldName, fieldLabel, fieldValue, "tag", tagType);
        field.setRawValue(rawValue);
        addField(field);
    }

    /**
     * 根据槽位编码转换为槽位号
     */
    public static Integer slotCodeToNumber(String slotCode) {
        if (slotCode == null || slotCode.isEmpty()) {
            return null;
        }
        char code = slotCode.toLowerCase().charAt(0);
        if (code >= 'a' && code <= 'x') {
            return code - 'a' + 1;
        }
        return null;
    }

    /**
     * 根据槽位号转换为槽位编码
     */
    public static String slotNumberToCode(Integer slotNumber) {
        if (slotNumber == null || slotNumber < 1 || slotNumber > 24) {
            return null;
        }
        return String.valueOf((char) ('a' + slotNumber - 1));
    }

    // Getters and Setters
    public Integer getSlotNumber() {
        return slotNumber;
    }

    public void setSlotNumber(Integer slotNumber) {
        this.slotNumber = slotNumber;
    }

    public String getSlotCode() {
        return slotCode;
    }

    public void setSlotCode(String slotCode) {
        this.slotCode = slotCode;
        // 自动设置槽位号
        if (this.slotNumber == null) {
            this.slotNumber = slotCodeToNumber(slotCode);
        }
    }

    public String getCardTypeCode() {
        return cardTypeCode;
    }

    public void setCardTypeCode(String cardTypeCode) {
        this.cardTypeCode = cardTypeCode;
    }

    public String getCardModel() {
        return cardModel;
    }

    public void setCardModel(String cardModel) {
        this.cardModel = cardModel;
    }

    public String getCardTypeName() {
        return cardTypeName;
    }

    public void setCardTypeName(String cardTypeName) {
        this.cardTypeName = cardTypeName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getSpan() {
        return span;
    }

    public void setSpan(Integer span) {
        this.span = span;
    }

    public String getParams() {
        return params;
    }

    public void setParams(String params) {
        this.params = params;
    }

    public List<SlotFieldInfo> getFields() {
        return fields;
    }

    public void setFields(List<SlotFieldInfo> fields) {
        this.fields = fields;
    }

    public List<SatelliteInfo> getSatellites() {
        return satellites;
    }

    public void setSatellites(List<SatelliteInfo> satellites) {
        this.satellites = satellites;
    }

    /**
     * 添加卫星信息
     */
    public void addSatellite(SatelliteInfo satellite) {
        if (this.satellites == null) {
            this.satellites = new ArrayList<>();
        }
        this.satellites.add(satellite);
    }

    public List<PtpPortInfo> getPorts() {
        return ports;
    }

    public void setPorts(List<PtpPortInfo> ports) {
        this.ports = ports;
    }

    /**
     * 添加PTP端口信息
     */
    public void addPort(PtpPortInfo port) {
        if (this.ports == null) {
            this.ports = new ArrayList<>();
        }
        this.ports.add(port);
    }

    public List<RefInPortInfo> getRefInPorts() {
        return refInPorts;
    }

    public void setRefInPorts(List<RefInPortInfo> refInPorts) {
        this.refInPorts = refInPorts;
    }

    /**
     * 添加REFIN端口信息
     */
    public void addRefInPort(RefInPortInfo port) {
        if (this.refInPorts == null) {
            this.refInPorts = new ArrayList<>();
        }
        this.refInPorts.add(port);
    }

    public List<RbpRefSourceInfo> getRbpRefSources() {
        return rbpRefSources;
    }

    public void setRbpRefSources(List<RbpRefSourceInfo> rbpRefSources) {
        this.rbpRefSources = rbpRefSources;
    }

    /**
     * 添加RBP参考源信息
     */
    public void addRbpRefSource(RbpRefSourceInfo refSource) {
        if (this.rbpRefSources == null) {
            this.rbpRefSources = new ArrayList<>();
        }
        this.rbpRefSources.add(refSource);
    }

    public List<NtpPortInfo> getNtpPorts() {
        return ntpPorts;
    }

    public void setNtpPorts(List<NtpPortInfo> ntpPorts) {
        this.ntpPorts = ntpPorts;
    }

    /**
     * 添加NTP端口信息
     */
    public void addNtpPort(NtpPortInfo port) {
        if (this.ntpPorts == null) {
            this.ntpPorts = new ArrayList<>();
        }
        this.ntpPorts.add(port);
    }

    public List<NtpKeyInfo> getNtpKeys() {
        return ntpKeys;
    }

    public void setNtpKeys(List<NtpKeyInfo> ntpKeys) {
        this.ntpKeys = ntpKeys;
    }

    /**
     * 添加NTP密钥信息
     */
    public void addNtpKey(NtpKeyInfo key) {
        if (this.ntpKeys == null) {
            this.ntpKeys = new ArrayList<>();
        }
        this.ntpKeys.add(key);
    }

    public List<OutPortInfo> getOutPorts() {
        return outPorts;
    }

    public void setOutPorts(List<OutPortInfo> outPorts) {
        this.outPorts = outPorts;
    }

    /**
     * 添加OUT输出端口信息
     */
    public void addOutPort(OutPortInfo port) {
        if (this.outPorts == null) {
            this.outPorts = new ArrayList<>();
        }
        this.outPorts.add(port);
    }

    @Override
    public String toString() {
        return "SlotInfo{" +
                "slotNumber=" + slotNumber +
                ", cardTypeName='" + cardTypeName + '\'' +
                ", status='" + status + '\'' +
                ", fieldsCount=" + (fields != null ? fields.size() : 0) +
                '}';
    }
}
