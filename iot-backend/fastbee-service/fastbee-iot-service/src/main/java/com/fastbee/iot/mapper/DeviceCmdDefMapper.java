package com.fastbee.iot.mapper;

import com.fastbee.iot.domain.DeviceCmdDef;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 设备命令定义Mapper接口
 *
 * @author fastbee
 */
@Repository
public interface DeviceCmdDefMapper {

    /**
     * 根据板卡类型查询命令列表
     *
     * @param cardType 板卡类型
     * @return 命令定义列表
     */
    List<DeviceCmdDef> selectByCardType(@Param("cardType") String cardType);

    /**
     * 根据板卡类型和命令代码查询命令定义
     *
     * @param cardType 板卡类型
     * @param cmdCode 命令代码
     * @return 命令定义
     */
    DeviceCmdDef selectByCardTypeAndCmdCode(@Param("cardType") String cardType, @Param("cmdCode") String cmdCode);

    /**
     * 查询所有启用的命令定义
     *
     * @return 命令定义列表
     */
    List<DeviceCmdDef> selectAllEnabled();

    /**
     * 根据ID查询命令定义
     *
     * @param id 主键
     * @return 命令定义
     */
    DeviceCmdDef selectById(@Param("id") Long id);

    /**
     * 查询所有支持的板卡类型
     *
     * @return 板卡类型列表
     */
    List<String> selectAllCardTypes();

    /**
     * 根据CTAG查询命令定义
     *
     * @param ctag 命令标识
     * @return 命令定义
     */
    DeviceCmdDef selectByCtag(@Param("ctag") String ctag);
}
