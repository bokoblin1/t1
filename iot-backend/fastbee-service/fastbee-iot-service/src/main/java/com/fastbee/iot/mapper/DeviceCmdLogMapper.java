package com.fastbee.iot.mapper;

import com.fastbee.iot.domain.DeviceCmdLog;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 设备命令日志Mapper接口
 *
 * @author fastbee
 */
@Repository
public interface DeviceCmdLogMapper {

    /**
     * 插入命令日志
     *
     * @param cmdLog 命令日志
     * @return 影响行数
     */
    int insert(DeviceCmdLog cmdLog);

    /**
     * 根据CTAG查询命令日志
     *
     * @param ctag 关联标签
     * @return 命令日志
     */
    DeviceCmdLog selectByCtag(@Param("ctag") String ctag);

    /**
     * 根据CTAG查询等待响应的命令日志(状态为发送中)
     *
     * @param ctag 关联标签
     * @return 命令日志
     */
    DeviceCmdLog selectPendingByCtag(@Param("ctag") String ctag);

    /**
     * 根据ID查询命令日志
     *
     * @param id 主键
     * @return 命令日志
     */
    DeviceCmdLog selectById(@Param("id") Long id);

    /**
     * 更新命令日志状态(收到响应时)
     *
     * @param cmdLog 命令日志
     * @return 影响行数
     */
    int updateResponse(DeviceCmdLog cmdLog);

    /**
     * 查询设备的命令历史
     *
     * @param deviceId 设备ID
     * @param limit 限制数量
     * @return 命令日志列表
     */
    List<DeviceCmdLog> selectByDeviceId(@Param("deviceId") Long deviceId, @Param("limit") Integer limit);

    /**
     * 查询设备槽位的命令历史
     *
     * @param deviceId 设备ID
     * @param slotCode 槽位编号
     * @param limit 限制数量
     * @return 命令日志列表
     */
    List<DeviceCmdLog> selectByDeviceIdAndSlot(@Param("deviceId") Long deviceId,
                                                @Param("slotCode") String slotCode,
                                                @Param("limit") Integer limit);

    /**
     * 更新超时的命令日志
     *
     * @param timeoutSeconds 超时时间(秒)
     * @return 影响行数
     */
    int updateTimeoutLogs(@Param("timeoutSeconds") int timeoutSeconds);
}
