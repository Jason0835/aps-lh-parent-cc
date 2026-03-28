package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.LhMachineInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 硫化机台信息Mapper接口
 * 表名：T_LH_MACHINE_INFO
 */
@Mapper
public interface LhMachineInfoMapper extends BaseMapper<LhMachineInfo> {

    /**
     * 查询可用硫化机台列表
     *
     * @param factoryCode 分厂编号
     * @param status      机台状态（可为空，查询所有）
     * @return 可用硫化机台列表
     */
    List<LhMachineInfo> selectAvailableMachines(@Param("factoryCode") String factoryCode,
                                                  @Param("status") String status);

    /**
     * 根据机台编号查询硫化机台信息
     *
     * @param machineCode 硫化机台编号
     * @return 硫化机台信息
     */
    LhMachineInfo selectByMachineCode(@Param("machineCode") String machineCode);

    /**
     * 根据分厂查询所有硫化机台
     *
     * @param factoryCode 分厂编号
     * @return 硫化机台列表
     */
    List<LhMachineInfo> selectByFactoryCode(@Param("factoryCode") String factoryCode);
}