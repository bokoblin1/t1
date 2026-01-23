package com.fastbee.tl1protocol;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import com.fastbee.common.utils.StringUtils;
import com.github.pagehelper.util.StringUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * TL1协议解析器
 *
 * @author fastbee
 * @date 2026-01-11
 */
@Slf4j
@Component
public class TL1Parser {

    /** 响应头部模式: TID DATE TIME */
    private static final Pattern RESPONSE_HEADER_PATTERN =
        Pattern.compile("^\\s*(\\S+)\\s+(\\d{4}-\\d{2}-\\d{2})\\s+(\\d{2}:\\d{2}:\\d{2})\\s*$");

    /** 响应状态行模式: M CTAG COMPLD/DENY */
    private static final Pattern RESPONSE_STATUS_PATTERN =
        Pattern.compile("^\\s*M\\s+(\\S+)\\s+(COMPLD|DENY|PRTL|DELAY)\\s*$");

    /** 自主消息头部模式 */
    private static final Pattern AUTONOMOUS_HEADER_PATTERN =
        Pattern.compile("^\\s*(\\S+)\\s+(\\d{4}-\\d{2}-\\d{2})\\s+(\\d{2}:\\d{2}:\\d{2})\\s*$");

    /** 自主消息状态行模式: A CTAG REPT EVT/ALM */
    private static final Pattern AUTONOMOUS_STATUS_PATTERN =
        Pattern.compile("^\\s*[A*]\\s+(\\S+)\\s+REPT\\s+(\\S+)\\s*$");

    /** 消息结束标记 */
    private static final String MESSAGE_TERMINATOR = ";";

    public List<TL1Message> parseResponse(String rawMessage) {
        List<TL1Message> results = new ArrayList<>();
        if (StringUtils.isEmpty(rawMessage))
            return results;
        if (!rawMessage.endsWith(";")) {
            int i = rawMessage.lastIndexOf(";");
            if (i < 0)
                rawMessage = "";
            else
                rawMessage = rawMessage.substring(0, rawMessage.lastIndexOf(";"));
        }
            
        String[] rawMsgs = rawMessage.split(";");
        for (String rawMsg : rawMsgs) {
            results.add(parseOneResponse(rawMsg));
        }
        return results;
    }
    /**
     * 解析TL1响应消息
     *
     * @param rawMessage 原始消息
     * @return 解析后的TL1消息对象
     */
    public TL1Message parseOneResponse(String rawMessage) {
        if (rawMessage == null || rawMessage.trim().isEmpty()) {
            return null;
        }

        TL1Message message = new TL1Message();
        message.setRawMessage(rawMessage);

        String[] lines = rawMessage.split("\\r?\\n");
        if (lines.length < 2) {
            log.warn("TL1消息格式不完整: {}", rawMessage);
            return null;
        }

        int lineIndex = 0;

        // 跳过空行
        while (lineIndex < lines.length && lines[lineIndex].trim().isEmpty()) {
            lineIndex++;
        }

        // 解析头部行
        if (lineIndex < lines.length) {
            Matcher headerMatcher = RESPONSE_HEADER_PATTERN.matcher(lines[lineIndex]);
            if (headerMatcher.matches()) {
                message.setTid(headerMatcher.group(1));
                lineIndex++;
            }
        }

        // 解析状态行
        while (lineIndex < lines.length) {
            String line = lines[lineIndex].trim();

            // 检查是否为响应状态行
            Matcher statusMatcher = RESPONSE_STATUS_PATTERN.matcher(line);
            if (statusMatcher.matches()) {
                message.setCtag(statusMatcher.group(1));
                message.setCompletionCode(statusMatcher.group(2));
                message.setMessageType(TL1Message.MessageType.RESPONSE);
                lineIndex++;
                break;
            }

            // 检查是否为自主消息状态行
            Matcher autoMatcher = AUTONOMOUS_STATUS_PATTERN.matcher(line);
            if (autoMatcher.matches()) {
                message.setCtag(autoMatcher.group(1));
                message.setCommand(autoMatcher.group(2));
                message.setMessageType(TL1Message.MessageType.AUTONOMOUS);
                lineIndex++;
                break;
            }

            lineIndex++;
        }

        // 解析数据块
        StringBuilder dataBuilder = new StringBuilder();
        while (lineIndex < lines.length) {
            String line = lines[lineIndex];
            if (line.trim().equals(MESSAGE_TERMINATOR)) {
                break;
            }
            // 移除引号
            String data = line.trim();
            if (data.startsWith("\"") && data.endsWith("\"")) {
                data = data.substring(1, data.length() - 1);
            }
            if (dataBuilder.length() > 0) {
                dataBuilder.append("\n");
            }
            dataBuilder.append(data);
            lineIndex++;
        }
        message.setResponseData(dataBuilder.toString());

        // 如果是DENY，解析错误信息
        if (TL1Message.CompletionCode.DENY.name().equals(message.getCompletionCode())) {
            parseErrorInfo(message);
        }

        return message;
    }

