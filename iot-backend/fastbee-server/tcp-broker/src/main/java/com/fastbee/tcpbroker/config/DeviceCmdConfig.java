package com.fastbee.tcpbroker.config;

import com.fastbee.tcpbroker.manager.TcpClientManager;
import com.fastbee.iot.service.impl.DeviceCmdServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * 设备命令配置
 * 用于初始化命令发送器
 *
 * @author fastbee
 */
@Component
public class DeviceCmdConfig {

    private static final Logger log = LoggerFactory.getLogger(DeviceCmdConfig.class);

    @PostConstruct
    public void init() {
        // 设置命令发送器
        DeviceCmdServiceImpl.setCommandSender((deviceId, message) -> {
            boolean sent = TcpClientManager.sendMessage(deviceId, message);
            if (!sent) {
                throw new RuntimeException("TCP连接不可用或发送失败");
            }
        });

        log.info("设备命令发送器已配置");
    }
}
