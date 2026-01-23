package com.fastbee.tcpclient.config;

import lombok.Data;

@Data
public class TcpClientConfig {
    private String host;
    private int port;
    private int connectTimeout;
    private int readTimeout;
    private boolean autoReconnect;
    private int reconnectInterval;
    private int maxReconnectAttempts;
    private boolean enabled;

    // 心跳配置
    private int heartbeatInterval = 15000;  // 心跳发送间隔（毫秒）
    private String heartbeatMessage = "PING";  // 心跳消息内容
    private boolean heartbeatEnabled = true;  // 是否启用心跳

    // 指数退避配置
    private int maxReconnectDelay = 30000;  // 最大重连延迟（毫秒）
    private boolean useExponentialBackoff = true;  // 是否使用指数退避

    // 连接池配置
    private int poolSize = 1;  // 连接池大小（每个目标地址）
    private boolean poolEnabled = false;  // 是否启用连接池

    public TcpClientConfig(String host, int port, int connectTimeout, int readTimeout,
        boolean autoReconnect, int reconnectInterval, int maxReconnectAttempts, boolean enabled) {
            this.host = host;
            this.port = port;
            this.connectTimeout = connectTimeout;
            this.readTimeout = readTimeout;
            this.autoReconnect = autoReconnect;
            this.reconnectInterval = reconnectInterval;
            this.maxReconnectAttempts = maxReconnectAttempts;
            this.maxReconnectAttempts = maxReconnectAttempts;
            this.enabled = enabled;
    }
}
