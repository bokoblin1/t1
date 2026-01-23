package com.fastbee.iot.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * 设备命令日志实体
 *
 * @author fastbee
 */
public class DeviceCmdLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 设备ID */
    private Long deviceId;

    /** 槽位编号 */
    private String slotCode;

    /** 板卡类型 */
    private String cardType;

    /** 命令代码 */
    private String cmdCode;

    /** 关联标签(CTAG) */
    private String ctag;

    /** 命令内容 */
    private String cmdContent;

    /** 命令参数JSON */
    private String params;

    /** 状态:0-发送中,1-成功,2-失败,3-超时 */
    private Integer status;

    /** 响应代码 */
    private String responseCode;

    /** 响应数据 */
    private String responseData;

    /** 错误信息 */
    private String errorMessage;

    /** 发送时间 */
    private Date sendTime;

    /** 响应时间 */
    private Date responseTime;

    /** 操作人 */
    private String operator;

    /** 创建时间 */
    private Date createTime;

    /** 命令名称(非数据库字段) */
    private String cmdName;

    /** 状态常量 */
    public static final int STATUS_SENDING = 0;
    public static final int STATUS_SUCCESS = 1;
    public static final int STATUS_FAILED = 2;
    public static final int STATUS_TIMEOUT = 3;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public String getSlotCode() {
        return slotCode;
    }

    public void setSlotCode(String slotCode) {
        this.slotCode = slotCode;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getCmdCode() {
        return cmdCode;
    }

    public void setCmdCode(String cmdCode) {
        this.cmdCode = cmdCode;
    }

    public String getCtag() {
        return ctag;
    }

    public void setCtag(String ctag) {
        this.ctag = ctag;
    }

    public String getCmdContent() {
        return cmdContent;
    }

    public void setCmdContent(String cmdContent) {
        this.cmdContent = cmdContent;
    }

    public String getParams() {
        return params;
    }

    public void setParams(String params) {
        this.params = params;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    public String getResponseData() {
        return responseData;
    }

    public void setResponseData(String responseData) {
        this.responseData = responseData;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Date getSendTime() {
        return sendTime;
    }

    public void setSendTime(Date sendTime) {
        this.sendTime = sendTime;
    }

    public Date getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(Date responseTime) {
        this.responseTime = responseTime;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getCmdName() {
        return cmdName;
    }

    public void setCmdName(String cmdName) {
        this.cmdName = cmdName;
    }

    public String getStatusText() {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case STATUS_SENDING:
                return "发送中";
            case STATUS_SUCCESS:
                return "成功";
            case STATUS_FAILED:
                return "失败";
            case STATUS_TIMEOUT:
                return "超时";
            default:
                return "未知";
        }
    }

    @Override
    public String toString() {
        return "DeviceCmdLog{" +
                "id=" + id +
                ", deviceId=" + deviceId +
                ", slotCode='" + slotCode + '\'' +
                ", cmdCode='" + cmdCode + '\'' +
                ", ctag='" + ctag + '\'' +
                ", status=" + status +
                ", sendTime=" + sendTime +
                '}';
    }
}
