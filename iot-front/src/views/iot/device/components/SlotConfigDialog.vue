<template>
    <el-dialog
        :visible.sync="dialogVisible"
        width="950px"
        :close-on-click-modal="false"
        @close="handleClose"
        top="5vh"
    >
        <template slot="title">
            <span class="dialog-title">槽位配置</span>
            <span class="dialog-slot-info">
                <span class="slot-code">槽位 {{ slotCode }}</span>
                <span class="slot-type">{{ cardType }}{{ cardTypeName ? ' - ' + cardTypeName : '' }}</span>
            </span>
        </template>
        <div class="slot-config-dialog" v-loading="loading">

            <!-- 无命令提示 -->
            <div v-if="commandList.length === 0" class="no-data-tip">
                暂无可用命令，请先在数据库中配置命令定义
            </div>

            <!-- 所有命令列表 -->
            <div class="all-commands-container" v-else>
                <div
                    v-for="(cmd, index) in commandList"
                    :key="cmd.cmdCode"
                    class="command-card"
                >
                    <!-- 命令标题 -->
                    <div class="command-header">
                        <div class="command-title">
                            <span class="cmd-index">{{ index + 1 }}</span>
                            <span class="cmd-name">{{ cmd.cmdName }}</span>
                            <span class="cmd-code">({{ cmd.cmdCode }})</span>
                        </div>
                        <div class="command-desc" v-if="cmd.description">{{ cmd.description }}</div>
                    </div>

                    <!-- 多端口命令：展开显示所有端口 -->
                    <div class="command-body" v-if="cmd.isMultiPort && cmd.portList && cmd.portList.length > 0">
                        <div
                            v-for="portItem in cmd.portList"
                            :key="portItem.port"
                            class="port-row"
                        >
                            <el-form
                                :ref="'form_' + cmd.cmdCode + '_' + portItem.port"
                                :model="portItem"
                                label-width="80px"
                                size="small"
                                inline
                            >
                                <!-- 端口号（只读） -->
                                <el-form-item label="端口">
                                    <el-tag size="small">{{ portItem.port }}</el-tag>
                                </el-form-item>

                                <!-- 其他参数 -->
                                <el-form-item
                                    v-for="param in cmd.nonPortParams"
                                    :key="param.name"
                                    :label="param.label"
                                    :prop="param.name"
                                    class="param-item"
                                >
                                        <!-- 下拉选择 -->
                                        <el-select
                                            v-if="param.type === 'select'"
                                            v-model="portItem[param.name]"
                                            :placeholder="'请选择'"
                                            style="width: 120px"
                                        >
                                            <el-option
                                                v-for="opt in param.options"
                                                :key="opt.value"
                                                :label="`${opt.label} (${opt.value})`"
                                                :value="opt.value"
                                            />
                                        </el-select>
                                        <!-- 数字输入 -->
                                        <el-input-number
                                            v-else-if="param.type === 'number'"
                                            v-model="portItem[param.name]"
                                            :min="param.min"
                                            :max="param.max"
                                            style="width: 120px"
                                            controls-position="right"
                                        />
                                        <!-- 文本输入 -->
                                        <el-input
                                            v-else
                                            v-model="portItem[param.name]"
                                            :placeholder="param.label"
                                            :maxlength="param.maxLength"
                                            style="width: 120px"
                                        />
                                </el-form-item>

                                <!-- 发送按钮 -->
                                <el-form-item>
                                    <el-button
                                        type="success"
                                        size="mini"
                                        @click="handleSendPort(cmd, portItem)"
                                        :loading="sendingCmd === cmd.cmdCode + '_' + portItem.port"
                                        icon="el-icon-s-promotion"
                                    >发送</el-button>
                                </el-form-item>
                            </el-form>
                        </div>

                        <!-- 多端口命令的执行结果 -->
                        <div class="command-result" v-if="commandResults[cmd.cmdCode]">
                            <el-tag
                                :type="getStatusType(commandResults[cmd.cmdCode].status)"
                                size="mini"
                            >
                                {{ getStatusText(commandResults[cmd.cmdCode].status) }}
                            </el-tag>
                            <span class="result-time">{{ commandResults[cmd.cmdCode].sendTime }}</span>
                            <span class="result-msg" v-if="commandResults[cmd.cmdCode].errorMessage">
                                {{ commandResults[cmd.cmdCode].errorMessage }}
                            </span>
                        </div>
                    </div>

                    <!-- 普通命令：原有的单表单显示 -->
                    <div class="command-body" v-else-if="commandForms[cmd.cmdCode]">
                        <el-form
                            :ref="'form_' + cmd.cmdCode"
                            :model="commandForms[cmd.cmdCode]"
                            label-width="100px"
                            size="small"
                            inline
                        >
                            <template v-if="cmd.parsedParams && cmd.parsedParams.length > 0">
                                <el-form-item
                                    v-for="param in cmd.parsedParams"
                                    :key="param.name"
                                    :label="param.label"
                                    :prop="param.name"
                                    :rules="getParamRules(param, cmd.cmdCode)"
                                    class="param-item"
                                >
                                    <!-- 下拉选择 -->
                                    <el-select
                                        v-if="param.type === 'select'"
                                        v-model="commandForms[cmd.cmdCode][param.name]"
                                        :placeholder="'请选择'"
                                        style="width: 140px"
                                        :disabled="isParamDisabled(cmd.cmdCode, param.name)"
                                        @change="handleParamChange(cmd.cmdCode, param.name, $event)"
                                    >
                                        <el-option
                                            v-for="opt in param.options"
                                            :key="opt.value"
                                            :label="`${opt.label} (${opt.value})`"
                                            :value="opt.value"
                                        />
                                    </el-select>
                                    <!-- 数字输入 -->
                                    <el-input-number
                                        v-else-if="param.type === 'number'"
                                        v-model="commandForms[cmd.cmdCode][param.name]"
                                        :min="param.min"
                                        :max="param.max"
                                        style="width: 140px"
                                        controls-position="right"
                                    />
                                    <!-- 日期选择 -->
                                    <el-date-picker
                                        v-else-if="param.type === 'date'"
                                        v-model="commandForms[cmd.cmdCode][param.name]"
                                        type="date"
                                        placeholder="选择日期"
                                        value-format="yyyy-MM-dd"
                                        style="width: 140px"
                                    />
                                    <!-- 时间选择 -->
                                    <el-time-picker
                                        v-else-if="param.type === 'time'"
                                        v-model="commandForms[cmd.cmdCode][param.name]"
                                        placeholder="选择时间"
                                        value-format="HH:mm:ss"
                                        style="width: 140px"
                                    />
                                    <!-- 文本输入 -->
                                    <el-input
                                        v-else
                                        v-model="commandForms[cmd.cmdCode][param.name]"
                                        :placeholder="param.label"
                                        :maxlength="param.maxLength"
                                        style="width: 140px"
                                    />
                                </el-form-item>
                            </template>
                            <span v-else class="no-params">无参数</span>

                            <!-- 操作按钮 -->
                            <el-form-item class="action-buttons">
                                <el-button
                                    type="primary"
                                    size="mini"
                                    @click="handlePreview(cmd)"
                                    icon="el-icon-view"
                                >预览</el-button>
                                <el-button
                                    type="success"
                                    size="mini"
                                    @click="handleSend(cmd)"
                                    :loading="sendingCmd === cmd.cmdCode"
                                    icon="el-icon-s-promotion"
                                >发送</el-button>
                            </el-form-item>
                        </el-form>

                        <!-- 命令预览 -->
                        <div class="command-preview" v-if="commandPreviews[cmd.cmdCode]">
                            <span class="preview-label">命令预览:</span>
                            <code>{{ commandPreviews[cmd.cmdCode] }}</code>
                        </div>

                        <!-- 该命令的执行结果 -->
                        <div class="command-result" v-if="commandResults[cmd.cmdCode]">
                            <el-tag
                                :type="getStatusType(commandResults[cmd.cmdCode].status)"
                                size="mini"
                            >
                                {{ getStatusText(commandResults[cmd.cmdCode].status) }}
                            </el-tag>
                            <span class="result-time">{{ commandResults[cmd.cmdCode].sendTime }}</span>
                            <span class="result-msg" v-if="commandResults[cmd.cmdCode].errorMessage">
                                {{ commandResults[cmd.cmdCode].errorMessage }}
                            </span>
                        </div>
                    </div>
                </div>
            </div>

            <!-- 命令历史 -->
            <div class="command-history" v-if="commandHistory.length > 0 || historyLoading" v-loading="historyLoading">
                <div class="section-title">最近执行记录</div>
                <el-table v-if="commandHistory.length > 0" :data="commandHistory" size="mini" max-height="150" border>
                    <el-table-column prop="cmdName" label="命令" width="100" show-overflow-tooltip />
                    <el-table-column prop="cmdCode" label="代码" width="100" show-overflow-tooltip />
                    <el-table-column prop="sendTime" label="发送时间" width="150" />
                    <el-table-column label="状态" width="70" align="center">
                        <template slot-scope="scope">
                            <el-tag :type="getStatusType(scope.row.status)" size="mini">
                                {{ scope.row.statusText || getStatusText(scope.row.status) }}
                            </el-tag>
                        </template>
                    </el-table-column>
                    <el-table-column prop="responseCode" label="响应码" width="80" />
                    <el-table-column prop="operator" label="操作人" width="80" />
                </el-table>
                <div v-else-if="!historyLoading" class="no-history">暂无执行记录</div>
            </div>
        </div>

        <div slot="footer" class="dialog-footer">
            <el-button @click="dialogVisible = false">关闭</el-button>
        </div>
    </el-dialog>
