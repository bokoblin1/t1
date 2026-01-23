package com.fastbee.iot.service.impl;

import com.fastbee.iot.domain.Device;
import com.fastbee.iot.domain.DeviceCmdDef;
import com.fastbee.iot.domain.DeviceCmdLog;
import com.fastbee.iot.domain.DeviceCmdSendRequest;
import com.fastbee.iot.mapper.DeviceCmdDefMapper;
import com.fastbee.iot.mapper.DeviceCmdLogMapper;
import com.fastbee.iot.service.IDeviceCmdService;
import com.fastbee.iot.service.IDeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 设备命令服务实现
 *
 * @author fastbee
 */
@Service
public class DeviceCmdServiceImpl implements IDeviceCmdService {

    private static final Logger log = LoggerFactory.getLogger(DeviceCmdServiceImpl.class);

    @Autowired
    private DeviceCmdDefMapper cmdDefMapper;

    @Autowired
    private DeviceCmdLogMapper cmdLogMapper;

    @Autowired
    private IDeviceService deviceService;

    /** 参数占位符模式 */
    private static final Pattern PARAM_PATTERN = Pattern.compile("\\{(\\w+)\\}");

    /** 命令发送回调(由TcpClientManager设置) */
    private static BiConsumer<Long, String> commandSender;

    /**
     * 设置命令发送器
     */
    public static void setCommandSender(BiConsumer<Long, String> sender) {
        commandSender = sender;
    }

    @Override
    public List<DeviceCmdDef> getCommandsByCardType(String cardType) {
        return cmdDefMapper.selectByCardType(cardType);
    }

    @Override
    public DeviceCmdDef getCommandDef(String cardType, String cmdCode) {
        return cmdDefMapper.selectByCardTypeAndCmdCode(cardType, cmdCode);
    }

    @Override
    public Long sendCommand(DeviceCmdSendRequest request) {
        // 1. 获取命令定义
        DeviceCmdDef cmdDef = cmdDefMapper.selectByCardTypeAndCmdCode(request.getCardType(), request.getCmdCode());
        if (cmdDef == null) {
            throw new RuntimeException("命令定义不存在: " + request.getCardType() + "/" + request.getCmdCode());
        }

        // 2. 从命令定义获取CTAG
        String ctag = cmdDef.getCtag();
        if (ctag == null || ctag.isEmpty()) {
            throw new RuntimeException("命令定义缺少ctag: " + request.getCardType() + "/" + request.getCmdCode());
        }

        // 3. 获取TID (从设备的sid字段)
        String tid = "";
        Device device = deviceService.selectDeviceByDeviceId(request.getDeviceId());
        if (device != null) {
            log.debug("设备信息: deviceId={}, sid={}, serialNumber={}",
                device.getDeviceId(), device.getSid(), device.getSerialNumber());
            if (device.getSid() != null && !device.getSid().isEmpty()) {
                tid = device.getSid();
            }
        } else {
            log.warn("未找到设备: deviceId={}", request.getDeviceId());
        }

        // 4. 构建命令参数
        Map<String, Object> params = new HashMap<>();
        params.put("tid", tid);
        params.put("aid", request.getSlotCode() != null ? request.getSlotCode() : "");
        params.put("ctag", ctag);
        if (request.getParams() != null) {
            params.putAll(request.getParams());
        }

        // 5. 替换模板参数生成命令
        String cmdContent = buildCommand(cmdDef.getCmdTemplate(), params);

        // 6. 创建日志记录
        DeviceCmdLog cmdLog = new DeviceCmdLog();
        cmdLog.setDeviceId(request.getDeviceId());
        cmdLog.setSlotCode(request.getSlotCode());
        cmdLog.setCardType(request.getCardType());
        cmdLog.setCmdCode(request.getCmdCode());
        cmdLog.setCtag(ctag);
        cmdLog.setCmdContent(cmdContent);
        cmdLog.setParams(toJsonString(request.getParams()));
        cmdLog.setStatus(DeviceCmdLog.STATUS_SENDING);
        cmdLog.setSendTime(new Date());
        // TODO: 从SecurityContext获取当前用户
        cmdLog.setOperator("admin");

        cmdLogMapper.insert(cmdLog);

        // 7. 发送命令
        if (commandSender != null) {
            try {
                commandSender.accept(request.getDeviceId(), cmdContent);
                log.info("命令已发送: deviceId={}, ctag={}, cmd={}", request.getDeviceId(), ctag, cmdContent);
            } catch (Exception e) {
                log.error("命令发送失败: deviceId={}, ctag={}", request.getDeviceId(), ctag, e);
                // 更新状态为失败
                cmdLog.setStatus(DeviceCmdLog.STATUS_FAILED);
                cmdLog.setErrorMessage("发送失败: " + e.getMessage());
                cmdLog.setResponseTime(new Date());
                cmdLogMapper.updateResponse(cmdLog);
                throw new RuntimeException("命令发送失败: " + e.getMessage());
            }
        } else {
            log.warn("命令发送器未设置, 命令未实际发送: {}", cmdContent);
        }

        return cmdLog.getId();
    }

