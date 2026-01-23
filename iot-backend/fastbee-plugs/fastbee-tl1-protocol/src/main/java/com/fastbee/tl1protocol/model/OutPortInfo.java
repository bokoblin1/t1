package com.fastbee.tl1protocol.model;

import java.io.Serializable;

/**
 * OUT输出端口信息
 * 用于存储TFB-OUT盘的输出端口详细数据
 *
 * @author fastbee
 */
public class OutPortInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 端口序号 (1-18) */
    private Integer index;

    /** 端口号 */
    private String portNum;

    /** 输出类型原始值 */
    private String outputTypeCode;

    /** 输出类型文本 (2.048MHz/2.048Mbit/s/1MHz/5MHz/10MHz/无输出) */
    private String outputType;

    public OutPortInfo() {
    }

    public OutPortInfo(Integer index) {
        this.index = index;
        this.portNum = String.valueOf(index);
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

    public String getOutputTypeCode() {
        return outputTypeCode;
    }

    public void setOutputTypeCode(String outputTypeCode) {
        this.outputTypeCode = outputTypeCode;
    }

    public String getOutputType() {
        return outputType;
    }

    public void setOutputType(String outputType) {
        this.outputType = outputType;
    }

    @Override
    public String toString() {
        return "OutPortInfo{" +
                "index=" + index +
                ", portNum='" + portNum + '\'' +
                ", outputType='" + outputType + '\'' +
                '}';
    }
}
