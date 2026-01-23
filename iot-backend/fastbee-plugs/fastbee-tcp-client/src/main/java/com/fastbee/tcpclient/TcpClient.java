package com.fastbee.tcpclient;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.fastbee.tcpclient.config.TcpClientConfig;
import com.fastbee.tcpclient.handler.MessageHandlerService;
import com.fastbee.tcpclient.handler.TcpClientChannelInitializer;
import com.fastbee.tcpclient.handler.TcpClientHandler;
import com.fastbee.tcpclient.handler.TcpClientMessageCallback;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

// @Component
@Slf4j
public class TcpClient{
    @Getter
    private final Long id;
    private final TcpClientConfig config;
    private ChannelFuture future;
    private EventLoopGroup group;
    private Bootstrap bootstrap;
    private Channel channel;
    private final AtomicBoolean connected = new AtomicBoolean(false);
    private final AtomicBoolean connecting = new AtomicBoolean(false);
    private final AtomicInteger reconnectAttempts = new AtomicInteger(0);
    @Getter
    private TcpClientMessageCallback messageCallback;
    @Getter
    private MessageHandlerService messageHandlerService;
    @Getter
    private volatile boolean shutdown = false;

    public TcpClient(Long id, TcpClientConfig config, EventLoopGroup group, TcpClientMessageCallback messageCallback, MessageHandlerService messageHandlerService) {
        this.id = id;
        this.config = config;
        this.group = group;
        this.messageCallback = messageCallback;
        this.messageHandlerService = messageHandlerService;
        init();
    }

    public void init() {
        bootstrap = new Bootstrap()
                    .group(this.group)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, config.getConnectTimeout())
                    .option(ChannelOption.SO_KEEPALIVE, true)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .handler(new TcpClientChannelInitializer(config, messageCallback));
    }

    public void connect() {
        if (shutdown) {
            log.warn("[{}] Client is shutdown, cannot connect", id);
            return;
        }

        if (connecting.get()) {
            log.warn("[{}] Connection attempt already in progress", id);
            return;
        }

        if (connected.get()) {
            log.warn("[{}] Already connected to server", id);
            return;
        }

        connecting.set(true);
        String host = config.getHost();
        int port = config.getPort();

        log.debug("[{}] Connecting to server {}:{}", id, host, port);

        ChannelFuture future = bootstrap.connect(host, port);
        future.addListener((ChannelFutureListener) f -> {
            connecting.set(false);
            if (f.isSuccess()) {
                channel = f.channel();
                connected.set(true);
                reconnectAttempts.set(0);
                log.debug("[{}] Successfully connected to server {}:{}", id, host, port);

                // 发布连接成功事件
                // publishConnectionEvent(true);

                channel.closeFuture().addListener((ChannelFutureListener) closeFuture -> {
                    connected.set(false);
                    log.debug("[{}] Connection closed", id);

                    // 发布断开连接事件
                    // publishConnectionEvent(false);

                    if (config.isAutoReconnect() && !shutdown) {
                        scheduleReconnect();
                    } else {
                        shutdown();
                    }
                });
            } else {
                log.error("[{}] Failed to connect to server {}:{}", id, host, port, f.cause());
                if (config.isAutoReconnect() && !shutdown) {
                    scheduleReconnect();
                } else {
                    shutdown();
                }
            }
        });
    }

    private void scheduleReconnect() {
        int attempts = reconnectAttempts.incrementAndGet();
        if (attempts > config.getMaxReconnectAttempts()) {
            log.error("[{}] Max reconnect attempts ({}) reached, giving up", id, config.getMaxReconnectAttempts());
            return;
        }

        // 计算重连延迟：使用指数退避策略
        long delay = calculateReconnectDelay(attempts);
        log.info("[{}] Scheduling reconnect attempt {} in {}ms (exponential backoff: {})",
                id, attempts, delay, config.isUseExponentialBackoff());
        group.schedule(this::connect, delay, TimeUnit.MILLISECONDS);
    }

    /**
     * 计算重连延迟时间，支持指数退避
     */
    private long calculateReconnectDelay(int attempts) {
        if (!config.isUseExponentialBackoff()) {
            return config.getReconnectInterval();
        }
        // 指数退避: baseDelay * 2^(attempts-1)，但不超过 maxReconnectDelay
        // 添加随机抖动避免惊群效应
        long baseDelay = config.getReconnectInterval();
        long exponentialDelay = baseDelay * (1L << Math.min(attempts - 1, 10));  // 防止溢出
        long maxDelay = config.getMaxReconnectDelay();
        long delay = Math.min(exponentialDelay, maxDelay);

        // 添加 ±20% 的随机抖动
        double jitter = 0.8 + Math.random() * 0.4;
        return (long) (delay * jitter);
    }

    public void disconnect() {
        if (channel != null && channel.isActive()) {
            try {
                channel.close();
                if (!shutdown)
                    shutdown();
            } catch(Exception exception) {
                log.error("dissconnect failed: [{}]", exception);
            }
        }
    }

    public boolean isConnected() {
        return connected.get() && channel != null && channel.isActive();
    }

    public boolean send(String message) {
        if (!isConnected()) {
            log.warn("[{}] Cannot send message, not connected to server", id);
            return false;
        }

        channel.writeAndFlush(message).addListener((ChannelFutureListener) future -> {
            if (future.isSuccess()) {
                // log.debug("[{}] Message sent successfully: {}", id, message);
            } else {
                log.error("[{}] Failed to send message: {}", id, message, future.cause());
            }
        });
        return true;
    }

    public void shutdown() {
        log.info("[{}] Shutting down TCP client", id);
        shutdown = true;
        disconnect();
    }
}

