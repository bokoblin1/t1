package com.fastbee.tl1protocol;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

@Data
public class TL1Message {

    /** 命令码 */
    private String command;

    /** 目标标识符 (Target Identifier) */
    private String tid;

    /** 接入标识符 (Access Identifier) */
    private String aid;

    /** 关联标签 (Correlation Tag) - 用于匹配请求和响应 */
    private String ctag;

    /** 参数块 */
    private Map<String, String> parameters = new HashMap<>();

    /** 原始消息内容 */
    private String rawMessage;

    /** 消息类型 */
    private MessageType messageType;

    /** 响应完成码 */
    private String completionCode;

    /** 响应数据 */
    private String responseData;

    /** 错误码 */
    private String errorCode;

    /** 错误描述 */
    private String errorDesc;

    /**
     * 消息类型枚举
     */
    public enum MessageType {
        /** 命令请求 */
        COMMAND,
        /** 响应消息 */
        RESPONSE,
        /** 自主消息（告警等） */
        AUTONOMOUS
    }

    /**
     * 完成码枚举
     */
    public enum CompletionCode {
        /** 命令完成 */
        COMPLD,
        /** 命令拒绝 */
        DENY,
        /** 部分完成 */
        PRTL,
        /** 命令延迟 */
        DELAY
    }

    /**
     * 构建TL1命令字符串
     */
    public String toCommandString() {
        StringBuilder sb = new StringBuilder();
        sb.append(command).append(":");
        sb.append(tid != null ? tid : "").append(":");
        sb.append(aid != null ? aid : "").append(":");
        sb.append(ctag != null ? ctag : "");
        sb.append("::");

        if (!parameters.isEmpty()) {
            boolean first = true;
            for (Map.Entry<String, String> entry : parameters.entrySet()) {
                if (!first) {
                    sb.append(",");
                }
                sb.append(entry.getKey()).append(":").append(entry.getValue());
                first = false;
            }
        }
        sb.append(";");

        return sb.toString();
    }

    /**
     * 判断是否为成功响应
     */
    public boolean isSuccess() {
        return CompletionCode.COMPLD.name().equals(completionCode);
    }

    /**
     * 添加参数
     */
    public TL1Message addParameter(String key, String value) {
        this.parameters.put(key, value);
        return this;
    }

    /**
     * 创建命令消息
     */
    public static TL1Message createCommand(String command, String tid, String aid, String ctag) {
        TL1Message msg = new TL1Message();
        msg.setMessageType(MessageType.COMMAND);
        msg.setCommand(command);
        msg.setTid(tid);
        msg.setAid(aid);
        //TODO ctag
        msg.setCtag(ctag);
        return msg;
    }
}
