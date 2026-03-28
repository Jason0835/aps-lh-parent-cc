package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.MdmDevicePlanShut;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 设备计划停机Mapper接口
 * 表名：T_MDM_DEVICE_PLAN_SHUT
 */
@Mapper
public interface MdmDevicePlanShutMapper extends BaseMapper<MdmDevicePlanShut> {

    /**
     * 根据机台编号查询设备计划停机列表
     *
     * @param machineCode  机台编号
     * @param startDate    开始日期
     * @param endDate      结束日期
     * @return 设备计划停机列表
     */
    List<MdmDevicePlanShut> selectByMachineCode(@Param("machineCode") String machineCode,
                                                  @Param("startDate") Date startDate,
                                                  @Param("endDate") Date endDate);

    /**
     * 查询某日期范围内的设备计划停机列表
     *
     * @param factoryCode 分厂编号
     * @param startDate   开始日期
     * @param endDate     结束日期
     * @return 设备计划停机列表
     */
    List<MdmDevicePlanShut> selectByDateRange(@Param("factoryCode") String factoryCode,
                                                @Param("startDate") Date startDate,
                                                @Param("endDate") Date endDate);

    /**
     * 查询某机台在某时间点的设备计划停机
     *
     * @param machineCode 机台编号
     * @param checkTime   检查时间
     * @return 设备计划停机
     */
    MdmDevicePlanShut selectActiveShut(@Param("machineCode") String machineCode,
                                        @Param("checkTime") Date checkTime);

    /**
     * 查询某日期的设备计划停机列表（包含所有机台）
     *
     * @param factoryCode 分厂编号
     * @param planDate    计划日期
     * @return 设备计划停机列表
     */
    List<MdmDevicePlanShut> selectByPlanDate(@Param("factoryCode") String factoryCode,
                                              @Param("planDate") Date planDate);
}