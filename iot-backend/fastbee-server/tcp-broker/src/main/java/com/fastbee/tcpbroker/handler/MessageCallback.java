package com.fastbee.tcpbroker.handler;


import com.fastbee.common.enums.DeviceStatus;
import com.fastbee.common.utils.spring.SpringUtils;
import com.fastbee.iot.domain.Device;
import com.fastbee.iot.service.IDeviceService;
import com.fastbee.mq.service.IMqttMessagePublish;
import com.fastbee.tcpbroker.manager.TcpClientManager;
import com.fastbee.tcpbroker.service.impl.TL1MessageHandlerImpl;
import com.fastbee.tcpclient.handler.TcpClientMessageCallback;
import com.fastbee.tl1handler.TL1MessageHandler;
import com.fastbee.tl1protocol.TL1Parser;

import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;

// @Service
@Slf4j
public class MessageCallback implements TcpClientMessageCallback{

    Long id;
    Device device;
    private IDeviceService deviceService = SpringUtils.getBean(IDeviceService.class);
    private IMqttMessagePublish mqttMessagePublish = SpringUtils.getBean(IMqttMessagePublish.class);
    TL1MessageHandler messageHandler = new TL1MessageHandler();

    public MessageCallback(Long id, Device device) {
        this.id = id;
        this.device = device;
    }
    @Override
    public void onMessage(ChannelHandlerContext ctx, String message) {
        TcpClientManager.getClient(id).getMessageHandlerService().handleMessage(id, message);
    }

    public void onConnected(ChannelHandlerContext ctx) {
        device.setStatus(DeviceStatus.ONLINE.getType());
        deviceService.updateDeviceStatus(device);
        mqttMessagePublish.pushDeviceStatus(device, DeviceStatus.ONLINE);
    }
    public void onDisconnected(ChannelHandlerContext ctx) {
        TcpClientManager.removeClient(id);
        device.setStatus(DeviceStatus.OFFLINE.getType());
        deviceService.updateDeviceStatus(device);
        mqttMessagePublish.pushDeviceStatus(device, DeviceStatus.OFFLINE);
    }
    public void onError(ChannelHandlerContext ctx, Throwable cause) {
        TcpClientManager.removeClient(id);
        device.setStatus(DeviceStatus.OFFLINE.getType());
        deviceService.updateDeviceStatus(device);
        mqttMessagePublish.pushDeviceStatus(device, DeviceStatus.OFFLINE);
    }
    public void onReadIdle(ChannelHandlerContext ctx) {

    }  // 读空闲回调
    public void onWriteIdle(ChannelHandlerContext ctx) {

    }  // 写空闲回调（用于发送心跳）
}
