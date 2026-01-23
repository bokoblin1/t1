package com.fastbee.tcpbroker.manager;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.annotation.PostConstruct;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.fastbee.iot.domain.Device;
import com.fastbee.tcpbroker.handler.MessageCallback;
import com.fastbee.tcpbroker.service.impl.TL1MessageHandlerImpl;
import com.fastbee.tcpclient.TcpClient;
import com.fastbee.tcpclient.config.TcpClientConfig;
import com.fastbee.tcpclient.handler.MessageHandlerService;
import com.fastbee.tcpclient.handler.TcpClientMessageCallback;

import cn.hutool.core.util.ObjectUtil;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import lombok.extern.slf4j.Slf4j;

@Slf4j
// @Component
public class TcpClientManager {

    private static int workerThreads = Math.max(1, Runtime.getRuntime().availableProcessors() * 2);
    // private final ApplicationEventPublisher eventPublisher;
    private static Map<Long, TcpClient> clients = new ConcurrentHashMap<>();
    private static EventLoopGroup group = new NioEventLoopGroup(workerThreads);
    private final AtomicBoolean healthCheckEnabled = new AtomicBoolean(false);

    // 消息队列：每个设备一个队列
    private static Map<Long, LinkedBlockingQueue<String>> messageQueues = new ConcurrentHashMap<>();
    // 消息发送调度器
    private static ScheduledExecutorService messageScheduler = Executors.newScheduledThreadPool(4);
    // 每个设备的发送任务是否已启动
    private static Map<Long, AtomicBoolean> senderStarted = new ConcurrentHashMap<>();
    // 消息发送间隔（毫秒），可根据设备能力调整
    private static final long MESSAGE_INTERVAL_MS = 100;
    // 单个设备的消息队列最大容量
    private static final int MAX_QUEUE_SIZE = 1000;

    // public static TcpClientManager(ApplicationEventPublisher eventPublisher) {
    //     this.eventPublisher = eventPublisher;
    // }

    // @PostConstruct
    // public static void init() {
    //     getActualWorkerThreads();
    //     group = new NioEventLoopGroup(workerThreads);
    //     log.debug("EventLoopGroup initialized with {} worker threads", workerThreads);
    // }

    public static void createAndConnectClient(Long id, Device device, TcpClientConfig config) {
        TcpClientMessageCallback messageCallback = new MessageCallback(id, device);
        MessageHandlerService messageHandlerService;
        //TODO
        // if ("tl1".equals(device.getProtocol())) {
            messageHandlerService = new TL1MessageHandlerImpl();
        // }
        TcpClient client = new TcpClient(id, config, group, messageCallback, messageHandlerService);
        client.connect();
        clients.put(id, client);
        log.debug("Created TCP client '{}' connecting to {}:{}", id, config.getHost(), config.getPort());
    }

    public static TcpClient getClient(Long id) {
        TcpClient client = clients.get(id);
        if (ObjectUtil.isNotNull(client) && client.isShutdown()) {
            clients.remove(id);
            return null;
        }
        return client;
    }

    public static boolean removeClient(Long id) {
        TcpClient client = clients.remove(id);
        if (client != null) {
            client.shutdown();
            // 清理消息队列和发送状态
            messageQueues.remove(id);
            senderStarted.remove(id);
            log.debug("Removed TCP client '{}'", id);
            return true;
        }
        return false;
    }

    /**
     * 发送消息（通过队列，受速率控制）
     * 消息会被放入队列，按固定间隔发送，避免瞬时大量消息导致设备处理不过来
     */
    public static boolean sendMessage(Long id, String message) {
        TcpClient client = TcpClientManager.getClient(id);
        if (ObjectUtil.isNull(client)) {
            log.warn("TCP client '{}' not found", id);
            return false;
        }

        if (!client.isConnected()) {
            log.warn("TCP client '{}' is not connected", id);
            return false;
        }

        // 获取或创建该设备的消息队列
        LinkedBlockingQueue<String> queue = messageQueues.computeIfAbsent(id,
            k -> new LinkedBlockingQueue<>(MAX_QUEUE_SIZE));

        // 尝试将消息加入队列
        boolean offered = queue.offer(message);
        if (!offered) {
            log.warn("TCP client '{}' message queue is full, dropping message", id);
            return false;
        }

        // 确保该设备的发送任务已启动
        ensureSenderStarted(id);
        return true;
    }

    /**
     * 立即发送消息（绕过队列，不受速率控制）
     * 仅用于需要立即发送的紧急消息，如心跳、登录等
     */
    public static boolean sendMessageImmediately(Long id, String message) {
        TcpClient client = TcpClientManager.getClient(id);
        if (ObjectUtil.isNull(client)) {
            log.warn("TCP client '{}' not found", id);
            return false;
        }

        if (!client.isConnected()) {
            log.warn("TCP client '{}' is not connected", id);
            return false;
        }

        return client.send(message);
    }

    /**
     * 确保该设备的消息发送任务已启动
     */
    private static void ensureSenderStarted(Long id) {
        AtomicBoolean started = senderStarted.computeIfAbsent(id, k -> new AtomicBoolean(false));
        if (started.compareAndSet(false, true)) {
            // 启动该设备的消息发送任务
            messageScheduler.scheduleWithFixedDelay(
                () -> processSendQueue(id),
                0,
                MESSAGE_INTERVAL_MS,
                TimeUnit.MILLISECONDS
            );
            log.debug("Started message sender for TCP client '{}'", id);
        }
    }

    /**
     * 处理消息队列，发送下一条消息
     */
    private static void processSendQueue(Long id) {
        LinkedBlockingQueue<String> queue = messageQueues.get(id);
        if (queue == null || queue.isEmpty()) {
            return;
        }

        TcpClient client = clients.get(id);
        if (client == null || !client.isConnected()) {
            return;
        }

        String message = queue.poll();
        if (message != null) {
            try {
                client.send(message);
            } catch (Exception e) {
                log.error("Failed to send message to TCP client '{}': {}", id, e.getMessage());
            }
        }
    }
    // public static int getActualWorkerThreads() {
    //     if (workerThreads <= 0) {
    //     }
    //     return workerThreads;
    // }
}
