package com.fastbee.tl1protocol.service;

import com.fastbee.tl1protocol.model.SlotInfo;

import java.util.List;

/**
 * 设备槽位服务接口
 *
 * @author fastbee
 */
public interface IDeviceSlotService {

    /**
     * 获取设备所有槽位信息
     *
     * @param deviceId 设备ID
     * @return 槽位信息列表
     */
    List<SlotInfo> getAllSlotInfo(Long deviceId);
}
