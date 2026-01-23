package com.fastbee.tcpbroker.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.fastbee.common.constant.CacheConstants;
import com.fastbee.common.core.redis.RedisCache;
import com.fastbee.common.utils.spring.SpringUtils;
import com.fastbee.iot.domain.DeviceCmdLog;
import com.fastbee.iot.service.IDeviceCmdService;
import com.fastbee.mq.service.IMqttMessagePublish;
import com.fastbee.tcpbroker.manager.TcpClientManager;
import com.fastbee.tcpclient.handler.MessageHandlerService;
import com.fastbee.tl1command.TL1CommandBuilder;
import com.fastbee.tl1handler.TL1MessageHandler;
import com.fastbee.tl1protocol.TL1DataRow;
import com.fastbee.tl1protocol.TL1Message;
import com.fastbee.tl1protocol.TL1Parser;
import com.github.pagehelper.util.StringUtil;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TL1MessageHandlerImpl implements MessageHandlerService{

    private static TL1MessageHandler messageHandler = new TL1MessageHandler();
    private static TL1Parser parser = new TL1Parser();

    // 用于延迟执行自动查询的调度器
    private static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    // 使用懒加载方式获取Spring Bean，避免启动时上下文未准备好的问题
    private static RedisCache redisCache;
    private static TL1CommandBuilder commandBuilder;
    private static IDeviceCmdService deviceCmdService;

    private static RedisCache getRedisCache() {
        if (redisCache == null) {
            redisCache = SpringUtils.getBean(RedisCache.class);
        }
        return redisCache;
    }

    private static TL1CommandBuilder getCommandBuilder() {
        if (commandBuilder == null) {
            commandBuilder = SpringUtils.getBean(TL1CommandBuilder.class);
        }
        return commandBuilder;
    }

    private static IDeviceCmdService getDeviceCmdService() {
        if (deviceCmdService == null) {
            deviceCmdService = SpringUtils.getBean(IDeviceCmdService.class);
        }
        return deviceCmdService;
    }

    /** 系统内部查询所有槽位的ctag */
    public static final String CTAG_QUERY_ALL_SLOTS = "L10000";

    /** 系统内部槽位详情查询的ctag */
    private static final String CTAG_INTERNAL_SLOT_QUERY = "L20000";

    /** 设置命令后自动查询的ctag */
    private static final String CTAG_AUTO_QUERY = "L30000";

    /** 自动查询重试配置 */
    private static final int AUTO_QUERY_MAX_RETRIES = 3;        // 最大重试次数
    private static final long AUTO_QUERY_RETRY_DELAY_MS = 2000; // 重试间隔（毫秒）
    private static final long AUTO_QUERY_INITIAL_DELAY_MS = 2000; // 首次查询延迟（毫秒）

    /** 存储自动查询重试状态: key="deviceId:slotCode", value=已重试次数 */
    private static final ConcurrentHashMap<String, Integer> autoQueryRetryMap = new ConcurrentHashMap<>();

    @Override
    public void handleMessage(Long id, String message) {
        List<TL1Message> tl1MessageList = parser.parseResponse(message);
        List<TL1DataRow> slotsDataRows = new ArrayList<>();
        // 用于自动查询的重试信息收集
        String lastAutoQuerySlotCode = null;
        String lastAutoQueryTid = null;
        boolean hasAutoQuery = false;

        for (TL1Message tl1Message : tl1MessageList) {
            if (ObjectUtil.isNotEmpty(tl1Message)) {
                if (tl1Message.getMessageType() == TL1Message.MessageType.AUTONOMOUS) {
                    messageHandler.handleAutonomousMessage(id, tl1Message);
                } else if (tl1Message.getMessageType() == TL1Message.MessageType.RESPONSE) {
                    String ctag = tl1Message.getCtag();

                    // 检查响应类型：用户命令ctag以L0开头(L00001-L00083)
                    boolean isUserCommand = ctag != null && ctag.startsWith("L0");
                    boolean isAllSlotsQuery = CTAG_QUERY_ALL_SLOTS.equals(ctag);
                    boolean isInternalQuery = CTAG_INTERNAL_SLOT_QUERY.equals(ctag);
                    boolean isAutoQuery = CTAG_AUTO_QUERY.equals(ctag);

                    if (isUserCommand) {
                        // 用户命令：查数据库获取详情
                        DeviceCmdLog pendingCmd = getDeviceCmdService().getPendingCommand(ctag);
                        if (pendingCmd != null) {
                            // 更新数据库、推送MQTT
                            handleCommandResponse(tl1Message);

                            // 如果是RTRV-EQPT命令，同时保存槽位数据到Redis
                            if ("RTRV-EQPT".equals(pendingCmd.getCmdCode())) {
                                List<TL1DataRow> dataRows = parser.parseResponseData(tl1Message.getResponseData(), null);
                                for (TL1DataRow tl1DataRow : dataRows) {
                                    if (StringUtil.isNotEmpty(tl1DataRow.getAid()) && !tl1DataRow.getAid().startsWith("\"")) {
                                        slotsDataRows.add(tl1DataRow);
                                    }
                                }
                            }
                        }
                    } else if (isAutoQuery) {
                        // 设置命令后的自动查询响应：只收集数据，不在循环内保存
                        hasAutoQuery = true;
                        String responseData = tl1Message.getResponseData();
                        lastAutoQueryTid = tl1Message.getTid();
                        if (StringUtil.isEmpty(responseData)) {
                            log.warn("自动查询响应数据为空: ctag={}", tl1Message.getCtag());
                        } else {
                            List<TL1DataRow> dataRows = parser.parseResponseData(responseData, null);
                            // 解析数据，收集到slotsDataRows中
                            for (TL1DataRow tl1DataRow : dataRows) {
                                if (StringUtil.isNotEmpty(tl1DataRow.getAid()) && !tl1DataRow.getAid().startsWith("\"")) {
                                    slotsDataRows.add(tl1DataRow);
                                    lastAutoQuerySlotCode = tl1DataRow.getAid();
                                }
                            }
                        }
                    } else if (isInternalQuery) {
                        // 内部槽位详情查询的响应：保存到Redis
                        List<TL1DataRow> dataRows = parser.parseResponseData(tl1Message.getResponseData(), null);
                        for (TL1DataRow tl1DataRow : dataRows) {
                            if (StringUtil.isNotEmpty(tl1DataRow.getAid()) && !tl1DataRow.getAid().startsWith("\"")) {
                                slotsDataRows.add(tl1DataRow);
                            }
                        }
                    } else if (isAllSlotsQuery) {
                        // 系统内部查询所有槽位的响应
                        List<TL1DataRow> dataRows = parser.parseResponseData(tl1Message.getResponseData(), ":");
                        rtrvAllSlotsReceive(id, tl1Message.getTid(), dataRows);
                    }
                }
            }
        }

        // 循环结束后统一保存数据（只通知一次）
        if (!slotsDataRows.isEmpty()) {
            boolean hasChange = saveSlots(id, slotsDataRows);

            // 处理自动查询的重试逻辑
            if (hasAutoQuery && lastAutoQuerySlotCode != null) {
                String retryKey = id + ":" + lastAutoQuerySlotCode;
                if (hasChange) {
                    // 有变动，清除重试状态
                    autoQueryRetryMap.remove(retryKey);
                } else {
                    // 无变动，检查是否需要重试
                    int retryCount = autoQueryRetryMap.getOrDefault(retryKey, 0);
                    if (retryCount < AUTO_QUERY_MAX_RETRIES) {
                        autoQueryRetryMap.put(retryKey, retryCount + 1);
                        final Long finalDeviceId = id;
                        final String finalSlotCode = lastAutoQuerySlotCode;
                        final String finalTid = lastAutoQueryTid;
                        scheduler.schedule(() -> {
                            try {
                                TL1Message queryMsg = getCommandBuilder().rtrvSlot(finalTid, finalSlotCode, CTAG_AUTO_QUERY);
                                TcpClientManager.sendMessage(finalDeviceId, queryMsg.toCommandString());
                            } catch (Exception e) {
                                log.error("重试查询失败: deviceId={}, slotCode={}", finalDeviceId, finalSlotCode, e);
                                autoQueryRetryMap.remove(finalDeviceId + ":" + finalSlotCode);
                            }
                        }, AUTO_QUERY_RETRY_DELAY_MS, TimeUnit.MILLISECONDS);
                    } else {
                        autoQueryRetryMap.remove(retryKey);
                    }
                }
            }
        }
    }

    /**
     * 保存槽位数据到Redis，如果有变动则通知前端刷新
     * @return true=有变动, false=无变动
     */
    public boolean saveSlots(Long id, List<TL1DataRow> dataRows) {
        Map<String, String> newDataMap = new HashMap<>();
        boolean hasChange = false;

        for (TL1DataRow dataRow : dataRows) {
            if (StringUtil.isNotEmpty(dataRow.getAid())) {
                newDataMap.put(dataRow.getAid(), dataRow.getData());
            }
        }

        // 检测是否有任何变动
        String key = CacheConstants.DEVICE_DATA + Long.toString(id);
        for (Map.Entry<String, String> entry : newDataMap.entrySet()) {
            Object oldData = getRedisCache().getCacheMapValue(key, entry.getKey());
            if (oldData == null || !entry.getValue().equals(oldData.toString())) {
                hasChange = true;
                break;
            }
        }

        // 保存到Redis
        getRedisCache().hashPutAll(key, newDataMap);

        // 有变动则推送一次刷新通知
        if (hasChange) {
            pushSlotRefreshToMqtt(id, null);
        }

        return hasChange;
    }

    public void rtrvAllSlotsReceive(Long id, String tid, List<TL1DataRow> dataRows) {
        // TODO 整体需要考量
        // log.debug("RTRV-EQPT received {}", dataRows.toString());
        // StringBuilder msgBuilder = new StringBuilder();
        // Set<String> aids = new HashSet<>();
        for (TL1DataRow dataRow : dataRows) {
            if (StringUtil.isNotEmpty(dataRow.getAttribute("BOARD_TYPE")) 
                && !"O".equals(dataRow.getAttribute("BOARD_TYPE"))
                && !"IDNV".equals(dataRow.getAttribute("BOARD_TYPE"))) {
                String aid = dataRow.getAid();
                // 发送RTRV-EQPT查询槽位详情
                TL1Message tMsg = getCommandBuilder().rtrvSlot(tid, aid, CTAG_INTERNAL_SLOT_QUERY);
                rtrvSlots(id, tMsg.toCommandString());
                // msgBuilder.append(tMsg.toCommandString());
                // aids.add(aid);
            } else {
                String key = CacheConstants.DEVICE_DATA + Long.toString(id);
                getRedisCache().delHashValue(key, dataRow.getAid());
            }
        }
        // String key = CacheConstants.DEVICE_DATA + Long.toString(id);
        // Map<String, Object> map = getRedisCache().getCacheMap(key);
        // for (String s : map.keySet()) {
        //     if (!aids.contains(s)) {
        //         getRedisCache().delHashValue(key, s);
        //     }
        // }
        // String msg = msgBuilder.toString();
        // if (!StringUtil.isEmpty(msg)) {
        //     // log.debug("rtrvSlots:{}", msg);
        //     rtrvSlots(id, msg);
        // }
    }

    @Override
    public void queryAllSlots(Long id, String tid, String ctag) {
        // 如果没有传入ctag，使用系统内部查询的ctag
        String queryCtag = (ctag != null && !ctag.isEmpty()) ? ctag : CTAG_QUERY_ALL_SLOTS;
        TL1Message tMsg = getCommandBuilder().rtrvAllSlots(tid, queryCtag);
        TcpClientManager.sendMessage(id, tMsg.toCommandString());
    }

    public void rtrvSlots(Long id, String msg) {
        TcpClientManager.sendMessage(id, msg);
    }

    /**
     * 处理命令发送系统的响应
     */
    private void handleCommandResponse(TL1Message message) {
        String ctag = message.getCtag();
        String completionCode = message.getCompletionCode();
        boolean success = TL1Message.CompletionCode.COMPLD.name().equals(completionCode);
        String responseCode = completionCode != null ? completionCode : "UNKNOWN";
        String responseData = message.getResponseData();
        String errorMessage = null;

        if (!success) {
            // 提取错误信息
            if (responseData != null && !responseData.isEmpty()) {
                errorMessage = responseData;
            } else {
                errorMessage = "命令执行失败: " + responseCode;
            }
        }

        try {
            // 1. 获取等待响应的命令
            IDeviceCmdService cmdService = getDeviceCmdService();
            DeviceCmdLog pendingCmd = cmdService.getPendingCommand(ctag);
            Long deviceId = null;
            Long cmdLogId = null;
            if (pendingCmd != null) {
                deviceId = pendingCmd.getDeviceId();
                cmdLogId = pendingCmd.getId();
            }

            // 2. 处理命令响应(更新数据库)
            cmdService.handleCommandResponse(ctag, success, responseCode, responseData, errorMessage);

            // 3. 推送命令执行结果到MQTT(通知网页客户端)
            if (deviceId != null) {
                pushCommandResultToMqtt(deviceId, cmdLogId, ctag, success, responseCode, responseData, errorMessage);
            }

            // 4. 如果是设置命令且成功，自动发送RTRV-EQPT查询该槽位
            if (success && pendingCmd != null && isSetCommand(pendingCmd.getCmdCode())) {
                String slotCode = pendingCmd.getSlotCode();
                String tid = message.getTid();
                if (slotCode != null && !slotCode.isEmpty() && tid != null) {
                    // 延迟发送RTRV-EQPT查询命令，等待设备配置更新
                    final Long finalDeviceId = deviceId;
                    final String finalSlotCode = slotCode;
                    final String finalTid = tid;
                    scheduler.schedule(() -> {
                        try {
                            TL1Message queryMsg = getCommandBuilder().rtrvSlot(finalTid, finalSlotCode, CTAG_AUTO_QUERY);
                            TcpClientManager.sendMessage(finalDeviceId, queryMsg.toCommandString());
                        } catch (Exception e) {
                            log.error("自动查询失败: deviceId={}, slotCode={}", finalDeviceId, finalSlotCode, e);
                        }
                    }, AUTO_QUERY_INITIAL_DELAY_MS, TimeUnit.MILLISECONDS);
                }
            }
        } catch (Exception e) {
            log.error("处理命令响应失败: ctag={}", ctag, e);
        }
    }

    /**
     * 判断是否为设置命令（非查询命令）
     */
    private boolean isSetCommand(String cmdCode) {
        if (cmdCode == null) return false;
        // 查询命令以RTRV开头，其他都是设置命令
        return !cmdCode.startsWith("RTRV");
    }

    /**
     * 推送命令执行结果到MQTT
     */
    private void pushCommandResultToMqtt(Long deviceId, Long cmdLogId, String ctag,
                                         boolean success, String responseCode,
                                         String responseData, String errorMessage) {
        try {
            IMqttMessagePublish mqttMessagePublish = SpringUtils.getBean(IMqttMessagePublish.class);
            mqttMessagePublish.pushCommandResult(
                deviceId,
                cmdLogId,
                ctag,
                success,
                responseCode,
                responseData,
                errorMessage
            );
        } catch (Exception e) {
            log.error("推送命令结果到MQTT失败: ctag={}", ctag, e);
        }
    }

    /**
     * 推送槽位刷新通知到MQTT
     */
    private void pushSlotRefreshToMqtt(Long deviceId, String slotCode) {
        try {
            IMqttMessagePublish mqttMessagePublish = SpringUtils.getBean(IMqttMessagePublish.class);
            mqttMessagePublish.pushSlotRefresh(deviceId, slotCode);
        } catch (Exception e) {
            log.error("推送槽位刷新通知失败: deviceId={}, slotCode={}", deviceId, slotCode, e);
        }
    }
}