    @Override
    public DeviceCmdLog getCommandResult(Long cmdLogId) {
        return cmdLogMapper.selectById(cmdLogId);
    }

    @Override
    public List<DeviceCmdLog> getCommandHistory(Long deviceId, String slotCode, Integer limit) {
        if (slotCode != null && !slotCode.isEmpty()) {
            return cmdLogMapper.selectByDeviceIdAndSlot(deviceId, slotCode, limit);
        }
        return cmdLogMapper.selectByDeviceId(deviceId, limit);
    }

    @Override
    public void handleCommandResponse(String ctag, boolean success, String responseCode,
                                       String responseData, String errorMessage) {
        // 从数据库查询状态为"发送中"的命令记录
        DeviceCmdLog cmdLog = cmdLogMapper.selectPendingByCtag(ctag);
        if (cmdLog == null) {
            log.warn("未找到CTAG对应的等待响应命令记录: {}", ctag);
            return;
        }

        cmdLog.setStatus(success ? DeviceCmdLog.STATUS_SUCCESS : DeviceCmdLog.STATUS_FAILED);
        cmdLog.setResponseCode(responseCode);
        cmdLog.setResponseData(responseData);
        cmdLog.setErrorMessage(errorMessage);
        cmdLog.setResponseTime(new Date());

        cmdLogMapper.updateResponse(cmdLog);
        log.info("命令响应已处理: ctag={}, success={}, code={}", ctag, success, responseCode);
    }

    @Override
    public List<String> getAllCardTypes() {
        return cmdDefMapper.selectAllCardTypes();
    }

    @Override
    public String previewCommand(DeviceCmdSendRequest request) {
        DeviceCmdDef cmdDef = cmdDefMapper.selectByCardTypeAndCmdCode(request.getCardType(), request.getCmdCode());
        if (cmdDef == null) {
            throw new RuntimeException("命令定义不存在");
        }

        Map<String, Object> params = new HashMap<>();
        params.put("tid", "<TID>");
        params.put("aid", request.getSlotCode() != null ? request.getSlotCode() : "<AID>");
        params.put("ctag", "<CTAG>");
        if (request.getParams() != null) {
            params.putAll(request.getParams());
        }

        return buildCommand(cmdDef.getCmdTemplate(), params);
    }

    @Override
    public Map<String, List<DeviceCmdDef>> getCommandsGroupByCardType() {
        List<DeviceCmdDef> allCmds = cmdDefMapper.selectAllEnabled();
        Map<String, List<DeviceCmdDef>> result = new LinkedHashMap<>();
        for (DeviceCmdDef cmd : allCmds) {
            result.computeIfAbsent(cmd.getCardType(), k -> new ArrayList<>()).add(cmd);
        }
        return result;
    }

    /**
     * 构建命令字符串
     */
    private String buildCommand(String template, Map<String, Object> params) {
        if (template == null || params == null) {
            return template;
        }

        StringBuffer result = new StringBuffer();
        Matcher matcher = PARAM_PATTERN.matcher(template);
        while (matcher.find()) {
            String paramName = matcher.group(1);
            Object value = params.get(paramName);
            String replacement = value != null ? value.toString() : "";
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * 转换Map为JSON字符串
     */
    private String toJsonString(Map<String, Object> params) {
        if (params == null || params.isEmpty()) {
            return null;
        }
        try {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (!first) {
                    sb.append(",");
                }
                sb.append("\"").append(entry.getKey()).append("\":");
                Object value = entry.getValue();
                if (value instanceof String) {
                    sb.append("\"").append(value).append("\"");
                } else {
                    sb.append(value);
                }
                first = false;
            }
            sb.append("}");
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取等待响应的命令（从数据库查询）
     */
    public DeviceCmdLog getPendingCommand(String ctag) {
        return cmdLogMapper.selectPendingByCtag(ctag);
    }
}
