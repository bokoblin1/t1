<template>
    <div class="device-edit-container">
        <!-- 顶部设备信息卡片和设备信息展示区 -->
        <div class="device-header-wrapper">
            <div class="device-header">
                <div class="device-header-left">
                    <div class="device-title">
                        <i class="el-icon-monitor"></i>
                        <span class="device-name">{{ form.deviceName || '新设备' }}</span>
                        <el-tag
                            :type="form.status === 3 ? 'success' : form.status === 4 ? 'info' : form.status === 2 ? 'danger' : 'warning'"
                            size="small"
                            class="status-tag"
                        >
                            {{ form.status === 3 ? '在线' : form.status === 4 ? '离线' : form.status === 2 ? '禁用' : '未激活' }}
                        </el-tag>
                    </div>
                </div>
                <div class="device-info-bar">
                    <!-- TCP设备显示 -->
                    <template v-if="form.transport === 'TCP'">
                        <div class="info-item">
                            <span class="info-label">IP地址</span>
                            <span class="info-value">{{ form.tcpIp || '-' }}</span>
                        </div>
                        <div class="info-item">
                            <span class="info-label">所属产品</span>
                            <span class="info-value">{{ form.productName || '-' }}</span>
                        </div>
                        <div class="info-item">
                            <span class="info-label">激活时间</span>
                            <span class="info-value">{{ form.activeTime || '-' }}</span>
                        </div>
                    </template>
                    <!-- 非TCP设备显示 -->
                    <template v-else>
                        <div class="info-item">
                            <span class="info-label">设备编号</span>
                            <span class="info-value">{{ form.serialNumber || '-' }}</span>
                        </div>
                        <div class="info-item">
                            <span class="info-label">入网地址</span>
                            <span class="info-value">{{ form.networkIp || '-' }}</span>
                        </div>
                        <div class="info-item">
                            <span class="info-label">所属产品</span>
                            <span class="info-value">{{ form.productName || '-' }}</span>
                        </div>
                        <div class="info-item">
                            <span class="info-label">固件版本</span>
                            <span class="info-value">{{ form.firmwareVersion ? 'v' + form.firmwareVersion : '-' }}</span>
                        </div>
                        <div class="info-item">
                            <span class="info-label">激活时间</span>
                            <span class="info-value">{{ form.activeTime || '-' }}</span>
                        </div>
                    </template>
                </div>
                <div class="device-header-right">
                    <el-button size="small" icon="el-icon-edit" @click="submitForm" v-hasPermi="['iot:device:edit']" v-show="form.deviceId != 0 && form.transport !== 'TCP'">编辑</el-button>
                    <el-button size="small" icon="el-icon-connection" @click="handleViewMqtt()" v-if="form.deviceId != 0 && form.transport !== 'TCP'">测试连接</el-button>
                    <el-button size="small" icon="el-icon-back" @click="goBack()">返回</el-button>
                </div>
            </div>
        </div>

        <!-- Tab 内容区 -->
        <div class="device-content">
            <el-tabs v-model="activeName" @tab-click="tabChange" class="device-tabs">
                <el-tab-pane label="槽位一览" name="slotOverview" v-if="form.deviceId != 0 && form.transport === 'TCP'">
                    <div class="slot-overview-wrapper">
                        <!-- 槽位图区域 -->
                        <div class="slot-main-content" :class="{ 'with-detail': selectedSlot }">
                            <div class="slot-diagram">
                                <div class="slot-column" :style="{ width: slotCellWidth + 'px' }">
                                    <div
                                        v-for="slot in slotDiagramLeft"
                                        :key="'left-' + slot.number"
                                        :class="['slot-cell', slot.statusClass, { 'slot-selected': selectedSlot && selectedSlot.number === slot.number }]"
                                        :style="{ height: (slot.span || 1) * slotCellHeight + (slot.span - 1 || 0) * 2 + 'px' }"
                                        @click="onSlotCellClick(slot)"
                                    >
                                        <span class="slot-number">{{ slot.number }}</span>
                                        <span class="slot-name">{{ slot.name }}</span>
                                        <span class="slot-param" v-if="slot.keyParams && slot.keyParams.line1" v-html="formatParamHighlight(slot.keyParams.line1)"></span>
                                    </div>
                                </div>
                                <div class="slot-column" :style="{ width: slotCellWidth + 'px' }">
                                    <div
                                        v-for="slot in slotDiagramRight"
                                        :key="'right-' + slot.number"
                                        :class="['slot-cell', slot.statusClass, { 'slot-selected': selectedSlot && selectedSlot.number === slot.number }]"
                                        :style="{ height: (slot.span || 1) * slotCellHeight + (slot.span - 1 || 0) * 2 + 'px' }"
                                        @click="onSlotCellClick(slot)"
                                    >
                                        <span class="slot-number">{{ slot.number }}</span>
                                        <span class="slot-name">{{ slot.name }}</span>
                                        <span class="slot-param" v-if="slot.keyParams && slot.keyParams.line1" v-html="formatParamHighlight(slot.keyParams.line1)"></span>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <!-- 右侧详情面板 -->
                        <transition name="slide-right">
                            <div class="slot-detail-panel" v-if="selectedSlot">
                                <div class="detail-header">
                                    <span class="detail-title">槽位 {{ selectedSlot.slotCode || selectedSlot.slot || selectedSlot.number }}</span>
                                    <span class="detail-subtitle">{{ selectedSlot.cardModel || '' }}{{ (selectedSlot.cardTypeName || selectedSlot.name) ? ' - ' + (selectedSlot.cardTypeName || selectedSlot.name) : '' }}</span>
                                    <div class="header-actions">
                                        <el-button size="mini" type="primary" @click="sendSlotCommand(selectedSlot)">槽位配置</el-button>
                                        <el-button size="mini" @click="viewSlotAlarms(selectedSlot)">查看告警</el-button>
                                    </div>
                                    <el-button type="text" icon="el-icon-close" @click="closeSlotDetail"></el-button>
                                </div>
                                <div class="detail-content">
                                    <div class="detail-section" v-if="selectedSlot.alarmCount > 0">
                                        <div class="detail-row">
                                            <span class="detail-label">当前告警</span>
                                            <span class="detail-value alarm-count">{{ selectedSlot.alarmCount }} 个</span>
                                        </div>
                                    </div>
                                    <!-- 槽位信息表格（两列布局） -->
                                    <div class="detail-section" v-if="slotInfoTableData && slotInfoTableData.length > 0" v-loading="slotInfoLoading">
                                        <el-row :gutter="16" type="flex" class="slot-info-grid">
                                            <el-col :span="12" v-for="(item, index) in slotInfoTableData" :key="index">
                                                <div class="slot-info-item">
                                                    <span class="slot-info-label">
                                                        {{ item.label }}
                                                        <span v-if="item.rawKey" class="slot-info-raw-key">({{ item.rawKey }})</span>
                                                    </span>
                                                    <span class="slot-info-value">
                                                        <el-tag v-if="item.type === 'tag'" :type="item.tagType" size="mini">{{ item.value }}</el-tag>
                                                        <template v-else>{{ item.value }}<span v-if="item.unit" class="slot-info-unit">{{ item.unit }}</span></template>
                                                        <span v-if="item.rawValue !== undefined && item.rawValue !== null && String(item.rawValue) !== String(item.value)" class="slot-info-raw-value">[{{ item.rawValue }}]</span>
                                                    </span>
                                                </div>
                                            </el-col>
                                        </el-row>
                                    </div>
                                    <!-- PTP端口详细信息表格（仅PTP盘显示） -->
                                    <div class="detail-section" v-if="ptpPortTableData && ptpPortTableData.length > 0">
                                        <div class="section-title">端口详细信息</div>
                                        <el-table :data="ptpPortTableData" size="mini" border class="ptp-port-table" max-height="300" key="ptp-port-table">
                                            <el-table-column prop="portNum" label="端口号" width="60" align="center" fixed></el-table-column>
                                            <el-table-column label="IP地址" width="180" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.ipAddress }}<span v-if="scope.row.ipAddressRaw" class="table-raw-value">[{{ scope.row.ipAddressRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="MAC地址" width="200" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.macAddress }}<span v-if="scope.row.macAddressRaw" class="table-raw-value">[{{ scope.row.macAddressRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="网关" width="180" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.gateway }}<span v-if="scope.row.gatewayRaw" class="table-raw-value">[{{ scope.row.gatewayRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="子网掩码" width="200" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.netmask }}<span v-if="scope.row.netmaskRaw" class="table-raw-value">[{{ scope.row.netmaskRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="使能" width="80" align="center">
                                                <template slot-scope="scope">
                                                    <el-tag :type="scope.row.portEnable === '启用' ? 'success' : 'info'" size="mini">
                                                        {{ scope.row.portEnable }}
                                                    </el-tag>
                                                    <span v-if="scope.row.portEnableRaw" class="table-raw-value">[{{ scope.row.portEnableRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="时延类型" width="90" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.delayType }}<span v-if="scope.row.delayTypeRaw" class="table-raw-value">[{{ scope.row.delayTypeRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="单播/多播" width="100" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.multicast }}<span v-if="scope.row.multicastRaw" class="table-raw-value">[{{ scope.row.multicastRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="单播自协商" width="100" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.uniNego }}<span v-if="scope.row.uniNegoRaw" class="table-raw-value">[{{ scope.row.uniNegoRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="封装类型" width="90" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.encapType }}<span v-if="scope.row.encapTypeRaw" class="table-raw-value">[{{ scope.row.encapTypeRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="时戳模式" width="110" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.stepMode }}<span v-if="scope.row.stepModeRaw" class="table-raw-value">[{{ scope.row.stepModeRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column prop="syncRate" label="Sync频率" width="70" align="center"></el-table-column>
                                            <el-table-column prop="announceRate" label="Announce频率" width="100" align="center"></el-table-column>
                                            <el-table-column prop="delayReqRate" label="DelayReq频率" width="100" align="center"></el-table-column>
                                            <el-table-column prop="delayCompensation" label="延时补偿" width="100" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.delayCompensation }}{{ scope.row.delayCompensation ? ' ns' : '' }}
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="连接模式" width="100" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.linkMode }}<span v-if="scope.row.linkModeRaw" class="table-raw-value">[{{ scope.row.linkModeRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="协议类型" width="90" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.outType }}<span v-if="scope.row.outTypeRaw" class="table-raw-value">[{{ scope.row.outTypeRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column prop="priority1" label="优先级1" width="70" align="center"></el-table-column>
                                            <el-table-column prop="priority2" label="优先级2" width="70" align="center"></el-table-column>
                                        </el-table>
                                    </div>
                                    <!-- 卫星详细信息表格（仅卫星盘显示） -->
                                    <div class="detail-section" v-if="satelliteTableData && satelliteTableData.length > 0">
                                        <div class="section-title">卫星详细信息</div>
                                        <el-table :data="satelliteTableData" size="mini" border class="satellite-table" key="satellite-table">
                                            <el-table-column prop="satelliteId" label="卫星号" width="80" align="center"></el-table-column>
                                            <el-table-column prop="satelliteTypeName" label="卫星类型" width="80" align="center"></el-table-column>
                                            <el-table-column prop="cnr" label="载噪比" width="80" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.cnr }} dB-Hz
                                                </template>
                                            </el-table-column>
                                            <el-table-column prop="availableText" label="可用状态" width="80" align="center">
                                                <template slot-scope="scope">
                                                    <el-tag :type="scope.row.available === 1 ? 'success' : 'info'" size="mini">
                                                        {{ scope.row.availableText }}
                                                    </el-tag>
                                                </template>
                                            </el-table-column>
                                            <el-table-column prop="elevation" label="卫星仰角" width="80" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.elevation }}°
                                                </template>
                                            </el-table-column>
                                        </el-table>
                                    </div>
                                    <!-- REFIN端口详细信息表格（仅REFIN盘显示） -->
                                    <div class="detail-section" v-if="refInPortTableData && refInPortTableData.length > 0">
                                        <div class="section-title">端口详细信息</div>
                                        <el-table :data="refInPortTableData" size="mini" border class="refin-port-table" max-height="300" key="refin-port-table">
                                            <el-table-column prop="index" label="端口" width="50" align="center" fixed></el-table-column>
                                            <el-table-column prop="e1Priority" label="E1优先级" width="80" align="center"></el-table-column>
                                            <el-table-column prop="timePriority" label="时间优先级" width="90" align="center"></el-table-column>
                                            <el-table-column label="E1输入类型" width="120" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.e1InputType }}<span v-if="scope.row.e1InputTypeRaw" class="table-raw-value">[{{ scope.row.e1InputTypeRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="时间输入类型" width="120" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.timeInputType }}<span v-if="scope.row.timeInputTypeRaw" class="table-raw-value">[{{ scope.row.timeInputTypeRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="SA状态" width="90" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.saStatus }}<span v-if="scope.row.saStatusRaw" class="table-raw-value">[{{ scope.row.saStatusRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="信号级别" width="140" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.signalLevel }}<span v-if="scope.row.signalLevelRaw" class="table-raw-value">[{{ scope.row.signalLevelRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="鉴相使能" width="100" align="center">
                                                <template slot-scope="scope">
                                                    <el-tag :type="scope.row.phaseEnable === '打开' ? 'success' : 'info'" size="mini">
                                                        {{ scope.row.phaseEnable }}
                                                    </el-tag>
                                                    <span v-if="scope.row.phaseEnableRaw" class="table-raw-value">[{{ scope.row.phaseEnableRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column prop="phaseValue" label="鉴相值" width="100" align="center"></el-table-column>
                                            <el-table-column label="SSM使能" width="100" align="center">
                                                <template slot-scope="scope">
                                                    <el-tag :type="scope.row.ssmEnable === '打开' ? 'success' : 'info'" size="mini">
                                                        {{ scope.row.ssmEnable }}
                                                    </el-tag>
                                                    <span v-if="scope.row.ssmEnableRaw" class="table-raw-value">[{{ scope.row.ssmEnableRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                        </el-table>
                                    </div>
                                    <!-- RBP参考源详细信息表格（仅铷钟盘显示） -->
                                    <div class="detail-section" v-if="rbpRefSourceTableData && rbpRefSourceTableData.length > 0">
                                        <div class="section-title">参考源详细信息</div>
                                        <el-table :data="rbpRefSourceTableData" size="mini" border class="rbp-ref-table" max-height="300" key="rbp-ref-table">
                                            <el-table-column prop="name" label="参考源名称" width="130" align="center"></el-table-column>
                                            <el-table-column prop="priority" label="优先级" width="70" align="center"></el-table-column>
                                            <el-table-column label="屏蔽状态" width="100" align="center">
                                                <template slot-scope="scope">
                                                    <el-tag :type="scope.row.maskStatus === '不屏蔽' ? 'success' : 'danger'" size="mini">
                                                        {{ scope.row.maskStatus }}
                                                    </el-tag>
                                                    <span v-if="scope.row.maskStatusRaw" class="table-raw-value">[{{ scope.row.maskStatusRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column prop="delay" label="时延补偿" width="100" align="center"></el-table-column>
                                            <el-table-column label="闰秒屏蔽" width="100" align="center">
                                                <template slot-scope="scope">
                                                    <el-tag v-if="scope.row.leapMask !== '-'" :type="scope.row.leapMask === '不屏蔽' ? 'success' : 'danger'" size="mini">
                                                        {{ scope.row.leapMask }}
                                                    </el-tag>
                                                    <span v-else>-</span>
                                                    <span v-if="scope.row.leapMaskRaw" class="table-raw-value">[{{ scope.row.leapMaskRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="SSM等级" width="140" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.ssmLevel }}<span v-if="scope.row.ssmLevelRaw" class="table-raw-value">[{{ scope.row.ssmLevelRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                        </el-table>
                                    </div>
                                    <!-- NTP端口详细信息表格（仅NTP盘显示） -->
                                    <div class="detail-section" v-if="ntpPortTableData && ntpPortTableData.length > 0">
                                        <div class="section-title">端口详细信息</div>
                                        <el-table :data="ntpPortTableData" size="mini" border class="ntp-port-table" max-height="300" key="ntp-port-table">
                                            <el-table-column prop="portNo" label="端口号" width="60" align="center" fixed></el-table-column>
                                            <el-table-column label="使能状态" width="100" align="center">
                                                <template slot-scope="scope">
                                                    <el-tag :type="scope.row.portEnable === '启用' ? 'success' : 'info'" size="mini">
                                                        {{ scope.row.portEnable }}
                                                    </el-tag>
                                                    <span v-if="scope.row.portEnableRaw" class="table-raw-value">[{{ scope.row.portEnableRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="连接状态" width="120" align="center">
                                                <template slot-scope="scope">
                                                    <el-tag :type="scope.row.linkStatus === 'Link Up' ? 'success' : 'danger'" size="mini">
                                                        {{ scope.row.linkStatus }}
                                                    </el-tag>
                                                    <span v-if="scope.row.linkStatusRaw" class="table-raw-value">[{{ scope.row.linkStatusRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="IP地址" width="200" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.ipAddress }}<span v-if="scope.row.ipAddressRaw" class="table-raw-value">[{{ scope.row.ipAddressRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="MAC地址" width="220" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.macAddress }}<span v-if="scope.row.macAddressRaw" class="table-raw-value">[{{ scope.row.macAddressRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="网关" width="200" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.gateway }}<span v-if="scope.row.gatewayRaw" class="table-raw-value">[{{ scope.row.gatewayRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                            <el-table-column label="子网掩码" width="220" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row.netmask }}<span v-if="scope.row.netmaskRaw" class="table-raw-value">[{{ scope.row.netmaskRaw }}]</span>
                                                </template>
                                            </el-table-column>
                                        </el-table>
                                    </div>
                                    <!-- NTP密钥详细信息表格（仅NTP盘显示） -->
                                    <div class="detail-section" v-if="ntpKeyTableData && ntpKeyTableData.length > 0">
                                        <div class="section-title">MD5密钥信息</div>
                                        <el-table :data="ntpKeyTableData" size="mini" border class="ntp-key-table" max-height="200" key="ntp-key-table">
                                            <el-table-column prop="keyId" label="密钥ID" width="120" align="center"></el-table-column>
                                            <el-table-column prop="md5Key" label="MD5密钥" align="center"></el-table-column>
                                        </el-table>
                                    </div>
                                    <!-- OUT输出端口详细信息表格（仅OUT盘显示，横向展示） -->
                                    <div class="detail-section" v-if="outPortTableData && outPortTableData.length > 0">
                                        <div class="section-title">输出端口详细信息</div>
                                        <el-table :data="[outPortTableData]" size="mini" border class="out-port-table" key="out-port-table">
                                            <el-table-column v-for="port in outPortTableData" :key="'out-port-' + port.index" :label="'端口' + port.portNum" width="120" align="center">
                                                <template slot-scope="scope">
                                                    {{ scope.row[port.index - 1].outputType }}<span v-if="scope.row[port.index - 1].outputTypeCode" class="table-raw-value">[{{ scope.row[port.index - 1].outputTypeCode }}]</span>
                                                </template>
                                            </el-table-column>
                                        </el-table>
                                    </div>
                                </div>
                            </div>
                        </transition>
                    </div>
                </el-tab-pane>

                <el-tab-pane label="基本信息" name="basic">
                    <div class="tab-content">
                        <el-form ref="form" :model="form" :rules="rules" label-width="100px">
                            <el-row :gutter="60">
                                <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="8">
                                    <el-form-item label="设备名称" prop="deviceName">
                                        <el-input v-model="form.deviceName" placeholder="请输入设备名称">
                                            <el-button slot="append" @click="openSummaryDialog" v-if="form.deviceId != 0">摘要</el-button>
                                        </el-input>
                                    </el-form-item>
                                    <el-form-item label="" prop="productName">
                                        <template slot="label">
                                            <span style="color: red">*</span>
                                            所属产品
                                        </template>
                                        <el-input readonly v-model="form.productName" placeholder="请选择产品" :disabled="form.status != 1">
                                            <el-button slot="append" @click="selectProduct()" :disabled="form.status != 1">选择</el-button>
                                        </el-input>
                                    </el-form-item>
                                    <el-form-item label="" prop="serialNumber">
                                        <template slot="label">
                                            <span style="color: red">*</span>
                                            设备编号
                                        </template>
                                        <el-input v-model="form.serialNumber" placeholder="请输入设备编号" :disabled="form.status !== 1" maxlength="32">
                                            <el-button v-if="form.deviceType !== 3" slot="append" @click="generateNum" :loading="genDisabled" :disabled="form.status != 1" v-hasPermi="['iot:device:add']">生成</el-button>
                                            <el-button v-if="form.deviceType === 3" slot="append" @click="genSipID()" :disabled="form.status != 1" v-hasPermi="['iot:device:add']">生成</el-button>
                                        </el-input>
                                    </el-form-item>
                                    <el-form-item v-if="openServerTip">
                                        <template>
                                            <el-alert type="info" show-icon description="当前选择TCP协议,设备编号生成为HEX格式"></el-alert>
                                        </template>
                                    </el-form-item>
                                    <el-form-item v-if="openTip">
                                        <template>
                                            <el-alert type="success" show-icon description="当前选择的产品属于modbus协议,将在网关设备创建后根据采集点模板生成子设备"></el-alert>
                                        </template>
                                    </el-form-item>
                                    <el-form-item label="固件版本" prop="firmwareVersion">
                                        <el-input v-model="form.firmwareVersion" placeholder="请输入固件版本" type="number" step="0.1" :disabled="form.status != 1 || form.deviceType === 3">
                                            <template slot="prepend">Version</template>
                                        </el-input>
                                    </el-form-item>
                                    <el-form-item label="设备影子" prop="isShadow">
                                        <el-switch v-model="form.isShadow" active-text="" inactive-text="" :active-value="1" :inactive-value="0" :disabled="form.deviceType === 3"></el-switch>
                                    </el-form-item>
                                    <el-form-item label="禁用设备" prop="deviceStatus">
                                        <el-switch
                                            v-model="deviceStatus"
                                            active-text=""
                                            inactive-text=""
                                            :disabled="form.status === 1 || form.deviceType === 3"
                                            :active-value="1"
                                            :inactive-value="0"
                                            active-color="#F56C6C"
                                        ></el-switch>
                                    </el-form-item>
                                    <el-form-item label="备注信息" prop="remark">
                                        <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" rows="3" />
                                    </el-form-item>
                                </el-col>
                                <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="8">
                                    <el-form-item label="定位方式" prop="locationWay">
                                        <el-select v-model="form.locationWay" placeholder="请选择设备状态" clearable size="small" style="width: 100%" :disabled="form.deviceType === 3">
                                            <el-option v-for="dict in dict.type.iot_location_way" :key="dict.value" :label="dict.label" :value="Number(dict.value)" />
                                        </el-select>
                                    </el-form-item>
                                    <el-form-item label="设备经度" prop="longitude">
                                        <el-input v-model="form.longitude" placeholder="请输入设备经度" type="number" :disabled="form.locationWay != 3">
                                            <el-link slot="append" :underline="false" href="https://api.map.baidu.com/lbsapi/getpoint/index.html" target="_blank" :disabled="form.locationWay != 3">坐标拾取</el-link>
                                        </el-input>
                                    </el-form-item>
                                    <el-form-item label="设备纬度" prop="latitude">
                                        <el-input v-model="form.latitude" placeholder="请输入设备纬度" type="number" :disabled="form.locationWay != 3">
                                            <el-link slot="append" :underline="false" href="https://api.map.baidu.com/lbsapi/getpoint/index.html" target="_blank" :disabled="form.locationWay != 3">坐标拾取</el-link>
                                        </el-input>
                                    </el-form-item>
                                    <el-form-item label="所在地址" prop="networkAddress">
                                        <el-input v-model="form.networkAddress" placeholder="请输入设备所在地址" :disabled="form.locationWay != 3" />
                                    </el-form-item>
                                    <el-form-item label="入网地址" prop="networkIp">
                                        <el-input v-model="form.networkIp" placeholder="设备入网IP" disabled />
                                    </el-form-item>
                                    <el-form-item label="激活时间" prop="activeTime">
                                        <el-date-picker clearable v-model="form.activeTime" type="date" value-format="yyyy-MM-dd" placeholder="设备激活时间" disabled style="width: 100%"></el-date-picker>
                                    </el-form-item>
                                    <el-form-item label="设备信号" prop="rssi">
                                        <el-input v-model="form.rssi" placeholder="设备信号强度" disabled />
                                    </el-form-item>
                                    <el-form-item label="其他信息" prop="remark" v-if="form.deviceId != 0">
                                        <dict-tag :options="dict.type.iot_device_status" :value="form.status" style="display: inline-block; margin-right: 8px" />
                                        <el-button size="small" @click="handleViewMqtt()">认证信息</el-button>
                                        <el-button size="small" @click="openCodeDialog()">二维码</el-button>
                                    </el-form-item>
                                </el-col>
                                <el-col :xs="24" :sm="24" :md="24" :lg="8" :xl="8" v-if="form.deviceId != 0">
                                    <div class="map-container">
                                        <div id="map" class="map-area">地图展示区域，新增后显示</div>
                                    </div>
                                </el-col>
                            </el-row>
                        </el-form>

                        <div class="form-actions" v-if="form.deviceId == 0">
                            <el-button type="primary" @click="submitForm" v-hasPermi="['iot:device:add']">新 增</el-button>
                        </div>

                        <!-- 选择产品 -->
                        <product-list ref="productList" :productId="form.productId" @productEvent="getProductData($event)" />

                        <sipid ref="sipidGen" :product="form" @addGenEvent="getSipIDData($event)" />
                    </div>
                </el-tab-pane>

                <el-tab-pane label="运行状态" name="runningStatus" v-if="form.deviceType !== 3 && form.deviceId !=0 && !isSubDev && form.transport !== 'TCP'">
                    <running-status ref="runningStatus" :device="form" @statusEvent="getDeviceStatusData($event)"/>
                </el-tab-pane>

                <el-tab-pane label="设备直播" name="videoLive" v-if="form.deviceType === 3 && form.deviceId !=0">
                    <device-live-stream ref="deviceLiveStream" :device="form" />
                </el-tab-pane>

                <el-tab-pane label="设备定时" name="deviceTimer" v-if="form.deviceType !== 3 && form.deviceId !=0 && hasShrarePerm('timer') && form.transport !== 'TCP'">
                    <device-timer ref="deviceTimer" :device="form" />
                </el-tab-pane>

                <el-tab-pane label="设备用户" name="deviceUser" v-if="form.deviceId !=0 && form.transport !== 'TCP'">
                    <device-user ref="deviceUser" :device="form" @userEvent="getUserData($event)" />
                </el-tab-pane>

                <el-tab-pane label="事件日志" name="deviceLog" v-if="form.deviceType !== 3 && form.deviceId !=0 && hasShrarePerm('log')" lazy>
                    <device-log ref="deviceLog" :device="form" />
                </el-tab-pane>

                <el-tab-pane label="指令日志" name="deviceFuncLog" v-if="form.deviceType !== 3 && form.deviceId !=0 && hasShrarePerm('log')" lazy>
                    <device-func ref="deviceFuncLog" :device="form" />
                </el-tab-pane>
            </el-tabs>
        </div>

        <!-- 设备配置JSON -->
        <el-dialog title="摘要（设备上传的只读数据）" :visible.sync="openSummary" width="700px" append-to-body>
            <el-row :gutter="20">
                <el-col :span="14">
                    <div style="border: 1px solid #ccc; margin-top: -15px; height: 350px; width: 360px; overflow: scroll">
                        <json-viewer :value="summary" :expand-depth="10" copyable>
                            <template v-slot:copy>复制</template>
                        </json-viewer>
                    </div>
                </el-col>
                <el-col :span="10">
                    <div style="border: 1px solid #ccc; width: 200px; text-align: center; margin-left: 20px; margin-top: -10px">
                        <vue-qr :text="qrText" :size="200"></vue-qr>
                        <div style="padding-bottom: 10px">设备二维码</div>
                    </div>
                </el-col>
            </el-row>
            <div slot="footer" class="dialog-footer">
                <el-button type="info" @click="closeSummaryDialog">关 闭</el-button>
            </div>
        </el-dialog>
        <!-- 二维码 -->
        <el-dialog :visible.sync="openCode" width="300px" append-to-body>
            <div style="border: 1px solid #ccc; width: 220px; text-align: center; margin: 0 auto; margin-top: -15px">
                <vue-qr :text="qrText" :size="200"></vue-qr>
                <div style="padding-bottom: 10px">设备二维码</div>
            </div>
        </el-dialog>
        <el-dialog title="Mqtt连接参数" :visible.sync="openViewMqtt" width="600px" :show-close="true" append-to-body :close-on-click-modal="false">
            <el-form ref="listQuery" :model="listQuery" :rules="rules" label-width="150px">
                <el-form-item label="客户端ID" prop="clientId">
                    <el-input v-model="listQuery.clientId" readonly style="width: 80%" />
                </el-form-item>
                <el-form-item label="MQ账号" prop="username">
                    <el-input v-model="listQuery.username" readonly style="width: 80%" />
                </el-form-item>
                <el-form-item label="MQ密码" prop="passwd">
                    <el-input clearable v-model="listQuery.passwd" readonly style="width: 80%"></el-input>
                </el-form-item>
                <el-form-item label="订阅主题" prop="subscribeTopic">
                    <el-input clearable v-model="listQuery.subscribeTopic" readonly style="width: 80%"></el-input>
                </el-form-item>
                <el-form-item label="发布主题" prop="reportTopic">
                    <el-input clearable v-model="listQuery.reportTopic" readonly style="width: 80%"></el-input>
                </el-form-item>
                <el-form-item label="连接端口" prop="port">
                    <el-input clearable v-model="listQuery.port" readonly style="width: 80%"></el-input>
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button class="btns" type="primary" @click="doCopy(2)">一键复制</el-button>
                <el-button @click="closeSummaryDialog">关 闭</el-button>
            </div>
        </el-dialog>

        <!-- 槽位配置对话框 -->
        <SlotConfigDialog
            :visible.sync="slotConfigDialogVisible"
            :device-id="form.deviceId"
            :slot-code="slotConfigData.slotCode"
            :card-type="slotConfigData.cardType"
            :card-type-name="slotConfigData.cardTypeName"
            :current-values="slotConfigData.currentValues"
            :preloaded-commands="slotConfigData.preloadedCommands"
        />
    </div>
</template>

<script>
import JsonViewer from 'vue-json-viewer';
import 'vue-json-viewer/style.css';
import productList from './product-list';
import deviceLog from './device-log';
import deviceUser from './device-user';
import runningStatus from './running-status';

import deviceTimer from './device-timer';
import DeviceFunc from './device-functionlog';
import vueQr from 'vue-qr';
import { loadBMap } from '@/utils/map.js';
import { deviceSynchronization, getDevice, addDevice, updateDevice, generatorDeviceNum, getMqttConnect, getAllSlotInfo } from '@/api/iot/device';
import { getDeviceRunningStatus } from '@/api/iot/device';
import { cacheJsonThingsModel } from '@/api/iot/model';
import deviceLiveStream from '@/views/components/player/deviceLiveStream';
import sipid from '../sip/sipidGen.vue';
import player from '@/views/components/player/player.vue';
import channel from '../sip/channel';
import SlotConfigDialog from './components/SlotConfigDialog.vue';
import { getCommandList } from '@/api/iot/deviceCommand';

export default {
    name: 'DeviceEdit',
    dicts: ['iot_device_status', 'iot_location_way'],
    components: {
        DeviceFunc,
        deviceLog,
        deviceUser,
        runningStatus,
        productList,
        deviceTimer,
        JsonViewer,
        vueQr,
        deviceLiveStream,
        player,
        channel,
        sipid,
        SlotConfigDialog,
    },
    watch: {
        activeName(val) {
            if (val == 'deviceStastic') {
                this.$nextTick(() => {
                    // TODO 重置统计表格的尺寸
                });
            }
        },
    },
    computed: {
        deviceStatus: {
            set(val) {
                if (val == 1) {
                    // 1-未激活，2-禁用，3-在线，4-离线
                    this.form.status = 2;
                } else if (val == 0) {
                    this.form.status = 4;
                } else {
                    this.form.status = this.oldDeviceStatus;
                }
            },
            get() {
                if (this.form.status == 2) {
                    return 1;
                }
                return 0;
            },
        },
        // 过滤后的槽位列表
        filteredSlotList() {
            if (!this.slotFilter) return this.slotList;
            const statusMap = { normal: '正常', warning: '告警', fault: '故障' };
            return this.slotList.filter(item => item.status === statusMap[this.slotFilter]);
        },
        // 槽位图左侧 (1-10)
        slotDiagramLeft() {
            return this.slotDiagramData.filter(s => s.column === 'left');
        },
        // 槽位图右侧 (11-24)
        slotDiagramRight() {
            return this.slotDiagramData.filter(s => s.column === 'right');
        },
    },
    data() {
        return {
            // 二维码内容
            qrText: 'fastbee',
            // 打开设备配置对话框
            openSummary: false,
            //二维码
            openCode: false,
            openViewMqtt: false,
            // 生成设备编码是否禁用
            genDisabled: false,
            // 选中选项卡
            activeName: 'slotOverview',
            //查看mqtt参数
            mqttList: [],
            // 遮罩层
            loading: true,
            // 设备开始状态
            oldDeviceStatus: null,
            deviceId: '',
            channelId: '',
            // 表单参数
            form: {
                productId: 0,
                status: 1,
                locationWay: 1,
                firmwareVersion: 1.0,
                serialNumber: '',
                deviceType: 1,
                isSimulate: 0,
            },
            //mqtt参数查看
            listQuery: {
                clientId: 0,
                username: '',
                passwd: '',
                subscribeTopic: '',
                reportTopic: '',
                port: '',
            },
            openTip: false,
            openServerTip: false,
            serverType: 1,
            //用于判断是否是设备组(modbus)
            isSubDev: false,
            // 设备摘要
            summary: [],
            // 地址
            baseUrl: process.env.VUE_APP_BASE_API,
            // 地图相关
            map: null,
            mk: null,
            latitude: '',
            longitude: '',
            // 表单校验
            rules: {
                deviceName: [
                    {
                        required: true,
                        message: '设备名称不能为空',
                        trigger: 'blur',
                    },
                    {
                        min: 2,
                        max: 32,
                        message: '设备名称长度在 2 到 32 个字符',
                        trigger: 'blur',
                    },
                ],
                firmwareVersion: [
                    {
                        required: true,
                        message: '固件版本不能为空',
                        trigger: 'blur',
                    },
                ],
            },
            isMediaDevice: false,
            // 槽位相关数据
            slotTabName: 'slotList',
            slotFilter: '',
            selectedSlot: null,
            slotInfoLoading: false,  // 槽位信息加载状态
            lastSlotRefreshTime: 0,  // 上次槽位刷新时间戳，用于防抖
            slotRefreshDebounceMs: 2000,  // 槽位刷新防抖间隔（毫秒）
            slotInfoTableData: [],   // 槽位信息表格数据（从后端获取）
            satelliteTableData: [],  // 卫星详细信息表格数据（仅卫星盘使用）
            ptpPortTableData: [],    // PTP端口详细信息表格数据（仅PTP盘使用）
            refInPortTableData: [],  // REFIN端口详细信息表格数据（仅REFIN盘使用）
            rbpRefSourceTableData: [],  // RBP参考源详细信息表格数据（仅铷钟盘使用）
            ntpPortTableData: [],       // NTP端口详细信息表格数据（仅NTP盘使用）
            ntpKeyTableData: [],        // NTP密钥详细信息表格数据（仅NTP盘使用）
            outPortTableData: [],       // OUT输出端口详细信息表格数据（仅OUT盘使用）
            allSlotInfoData: {},     // 所有槽位信息缓存（一次性从后端获取）
            allSlotInfoLoaded: false, // 所有槽位信息是否已加载
            // 槽位配置对话框相关
            slotConfigDialogVisible: false,
            slotConfigData: {
                slotCode: '',
                cardType: '',
                cardTypeName: '',
                currentValues: {},
                preloadedCommands: null,  // 预加载的命令列表
            },
            slotCommandsCache: {},  // 按板卡类型缓存命令列表
            // 槽位格子配置
            slotCellWidth: 480,  // 可配置的格子宽度
            slotCellHeight: 40,  // 单个格子高度
            slotList: [],
            slotDiagramData: [], // 槽位图数据（从后端接口获取）
            // 各盘类型的槽位信息字段配置（根据CJ-TF21-B600网管通信协议）
            slotInfoConfigs: {
                // TFB-BGPS盘（卫星盘）- 槽位3、4
                '卫星': {
                    fields: [
                        { key: 'antennaStatus', label: '天馈线状态', defaultValue: '正常', type: 'tag', tagMap: { '正常': 'success', '短路': 'danger', '开路': 'warning' } },
                        { key: 'refEnable', label: '参考源使能', defaultValue: '使能' },
                        { key: 'posStatus', label: '定位状态', defaultValue: '定位', type: 'tag', tagMap: { '定位': 'success', '保持': 'warning' } },
                        { key: 'trackMode', label: '跟踪模式', defaultValue: 'GPS+BD混合' },
                        { key: 'signalDelay', label: '信号时延补偿', defaultValue: '0 ns' },
                        { key: 'ppsDelay', label: '1PPS时延补偿', defaultValue: '0 ns' },
                        { key: 'ppsStatus', label: '1PPS状态', defaultValue: '正常', type: 'tag', tagMap: { '正常': 'success', '不可用': 'danger' } },
                        { key: 'leapAlarm', label: '闰秒预告', defaultValue: '无闰秒预告' },
                        { key: 'leapSecond', label: '当前闰秒数', defaultValue: '18' },
                        { key: 'satCount', label: '定位星数', defaultValue: '9' },
                        { key: 'utcTime', label: 'UTC时间', defaultValue: '-' },
                        { key: 'latitude', label: '纬度', defaultValue: '-' },
                        { key: 'longitude', label: '经度', defaultValue: '-' },
                        { key: 'altitude', label: '海拔高度', defaultValue: '-' },
                        { key: 'receiverType', label: '接收机型号', defaultValue: '-' },
                        { key: 'receiverVersion', label: '接收机版本', defaultValue: '-' },
                    ]
                },
                // TFB-RBP盘（锁钟/铷钟盘）- 槽位5、6
                '锁钟': {
                    fields: [
                        { key: 'currentRef', label: '当前参考源', defaultValue: '卫星盘-3时间输入' },
                        { key: 'refPriority', label: '参考源优先级', defaultValue: '12345678' },
                        { key: 'refMask', label: '参考源屏蔽', defaultValue: '00000000' },
                        { key: 'leapMask', label: '闰秒屏蔽', defaultValue: '00000' },
                        { key: 'leapSecond', label: '当前闰秒数', defaultValue: '18' },
                        { key: 'leapTag', label: '闰秒标记', defaultValue: '无闰秒' },
                        { key: 'msMode', label: '主备状态', defaultValue: '主用', type: 'tag', tagMap: { '主用': 'success', '备用': 'info' } },
                        { key: 'trackMode', label: '跟踪模式', defaultValue: '跟踪', type: 'tag', tagMap: { '跟踪': 'success', '保持': 'warning', '快捕': 'info', '判源': 'info', '自由运行': 'danger' } },
                        { key: 'clockType', label: '钟盘类型', defaultValue: 'RB-X.72' },
                        { key: 'outputTimezone', label: '输出时区', defaultValue: '东8区' },
                        { key: 'saBytePos', label: 'SA字节位置', defaultValue: 'sa4' },
                        { key: 'signalLevel2mb', label: '2048kbit/s信号级别', defaultValue: 'G.812转接局时钟' },
                        { key: 'signalLevel2048k', label: '2048kHz信号级别', defaultValue: 'G.812转接局时钟' },
                    ]
                },
                // TFB-MCP盘（管理盘）- 槽位7、8
                '管理': {
                    fields: [
                        { key: 'ipv6Enable', label: 'IPv6使能', defaultValue: '关闭' },
                        { key: 'ipAddress', label: 'IP地址', defaultValue: '172.18.5.51' },
                        { key: 'gateway', label: '网关地址', defaultValue: '-' },
                        { key: 'netmask', label: '子网掩码', defaultValue: '255.255.255.0' },
                        { key: 'dns1', label: 'DNS服务器', defaultValue: '-' },
                        { key: 'dns2', label: '备用DNS', defaultValue: '-' },
                        { key: 'macAddress', label: 'MAC地址', defaultValue: '-' },
                        { key: 'timeSource', label: '时间源', defaultValue: '从主铷钟盘获取' },
                        { key: 'leapSecond', label: '当前闰秒数', defaultValue: '18' },
                        { key: 'ssmEnable', label: 'SSM门限告警', defaultValue: '打开' },
                        { key: 'ssmThreshold', label: 'SSM告警门限', defaultValue: 'G.812转接局时钟' },
                        { key: 'protocol', label: 'PTP/TOD协议', defaultValue: '移动规范' },
                        { key: 'datetime', label: '系统时间', defaultValue: '-' },
                    ]
                },
                // TFB-PWRD盘（电源盘）- 槽位7
                '电源': {
                    fields: []
                },
                // TFB-NTP盘 - 槽位11-24
                'NTP': {
                    fields: [
                        { key: 'broadcastEnable', label: '广播使能', defaultValue: '关闭广播', type: 'tag', tagMap: { '开启广播': 'success', '关闭广播': 'info' } },
                        { key: 'broadcastInterval', label: '广播间隔', defaultValue: '1024', unit: '秒' },
                        { key: 'ntpVersionEnable', label: 'NTP版本使能', defaultValue: '-' },
                        { key: 'md5Enable', label: 'MD5验证', defaultValue: '关闭', type: 'tag', tagMap: { '开启': 'success', '关闭': 'info' } },
                        { key: 'leapSecond', label: '闰秒数', defaultValue: '18' },
                        { key: 'mcuType', label: '处理器类型', defaultValue: 'ARM A8' },
                        { key: 'portEnable', label: '端口使能状态', defaultValue: '-' },
                        { key: 'portStatus', label: '端口物理状态', defaultValue: '-' },
                        // 端口1信息
                        { key: 'port1No', label: '端口1号', defaultValue: '-' },
                        { key: 'port1Mac', label: '端口1MAC', defaultValue: '-' },
                        { key: 'port1Ip', label: '端口1IP地址', defaultValue: '-' },
                        { key: 'port1Gateway', label: '端口1网关', defaultValue: '-' },
                        { key: 'port1Netmask', label: '端口1子网掩码', defaultValue: '-' },
                        // 端口2信息
                        { key: 'port2No', label: '端口2号', defaultValue: '-' },
                        { key: 'port2Mac', label: '端口2MAC', defaultValue: '-' },
                        { key: 'port2Ip', label: '端口2IP地址', defaultValue: '-' },
                        { key: 'port2Gateway', label: '端口2网关', defaultValue: '-' },
                        { key: 'port2Netmask', label: '端口2子网掩码', defaultValue: '-' },
                        // MD5密钥信息 (4组)
                        { key: 'keyId1', label: '密钥ID1', defaultValue: '-' },
                        { key: 'md5Key1', label: 'MD5密钥1', defaultValue: '-' },
                        { key: 'keyId2', label: '密钥ID2', defaultValue: '-' },
                        { key: 'md5Key2', label: 'MD5密钥2', defaultValue: '-' },
                        { key: 'keyId3', label: '密钥ID3', defaultValue: '-' },
                        { key: 'md5Key3', label: 'MD5密钥3', defaultValue: '-' },
                        { key: 'keyId4', label: '密钥ID4', defaultValue: '-' },
                        { key: 'md5Key4', label: 'MD5密钥4', defaultValue: '-' },
                    ]
                },
                // TFB-PTP盘 - 槽位11-24
                // 注意：多端口时字段名带后缀 _1, _2 等，单端口无后缀
                'PTP': {
                    fields: [
                        { key: 'portCount', label: '端口数量', defaultValue: '-' },
                        { key: 'leapSeconds', label: '闰秒数', defaultValue: '18' },
                        // 端口1信息（单端口无后缀，多端口第一个端口用 _1）
                        { key: 'portNum', label: '端口号', defaultValue: '-' },
                        { key: 'ipAddress', label: 'IP地址', defaultValue: '-' },
                        { key: 'macAddress', label: 'MAC地址', defaultValue: '-' },
                        { key: 'gateway', label: '网关地址', defaultValue: '-' },
                        { key: 'netmask', label: '子网掩码', defaultValue: '-' },
                        { key: 'portEnable', label: '端口使能', defaultValue: '-', type: 'tag', tagMap: { '启用': 'success', '禁用': 'info' } },
                        { key: 'delayType', label: '时延类型', defaultValue: '-' },
                        { key: 'multicast', label: '单播/多播', defaultValue: '-' },
                        { key: 'uniNego', label: '单播自协商', defaultValue: '-', type: 'tag', tagMap: { '启用': 'success', '禁用': 'info' } },
                        { key: 'encapType', label: '封装类型', defaultValue: '-' },
                        { key: 'stepMode', label: '时戳发送模式', defaultValue: '-' },
                        { key: 'syncRate', label: 'Sync发包频率', defaultValue: '-' },
                        { key: 'announceRate', label: 'Announce发包频率', defaultValue: '-' },
                        { key: 'delayReqRate', label: 'DelayReq发包频率', defaultValue: '-' },
                        { key: 'pdelayReqRate', label: 'PDelayReq发包频率', defaultValue: '-' },
                        { key: 'delayCompensation', label: '接口延时补偿', defaultValue: '-' },
                        { key: 'linkMode', label: '连接模式', defaultValue: '-' },
                        { key: 'outType', label: '输出协议类型', defaultValue: '-' },
                        { key: 'priority1', label: '优先级1', defaultValue: '-' },
                        { key: 'priority2', label: '优先级2', defaultValue: '-' },
                    ]
                },
                // TFB-OUT盘（频率盘）- 槽位11-24
                '频率': {
                    fields: [
                        { key: 'signalLevel', label: '输出信号级别', defaultValue: 'G.812转接局时钟' },
                        { key: 'workMode', label: '工作模式', defaultValue: '普通模式', type: 'tag', tagMap: { '普通模式': 'info', '主备模式': 'success' } },
                        { key: 'outputStatus', label: '输出状态', defaultValue: '主用', type: 'tag', tagMap: { '主用': 'success', '备用': 'info', '普通模式': '' } },
                        { key: 'outputType', label: '输出信号类型(原始)', defaultValue: '-' },
                        { key: 'outputTypeDetail1_16', label: '1-16路输出类型', defaultValue: '-' },
                        { key: 'outputTypeDetail17_18', label: '17-18路输出类型', defaultValue: '-' },
                    ]
                },
                // TFB-PPST盘（1PPS+TOD盘）- 槽位11-24
                '时码': {
                    fields: [
                        { key: 'ppsStatus', label: '1PPS状态', defaultValue: '正常', type: 'tag', tagMap: { '正常': 'success', '原子钟保持': 'warning', '不可用': 'danger', '高稳晶振保持': 'warning' } },
                        { key: 'clockSource', label: '时钟源类型', defaultValue: '北斗' },
                        { key: 'outputEnable', label: '输出使能', defaultValue: '11111111' },
                        { key: 'leapSecond', label: '当前闰秒数', defaultValue: '18' },
                    ]
                },
                // TFB-REFIN盘（参考输入盘）- 槽位1、2
                '参考输入': {
                    fields: [
                        { key: 'e1Priority', label: 'E1信号优先级', defaultValue: '12345678' },
                        { key: 'timePriority', label: '时间信号优先级', defaultValue: '12345678' },
                        { key: 'e1Mode', label: 'E1信号模式', defaultValue: '自由模式' },
                        { key: 'e1CurrentPort', label: 'E1当前参考源', defaultValue: '-' },
                        { key: 'timeMode', label: '时间信号模式', defaultValue: '自由模式' },
                        { key: 'timeCurrentPort', label: '时间当前参考源', defaultValue: '-' },
                        { key: 'e1InputType', label: 'E1端口输入类型', defaultValue: '-' },
                        { key: 'timeInputType', label: '时间端口输入类型', defaultValue: '-' },
                        { key: 'saByteStatus', label: 'SA字节状态', defaultValue: '-' },
                        { key: 'signalLevel', label: '信号级别', defaultValue: '-' },
                        { key: 'phaseEnable', label: '鉴相使能', defaultValue: '-' },
                        { key: 'phase1', label: '端口1鉴相值', defaultValue: '-', unit: 'ns' },
                        { key: 'phase2', label: '端口2鉴相值', defaultValue: '-', unit: 'ns' },
                        { key: 'phase3', label: '端口3鉴相值', defaultValue: '-', unit: 'ns' },
                        { key: 'phase4', label: '端口4鉴相值', defaultValue: '-', unit: 'ns' },
                        { key: 'phase5', label: '端口5鉴相值', defaultValue: '-', unit: 'ns' },
                        { key: 'phase6', label: '端口6鉴相值', defaultValue: '-', unit: 'ns' },
                        { key: 'phase7', label: '端口7鉴相值', defaultValue: '-', unit: 'ns' },
                        { key: 'phase8', label: '端口8鉴相值', defaultValue: '-', unit: 'ns' },
                        { key: 'ssmEnable', label: 'SSM使能', defaultValue: '-' },
                    ]
                },
                // TFB-PTPIN盘（PTP输入盘）- 槽位1、2
                'PTP输入': {
                    fields: [
                        { key: 'portNum', label: '端口号', defaultValue: '-' },
                        { key: 'ipAddress', label: 'IP地址', defaultValue: '-' },
                        { key: 'gateway', label: '网关地址', defaultValue: '-' },
                        { key: 'netmask', label: '子网掩码', defaultValue: '-' },
                        { key: 'delayType', label: '时延类型', defaultValue: '-' },
                        { key: 'multicast', label: '单播/多播', defaultValue: '-' },
                        { key: 'uniNego', label: '单播自协商', defaultValue: '-', isTag: true },
                        { key: 'encapType', label: '封装类型', defaultValue: '-' },
                        { key: 'stepMode', label: '时戳模式', defaultValue: '-' },
                        { key: 'delayReqRate', label: 'DelayReq发包频率', defaultValue: '-' },
                        { key: 'pdelayReqRate', label: 'PDelayReq发包频率', defaultValue: '-' },
                        { key: 'ptpStatus', label: '授时状态', defaultValue: '-', isTag: true },
                        { key: 'leapSeconds', label: '闰秒数', defaultValue: '-', unit: '秒' },
                    ]
                },
            },
        };
    },
    created() {
        let activeName = this.$route.query.activeName;
        if (activeName != null && activeName != '') {
            this.activeName = activeName;
        }
        // 获取设备信息
        this.form.deviceId = this.$route.query && this.$route.query.deviceId;
        if (this.form.deviceId != 0) {
            // this.connectMqtt();
            this.getDevice(this.form.deviceId);
        }
        this.isSubDev = this.$route.query.isSubDev === 1;
    },
    activated() {
        // 跳转选项卡
        let activeName = this.$route.query.activeName;
        if (activeName != null && activeName != '') {
            this.activeName = activeName;
        }
    },
    destroyed() {
        // 取消订阅主题
        this.mqttUnSubscribe(this.form);
    },
    methods: {
        /* 连接Mqtt消息服务器 */
        async connectMqtt() {
            if (this.$mqttTool.client == null) {
                await this.$mqttTool.connect(this.vuex_token);
            }
            this.mqttCallback();
        },
        /* Mqtt回调处理  */
        mqttCallback() {
            this.$mqttTool.client.on('message', (topic, message, buffer) => {
                let topics = topic.split('/');
                let productId = topics[1];
                let deviceNum = topics[2];
                message = JSON.parse(message.toString());
                if (!message) {
                    return;
                }
                // 处理槽位刷新通知
                if (topic.includes('/slot/refresh')) {
                    console.log('=== 接收到槽位刷新通知 ===');
                    console.log('主题:', topic);
                    console.log('内容:', message);
                    console.log('当前deviceId:', this.form.deviceId);
                    this.handleSlotRefreshNotification(message);
                    return;
                }
                if (topics[3] == 'status' || topics[2] == 'status') {
                    console.log('接收到【设备状态-详情】主题：', topic);
                    console.log('接收到【设备状态-详情】内容：', message);
                    // 更新列表中设备的状态
                    if (this.form.serialNumber == deviceNum) {
                        this.oldDeviceStatus = message.status;
                        this.form.status = message.status;
                        this.form.isShadow = message.isShadow;
                        this.form.rssid = message.rssid;
                    }
                }
                //不是modbus不转发到子页面，其他设备的页面有回调方法
                if (this.isSubDev) {
                    /*发送设备上报到子模块*/
                    if (topic.endsWith('ws/service')) {
                        this.$busEvent.$emit('updateData', {
                            serialNumber: topics[2],
                            productId: this.form.productId,
                            data: message,
                        });
                    }
                }
                /*发送设备上报到子模块*/
                if (topic.endsWith('ws/post/simulate')) {
                    this.$busEvent.$emit('logData', {
                        serialNumber: topics[1],
                        productId: this.form.productId,
                        data: message,
                    });
                }
            });
        },
        /** Mqtt订阅主题 */
        mqttSubscribe(device) {
            // 订阅当前设备状态和实时监测
            let topicStatus = '/' + device.productId + '/' + device.serialNumber + '/status/post';
            let topicProperty = '/' + device.productId + '/' + device.serialNumber + '/property/post';
            let topicFunction = '/' + device.productId + '/' + device.serialNumber + '/function/post';
            let topicMonitor = '/' + device.productId + '/' + device.serialNumber + '/monitor/post';
            let topicReply = '/' + device.productId + '/' + device.serialNumber + '/service/reply';
            let topics = [];
            let serviceTop = '/' + device.productId + '/' + device.serialNumber + '/ws/service';
            topics.push(serviceTop);

            topics.push(topicStatus);
            topics.push(topicFunction);
            topics.push(topicMonitor);
            topics.push(topicReply);
            /*modbus设备不订阅此topic*/
            if (!this.isSubDev) {
                // topics.push(topicProperty);
            }
            // 订阅槽位刷新通知主题
            if (device.deviceId) {
                let topicSlotRefresh = '/device/' + device.deviceId + '/slot/refresh';
                topics.push(topicSlotRefresh);
                console.log('订阅槽位刷新主题:', topicSlotRefresh);
            }
            this.$mqttTool.subscribe(topics);
        },
        /** Mqtt取消订阅主题 */
        mqttUnSubscribe(device) {
            // 订阅当前设备状态和实时监测
            let topicStatus = '/' + device.productId + '/' + device.serialNumber + '/status/post';
            let topicProperty = '/' + device.productId + '/' + device.serialNumber + '/property/post';
            let topicFunction = '/' + device.productId + '/' + device.serialNumber + '/function/post';
            let topicMonitor = '/' + device.productId + '/' + device.serialNumber + '/monitor/post';
            let topicReply = '/' + device.productId + '/' + device.serialNumber + '/service/reply';
            let topics = [];
            let serviceTop = '/' + device.productId + '/' + device.serialNumber + '/ws/service';
            topics.push(serviceTop);

            topics.push(topicStatus);
            topics.push(topicFunction);
            topics.push(topicMonitor);
            topics.push(topicReply);
            /*modbus设备不订阅此topic*/
            if (!this.isSubDev) {
                /*通过网关再转发*/
                // topics.push(topicProperty);
            }
            // 取消订阅槽位刷新通知主题
            if (device.deviceId) {
                let topicSlotRefresh = '/device/' + device.deviceId + '/slot/refresh';
                topics.push(topicSlotRefresh);
            }
            this.$mqttTool.unsubscribe(topics);
        },

        //获取子组件订阅的设备状态
        getDeviceStatusData(status) {
          this.form.status = status;
        },
        getPlayerData(data) {
            this.activeName = data.tabName;
            this.channelId = data.channelId;
            if (this.channelId) {
                this.$refs.deviceLiveStream.channelId = this.channelId;
                this.$refs.deviceLiveStream.changeChannel();
            }
        },
        /** 选项卡改变事件*/
        tabChange(panel) {
            this.$nextTick(() => {
                if (this.form.deviceType == 3 && panel.name != 'deviceReturn') {
                    if (panel.name === 'sipPlayer') {
                        if (this.$refs.deviceVideo && this.$refs.deviceVideo.destroy) {
                            this.$refs.deviceVideo.destroy();
                        }
                        if (this.channelId) {
                            if (this.$refs.deviceLiveStream && this.$refs.deviceLiveStream.channelId !== undefined) {
                                this.$refs.deviceLiveStream.channelId = this.channelId;
                            }
                            this.$refs.deviceLiveStream.changeChannel();
                        }
                        if (this.$refs.deviceLiveStream.channelId !== undefined) {
                            this.$refs.deviceLiveStream.changeChannel();
                        }
                    } else if (panel.name === 'sipVideo') {
                        if (this.$refs.deviceLiveStream && this.$refs.deviceLiveStream.destroy) {
                            this.$refs.deviceLiveStream.destroy();
                        }
                        if (this.$refs.deviceVideo && this.$refs.deviceVideo.channelId !== undefined && this.$refs.deviceVideo.queryDate) {
                            this.$refs.deviceVideo.loadDevRecord();
                        }
                    } else if (panel.name === 'sipChannel') {
                        this.$nextTick(() => {
                            this.$refs.Channel.getList();
                        });
                    }
                    //关闭直播流
                    if (panel.name !== 'sipPlayer' && this.$refs.deviceLiveStream && this.$refs.deviceLiveStream.playing) {
                        this.$refs.deviceLiveStream.closeDestroy(false);
                    }
                    //关闭录像流
                    if (panel.name !== 'sipVideo' && this.$refs.deviceVideo && this.$refs.deviceVideo.playing) {
                        this.$refs.deviceVideo.closeDestroy();
                    }
                }
            });

            this.$nextTick(() => {
                // 获取监测统计数据
                if (panel.name === 'deviceStastic') {
                    this.$refs.deviceStatistic.getListHistory();
                } else if (panel.name === 'deviceTimer') {
                    this.$refs.deviceTimer.getList();
                } else if (panel.name === 'deviceSub') {
                    if (this.form.serialNumber) {
                        this.$refs.deviceSub.queryParams.gwDeviceId = this.form.deviceId;
                        this.$refs.deviceSub.gateway.gwDeviceId = this.form.deviceId;
                        this.$refs.deviceSub.getList();
                    }
                } else if (panel.name === 'slotOverview') {
                    // 切换到槽位一览tab时，一次性加载所有槽位信息
                    if (!this.allSlotInfoLoaded) {
                        this.fetchAllSlotInfo();
                    }
                }
            });
            if (this.form.deviceType !== 3) {
                // 用于关闭视频推流（页面切换时候需要关闭推流）
                if (panel.name !== 'inlineVideo') {
                    this.$refs.deviceInlineVideo && this.$refs.deviceInlineVideo.handleClose();
                }
                if (panel.name !== 'scada') {
                    const scadaRef = this.$refs.deviceScada || {};
                    if (scadaRef && scadaRef.$refs && scadaRef.$refs.deviceScada) {
                        const copmRef = scadaRef.$refs.deviceScada;
                        if (copmRef.$refs && copmRef.$refs.spirit) {
                            copmRef.$refs.spirit.forEach((item) => {
                                if (item.$vnode.tag.includes('ViewInlineVideo')) {
                                    item.handleCloseJessibuca();
                                }
                            });
                        }
                    }
                }
            }
        },
        /** 数据同步*/
        deviceSynchronization() {
            deviceSynchronization(this.form.serialNumber).then(async (response) => {
                // 获取缓存物模型
                response.data.cacheThingsModel = await this.getCacheThingsModdel(response.data.productId);
                // 获取设备运行状态
                response.data.thingsModels = await this.getDeviceStatus(this.form);
                // 格式化物模型，拆分出监测值,数组添加前缀
                this.formatThingsModel(response.data);
                this.form = response.data;
                // 选项卡切换
                this.activeName = 'runningStatus';
                this.oldDeviceStatus = this.form.status;
                this.loadMap();
            });
        },
        /**获取设备详情*/
        getDevice(deviceId) {
            getDevice(deviceId).then(async (response) => {
                // 分享设备获取用户权限
                response.data.userPerms = [];
                if (response.data.isOwner == 0) {
                    getDeviceUser(deviceId, this.$store.state.user.userId).then((permResponse) => {
                        response.data.userPerms = permResponse.data.perms.split(',');
                        // 获取设备状态和物模型
                        this.getDeviceStatusWitchThingsModel(response);
                    });
                } else {
                    // 获取设备状态和物模型
                    this.getDeviceStatusWitchThingsModel(response);
                }
            });
        },
        /**用户是否拥有分享设备权限*/
        hasShrarePerm(permission) {
            if (this.form.isOwner == 0) {
                // 分享设备权限
                if (this.form.userPerms.indexOf(permission) == -1) {
                    return false;
                }
            }
            return true;
        },
        /** 获取缓存物模型*/
        getCacheThingsModdel(productId) {
            return new Promise((resolve, reject) => {
                cacheJsonThingsModel(productId)
                    .then((response) => {
                        resolve(JSON.parse(response.data));
                    })
                    .catch((error) => {
                        reject(error);
                    });
            });
        },
        /**获取设备运行状态*/
        getDeviceStatus(data) {
            const params = {
                deviceId: data.deviceId,
            };
            return new Promise((resolve, reject) => {
                getDeviceRunningStatus(params)
                    .then((response) => {
                        resolve(response.data.thingsModels);
                    })
                    .catch((error) => {
                        reject(error);
                    });
            });
        },
        formatThingsModel(data) {
            data.chartList = [];
            data.monitorList = [];
            data.staticList = [];
            // 物模型格式化
            for (let i = 0; i < data.thingsModels.length; i++) {
                // 数字类型设置默认值并转换未数值
                if (data.thingsModels[i].datatype.type == 'integer' || data.thingsModels[i].datatype.type == 'decimal') {
                    if (data.thingsModels[i].shadow == '') {
                        data.thingsModels[i].shadow = Number(data.thingsModels[i].datatype.min);
                    } else {
                        data.thingsModels[i].shadow = Number(data.thingsModels[i].shadow);
                    }
                }

                // 物模型分类放置
                if (data.thingsModels[i].datatype.type == 'array') {
                    if (data.thingsModels[i].datatype.arrayType == 'object') {
                        for (let k = 0; k < data.thingsModels[i].datatype.arrayParams.length; k++) {
                            for (let j = 0; j < data.thingsModels[i].datatype.arrayParams[k].length; j++) {
                                // 数组元素中参数ID添加前缀，例如：array_00_
                                let index = k > 9 ? String(k) : '0' + k;
                                let prefix = 'array_' + index + '_';
                                data.thingsModels[i].datatype.arrayParams[k][j].id = prefix + data.thingsModels[i].datatype.arrayParams[k][j].id;
                                // 图表、实时监测、监测统计分类放置
                                if (data.thingsModels[i].datatype.arrayParams[k][j].isChart == 1) {
                                    // 图表
                                    data.thingsModels[i].datatype.arrayParams[k][j].name = '[' + data.thingsModels[i].name + (k + 1) + '] ' + data.thingsModels[i].datatype.arrayParams[k][j].name;
                                    data.thingsModels[i].datatype.arrayParams[k][j].datatype.arrayType = 'object';
                                    data.chartList.push(data.thingsModels[i].datatype.arrayParams[k][j]);

                                    if (data.thingsModels[i].datatype.arrayParams[k][j].isMonitor == 1) {
                                        // 实时监测
                                        data.monitorList.push(data.thingsModels[i].datatype.arrayParams[k][j]);
                                    }
                                    data.thingsModels[i].datatype.arrayParams[k].splice(j--, 1);
                                }
                            }
                        }
                    } else {
                        // 字符串拆分为物模型数组 model=id/name/type/isReadonly/value/shadow
                        let values = data.thingsModels[i].value != '' ? data.thingsModels[i].value.split(',') : [];
                        let shadows = data.thingsModels[i].shadow != '' ? data.thingsModels[i].shadow.split(',') : [];
                        for (let j = 0; j < data.thingsModels[i].datatype.arrayCount; j++) {
                            if (!data.thingsModels[i].datatype.arrayModel) {
                                data.thingsModels[i].datatype.arrayModel = [];
                            }
                            // 数组里面的ID需要添加前缀和索引，例如：array_00_temperature
                            let index = j > 9 ? String(j) : '0' + j;
                            let prefix = 'array_' + index + '_';
                            data.thingsModels[i].datatype.arrayModel[j] = {
                                id: prefix + data.thingsModels[i].id,
                                name: data.thingsModels[i].name,
                                type: data.thingsModels[i].type,
                                isReadonly: data.thingsModels[i].isReadonly,
                                value: values[j] ? values[j] : '',
                                shadow: shadows[j] ? shadows[j] : '',
                            };
                        }
                    }
                } else if (data.thingsModels[i].datatype.type == 'object') {
                    for (let j = 0; j < data.thingsModels[i].datatype.params.length; j++) {
                        // 图表、实时监测、监测统计分类放置
                        if (data.thingsModels[i].datatype.params[j].isChart == 1) {
                            // 图表
                            data.thingsModels[i].datatype.params[j].name = '[' + data.thingsModels[i].name + '] ' + data.thingsModels[i].datatype.params[j].name;
                            data.chartList.push(data.thingsModels[i].datatype.params[j]);

                            if (data.thingsModels[i].datatype.params[j].isMonitor == 1) {
                                // 实时监测
                                data.monitorList.push(data.thingsModels[i].datatype.params[j]);
                            }
                            data.thingsModels[i].datatype.params.splice(j--, 1);
                        }
                    }
                } else if (data.thingsModels[i].isChart == 1) {
                    // // 图表、实时监测、监测统计分类放置
                    data.chartList.push(data.thingsModels[i]);

                    if (data.thingsModels[i].isMonitor == 1) {
                        // 实时监测
                        data.monitorList.push(data.thingsModels[i]);
                    }
                    // 使用i--解决索引变更问题
                    data.thingsModels.splice(i--, 1);
                }
            }
        },
        /**加载地图*/
        loadMap() {
            this.$nextTick(() => {
                loadBMap().then(() => {
                    this.getmap();
                });
            });
        },
        /** 返回按钮 */
        goBack() {
            const obj = {
                path: '/iot/device',
                query: {
                    t: Date.now(),
                    pageNum: this.$route.query.pageNum,
                },
            };
            this.$tab.closeOpenPage(obj);
            this.reset();
        },
        // 表单重置
        reset() {
            this.form = {
                deviceId: 0,
                deviceName: null,
                productId: null,
                productName: null,
                userId: null,
                userName: null,
                tenantId: null,
                tenantName: null,
                serialNumber: '',
                firmwareVersion: 1.0,
                status: 1,
                rssi: null,
                networkAddress: null,
                networkIp: null,
                longitude: null,
                latitude: null,
                activeTime: null,
                createBy: null,
                createTime: null,
                updateBy: null,
                updateTime: null,
                remark: null,
                locationWay: 1,
                clientId: 0,
            };
            this.deviceStatus = 0;
            this.resetForm('form');
        },
        /** 提交按钮 */
        async submitForm() {
            if (this.form.serialNumber == null || this.form.serialNumber == 0) {
                this.$modal.alertError('设备编号不能为空');
                return;
            }
            let reg = /^[0-9a-zA-Z]+$/;
            if (!reg.test(this.form.serialNumber)) {
                this.$modal.alertError('设备编号只能是字母和数字');
                return;
            }
            if (this.form.productId == null || this.form.productId == 0) {
                this.$modal.alertError('所属产品不能为空');
                return;
            }

            this.$refs['form'].validate((valid) => {
                if (valid) {
                    if (this.form.deviceId != 0) {
                        updateDevice(this.form).then((response) => {
                            if (response.data == 0) {
                                this.$modal.alertError(response.msg);
                            } else {
                                this.$modal.alertSuccess('修改成功');
                                this.form = JSON.parse(JSON.stringify(this.form));
                                this.loadMap();
                            }
                        });
                    } else {
                        addDevice(this.form).then(async (response) => {
                            // 获取设备状态
                            await this.getDeviceStatusWitchThingsModel(response);
                            if (this.form.deviceId == null || this.form.deviceId == 0) {
                                this.$modal.alertError('设备编号已经存在，添加设备失败');
                            } else {
                                if (this.form.status == 2) {
                                    this.deviceStatus = 1;
                                }

                                this.$modal.alertSuccess('添加设备成功');
                                this.loadMap();
                            }
                        });
                    }
                }
            });
        },
        /** 获取设备状态和物模型 **/
        async getDeviceStatusWitchThingsModel(response) {
            // 获取缓存物模型
            response.data.cacheThingsModel = await this.getCacheThingsModdel(response.data.productId);
            // 获取设备运行状态
            response.data.thingsModels = await this.getDeviceStatus(response.data);
            //分享设备过滤没有权限的物模型
            if (response.data.isOwner == 0) {
                for (let i = 0; i < response.data.thingsModels.length; i++) {
                    if (response.data.userPerms.indexOf(response.data.thingsModels[i].id) == -1) {
                        response.data.thingsModels.splice(i--, 1);
                    }
                }
            }
            // 格式化物模型，拆分出监测值,数组添加前缀
            this.formatThingsModel(response.data);
            this.form = response.data;
            // 解析设备摘要
            if (this.form.summary != null && this.form.summary != '') {
                this.summary = JSON.parse(this.form.summary);
            }
            this.isSubDev = this.form.subDeviceList && this.form.subDeviceList.length > 0;
            this.oldDeviceStatus = this.form.status;
            this.loadMap();
            //Mqtt订阅
            this.connectMqtt();
            this.mqttSubscribe(this.form);
            // 如果默认进入槽位一览且是TCP设备，加载槽位信息
            if (this.activeName === 'slotOverview' && this.form.transport === 'TCP' && !this.allSlotInfoLoaded) {
                this.fetchAllSlotInfo();
            }
        },
        /**选择产品 */
        selectProduct() {
            this.$refs.productList.open = true;
            this.$refs.productList.getList();
        },
        genSipID() {
            this.$refs.sipidGen.open = true;
        },
        /**获取选中的产品 */
        getProductData(product) {
            this.form.productId = product.productId;
            this.form.productName = product.productName;
            this.form.deviceType = product.deviceType;
            this.form.tenantId = product.tenantId;
            this.form.tenantName = product.tenantName;
            if (product.transport === 'TCP') {
                this.openServerTip = true;
                this.serverType = 3;
            } else {
                this.openServerTip = false;
                this.serverType = 1;
            }
        },
        getSipIDData(devsipid) {
            this.form.serialNumber = devsipid;
        },
        // 获取选中的用户
        getUserData(user) {},
        /**关闭物模型 */
        openSummaryDialog() {
            let json = {
                type: 1, // 1=扫码关联设备
                deviceNumber: this.form.serialNumber,
                productId: this.form.productId,
                // productName: this.form.productName,
            };
            this.qrText = JSON.stringify(json);
            this.openSummary = true;
        },
        /**关闭物模型 */
        closeSummaryDialog() {
            this.openSummary = false;
            this.openViewMqtt = false;
        },
        doCopy(type) {
            if (type == 2) {
                const input = document.createElement('input');
                input.value =
                    '{"clientId":"' +
                    this.listQuery.clientId +
                    '","username":"' +
                    this.listQuery.username +
                    '","passwd":"' +
                    this.listQuery.passwd +
                    '","subscribeTopic":"' +
                    this.listQuery.subscribeTopic +
                    '","reportTopic":"' +
                    this.listQuery.reportTopic +
                    '","port":"' +
                    this.listQuery.port +
                    '"}';
                document.body.appendChild(input);
                input.select(); //选中输入框
                document.execCommand('Copy'); //复制当前选中文本到前切板
                document.body.removeChild(input);
                this.$message.success('复制成功');
            }
        },
        openCodeDialog() {
            let json = {
                type: 1, // 1=扫码关联设备
                deviceNumber: this.form.serialNumber,
                productId: this.form.productId,
                productName: this.form.productName,
            };
            this.qrText = JSON.stringify(json);
            this.openCode = true;
        },
        // 地图定位
        getmap() {
            this.map = new BMap.Map('map');
            let point = null;
            if (this.form.longitude != null && this.form.longitude != '' && this.form.latitude != null && this.form.latitude != '') {
                point = new BMap.Point(this.form.longitude, this.form.latitude);
            } else {
                point = new BMap.Point(116.404, 39.915);
            }
            this.map.centerAndZoom(point, 19);
            this.map.enableScrollWheelZoom(true); // 开启鼠标滚轮缩放
            this.map.addControl(new BMap.NavigationControl());

            // 标注设备位置
            this.mk = new BMap.Marker(point);
            this.map.addOverlay(this.mk);
            this.map.panTo(point);
        },
        // 生成随机字母和数字
        generateNum() {
            if (!this.form.productId || this.form.productId == 0) {
                this.$modal.alertError('请先选择产品');
                return;
            }
            this.genDisabled = true;
            const params = { type: this.serverType };
            generatorDeviceNum(params).then((response) => {
                this.form.serialNumber = response.data;
                this.genDisabled = false;
            });
        },
        // 槽位相关方法
        refreshSlots() {
            this.$message.success('槽位数据已刷新');
        },
        // 处理槽位刷新通知
        handleSlotRefreshNotification(message) {
            const slotCode = message.slotCode;
            console.log('处理槽位刷新通知, slotCode:', slotCode);

            // 防抖检查：短时间内不重复刷新
            const now = Date.now();
            if (now - this.lastSlotRefreshTime < this.slotRefreshDebounceMs) {
                console.log('槽位刷新防抖中，跳过本次刷新');
                return;
            }
            this.lastSlotRefreshTime = now;

            // 记录当前状态
            const wasDialogOpen = this.slotConfigDialogVisible;
            const previousSlotCode = wasDialogOpen ? this.slotConfigData?.slotCode : null;
            const currentSelectedSlotCode = this.selectedSlot ? (this.selectedSlot.slotCode || this.selectedSlot.slot) : null;
            const currentSelectedSlotNumber = this.selectedSlot ? this.selectedSlot.number : null;

            // 刷新所有槽位数据
            this.slotInfoLoading = true;
            getAllSlotInfo(this.form.deviceId).then(response => {
                if (response.code === 200 && response.data) {
                    this.processSlotData(response.data);
                    this.allSlotInfoLoaded = true;

                    // 如果有选中的槽位，刷新其详情
                    if (currentSelectedSlotNumber) {
                        const slot = this.slotDiagramData.find(s => s.number === currentSelectedSlotNumber);
                        if (slot) {
                            this.selectedSlot = slot;
                            this.getSlotInfoFromCache(slot);
                        }
                    }

                    // 如果配置对话框打开，更新对话框的数据
                    if (wasDialogOpen && previousSlotCode === slotCode) {
                        const slot = this.slotDiagramData.find(s => (s.slotCode || s.slot) === slotCode);
                        if (slot) {
                            const slotNumber = slot.number;
                            const cachedData = this.allSlotInfoData[slotNumber] || {};
                            // 更新对话框的当前值
                            this.slotConfigData = {
                                ...this.slotConfigData,
                                currentValues: cachedData
                            };
                            // 通知对话框刷新
                            this.$message.success('槽位数据已更新');
                        }
                    } else if (currentSelectedSlotCode === slotCode || currentSelectedSlotNumber) {
                        this.$message.success('槽位数据已更新');
                    }
                }
            }).catch(error => {
                console.error('刷新槽位数据失败:', error);
            }).finally(() => {
                this.slotInfoLoading = false;
            });
        },
        onSlotRowClick(row) {
            this.selectedSlot = { ...row, number: row.slot };
        },
        onSlotCellClick(slot) {
            if (slot.name) {
                this.selectedSlot = slot;
                // 从缓存中获取槽位详细信息
                this.getSlotInfoFromCache(slot);
            } else {
                this.$message.warning('当前无该槽位状态信息！');
                this.selectedSlot = null;
                this.slotInfoTableData = [];
                this.satelliteTableData = [];
                this.ptpPortTableData = [];
                this.refInPortTableData = [];
                this.rbpRefSourceTableData = [];
                this.ntpPortTableData = [];
                this.ntpKeyTableData = [];
                this.outPortTableData = [];
            }
        },
        // 一次性获取所有槽位信息（从后端接口）
        fetchAllSlotInfo() {
            if (!this.form.deviceId) {
                return;
            }
            this.slotInfoLoading = true;
            this.allSlotInfoLoaded = false;

            getAllSlotInfo(this.form.deviceId).then(response => {
                if (response.code === 200 && response.data) {
                    // 处理返回的槽位数据
                    this.processSlotData(response.data);
                    this.allSlotInfoLoaded = true;
                } else {
                    // 接口返回无数据时初始化空槽位
                    this.initEmptySlotDiagram();
                }
            }).catch(error => {
                console.error('获取所有槽位信息失败:', error);
                this.initEmptySlotDiagram();
            }).finally(() => {
                this.slotInfoLoading = false;
            });
        },
        // 处理后端返回的槽位数据
        processSlotData(data) {
            this.allSlotInfoData = {};
            const slotDataMap = {};

            // 解析后端数据，支持数组格式或对象格式
            if (data && Array.isArray(data.slots)) {
                data.slots.forEach(slotData => {
                    slotDataMap[slotData.slotNumber] = slotData;
                    this.allSlotInfoData[slotData.slotNumber] = slotData;
                });
            } else if (data && typeof data === 'object') {
                Object.keys(data).forEach(key => {
                    const slotNumber = parseInt(key);
                    if (!isNaN(slotNumber)) {
                        slotDataMap[slotNumber] = data[key];
                        this.allSlotInfoData[slotNumber] = data[key];
                    }
                });
            }

            // 更新槽位图数据
            this.updateSlotDiagramData(slotDataMap);
        },
        // 更新槽位图数据
        updateSlotDiagramData(slotDataMap) {
            const diagramData = [];
            // 生成24个槽位（1-10左侧，11-24右侧）
            // 第5和第6个槽位固定占3格，其它占1格
            for (let i = 1; i <= 24; i++) {
                const column = i <= 10 ? 'left' : 'right';
                const slotData = slotDataMap[i];
                const span = (i === 5 || i === 6) ? 3 : 1; // 第5、6槽位固定占3格

                if (slotData) {
                    // 有数据的槽位 - 使用cardTypeName（后端返回的板卡类型名称，如"卫星盘"）
                    const statusClass = this.getSlotStatusClass(slotData.status);
                    // 去掉"盘"后缀以匹配前端配置（如"卫星盘" -> "卫星"）
                    const cardName = slotData.cardTypeName ? slotData.cardTypeName.replace(/盘$/, '') : '';
                    // 提取关键参数用于槽位图显示
                    const keyParams = this.extractKeyParams(cardName, slotData);
                    diagramData.push({
                        number: i,
                        name: cardName,
                        slotCode: slotData.slotCode || '',
                        cardModel: slotData.cardModel || '',
                        cardTypeName: cardName,
                        cardType: slotData.cardModel || '',  // 使用cardModel作为命令查询的板卡类型
                        status: slotData.status || 'normal',
                        statusClass: statusClass,
                        column: column,
                        span: span,
                        params: slotData.params || '',
                        keyParams: keyParams  // 关键参数数据
                    });
                } else {
                    // 空槽位
                    diagramData.push({
                        number: i,
                        name: '',
                        status: 'empty',
                        statusClass: 'slot-empty',
                        column: column,
                        span: span,
                        keyParams: null
                    });
                }
            }
            this.slotDiagramData = diagramData;
        },
        // 从后端数据中提取关键参数用于槽位图显示
        extractKeyParams(cardType, slotData) {
            if (!slotData) return null;

            // 优先使用后端返回的 params 字段
            if (slotData.params) {
                return {
                    line1: slotData.params,
                    line2: null,
                    statusTag: null
                };
            }

            // 兼容旧数据：如果没有 params，返回空
            return {
                line1: '',
                line2: null,
                statusTag: null
            };
        },
        // 格式化参数高亮显示：将 [[值]] 转换为绿色高亮
        formatParamHighlight(text) {
            if (!text) return '';
            // 将 [[value]] 替换为带绿色高亮的 span
            return text.replace(/\[\[([^\]]*)\]\]/g, '<span class="highlight-value">$1</span>');
        },
        // 初始化空槽位图（接口失败时使用）
        initEmptySlotDiagram() {
            this.allSlotInfoData = {};
            this.updateSlotDiagramData({});
        },
        // 获取槽位状态对应的CSS类名
        getSlotStatusClass(status) {
            const statusClassMap = {
                'normal': 'slot-normal',
                'warning': 'slot-warning',
                'fault': 'slot-fault',
                'empty': 'slot-empty'
            };
            return statusClassMap[status] || 'slot-normal';
        },
        // 从缓存中获取槽位信息
        getSlotInfoFromCache(slot) {
            if (!slot || !slot.name) {
                this.slotInfoTableData = [];
                this.satelliteTableData = [];
                this.ptpPortTableData = [];
                this.refInPortTableData = [];
                this.rbpRefSourceTableData = [];
                this.ntpPortTableData = [];
                this.ntpKeyTableData = [];
                this.outPortTableData = [];
                return;
            }

            // 检查缓存中是否有该槽位的数据
            const cachedData = this.allSlotInfoData[slot.number];
            if (cachedData) {
                // 使用缓存的后端数据
                this.slotInfoTableData = this.formatSlotInfoData(slot.name, cachedData);
                // 处理卫星详细信息（仅卫星盘）
                if (cachedData.satellites && Array.isArray(cachedData.satellites)) {
                    this.satelliteTableData = cachedData.satellites;
                } else {
                    this.satelliteTableData = [];
                }
                // 处理PTP端口详细信息（仅PTP盘）
                if (cachedData.ports && Array.isArray(cachedData.ports)) {
                    this.ptpPortTableData = cachedData.ports;
                } else {
                    this.ptpPortTableData = [];
                }
                // 处理REFIN端口详细信息（仅REFIN盘）
                if (cachedData.refInPorts && Array.isArray(cachedData.refInPorts)) {
                    this.refInPortTableData = cachedData.refInPorts;
                } else {
                    this.refInPortTableData = [];
                }
                // 处理RBP参考源详细信息（仅铷钟盘）
                if (cachedData.rbpRefSources && Array.isArray(cachedData.rbpRefSources)) {
                    this.rbpRefSourceTableData = cachedData.rbpRefSources;
                } else {
                    this.rbpRefSourceTableData = [];
                }
                // 处理NTP端口详细信息（仅NTP盘）
                if (cachedData.ntpPorts && Array.isArray(cachedData.ntpPorts)) {
                    this.ntpPortTableData = cachedData.ntpPorts;
                } else {
                    this.ntpPortTableData = [];
                }
                // 处理NTP密钥详细信息（仅NTP盘）
                if (cachedData.ntpKeys && Array.isArray(cachedData.ntpKeys)) {
                    this.ntpKeyTableData = cachedData.ntpKeys;
                } else {
                    this.ntpKeyTableData = [];
                }
                // 处理OUT输出端口详细信息（仅OUT盘）
                if (cachedData.outPorts && Array.isArray(cachedData.outPorts)) {
                    this.outPortTableData = cachedData.outPorts;
                } else {
                    this.outPortTableData = [];
                }
                // 预加载该板卡类型的命令列表
                this.preloadSlotCommands(slot);
            } else {
                // 缓存中无数据，使用默认配置数据
                this.slotInfoTableData = this.getSlotInfoTableData(slot);
                this.satelliteTableData = [];
                this.ntpKeyTableData = [];
                this.ptpPortTableData = [];
                this.refInPortTableData = [];
                this.ntpPortTableData = [];
                this.rbpRefSourceTableData = [];
                this.outPortTableData = [];
            }
        },
        viewSlotDetail(row) {
            this.selectedSlot = { ...row, number: row.slot };
        },
        closeSlotDetail() {
            this.selectedSlot = null;
            this.satelliteTableData = [];
            this.ptpPortTableData = [];
            this.refInPortTableData = [];
            this.rbpRefSourceTableData = [];
            this.ntpPortTableData = [];
            this.ntpKeyTableData = [];
            this.outPortTableData = [];
        },
        sendSlotCommand(slot) {
            // 获取槽位的当前配置数据
            // slotCode用于显示(如"k")，number用于查找数据(如19)
            const slotCode = slot.slotCode || slot.slot || slot.number;
            const slotNumber = slot.number || slot.slot || slot.slotCode;
            const cachedData = this.allSlotInfoData[slotNumber] || {};
            const cardType = slot.cardType || this.getCardTypeFromName(slot.name || slot.cardTypeName);
            // 设置槽位配置数据，使用预加载的命令列表
            this.slotConfigData = {
                slotCode: slotCode,
                cardType: cardType,
                cardTypeName: slot.cardTypeName || slot.name || '',
                currentValues: cachedData,
                preloadedCommands: this.slotCommandsCache[cardType] || null,
            };
            // 打开配置对话框
            this.slotConfigDialogVisible = true;
        },
        // 预加载槽位命令列表
        preloadSlotCommands(slot) {
            const cardType = slot.cardType || this.getCardTypeFromName(slot.name || slot.cardTypeName);
            if (!cardType || this.slotCommandsCache[cardType]) {
                return; // 已缓存或无板卡类型
            }
            getCommandList(cardType).then(res => {
                if (res.code === 200 && res.data) {
                    this.$set(this.slotCommandsCache, cardType, res.data);
                }
            }).catch(err => {
                console.error('预加载命令列表失败:', err);
            });
        },
        // 从板卡名称获取板卡类型代码
        getCardTypeFromName(name) {
            const typeMap = {
                '卫星': 'TFB-BGPS',
                '卫星盘': 'TFB-BGPS',
                '主控': 'TFB-MCP',
                '主控盘': 'TFB-MCP',
                '管理': 'TFB-MCP',
                '管理盘': 'TFB-MCP',
                '锁钟': 'TFB-RBP',
                '锁钟盘': 'TFB-RBP',
                '铷钟': 'TFB-RBP',
                '铷钟盘': 'TFB-RBP',
                'PTP': 'TFB-PTP',
                'PTP盘': 'TFB-PTP',
                '频率': 'TFB-OUT',
                '频率盘': 'TFB-OUT',
                'NTP': 'TFB-NTP',
                'NTP盘': 'TFB-NTP',
                '参考输入': 'TFB-REFIN',
                '参考输入盘': 'TFB-REFIN',
            };
            return typeMap[name] || name;
        },
        viewSlotAlarms(slot) {
            this.slotTabName = 'alarmRecord';
            this.$message.info('查看告警: ' + (slot.name || slot.slot));
        },
        parseParams(paramsStr) {
            if (!paramsStr) return [];
            return paramsStr.split('   ').map(item => {
                const [key, value] = item.split(': ');
                return { key: key || '', value: value || '' };
            }).filter(item => item.key);
        },
        // 获取槽位信息配置
        getSlotInfoConfig(slotName) {
            if (!slotName) return null;
            return this.slotInfoConfigs[slotName] || null;
        },
        // 获取槽位信息表格数据（使用配置和默认值）
        getSlotInfoTableData(slot) {
            if (!slot || !slot.name) return [];
            const config = this.slotInfoConfigs[slot.name];
            if (!config) return [];

            return config.fields.map(field => {
                // 优先从slot对象中获取实际值，否则使用默认值
                const value = slot[field.key] !== undefined ? slot[field.key] : field.defaultValue;
                const result = {
                    label: field.label,
                    value: value,
                    type: field.type || 'text',
                };
                // 如果是tag类型，确定tag的类型
                if (field.type === 'tag' && field.tagMap) {
                    result.tagType = field.tagMap[value] || 'info';
                }
                return result;
            });
        },
        // 格式化后端返回的槽位信息数据
        formatSlotInfoData(cardType, backendData) {
            if (!backendData) return [];

            // 优先使用后端返回的fields数组（已解析的字段数据）
            if (backendData.fields && Array.isArray(backendData.fields) && backendData.fields.length > 0) {
                return backendData.fields
                    .filter(field => {
                        const label = field.fieldLabel || field.fieldName || '';
                        return label.trim() !== '';
                    })
                    .map(field => {
                        return {
                            label: field.fieldLabel || field.fieldName || '',
                            value: field.fieldValue || '-',
                            rawKey: field.fieldName || '',      // 原始字段名
                            rawValue: field.rawValue !== undefined ? field.rawValue : field.fieldValue,  // 原始值
                            type: field.fieldType || 'text',
                            tagType: field.tagType || 'info',
                            unit: field.unit || ''
                        };
                    });
            }

            // 如果后端没有fields数据，使用前端配置（兼容旧数据）
            const config = this.slotInfoConfigs[cardType];
            if (!config) return [];

            return config.fields.map(field => {
                // 从后端数据中获取值，如果没有则使用默认值
                const rawValue = backendData[field.key];
                const value = rawValue !== undefined ? rawValue : field.defaultValue;
                const result = {
                    label: field.label,
                    value: value,
                    rawKey: field.key,       // 原始字段名
                    rawValue: rawValue,      // 原始值
                    type: field.type || 'text',
                };
                // 如果是tag类型，确定tag的类型
                if (field.type === 'tag' && field.tagMap) {
                    result.tagType = field.tagMap[value] || 'info';
                }
                return result;
            });
        },
        //mqtt参数查看
        handleViewMqtt() {
            this.openViewMqtt = true;
            this.loading = true;
            const params = {
                deviceId: this.form.deviceId,
            };
            getMqttConnect(params).then((response) => {
                if (response.code == 200) {
                    this.listQuery = response.data;
                    this.loading = false;
                }
            });
        },
    },
};
</script>

<style lang="scss" scoped>
.device-edit-container {
    padding: 16px;
    background-color: #f5f7fa;
    min-height: 100vh;
}

.device-header-wrapper {
    background: #fff;
    border-radius: 4px 4px 0 0;
    border-bottom: 1px solid #e8e8e8;
}

.device-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 24px;
    flex-wrap: wrap;
    gap: 12px;
}

.device-header-left {
    display: flex;
    align-items: center;
    flex-shrink: 0;
}

.device-title {
    display: flex;
    align-items: center;
    font-size: 18px;
    font-weight: 600;
    color: #303133;

    i {
        font-size: 24px;
        margin-right: 12px;
        color: #409eff;
    }

    .device-name {
        margin-right: 12px;
    }

    .status-tag {
        margin-left: 8px;
    }
}

.device-header-right {
    display: flex;
    gap: 8px;
    flex-shrink: 0;
}

.device-info-bar {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    flex: 1;
    gap: 24px;
    padding: 0 32px;
    border-left: 1px solid #e8e8e8;
    border-right: 1px solid #e8e8e8;
    margin: 0 24px;

    .info-item {
        display: flex;
        flex-direction: column;

        .info-label {
            font-size: 12px;
            color: #909399;
            margin-bottom: 4px;
        }

        .info-value {
            font-size: 14px;
            color: #303133;
            font-weight: 500;
        }
    }
}

.device-content {
    background: #fff;
    border-radius: 0 0 4px 4px;
    min-height: 500px;
}

.device-tabs {
    ::v-deep .el-tabs__header {
        margin: 0;
        padding: 0 24px;
        border-bottom: 1px solid #e8e8e8;
    }

    ::v-deep .el-tabs__nav-wrap::after {
        display: none;
    }

    ::v-deep .el-tabs__item {
        height: 50px;
        line-height: 50px;
        font-size: 14px;
        color: #606266;

        &.is-active {
            color: #409eff;
            font-weight: 500;
        }
    }

    ::v-deep .el-tabs__active-bar {
        background-color: #409eff;
    }

    ::v-deep .el-tabs__content {
        padding: 24px;
    }
}

.map-container {
    border: 1px solid #dfe4ed;
    border-radius: 4px;
    overflow: hidden;

    .map-area {
        height: 400px;
        width: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #909399;
        background: #fafafa;
    }
}

.form-actions {
    text-align: center;
    margin-top: 32px;
    padding-top: 24px;
    border-top: 1px solid #e8e8e8;
}

// 槽位一览样式
.slot-overview-wrapper {
    display: flex;
    height: 100%;
    min-height: 500px;
}

.slot-main-content {
    flex: 1;
    transition: all 0.3s ease;

    &.with-detail {
        margin-right: 540px;
    }
}

.slot-sub-tabs {
    ::v-deep .el-tabs__header {
        margin-bottom: 16px;
    }
}

.slot-toolbar {
    display: flex;
    align-items: center;
    margin-bottom: 16px;
}

.alarm-badge {
    display: inline-block;
    background: #f56c6c;
    color: #fff;
    border-radius: 50%;
    width: 20px;
    height: 20px;
    line-height: 20px;
    text-align: center;
    font-size: 12px;
}

.param-text {
    color: #909399;
    font-size: 12px;
}

// 槽位图样式
.slot-diagram {
    display: flex;
    gap: 8px;
    padding: 16px;
    background: #fff;
}

.slot-column {
    display: flex;
    flex-direction: column;
    gap: 2px;
}

.slot-cell {
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: flex-start;
    padding: 8px 12px;
    border: 1px solid #e8e8e8;
    border-radius: 4px;
    min-height: 36px;
    cursor: pointer;
    transition: all 0.15s;
    background: #fff;

    &:hover {
        border-color: #409eff;
    }

    &.slot-selected {
        border: 2px solid #409eff;
        background: #ecf5ff;
    }

    .slot-number {
        font-size: 15px;
        font-weight: 700;
        color: #333;
        min-width: 20px;
        margin-right: 4px;
    }

    .slot-name {
        font-size: 15px;
        font-weight: 600;
        color: #333;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        min-width: 40px;
        margin-right: 8px;
    }

    .slot-param {
        font-size: 14px;
        color: #666;
        font-weight: 500;
        margin-left: auto;
        flex: 1;
        text-align: right;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;

        ::v-deep .highlight-value {
            color: #67c23a;
            font-weight: 600;
        }

    }
}

.slot-normal {
    background: #e8f4fc;
    border-color: #b3d9f2;

    &:hover {
        background: #d6ebf9;
    }
}

.slot-warning {
    background: #fff3e0;
    border-color: #ffe0b2;

    &:hover {
        background: #ffe8cc;
    }
}

.slot-fault {
    background: #ffebee;
    border-color: #ffcdd2;

    &:hover {
        background: #ffdde1;
    }
}

.slot-empty {
    background: #fafafa;
    border-color: #e8e8e8;
    cursor: pointer;

    &:hover {
        border-color: #d0d0d0;
        background: #f5f5f5;
    }

    .slot-number {
        color: #ccc;
    }
}

// 右侧详情面板
.slot-detail-panel {
    position: fixed;
    right: 16px;
    top: 140px;
    width: 720px;
    background: #fff;
    border-radius: 8px;
    box-shadow: -2px 0 12px rgba(0, 0, 0, 0.1);
    z-index: 100;
    max-height: calc(100vh - 160px);
    overflow-y: auto;
}

.detail-header {
    display: flex;
    align-items: center;
    padding: 12px 16px;
    border-bottom: 1px solid #e8e8e8;
    position: sticky;
    top: 0;
    background: #fff;
    z-index: 1;

    .detail-title {
        font-size: 15px;
        font-weight: 600;
        color: #303133;
    }

    .detail-subtitle {
        font-size: 13px;
        color: #606266;
        margin-left: 12px;
    }

    .header-actions {
        display: flex;
        gap: 8px;
        margin-left: auto;
        margin-right: 12px;
    }
}

.detail-content {
    padding: 16px;
}

.detail-section {
    margin-bottom: 20px;
}

.detail-row {
    display: flex;
    justify-content: space-between;
    padding: 8px 0;
    border-bottom: 1px solid #f0f0f0;

    .detail-label {
        color: #909399;
        font-size: 13px;
    }

    .detail-value {
        color: #303133;
        font-size: 13px;
        font-weight: 500;

        &.alarm-count {
            color: #f56c6c;
        }
    }
}

.section-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid #e8e8e8;
}

.params-list {
    background: #f9f9f9;
    border-radius: 4px;
    padding: 12px;
}

.param-item {
    display: flex;
    justify-content: space-between;
    padding: 6px 0;
    font-size: 12px;

    .param-key {
        color: #909399;
    }

    .param-val {
        color: #303133;
        font-weight: 500;
    }
}


// 槽位信息网格样式（两列布局）
.slot-info-grid {
    margin-top: 12px;
    background: #f9f9f9;
    border-radius: 6px;
    padding: 12px 8px;
    flex-wrap: wrap;
}

.slot-info-item {
    display: flex;
    flex-direction: column;
    padding: 8px 10px;
    margin-bottom: 4px;
    background: #fff;
    border-radius: 4px;
    border: 1px solid #ebeef5;
    min-height: 52px;

    &:hover {
        border-color: #409eff;
        box-shadow: 0 2px 6px rgba(64, 158, 255, 0.1);
    }
}

.slot-info-label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 4px;
    line-height: 1.4;
}

.slot-info-value {
    font-size: 13px;
    color: #303133;
    font-weight: 500;
    word-break: break-all;
    line-height: 1.4;
}

.slot-info-unit {
    font-size: 12px;
    color: #909399;
    margin-left: 4px;
}

// 原始字段名样式
.slot-info-raw-key {
    font-size: 11px;
    color: #909399;
    margin-left: 4px;
    font-weight: normal;
}

// 原始值样式
.slot-info-raw-value {
    font-size: 11px;
    color: #e6a23c;
    margin-left: 6px;
    font-family: 'Courier New', Consolas, monospace;
}

// 表格中原始值样式
.table-raw-value {
    font-size: 10px;
    color: #e6a23c;
    margin-left: 4px;
    font-family: 'Courier New', Consolas, monospace;
}

// 卫星详细信息表格样式
.satellite-table {
    margin-top: 12px;

    ::v-deep .el-table__header th {
        background-color: #f5f7fa;
        color: #606266;
        font-weight: 500;
        font-size: 12px;
        padding: 6px 0;
    }

    ::v-deep .el-table__body td {
        padding: 4px 0;
        font-size: 12px;
    }

    ::v-deep .el-table__empty-text {
        font-size: 12px;
        color: #909399;
    }
}

// 滑入动画
.slide-right-enter-active,
.slide-right-leave-active {
    transition: all 0.3s ease;
}

.slide-right-enter,
.slide-right-leave-to {
    transform: translateX(100%);
    opacity: 0;
}
</style>