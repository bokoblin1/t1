package com.fastbee.tcpclient.handler;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TcpClientHandler extends SimpleChannelInboundHandler<String> {    private final TcpClientMessageCallback messageCallback;

    public TcpClientHandler(TcpClientMessageCallback messageCallback) {
        this.messageCallback = messageCallback;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        log.debug("Connected to server: {}", ctx.channel().remoteAddress());
        if (messageCallback != null) {
            messageCallback.onConnected(ctx);
        }
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) throws Exception {
        // log.debug("Received message from server: {}", msg);
        if (messageCallback != null) {
            messageCallback.onMessage(ctx, msg);
        }
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        log.warn("Disconnected from server: {}", ctx.channel().remoteAddress());
        if (messageCallback != null) {
            messageCallback.onDisconnected(ctx);
        }
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent idleStateEvent = (IdleStateEvent) evt;
            IdleState state = idleStateEvent.state();
            switch (state) {
                case READER_IDLE:
                    // 读空闲：长时间没有收到服务器消息，可能连接已断开
                    //log.debug("Reader idle detected, connection may be lost: {}", ctx.channel().remoteAddress());
                    if (messageCallback != null) {
                        messageCallback.onReadIdle(ctx);
                    }
                    break;
                case WRITER_IDLE:
                    // 写空闲：需要发送心跳
                    //log.debug("Writer idle detected, sending heartbeat to: {}", ctx.channel().remoteAddress());
                    if (messageCallback != null) {
                        messageCallback.onWriteIdle(ctx);
                    }
                    break;
                case ALL_IDLE:
                    //log.debug("All idle detected: {}", ctx.channel().remoteAddress());
                    break;
            }
        } else {
            super.userEventTriggered(ctx, evt);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.error("Exception caught in TCP client handler", cause);
        if (messageCallback != null) {
            messageCallback.onError(ctx, cause);
        }
        ctx.close();
    }

    // public interface MessageCallback {
    //     default void onConnected(ChannelHandlerContext ctx) {}
    //     void onMessage(ChannelHandlerContext ctx, String message);
    //     default void onDisconnected(ChannelHandlerContext ctx) {}
    //     default void onError(ChannelHandlerContext ctx, Throwable cause) {}
    //     default void onReadIdle(ChannelHandlerContext ctx) {}  // 读空闲回调
    //     default void onWriteIdle(ChannelHandlerContext ctx) {}  // 写空闲回调（用于发送心跳）
    // }
}
