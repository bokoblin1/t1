package com.fastbee.tcpclient.handler;

import io.netty.channel.ChannelHandlerContext;

public interface TcpClientMessageCallback {
        default void onConnected(ChannelHandlerContext ctx) {}
        void onMessage(ChannelHandlerContext ctx, String message);
        default void onDisconnected(ChannelHandlerContext ctx) {}
        default void onError(ChannelHandlerContext ctx, Throwable cause) {}
        default void onReadIdle(ChannelHandlerContext ctx) {}  // 读空闲回调
        default void onWriteIdle(ChannelHandlerContext ctx) {}  // 写空闲回调（用于发送心跳）
    }
