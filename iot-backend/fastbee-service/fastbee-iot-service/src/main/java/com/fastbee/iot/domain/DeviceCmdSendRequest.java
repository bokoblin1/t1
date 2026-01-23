package com.fastbee.iot.domain;

import java.io.Serializable;
import java.util.Map;

/**
 * 设备命令发送请求
 *
 * @author fastbee
 */
public class DeviceCmdSendRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 设备ID */
    private Long deviceId;

    /** 槽位编号 */
    private String slotCode;

    /** 板卡类型 */
    private String cardType;

    /** 命令代码 */
    private String cmdCode;

    /** 命令参数 */
    private Map<String, Object> params;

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

    public Map<String, Object> getParams() {
        return params;
    }

    public void setParams(Map<String, Object> params) {
        this.params = params;
    }

    @Override
    public String toString() {
        return "DeviceCmdSendRequest{" +
                "deviceId=" + deviceId +
                ", slotCode='" + slotCode + '\'' +
                ", cardType='" + cardType + '\'' +
                ", cmdCode='" + cmdCode + '\'' +
                ", params=" + params +
                '}';
    }
}
