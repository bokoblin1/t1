package com.fastbee.iot.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * 设备命令定义实体
 *
 * @author fastbee
 */
public class DeviceCmdDef implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 板卡类型(TFB-BGPS等) */
    private String cardType;

    /** 板卡名称 */
    private String cardTypeName;

    /** 命令代码 */
    private String cmdCode;

    /** 命令名称 */
    private String cmdName;

    /** 命令模板 */
    private String cmdTemplate;

    /** 参数定义JSON */
    private String paramDefs;

    /** 描述 */
    private String description;

    /** 是否启用 */
    private Integer enabled;

    /** 排序 */
    private Integer sortOrder;

    /** 命令标识(6位，如L00001) */
    private String ctag;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getCardTypeName() {
        return cardTypeName;
    }

    public void setCardTypeName(String cardTypeName) {
        this.cardTypeName = cardTypeName;
    }

    public String getCmdCode() {
        return cmdCode;
    }

    public void setCmdCode(String cmdCode) {
        this.cmdCode = cmdCode;
    }

    public String getCmdName() {
        return cmdName;
    }

    public void setCmdName(String cmdName) {
        this.cmdName = cmdName;
    }

    public String getCmdTemplate() {
        return cmdTemplate;
    }

    public void setCmdTemplate(String cmdTemplate) {
        this.cmdTemplate = cmdTemplate;
    }

    public String getParamDefs() {
        return paramDefs;
    }

    public void setParamDefs(String paramDefs) {
        this.paramDefs = paramDefs;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getEnabled() {
        return enabled;
    }

    public void setEnabled(Integer enabled) {
        this.enabled = enabled;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getCtag() {
        return ctag;
    }

    public void setCtag(String ctag) {
        this.ctag = ctag;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        return "DeviceCmdDef{" +
                "id=" + id +
                ", cardType='" + cardType + '\'' +
                ", cardTypeName='" + cardTypeName + '\'' +
                ", cmdCode='" + cmdCode + '\'' +
                ", cmdName='" + cmdName + '\'' +
                ", cmdTemplate='" + cmdTemplate + '\'' +
                ", ctag='" + ctag + '\'' +
                ", enabled=" + enabled +
                ", sortOrder=" + sortOrder +
                '}';
    }
}