    /**
     * 解析错误信息
     */
    private void parseErrorInfo(TL1Message message) {
        String data = message.getResponseData();
        if (data != null && !data.isEmpty()) {
            // 错误格式通常为: ERCD=code ERDS="description"
            Pattern errorPattern = Pattern.compile("ERCD=(\\S+)");
            Matcher matcher = errorPattern.matcher(data);
            if (matcher.find()) {
                message.setErrorCode(matcher.group(1));
            }

            Pattern descPattern = Pattern.compile("ERDS=\"([^\"]+)\"");
            Matcher descMatcher = descPattern.matcher(data);
            if (descMatcher.find()) {
                message.setErrorDesc(descMatcher.group(1));
            }
        }
    }

    /**
     * 解析响应数据为键值对列表
     *
     * @param responseData 响应数据
     * @return 解析后的数据行列表
     */
    public List<TL1DataRow> parseResponseData(String responseData, String split) {
        String sp = StringUtil.isEmpty(split) ? "\\r?\\n" : split;
        List<TL1DataRow> rows = new ArrayList<>();
        if (responseData == null || responseData.isEmpty()) {
            return rows;
        }

        // String[] lines = responseData.split("\\r?\\n");
        String[] lines = responseData.split(sp);
        for (String line : lines) {
            if (line.trim().isEmpty()) {
                continue;
            }
            TL1DataRow row = parseDataRow(line);
            if (row != null) {
                rows.add(row);
            }
        }
        return rows;
    }

    /**
     * 解析单行数据
     * 支持两种格式：
     * 1. 标准格式: "AID:PARAM1=VALUE1,PARAM2=VALUE2"
     * 2. 设备响应格式: "a,S,V1.0.0,V2.0.0:b,S,V1.0.0,V2.0.0"
     */
    private TL1DataRow parseDataRow(String line) {
        TL1DataRow row = new TL1DataRow();

        String data = line.trim();
        row.setData(data);
        if (data.startsWith("\"") && data.endsWith("\"")) {
            data = data.substring(1, data.length() - 1);
        }

        // 尝试判断数据格式
        if (data.contains("=")) {
            // 标准键值对格式: AID:PARAM1=VALUE1,PARAM2=VALUE2
            int colonIndex = data.indexOf(':');
            if (colonIndex > 0) {
                row.setAid(data.substring(0, colonIndex));
                String params = data.substring(colonIndex + 1);
                parseParameters(params, row);
            } else {
                parseParameters(data, row);
            }
        } else {
            // 设备槽位响应格式: slotCode,type,version1,version2,...
            parseSlotData(data, row);
        }

        return row;
    }

    /**
     * 解析参数列表 (键值对格式)
     */
    private void parseParameters(String params, TL1DataRow row) {
        String[] pairs = params.split(",");
        for (String pair : pairs) {
            int eqIndex = pair.indexOf('=');
            if (eqIndex > 0) {
                String key = pair.substring(0, eqIndex).trim();
                String value = pair.substring(eqIndex + 1).trim();
                row.addAttribute(key, value);
            }
        }
    }

    /**
     * 解析槽位数据 (设备响应格式)
     * 格式: slotCode,boardType,versionMCU,versionFPGA,versionCPLD,versionPCB
     */
    private void parseSlotData(String data, TL1DataRow row) {
        String[] parts = data.split(",");
        if (parts.length >= 1) {
            row.setAid(parts[0].trim());
        }
        if (parts.length >= 2) {
            row.addAttribute("BOARD_TYPE", parts[1].trim());
        }
        if (parts.length >= 3) {
            row.addAttribute("VERSION_MCU", parts[2].trim());
        }
        if (parts.length >= 4) {
            row.addAttribute("VERSION_FPGA", parts[3].trim());
        }
        if (parts.length >= 5) {
            row.addAttribute("VERSION_CPLD", parts[4].trim());
        }
        if (parts.length >= 6) {
            row.addAttribute("VERSION_PCB", parts[5].trim());
        }
    }

    /**
     * 解析多槽位响应数据
     * 格式: a,S,V1.0.0,V2.0.0:b,S,V1.0.0,V2.0.0:...
     */
    public List<TL1DataRow> parseMultiSlotResponse(String responseData) {
        List<TL1DataRow> rows = new ArrayList<>();
        if (responseData == null || responseData.isEmpty()) {
            return rows;
        }

        // 按冒号分割多个槽位数据
        String[] slotDataArray = responseData.split(":");
        for (String slotData : slotDataArray) {
            if (!slotData.trim().isEmpty()) {
                TL1DataRow row = new TL1DataRow();
                parseSlotData(slotData.trim(), row);
                rows.add(row);
            }
        }
        return rows;
    }
}