</template>

<script>
import { getCommandList, sendCommand, previewCommand, getCommandResult, getCommandHistory } from '@/api/iot/deviceCommand';

export default {
    name: 'SlotConfigDialog',
    props: {
        visible: {
            type: Boolean,
            default: false,
        },
        deviceId: {
            type: [Number, String],
            required: true,
        },
        slotCode: {
            type: String,
            default: '',
        },
        cardType: {
            type: String,
            default: '',
        },
        cardTypeName: {
            type: String,
            default: '',
        },
        currentValues: {
            type: Object,
            default: () => ({}),
        },
        preloadedCommands: {
            type: Array,
            default: null,
        },
    },
    data() {
        return {
            dialogVisible: false,
            loading: false,
            historyLoading: false,  // 命令历史单独的加载状态
            sendingCmd: null,
            commandList: [],
            commandForms: {},       // 普通命令的表单数据 { cmdCode: { param1: '', param2: '' } }
            commandPreviews: {},    // 每个命令的预览 { cmdCode: 'preview string' }
            commandResults: {},     // 每个命令的执行结果 { cmdCode: result }
            commandHistory: [],
            pollingTimers: {},
            // MQTT相关
            pendingCommands: {},    // 等待响应的命令 { cmdLogId: cmdCode }
            mqttSubscribed: false,  // 是否已订阅MQTT
            mqttMessageHandler: null, // MQTT消息处理函数引用
        };
    },
    computed: {
        // 命令结果MQTT主题
        mqttTopic() {
            if (this.deviceId) {
                return `/device/${this.deviceId}/cmd/result`;
            }
            return null;
        },
    },
    watch: {
        visible(val) {
            this.dialogVisible = val;
            if (val) {
                this.initDialog();
            } else {
                // 对话框关闭时清理MQTT订阅
                this.cleanupMqtt();
            }
        },
        dialogVisible(val) {
            this.$emit('update:visible', val);
        },
        // 监听currentValues变化，刷新表单数据
        currentValues: {
            handler(newVal) {
                if (this.dialogVisible && newVal) {
                    console.log('currentValues更新，刷新表单数据');
                    this.refreshFormValues();
                }
            },
            deep: true
        },
    },
    methods: {
        async initDialog() {
            // 清除所有表单的验证状态
            this.clearAllFormValidation();

            this.commandForms = {};
            this.commandPreviews = {};
            this.commandResults = {};
            this.pendingCommands = {};

            // 初始化MQTT订阅
            this.setupMqtt();

            // 加载命令列表（优先使用预加载的数据）
            // 只有没有预加载数据时才显示加载状态
            const hasPreloaded = this.preloadedCommands && this.preloadedCommands.length > 0;
            if (!hasPreloaded) {
                this.loading = true;
            }

            try {
                if (this.cardType) {
                    let list = [];
                    if (hasPreloaded) {
                        // 使用预加载的命令列表（深拷贝避免污染原数据）
                        list = JSON.parse(JSON.stringify(this.preloadedCommands));
                    } else {
                        // 没有预加载数据，从接口获取
                        const res = await getCommandList(this.cardType);
                        if (res.code === 200) {
                            list = res.data || [];
                        }
                    }
                    // 解析每个命令的参数定义，并初始化表单
                    list.forEach(cmd => {
                        // 解析参数
                        if (cmd.paramDefs) {
                            try {
                                cmd.parsedParams = JSON.parse(cmd.paramDefs);
                            } catch (e) {
                                cmd.parsedParams = [];
                            }
                        } else {
                            cmd.parsedParams = [];
                        }

                        // 检查是否是多端口命令
                        const portParam = cmd.parsedParams.find(p => p.name === 'port' || p.name === 'portNum');
                        if (portParam) {
                            // 多端口命令
                            cmd.isMultiPort = true;
                            cmd.portParamName = portParam.name;
                            cmd.nonPortParams = cmd.parsedParams.filter(p => p.name !== 'port' && p.name !== 'portNum');
                            // 获取端口列表和当前值
                            cmd.portList = this.getPortListWithValues(cmd, portParam);
                        } else {
                            // 普通命令
                            cmd.isMultiPort = false;
                            this.initCommandForm(cmd);
                        }
                    });
                    this.commandList = list;
                }
            } catch (error) {
                console.error('加载命令列表失败:', error);
            } finally {
                this.loading = false;
            }

            // 异步加载命令历史（不阻塞命令列表显示）
            this.loadCommandHistoryAsync();
        },

        /** 异步加载命令历史 */
        async loadCommandHistoryAsync() {
            this.historyLoading = true;
            try {
                const historyRes = await getCommandHistory({
                    deviceId: this.deviceId,
                    slotCode: this.slotCode,
                    limit: 10,
                });
                if (historyRes.code === 200) {
                    this.commandHistory = historyRes.data || [];
                }
            } catch (error) {
                console.error('加载命令历史失败:', error);
            } finally {
                this.historyLoading = false;
            }
        },

        /** 获取端口列表及其当前值 */
        getPortListWithValues(cmd, portParam) {
            const portList = [];
            const minPort = portParam.min || 1;
            let maxPort = portParam.max || 8;

            // 获取端口数组数据
            const portArrayData = this.getPortArrayData();

            // 如果实际端口数据存在，使用实际的端口数量
            if (portArrayData.length > 0) {
                maxPort = Math.max(maxPort, portArrayData.length);
            }

            for (let port = minPort; port <= maxPort; port++) {
                const portItem = { port };
                // 从端口数组中查找该端口的当前值（支持字符串和数字比较）
                // 支持不同板卡的端口字段名：port, portNum, portNo, index
                const portData = portArrayData.find(p => {
                    const pPort = p.port !== undefined ? p.port :
                                  (p.portNum !== undefined ? p.portNum :
                                  (p.portNo !== undefined ? p.portNo : p.index));
                    return String(pPort) === String(port) || Number(pPort) === port;
                });
                // 填充非端口参数的值
                cmd.nonPortParams.forEach(param => {
                    if (portData) {
                        // 从端口数据中获取值
                        const rawValue = this.getValueFromPortData(portData, param.name);
                        if (rawValue !== undefined && rawValue !== null) {
                            // 如果是select类型，需要把label转换为value
                            if (param.type === 'select' && param.options) {
                                const matchedOption = this.findMatchingOption(param.options, rawValue);
                                if (matchedOption) {
                                    portItem[param.name] = matchedOption.value;
                                    return;
                                }
                            }
                            portItem[param.name] = rawValue;
                            return;
                        }
                    }
                    // 使用默认值
                    if (param.defaultValue !== undefined && param.defaultValue !== null) {
                        portItem[param.name] = param.defaultValue;
                    } else if (param.type === 'select' && param.options && param.options.length > 0) {
                        portItem[param.name] = param.options[0].value;
                    } else if (param.type === 'number') {
                        portItem[param.name] = param.min !== undefined ? param.min : 0;
                    } else {
                        portItem[param.name] = '';
                    }
                });

                portList.push(portItem);
            }

            return portList;
        },

        /** 获取端口数组数据 */
        getPortArrayData() {
            if (!this.currentValues) return [];
            // 支持多种端口数组字段名，只返回非空数组
            const arrayFields = ['outPorts', 'ports', 'ptpPorts', 'ntpPorts', 'refInPorts'];
            for (const field of arrayFields) {
                if (this.currentValues[field] && Array.isArray(this.currentValues[field]) && this.currentValues[field].length > 0) {
                    return this.currentValues[field];
                }
            }
            return [];
        },

        /** 查找匹配的选项（支持同义词匹配） */
        findMatchingOption(options, rawValue) {
            if (!options || !rawValue) return null;
            const strValue = String(rawValue).toLowerCase();

            // 先精确匹配
            let matched = options.find(opt =>
                opt.value === rawValue || opt.label === rawValue ||
                String(opt.value).toLowerCase() === strValue ||
                String(opt.label).toLowerCase() === strValue
            );
            if (matched) return matched;

            // 同义词组（每组内的词视为等价）
            const synonymGroups = [
                // 启用/禁用状态
                ['打开', '启用', '开', '是', 'yes', 'y', 'on', 'true', '1', 'enable', 'enabled'],
                ['关闭', '关断', '禁用', '关', '否', 'no', 'n', 'off', 'false', '0', 'disable', 'disabled'],
                // 输入类型
                ['2m', '2.048mhz', '2048khz', '2048kbit/s'],
                ['1pps', '1 pps'],
                ['10m', '10mhz'],
                ['1m', '1mhz'],
                ['无输入', 'none', 'null', '无', '-'],
            ];

            // 找到rawValue所属的同义词组
            let matchedGroup = null;
            for (const group of synonymGroups) {
                if (group.some(word => word.toLowerCase() === strValue)) {
                    matchedGroup = group;
                    break;
                }
            }

            if (matchedGroup) {
                // 在选项中查找同义词组内的匹配
                for (const opt of options) {
                    const optValue = String(opt.value).toLowerCase();
                    const optLabel = String(opt.label).toLowerCase();
                    if (matchedGroup.some(word => word.toLowerCase() === optValue || word.toLowerCase() === optLabel)) {
                        return opt;
                    }
                }
            }

            return null;
        },

        /** 从端口数据对象中获取参数值 */
        getValueFromPortData(portData, paramName) {
            if (!portData) return undefined;
            // 参数名映射（支持各种板卡的字段命名）
            const mappings = {
                'outputType': ['outputType', 'outType', 'type', 'TYP'],
                'enable': ['enable', 'enabled', 'en', 'EN', 'phaseEnable', 'ssmEnable'],
                'ip': ['ip', 'ipAddress', 'IP', 'addr'],
                'ipAddress': ['ipAddress', 'ip', 'IP', 'addr'],
                'mask': ['mask', 'subnetMask', 'netmask', 'MASK'],
                'netmask': ['netmask', 'mask', 'subnetMask', 'MASK'],
                'gateway': ['gateway', 'gw', 'GW'],
                'stepMode': ['stepMode', 'step', 'STEP'],
                'priority1': ['priority1', 'pri1', 'PRI1'],
                'priority2': ['priority2', 'pri2', 'PRI2'],
                'inputType': ['inputType', 'inType', 'TYP', 'e1InputType', 'timeInputType'],
                'delay': ['delay', 'dly', 'DLY'],
                'ntpServer': ['ntpServer', 'server', 'ntpAddr'],
                'syncInterval': ['syncInterval', 'interval', 'sync'],
                // RefIn板卡特有字段
                'e1Priority': ['e1Priority', 'e1Pri', 'priority'],
                'timePriority': ['timePriority', 'timePri', 'priority'],
                'e1InputType': ['e1InputType', 'e1Type', 'inputType'],
                'timeInputType': ['timeInputType', 'timeType', 'inputType'],
                'phaseEnable': ['phaseEnable', 'phaseEn', 'enable'],
                'phaseValue': ['phaseValue', 'phase'],
                'ssmEnable': ['ssmEnable', 'ssmEn', 'enable'],
                'saStatus': ['saStatus', 'sa', 'status'],
                'signalLevel': ['signalLevel', 'level', 'signal'],
            };
            // 先直接匹配
            const lowerParamName = paramName.toLowerCase();
            for (const key of Object.keys(portData)) {
                if (key.toLowerCase() === lowerParamName) {
                    return portData[key];
                }
            }
            // 再用映射匹配
            const candidates = mappings[paramName] || [];
            for (const candidate of candidates) {
                for (const key of Object.keys(portData)) {
                    if (key.toLowerCase() === candidate.toLowerCase()) {
                        return portData[key];
                    }
                }
            }
            return undefined;
        },

        /** 刷新表单值（当currentValues更新时调用） */
        refreshFormValues() {
            if (!this.commandList || this.commandList.length === 0) {
                return;
            }
            // 重新初始化每个命令的表单数据
            this.commandList.forEach(cmd => {
                if (cmd.isMultiPort) {
                    // 多端口命令：重新获取端口列表和值
                    const portParam = cmd.parsedParams.find(p => p.name === 'port' || p.name === 'portNum');
                    if (portParam) {
                        cmd.portList = this.getPortListWithValues(cmd, portParam);
                    }
                } else {
                    // 普通命令：重新初始化表单
                    this.initCommandForm(cmd);
                }
            });
        },

        /** 初始化普通命令的表单数据 */
        initCommandForm(cmd) {
            const formData = {};
            cmd.parsedParams.forEach(param => {
                // 尝试从currentValues获取值
                const currentValue = this.getValueFromCurrentValues(param.name);
                if (currentValue !== undefined && currentValue !== null) {
                    // select类型需要匹配选项，可能是value也可能是label
                    if (param.type === 'select' && param.options) {
                        const strValue = String(currentValue);
                        // 先尝试直接匹配value
                        let matched = param.options.find(opt => String(opt.value) === strValue);
                        // 如果没匹配到，尝试匹配label
                        if (!matched) {
                            matched = param.options.find(opt => opt.label === currentValue || opt.label.includes(currentValue));
                        }
                        formData[param.name] = matched ? matched.value : strValue;
                    } else {
                        formData[param.name] = currentValue;
                    }
                } else if (param.defaultValue !== undefined && param.defaultValue !== null) {
                    formData[param.name] = param.defaultValue;
                } else if (param.type === 'select' && param.options && param.options.length > 0) {
                    formData[param.name] = param.options[0].value;
                } else if (param.type === 'number') {
                    formData[param.name] = param.min !== undefined ? param.min : 0;
                } else {
                    formData[param.name] = '';
                }
            });

            // 通用处理：根据lockedValue规则设置初始值
            cmd.parsedParams.forEach(param => {
                if (param.lockedValue && param.lockedValue.when) {
                    const shouldLock = param.lockedValue.when.some(condition => {
                        return String(formData[condition.field]) === String(condition.value);
                    });
                    if (shouldLock) {
                        formData[param.name] = param.lockedValue.value;
                    }
                }
            });

            this.$set(this.commandForms, cmd.cmdCode, formData);
        },

        getParamRules(param, cmdCode) {
            const rules = [];
            if (param.required) {
                rules.push({ required: true, message: `请输入${param.label}`, trigger: 'blur' });
            }
            // 精确长度验证
            if (param.exactLength) {
                rules.push({
                    validator: (rule, value, callback) => {
                        if (value && value.length !== param.exactLength) {
                            callback(new Error(`${param.label}必须为${param.exactLength}位`));
                        } else {
                            callback();
                        }
                    },
                    trigger: 'blur'
                });
            } else {
                // 最小长度验证
                if (param.minLength) {
                    rules.push({ min: param.minLength, message: `${param.label}至少${param.minLength}位`, trigger: 'blur' });
                }
                // 最大长度验证
                if (param.maxLength) {
                    rules.push({ max: param.maxLength, message: `${param.label}最多${param.maxLength}位`, trigger: 'blur' });
                }
            }
            // 正则验证
            if (param.pattern) {
                rules.push({ pattern: new RegExp(param.pattern), message: param.patternMessage || `${param.label}格式不正确`, trigger: 'blur' });
            }
            // 条件无效值验证 (invalidWhen)
            if (param.invalidWhen && param.invalidWhen.length > 0) {
                rules.push({
                    validator: (rule, value, callback) => {
                        const formData = this.commandForms[cmdCode];
                        if (!formData) {
                            callback();
                            return;
                        }
                        for (const condition of param.invalidWhen) {
                            // 检查条件是否满足
                            if (String(formData[condition.field]) === String(condition.value)) {
                                // 条件满足时，检查当前值是否在无效值列表中
                                if (condition.invalidValues && condition.invalidValues.includes(String(value))) {
                                    callback(new Error(condition.message || `${param.label}值无效`));
                                    return;
                                }
                            }
                        }
                        callback();
                    },
                    trigger: 'change'
                });
            }
            return rules;
        },

        /** 通用判断参数是否应该被禁用 (根据disabledWhen规则) */
        isParamDisabled(cmdCode, paramName) {
            const cmd = this.commandList.find(c => c.cmdCode === cmdCode);
            if (!cmd || !cmd.parsedParams) return false;

            const param = cmd.parsedParams.find(p => p.name === paramName);
            if (!param || !param.disabledWhen) return false;

            const formData = this.commandForms[cmdCode];
            if (!formData) return false;

            // 检查disabledWhen条件
            return param.disabledWhen.some(condition => {
                return String(formData[condition.field]) === String(condition.value);
            });
        },

        /** 通用参数变化处理 (根据lockedValue和invalidWhen规则自动设置值) */
        handleParamChange(cmdCode, paramName, value) {
            const cmd = this.commandList.find(c => c.cmdCode === cmdCode);
            if (!cmd || !cmd.parsedParams) return;

            const formData = this.commandForms[cmdCode];
            if (!formData) return;

            // 查找依赖当前参数的其他参数
            cmd.parsedParams.forEach(param => {
                if (param.dependsOn !== paramName) return;

                // 检查是否需要锁定值 (lockedValue)
                if (param.lockedValue) {
                    const shouldLock = param.lockedValue.when.some(condition => {
                        return String(formData[condition.field]) === String(condition.value);
                    });
                    if (shouldLock) {
                        this.$set(formData, param.name, param.lockedValue.value);
                        return;
                    }
                }

                // 检查当前值是否在无效值列表中 (invalidWhen)，如果是则自动改为第一个有效值
                if (param.invalidWhen) {
                    for (const condition of param.invalidWhen) {
                        if (String(formData[condition.field]) === String(condition.value)) {
                            const currentValue = String(formData[param.name]);
                            if (condition.invalidValues && condition.invalidValues.includes(currentValue)) {
                                // 找到第一个有效的选项值
                                if (param.options) {
                                    const validOption = param.options.find(opt =>
                                        !condition.invalidValues.includes(String(opt.value))
                                    );
                                    if (validOption) {
                                        this.$set(formData, param.name, validOption.value);
                                    }
                                }
                            }
                        }
                    }
                }
            });
        },

        async handlePreview(cmd) {
            try {
                const res = await previewCommand({
                    deviceId: this.deviceId,
                    slotCode: this.slotCode,
                    cardType: this.cardType,
                    cmdCode: cmd.cmdCode,
                    params: this.commandForms[cmd.cmdCode],
                });
                if (res.code === 200) {
                    // res.data 是实际的命令字符串，res.msg 是 "预览成功"
                    this.$set(this.commandPreviews, cmd.cmdCode, res.data || res.msg);
                } else {
                    this.$message.error(res.msg || '预览失败');
                }
            } catch (error) {
                console.error('预览失败:', error);
                this.$message.error('预览失败');
            }
        },

        async handleSend(cmd) {
            // 表单验证
            const formRef = this.$refs['form_' + cmd.cmdCode];
            if (formRef && formRef[0]) {
                formRef[0].validate(async valid => {
                    if (!valid) return;
                    this.doSend(cmd, this.commandForms[cmd.cmdCode]);
                });
            } else {
                this.doSend(cmd, this.commandForms[cmd.cmdCode]);
            }
        },

        /** 发送多端口命令 */
        async handleSendPort(cmd, portItem) {
            const params = { [cmd.portParamName]: portItem.port };
            cmd.nonPortParams.forEach(param => {
                params[param.name] = portItem[param.name];
            });
            this.doSend(cmd, params, portItem.port);
        },

        async doSend(cmd, params, portNum = null) {
            const loadingKey = portNum ? `${cmd.cmdCode}_${portNum}` : cmd.cmdCode;
            this.sendingCmd = loadingKey;
            this.$delete(this.commandResults, cmd.cmdCode);

            try {
                const res = await sendCommand({
                    deviceId: this.deviceId,
                    slotCode: this.slotCode,
                    cardType: this.cardType,
                    cmdCode: cmd.cmdCode,
                    params: params,
                });

                if (res.code === 200) {
                    const portMsg = portNum ? ` (端口${portNum})` : '';
                    this.$message.success(`命令 ${cmd.cmdName}${portMsg} 已发送`);
                    const cmdLogId = res.data;

                    // 记录等待响应的命令，使用MQTT接收结果
                    this.$set(this.pendingCommands, cmdLogId, cmd.cmdCode);

                    // 设置命令状态为发送中
                    this.$set(this.commandResults, cmd.cmdCode, {
                        status: 0,
                        sendTime: this.formatTime(new Date()),
                    });

                    // 如果MQTT不可用，则回退到轮询
                    if (!this.mqttSubscribed) {
                        console.log('MQTT未连接，使用轮询方式');
                        this.pollResult(cmd.cmdCode, cmdLogId);
                    }
                } else {
                    this.$message.error(res.msg || '发送失败');
                }
            } catch (error) {
                console.error('发送失败:', error);
                this.$message.error('发送失败');
            } finally {
                this.sendingCmd = null;
            }
        },

        async pollResult(cmdCode, cmdLogId) {
            let attempts = 0;
            const maxAttempts = 30;

            const poll = async () => {
                try {
                    const res = await getCommandResult(cmdLogId);
                    if (res.code === 200 && res.data) {
                        this.$set(this.commandResults, cmdCode, res.data);

                        if (res.data.status === 0 && attempts < maxAttempts) {
                            attempts++;
                            this.pollingTimers[cmdCode] = setTimeout(poll, 1000);
                        } else {
                            this.loadCommandHistory();
                        }
                    }
                } catch (error) {
                    console.error('获取结果失败:', error);
                }
            };

            poll();
        },

        async loadCommandHistory() {
            // 复用异步加载方法
            await this.loadCommandHistoryAsync();
        },

        getStatusType(status) {
            switch (status) {
                case 0: return 'warning';
                case 1: return 'success';
                case 2: return 'danger';
                case 3: return 'info';
                default: return 'info';
            }
        },

        getStatusText(status) {
            switch (status) {
                case 0: return '发送中';
                case 1: return '成功';
                case 2: return '失败';
                case 3: return '超时';
                default: return '未知';
            }
        },

        handleClose() {
            // 清理轮询定时器
            Object.values(this.pollingTimers).forEach(timer => {
                if (timer) clearTimeout(timer);
            });
            this.pollingTimers = {};
            // 清理MQTT订阅
            this.cleanupMqtt();
            // 清除表单验证状态
            this.clearAllFormValidation();
        },

        /** 清除所有表单的验证状态 */
        clearAllFormValidation() {
            // 清除普通命令表单的验证
            Object.keys(this.$refs).forEach(refName => {
                if (refName.startsWith('form_')) {
                    const formRef = this.$refs[refName];
                    if (formRef) {
                        const form = Array.isArray(formRef) ? formRef[0] : formRef;
                        if (form && form.clearValidate) {
                            form.clearValidate();
                        }
                    }
                }
            });
        },

        /** 设置MQTT订阅 */
        setupMqtt() {
            if (!this.mqttTopic) {
                console.warn('无法订阅MQTT: deviceId为空');
                return;
            }

            if (!this.$mqttTool || !this.$mqttTool.client) {
                console.warn('MQTT客户端未初始化');
                return;
            }

            // 订阅命令结果主题
            this.$mqttTool.subscribe(this.mqttTopic).then(res => {
                console.log('MQTT订阅结果:', res, '主题:', this.mqttTopic);
                this.mqttSubscribed = true;
            }).catch(err => {
                console.error('MQTT订阅失败:', err);
            });

            // 设置消息处理函数
            this.mqttMessageHandler = (topic, message) => {
                this.handleMqttMessage(topic, message);
            };
            this.$mqttTool.client.on('message', this.mqttMessageHandler);
        },

        /** 清理MQTT订阅 */
        cleanupMqtt() {
            // 取消订阅
            if (this.mqttSubscribed && this.mqttTopic) {
                this.$mqttTool.unsubscribe(this.mqttTopic).then(res => {
                    console.log('MQTT取消订阅:', res);
                }).catch(err => {
                    console.error('MQTT取消订阅失败:', err);
                });
                this.mqttSubscribed = false;
            }

            // 移除消息处理函数
            if (this.mqttMessageHandler && this.$mqttTool && this.$mqttTool.client) {
                this.$mqttTool.client.off('message', this.mqttMessageHandler);
                this.mqttMessageHandler = null;
            }

            // 清理等待响应的命令
            this.pendingCommands = {};
        },

        /** 处理MQTT消息 */
        handleMqttMessage(topic, message) {
            // 检查是否是我们订阅的主题
            if (topic !== this.mqttTopic) {
                return;
            }

            try {
                const data = JSON.parse(message.toString());
                console.log('收到命令结果MQTT消息:', data);

                // 根据cmdLogId找到对应的命令
                const cmdLogId = data.cmdLogId;
                const cmdCode = this.pendingCommands[cmdLogId];

                if (!cmdCode) {
                    console.log('未找到对应的等待命令, cmdLogId:', cmdLogId);
                    return;
                }

                // 更新命令结果
                this.$set(this.commandResults, cmdCode, {
                    status: data.success ? 1 : 2,
                    responseCode: data.responseCode,
                    responseData: data.responseData,
                    errorMessage: data.errorMessage,
                    sendTime: this.formatTime(new Date(data.timestamp)),
                });

                // 从等待列表中移除
                this.$delete(this.pendingCommands, cmdLogId);

                // 显示通知
                if (data.success) {
                    this.$message.success(`命令执行成功`);
                } else {
                    this.$message.error(`命令执行失败: ${data.errorMessage || data.responseCode}`);
                }

                // 刷新命令历史
                this.loadCommandHistory();

                // 如果没有等待的命令了，取消订阅
                if (Object.keys(this.pendingCommands).length === 0) {
                    this.cleanupMqtt();
                }
            } catch (e) {
                console.error('解析MQTT消息失败:', e, message.toString());
            }
        },

        /** 格式化时间 */
        formatTime(date) {
            if (!date) return '';
            const pad = n => n < 10 ? '0' + n : n;
            return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
        },

        /** 从当前配置值中获取参数值（普通命令用） */
        getValueFromCurrentValues(paramName) {
            if (!this.currentValues || typeof this.currentValues !== 'object') {
                return undefined;
            }

            const lowerParamName = paramName.toLowerCase();

            // 1. 从fields数组中查找（后端返回的标准格式）
            if (this.currentValues.fields && Array.isArray(this.currentValues.fields)) {
                for (const field of this.currentValues.fields) {
                    const fieldName = (field.fieldName || '').toLowerCase();
                    const fieldLabel = (field.fieldLabel || '').toLowerCase();
                    if (fieldName === lowerParamName || fieldLabel === lowerParamName) {
                        return field.fieldValue;
                    }
                }
            }

            // 2. 直接从对象属性中查找
            for (const key of Object.keys(this.currentValues)) {
                if (key.toLowerCase() === lowerParamName) {
                    return this.currentValues[key];
                }
            }

            // 3. 尝试常见的字段名映射
            const fieldMappings = {
                'mode': ['workMode', 'gnMode', 'mode', 'MODE'],
                'enable': ['enabled', 'en', 'enable', 'EN'],
                'delay': ['dly', 'delay', 'ppsDelay', 'DLY'],
                'ip': ['ipAddress', 'ip', 'IP'],
                'mask': ['subnetMask', 'mask', 'netmask', 'MASK'],
                'gateway': ['gw', 'gateway', 'GW'],
                'status': ['msta', 'masterStatus', 'status', 'MSTA'],
                'refSource': ['refSrc', 'reference', 'ref', 'REF'],
                'priority': ['pri', 'priority', 'PRI'],
                // TFB-REFIN 参考输入盘字段映射
                'priority1': ['ref_priority1', 'priority1', 'e1Priority'],
                'priority2': ['ref_priority2', 'priority2', 'timePriority'],
                'mode1': ['ref_mode1', 'mode1', 'e1Mode'],
                'port1': ['ref_port1', 'port1', 'e1Port'],
                'mode2': ['ref_mode2', 'mode2', 'timeMode'],
                'port2': ['ref_port2', 'port2', 'timePort'],
                'sa': ['ref_sa', 'sa', 'saStatus'],
                'tl': ['ref_tl', 'tl', 'signalLevel'],
                'src': ['ref_tlm', 'src', 'tlm', 'signalSource'],
                'en': ['ref_en', 'ref_ssm_en', 'en', 'enable', 'phaseEnable', 'ssmEnable'],
            };

            const mappings = fieldMappings[lowerParamName];
            if (mappings) {
                // 先从fields数组查找
                if (this.currentValues.fields && Array.isArray(this.currentValues.fields)) {
                    for (const mapping of mappings) {
                        for (const field of this.currentValues.fields) {
                            const fieldName = (field.fieldName || '').toLowerCase();
                            if (fieldName === mapping.toLowerCase()) {
                                return field.fieldValue;
                            }
                        }
                    }
                }
                // 再从对象属性查找
                for (const mapping of mappings) {
                    for (const key of Object.keys(this.currentValues)) {
                        if (key.toLowerCase() === mapping.toLowerCase()) {
                            return this.currentValues[key];
                        }
                    }
                }
            }

            return undefined;
        },
    },

    beforeDestroy() {
        this.handleClose();
    },
};
</script>

