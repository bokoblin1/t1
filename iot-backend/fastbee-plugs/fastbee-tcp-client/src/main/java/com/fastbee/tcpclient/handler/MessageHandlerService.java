package com.fastbee.tcpclient.handler;

import org.springframework.stereotype.Service;

@Service
public interface MessageHandlerService {
    public void handleMessage(Long id, String message);
    public void queryAllSlots(Long id, String tid, String ctag);
} 