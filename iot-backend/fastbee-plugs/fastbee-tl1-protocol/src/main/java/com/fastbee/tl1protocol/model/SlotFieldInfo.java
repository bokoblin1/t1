package com.fastbee.tl1protocol.model;

import java.io.Serializable;

/**
 * 槽位字段信息
 * 用于前端展示槽位的详细数据字段
 *
 * @author fastbee
 */
public class SlotFieldInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 英文字段名 */
    private String fieldName;

    /** 中文字段名 */
    private String fieldLabel;

    /** 字段值（可能是转换后的描述） */
    private String fieldValue;

    /** 原始值（转换前的值） */
    private String rawValue;

    /** 字段单位（可选） */
    private String unit;

    /** 字段类型：text-普通文本, tag-标签, status-状态 */
    private String fieldType;

    /** 标签类型（当fieldType为tag时使用）：success, warning, danger, info */
    private String tagType;

    /** 字段排序 */
    private Integer sortOrder;

    public SlotFieldInfo() {
    }

    public SlotFieldInfo(String fieldName, String fieldLabel, String fieldValue) {
        this.fieldName = fieldName;
        this.fieldLabel = fieldLabel;
        this.fieldValue = fieldValue;
        this.fieldType = "text";
    }

    public SlotFieldInfo(String fieldName, String fieldLabel, String fieldValue, String unit) {
        this.fieldName = fieldName;
        this.fieldLabel = fieldLabel;
        this.fieldValue = fieldValue;
        this.unit = unit;
        this.fieldType = "text";
    }

    public SlotFieldInfo(String fieldName, String fieldLabel, String fieldValue, String fieldType, String tagType) {
        this.fieldName = fieldName;
        this.fieldLabel = fieldLabel;
        this.fieldValue = fieldValue;
        this.fieldType = fieldType;
        this.tagType = tagType;
    }

    // Getters and Setters
    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldLabel() {
        return fieldLabel;
    }

    public void setFieldLabel(String fieldLabel) {
        this.fieldLabel = fieldLabel;
    }

    public String getFieldValue() {
        return fieldValue;
    }

    public void setFieldValue(String fieldValue) {
        this.fieldValue = fieldValue;
    }

    public String getRawValue() {
        return rawValue;
    }

    public void setRawValue(String rawValue) {
        this.rawValue = rawValue;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getFieldType() {
        return fieldType;
    }

    public void setFieldType(String fieldType) {
        this.fieldType = fieldType;
    }

    public String getTagType() {
        return tagType;
    }

    public void setTagType(String tagType) {
        this.tagType = tagType;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    @Override
    public String toString() {
        return "SlotFieldInfo{" +
                "fieldName='" + fieldName + '\'' +
                ", fieldLabel='" + fieldLabel + '\'' +
                ", fieldValue='" + fieldValue + '\'' +
                ", rawValue='" + rawValue + '\'' +
                ", unit='" + unit + '\'' +
                ", fieldType='" + fieldType + '\'' +
                ", tagType='" + tagType + '\'' +
                '}';
    }
}

