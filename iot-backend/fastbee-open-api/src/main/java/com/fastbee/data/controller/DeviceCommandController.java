package com.fastbee.data.controller;

import com.fastbee.common.core.controller.BaseController;
import com.fastbee.common.core.domain.AjaxResult;
import com.fastbee.iot.domain.DeviceCmdDef;
import com.fastbee.iot.domain.DeviceCmdLog;
import com.fastbee.iot.domain.DeviceCmdSendRequest;
import com.fastbee.iot.service.IDeviceCmdService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 设备命令Controller
 *
 * @author fastbee
 */
@Api(tags = "设备命令管理")
@RestController
@RequestMapping("/iot/device/command")
public class DeviceCommandController extends BaseController {

    @Autowired
    private IDeviceCmdService deviceCmdService;

    /**
     * 获取指定板卡类型的命令列表
     */
    @PreAuthorize("@ss.hasPermi('iot:device:query')")
    @GetMapping("/list/{cardType}")
    @ApiOperation("获取板卡命令列表")
    public AjaxResult getCommandList(@PathVariable("cardType") String cardType) {
        List<DeviceCmdDef> list = deviceCmdService.getCommandsByCardType(cardType);
        return AjaxResult.success(list);
    }

    /**
     * 获取命令定义详情
     */
    @PreAuthorize("@ss.hasPermi('iot:device:query')")
    @GetMapping("/def/{cardType}/{cmdCode}")
    @ApiOperation("获取命令定义详情")
    public AjaxResult getCommandDef(@PathVariable("cardType") String cardType,
                                    @PathVariable("cmdCode") String cmdCode) {
        DeviceCmdDef cmdDef = deviceCmdService.getCommandDef(cardType, cmdCode);
        if (cmdDef == null) {
            return AjaxResult.error("命令定义不存在");
        }
        return AjaxResult.success(cmdDef);
    }

    /**
     * 发送命令
     */
    @PreAuthorize("@ss.hasPermi('iot:device:edit')")
    @PostMapping("/send")
    @ApiOperation("发送设备命令")
    public AjaxResult sendCommand(@RequestBody DeviceCmdSendRequest request) {
        if (request.getDeviceId() == null) {
            return AjaxResult.error("设备ID不能为空");
        }
        if (request.getCardType() == null || request.getCardType().isEmpty()) {
            return AjaxResult.error("板卡类型不能为空");
        }
        if (request.getCmdCode() == null || request.getCmdCode().isEmpty()) {
            return AjaxResult.error("命令代码不能为空");
        }

        try {
            Long cmdLogId = deviceCmdService.sendCommand(request);
            return AjaxResult.success("命令已发送", cmdLogId);
        } catch (Exception e) {
            return AjaxResult.error("命令发送失败: " + e.getMessage());
        }
    }

    /**
     * 查询命令执行结果
     */
    @PreAuthorize("@ss.hasPermi('iot:device:query')")
    @GetMapping("/result/{cmdLogId}")
    @ApiOperation("查询命令执行结果")
    public AjaxResult getCommandResult(@PathVariable("cmdLogId") Long cmdLogId) {
        DeviceCmdLog cmdLog = deviceCmdService.getCommandResult(cmdLogId);
        if (cmdLog == null) {
            return AjaxResult.error("命令记录不存在");
        }
        return AjaxResult.success(cmdLog);
    }

    /**
     * 查询命令历史
     */
    @PreAuthorize("@ss.hasPermi('iot:device:query')")
    @GetMapping("/history")
    @ApiOperation("查询命令历史")
    public AjaxResult getCommandHistory(@RequestParam("deviceId") Long deviceId,
                                        @RequestParam(value = "slotCode", required = false) String slotCode,
                                        @RequestParam(value = "limit", defaultValue = "20") Integer limit) {
        List<DeviceCmdLog> list = deviceCmdService.getCommandHistory(deviceId, slotCode, limit);
        return AjaxResult.success(list);
    }

    /**
     * 获取所有支持的板卡类型
     */
    @PreAuthorize("@ss.hasPermi('iot:device:query')")
    @GetMapping("/cardTypes")
    @ApiOperation("获取所有支持的板卡类型")
    public AjaxResult getAllCardTypes() {
        List<String> cardTypes = deviceCmdService.getAllCardTypes();
        return AjaxResult.success(cardTypes);
    }

    /**
     * 预览命令内容
     */
    @PreAuthorize("@ss.hasPermi('iot:device:query')")
    @PostMapping("/preview")
    @ApiOperation("预览命令内容")
    public AjaxResult previewCommand(@RequestBody DeviceCmdSendRequest request) {
        if (request.getCardType() == null || request.getCardType().isEmpty()) {
            return AjaxResult.error("板卡类型不能为空");
        }
        if (request.getCmdCode() == null || request.getCmdCode().isEmpty()) {
            return AjaxResult.error("命令代码不能为空");
        }

        try {
            String cmdContent = deviceCmdService.previewCommand(request);
            return AjaxResult.success("预览成功", cmdContent);
        } catch (Exception e) {
            return AjaxResult.error("预览失败: " + e.getMessage());
        }
    }

    /**
     * 获取按板卡类型分组的所有命令
     */
    @PreAuthorize("@ss.hasPermi('iot:device:query')")
    @GetMapping("/all")
    @ApiOperation("获取所有命令(按板卡类型分组)")
    public AjaxResult getAllCommands() {
        Map<String, List<DeviceCmdDef>> commands = deviceCmdService.getCommandsGroupByCardType();
        return AjaxResult.success(commands);
    }
}
