import request from '@/utils/request';

/**
 * 获取指定板卡类型的命令列表
 * @param {string} cardType - 板卡类型
 */
export function getCommandList(cardType) {
  return request({
    url: '/iot/device/command/list/' + cardType,
    method: 'get',
  });
}

/**
 * 获取命令定义详情
 * @param {string} cardType - 板卡类型
 * @param {string} cmdCode - 命令代码
 */
export function getCommandDef(cardType, cmdCode) {
  return request({
    url: '/iot/device/command/def/' + cardType + '/' + cmdCode,
    method: 'get',
  });
}

/**
 * 发送设备命令
 * @param {Object} data - 命令请求数据
 * @param {number} data.deviceId - 设备ID
 * @param {string} data.slotCode - 槽位编号
 * @param {string} data.cardType - 板卡类型
 * @param {string} data.cmdCode - 命令代码
 * @param {Object} data.params - 命令参数
 */
export function sendCommand(data) {
  return request({
    url: '/iot/device/command/send',
    method: 'post',
    data: data,
  });
}

/**
 * 查询命令执行结果
 * @param {number} cmdLogId - 命令日志ID
 */
export function getCommandResult(cmdLogId) {
  return request({
    url: '/iot/device/command/result/' + cmdLogId,
    method: 'get',
  });
}

/**
 * 查询命令历史
 * @param {Object} params - 查询参数
 * @param {number} params.deviceId - 设备ID
 * @param {string} [params.slotCode] - 槽位编号(可选)
 * @param {number} [params.limit=20] - 限制数量
 */
export function getCommandHistory(params) {
  return request({
    url: '/iot/device/command/history',
    method: 'get',
    params: params,
  });
}

/**
 * 获取所有支持的板卡类型
 */
export function getAllCardTypes() {
  return request({
    url: '/iot/device/command/cardTypes',
    method: 'get',
  });
}

/**
 * 预览命令内容
 * @param {Object} data - 命令请求数据
 */
export function previewCommand(data) {
  return request({
    url: '/iot/device/command/preview',
    method: 'post',
    data: data,
  });
}

/**
 * 获取所有命令(按板卡类型分组)
 */
export function getAllCommands() {
  return request({
    url: '/iot/device/command/all',
    method: 'get',
  });
}
