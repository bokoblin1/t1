package com.fastbee.iot.service;

import com.fastbee.iot.domain.DeviceCmdDef;
import com.fastbee.iot.domain.DeviceCmdLog;
import com.fastbee.iot.domain.DeviceCmdSendRequest;

import java.util.List;
import java.util.Map;

/**
 * 设备命令服务接口
 *
 * @author fastbee
 */
public interface IDeviceCmdService {

    /**
     * 获取指定板卡类型的命令列表
     *
     * @param cardType 板卡类型
     * @return 命令定义列表
     */
    List<DeviceCmdDef> getCommandsByCardType(String cardType);

    /**
     * 获取命令定义详情
     *
     * @param cardType 板卡类型
     * @param cmdCode 命令代码
     * @return 命令定义
     */
    DeviceCmdDef getCommandDef(String cardType, String cmdCode);

    /**
     * 发送命令
     *
     * @param request 命令发送请求
     * @return 命令日志ID
     */
    Long sendCommand(DeviceCmdSendRequest request);

    /**
     * 获取命令执行结果
     *
     * @param cmdLogId 命令日志ID
     * @return 命令日志
     */
    DeviceCmdLog getCommandResult(Long cmdLogId);

    /**
     * 获取设备命令历史
     *
     * @param deviceId 设备ID
     * @param slotCode 槽位编号(可选)
     * @param limit 限制数量
     * @return 命令日志列表
     */
    List<DeviceCmdLog> getCommandHistory(Long deviceId, String slotCode, Integer limit);

    /**
     * 处理命令响应(由TL1MessageHandler调用)
     *
     * @param ctag 关联标签
     * @param success 是否成功
     * @param responseCode 响应代码
     * @param responseData 响应数据
     * @param errorMessage 错误信息
     */
    void handleCommandResponse(String ctag, boolean success, String responseCode,
                               String responseData, String errorMessage);

    /**
     * 获取所有支持的板卡类型
     *
     * @return 板卡类型列表
     */
    List<String> getAllCardTypes();

    /**
     * 预览命令内容(不发送)
     *
     * @param request 命令请求
     * @return 生成的命令字符串
     */
    String previewCommand(DeviceCmdSendRequest request);

    /**
     * 按板卡类型分组获取命令列表
     *
     * @return 按板卡类型分组的命令Map
     */
    Map<String, List<DeviceCmdDef>> getCommandsGroupByCardType();

    /**
     * 获取等待响应的命令（状态为发送中）
     *
     * @param ctag 命令标识
     * @return 命令日志，如果没有等待的命令则返回null
     */
    DeviceCmdLog getPendingCommand(String ctag);
}
