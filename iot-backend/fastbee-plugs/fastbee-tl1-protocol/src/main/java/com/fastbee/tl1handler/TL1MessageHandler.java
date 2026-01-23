package com.fastbee.tl1handler;
import lombok.extern.slf4j.Slf4j;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.fastbee.tl1protocol.TL1DataRow;
import com.fastbee.tl1protocol.TL1Message;
import com.fastbee.tl1protocol.TL1Parser;

/**
 * TL1消息处理器
 * 处理自主消息（告警、事件等）
 *
 * @author fastbee
 * @date 2026-01-11
 */
@Slf4j
@Component
public class TL1MessageHandler{

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private TL1Parser parser;

    /**
     * 处理自主消息
     *
     * @param deviceId 设备ID
     * @param message 自主消息
     */
    public void handleAutonomousMessage(Long deviceId, TL1Message message) {
        String command = message.getCommand();
        log.info("收到自主消息: deviceId={}, command={}", deviceId, command);

        if (command == null) {
            return;
        }

        // 根据命令类型分发处理
        if (command.startsWith("ALM") || command.contains("ALARM")) {
            handleAlarmMessage(deviceId, message);
        } else if (command.startsWith("EVT") || command.contains("EVENT")) {
            handleEventMessage(deviceId, message);
        } else if (command.contains("CHNG") || command.contains("CHANGE")) {
            handleChangeMessage(deviceId, message);
        } else {
            log.debug("未处理的自主消息类型: {}", command);
        }
    }

    /**
     * 处理告警消息
     */
    private void handleAlarmMessage(Long deviceId, TL1Message message) {
        log.info("处理告警消息: deviceId={}", deviceId);

        // 解析告警数据
        java.util.List<TL1DataRow> dataRows = parser.parseResponseData(message.getResponseData(), null);

        for (TL1DataRow row : dataRows) {
            String aid = row.getAid();
            String almCode = row.getAttribute("ALMCODE");
            String almSeverity = row.getAttribute("NTFCNCDE", "MN"); // 默认次要告警
            String almDesc = row.getAttribute("DESC", "");

            log.info("告警: aid={}, code={}, severity={}, desc={}", aid, almCode, almSeverity, almDesc);

            // 发布告警事件
            eventPublisher.publishEvent(new TL1AlarmEvent(this, deviceId, aid, almCode, almSeverity, almDesc));
        }
    }

    /**
     * 处理事件消息
     */
    private void handleEventMessage(Long deviceId, TL1Message message) {
        log.info("处理事件消息: deviceId={}", deviceId);

        java.util.List<TL1DataRow> dataRows = parser.parseResponseData(message.getResponseData(), null);
        for (TL1DataRow row : dataRows) {
            String aid = row.getAid();
            String eventType = row.getAttribute("EVTTYPE");
            String eventDesc = row.getAttribute("DESC", "");

            log.info("事件: aid={}, type={}, desc={}", aid, eventType, eventDesc);

            // 发布事件
            eventPublisher.publishEvent(new TL1EventMessage(this, deviceId, aid, eventType, eventDesc));
        }
    }

    /**
     * 处理状态变化消息
     */
    private void handleChangeMessage(Long deviceId, TL1Message message) {
        log.info("处理状态变化消息: deviceId={}", deviceId);

        java.util.List<TL1DataRow> dataRows = parser.parseResponseData(message.getResponseData(), null);
        for (TL1DataRow row : dataRows) {
            String aid = row.getAid();
            log.debug("状态变化: aid={}, attributes={}", aid, row.getAttributes());

            // 发布状态变化事件
            eventPublisher.publishEvent(new TL1StatusChangeEvent(this, deviceId, aid, row.getAttributes()));
        }
    }

    // ========== 事件类定义 ==========

    /**
     * TL1告警事件
     */
    public static class TL1AlarmEvent extends org.springframework.context.ApplicationEvent {
        private final Long deviceId;
        private final String aid;
        private final String alarmCode;
        private final String severity;
        private final String description;

        public TL1AlarmEvent(Object source, Long deviceId, String aid, String alarmCode,
                            String severity, String description) {
            super(source);
            this.deviceId = deviceId;
            this.aid = aid;
            this.alarmCode = alarmCode;
            this.severity = severity;
            this.description = description;
        }

        public Long getDeviceId() { return deviceId; }
        public String getAid() { return aid; }
        public String getAlarmCode() { return alarmCode; }
        public String getSeverity() { return severity; }
        public String getDescription() { return description; }
    }

    /**
     * TL1事件消息
     */
    public static class TL1EventMessage extends org.springframework.context.ApplicationEvent {
        private final Long deviceId;
        private final String aid;
        private final String eventType;
        private final String description;

        public TL1EventMessage(Object source, Long deviceId, String aid,
                              String eventType, String description) {
            super(source);
            this.deviceId = deviceId;
            this.aid = aid;
            this.eventType = eventType;
            this.description = description;
        }

        public Long getDeviceId() { return deviceId; }
        public String getAid() { return aid; }
        public String getEventType() { return eventType; }
        public String getDescription() { return description; }
    }

    /**
     * TL1状态变化事件
     */
    public static class TL1StatusChangeEvent extends org.springframework.context.ApplicationEvent {
        private final Long deviceId;
        private final String aid;
        private final java.util.Map<String, String> attributes;

        public TL1StatusChangeEvent(Object source, Long deviceId, String aid,
                                    java.util.Map<String, String> attributes) {
            super(source);
            this.deviceId = deviceId;
            this.aid = aid;
            this.attributes = attributes;
        }

        public Long getDeviceId() { return deviceId; }
        public String getAid() { return aid; }
        public java.util.Map<String, String> getAttributes() { return attributes; }
    }
}
