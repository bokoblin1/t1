package com.fastbee.tl1protocol.service.impl;

import com.fastbee.common.core.redis.RedisCache;
import com.fastbee.tl1protocol.TL1SlotParser;
import com.fastbee.tl1protocol.model.SlotInfo;
import com.fastbee.tl1protocol.service.IDeviceSlotService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 设备槽位服务实现
 *
 * @author fastbee
 */
@Service
public class DeviceSlotServiceImpl implements IDeviceSlotService {

    private static final Logger logger = LoggerFactory.getLogger(DeviceSlotServiceImpl.class);

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private TL1SlotParser tl1SlotParser;

    /**
     * 获取设备所有槽位信息
     * 从Redis中读取槽位原始数据并解析
     * Redis存储格式: device_data:{deviceId} -> {slotCode: rawData}
     *
     * @param deviceId 设备ID
     * @return 槽位信息列表（按槽位号排序）
     */
    @Override
    public List<SlotInfo> getAllSlotInfo(Long deviceId) {
        if (deviceId == null) {
            return new ArrayList<>();
        }

        // Redis key格式: device_data:{deviceId}
        String redisKey = "device_data:" + deviceId;

        // 从Redis获取所有槽位的原始数据
        Map<String, String> slotDataMap = redisCache.getCacheMap(redisKey);
        logger.info("从Redis获取槽位数据: key={}, slots={}", redisKey, slotDataMap != null ? slotDataMap.keySet() : "null");

        if (slotDataMap == null || slotDataMap.isEmpty()) {
            return new ArrayList<>();
        }

        // 解析每个槽位的数据
        List<SlotInfo> slotInfoList = new ArrayList<>();
        for (Map.Entry<String, String> entry : slotDataMap.entrySet()) {
            String slotCode = entry.getKey();
            String rawData = entry.getValue();

            if (rawData != null && !rawData.isEmpty()) {
                try {
                    SlotInfo slotInfo = tl1SlotParser.parseSlotData(rawData);
                    if (slotInfo != null) {
                        // 确保槽位编码设置正确
                        if (slotInfo.getSlotCode() == null || slotInfo.getSlotCode().isEmpty()) {
                            slotInfo.setSlotCode(slotCode);
                        }
                        slotInfoList.add(slotInfo);
                    }
                } catch (Exception e) {
                    logger.warn("解析槽位数据失败, slotCode: {}, error: {}", slotCode, e.getMessage());
                }
            }
        }

        // 按槽位号排序
        slotInfoList.sort((a, b) -> {
            Integer numA = a.getSlotNumber() != null ? a.getSlotNumber() : 0;
            Integer numB = b.getSlotNumber() != null ? b.getSlotNumber() : 0;
            return numA.compareTo(numB);
        });

        return slotInfoList;
    }
}