<style lang="scss" scoped>
.dialog-title {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    margin-right: 16px;
}

.dialog-slot-info {
    .slot-code {
        font-size: 14px;
        font-weight: 500;
        color: #606266;
        margin-right: 8px;
    }

    .slot-type {
        font-size: 13px;
        color: #909399;
    }
}

.slot-config-dialog {
    max-height: 75vh;
    overflow-y: auto;


    .no-data-tip {
        padding: 40px;
        text-align: center;
        color: #909399;
        background-color: #fafafa;
        border: 1px dashed #dcdfe6;
        border-radius: 4px;
    }

    .section-title {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 10px;
        padding-left: 8px;
        border-left: 3px solid #409eff;
    }

    .all-commands-container {
        .command-card {
            border: 1px solid #e4e7ed;
            border-radius: 4px;
            margin-bottom: 12px;
            overflow: hidden;

            &:hover {
                border-color: #c0c4cc;
            }

            .command-header {
                background-color: #f5f7fa;
                padding: 8px 12px;
                border-bottom: 1px solid #e4e7ed;

                .command-title {
                    display: flex;
                    align-items: center;

                    .cmd-index {
                        display: inline-block;
                        width: 20px;
                        height: 20px;
                        line-height: 20px;
                        text-align: center;
                        background-color: #409eff;
                        color: #fff;
                        border-radius: 50%;
                        font-size: 12px;
                        margin-right: 8px;
                    }

                    .cmd-name {
                        font-weight: 600;
                        color: #303133;
                        font-size: 14px;
                    }

                    .cmd-code {
                        color: #909399;
                        font-size: 12px;
                        margin-left: 8px;
                    }
                }

                .command-desc {
                    color: #909399;
                    font-size: 12px;
                    margin-top: 4px;
                    margin-left: 28px;
                }
            }

            .command-body {
                padding: 12px;

                .port-row {
                    padding: 6px 0;
                    border-bottom: 1px dashed #ebeef5;

                    &:last-child {
                        border-bottom: none;
                    }

                    .el-form {
                        display: flex;
                        flex-wrap: wrap;
                        align-items: center;

                        .el-form-item {
                            margin-bottom: 0;
                            margin-right: 12px;
                        }
                    }
                }

                .el-form {
                    display: flex;
                    flex-wrap: wrap;
                    align-items: flex-start;

                    .param-item {
                        margin-bottom: 8px;
                        margin-right: 12px;
                    }

                    .no-params {
                        color: #909399;
                        font-size: 12px;
                        line-height: 32px;
                        margin-right: 16px;
                    }

                    .action-buttons {
                        margin-bottom: 8px;
                        margin-left: auto;
                    }
                }

                .command-preview {
                    background-color: #1e1e1e;
                    color: #d4d4d4;
                    padding: 8px 12px;
                    border-radius: 4px;
                    font-family: 'Courier New', Courier, monospace;
                    font-size: 12px;
                    margin-top: 8px;
                    word-break: break-all;

                    .preview-label {
                        color: #909399;
                        margin-right: 8px;
                    }
                }

                .command-result {
                    margin-top: 8px;
                    padding: 6px 10px;
                    background-color: #f5f7fa;
                    border-radius: 4px;
                    font-size: 12px;

                    .result-time {
                        color: #909399;
                        margin-left: 8px;
                    }

                    .result-msg {
                        color: #f56c6c;
                        margin-left: 8px;
                    }
                }
            }
        }
    }

    .command-history {
        margin-top: 16px;
        padding-top: 12px;
        border-top: 1px solid #e4e7ed;
    }
}

.dialog-footer {
    text-align: right;
}
</style>
