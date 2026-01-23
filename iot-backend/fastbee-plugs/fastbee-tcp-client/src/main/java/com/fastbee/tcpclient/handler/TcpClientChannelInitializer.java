package com.fastbee.tcpclient.handler;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;

import com.fastbee.tcpclient.config.TcpClientConfig;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.DelimiterBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TcpClientChannelInitializer extends ChannelInitializer<SocketChannel>{
    @Autowired
    TcpClientHandler _handler;

    private final TcpClientConfig config;
    private final TcpClientMessageCallback messageCallback;

    public TcpClientChannelInitializer(TcpClientConfig config, TcpClientMessageCallback messageCallback) {
        this.config = config;
        this.messageCallback = messageCallback;
    }

    // TL1消息分隔符
    private static final String DELIMITER = ";";
    // 单条消息最大长度（字节）
    private static final int MAX_FRAME_LENGTH = 65535;

    @Override
    protected void initChannel(SocketChannel socketChannel) throws Exception {
        ChannelPipeline pipeline = socketChannel.pipeline();
        // 空闲检测处理器：读空闲用于检测服务器是否还在，写空闲用于触发心跳
        int readerIdleTime = config.getReadTimeout();
        int writerIdleTime = config.isHeartbeatEnabled() ? config.getHeartbeatInterval() : 0;
        pipeline.addLast("idleStateHandler",
                new IdleStateHandler(readerIdleTime, writerIdleTime, 0, TimeUnit.MILLISECONDS));
        // 基于分隔符的帧解码器，解决TCP粘包/拆包问题
        // stripDelimiter=false 保留分隔符，因为TL1解析器可能需要它
        pipeline.addLast("frameDecoder",
                new DelimiterBasedFrameDecoder(MAX_FRAME_LENGTH, false,
                        Unpooled.copiedBuffer(DELIMITER, StandardCharsets.UTF_8)));
        pipeline.addLast("decoder", new StringDecoder(StandardCharsets.UTF_8));
        pipeline.addLast("encoder", new StringEncoder(StandardCharsets.UTF_8));
        pipeline.addLast("handler", new TcpClientHandler(this.messageCallback));
        log.debug("TCP client channel initialized: {} (readTimeout={}ms, heartbeatInterval={}ms)",
                socketChannel, readerIdleTime, writerIdleTime);
    }
}
