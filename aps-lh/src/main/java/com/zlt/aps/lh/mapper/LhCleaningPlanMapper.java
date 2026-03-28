package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.LhCleaningPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 模具清洗计划Mapper接口
 * 表名：T_LH_CLEANING_PLAN
 */
@Mapper
public interface LhCleaningPlanMapper extends BaseMapper<LhCleaningPlan> {

    /**
     * 根据模具号查询清洗计划
     *
     * @param mouldNo 模具号
     * @return 清洗计划列表
     */
    List<LhCleaningPlan> selectByMouldNo(@Param("mouldNo") String mouldNo);

    /**
     * 查询日期范围内的清洗计划
     *
     * @param factoryCode 分厂编号
     * @param startDate   开始日期
     * @param endDate     结束日期
     * @return 清洗计划列表
     */
    List<LhCleaningPlan> selectByDateRange(@Param("factoryCode") String factoryCode,
                                             @Param("startDate") Date startDate,
                                             @Param("endDate") Date endDate);

    /**
     * 查询某日的清洗计划
     *
     * @param factoryCode 分厂编号
     * @param planDate    计划日期
     * @param cleaningType 清洗类型（可为空）
     * @return 清洗计划列表
     */
    List<LhCleaningPlan> selectByPlanDate(@Param("factoryCode") String factoryCode,
                                            @Param("planDate") Date planDate,
                                            @Param("cleaningType") String cleaningType);

    /**
     * 统计某日的清洗次数
     *
     * @param planDate    计划日期
     * @param cleaningType 清洗类型
     * @return 清洗次数
     */
    int countByPlanDateAndType(@Param("planDate") Date planDate,
                                @Param("cleaningType") String cleaningType);

    /**
     * 根据机台查询清洗计划
     *
     * @param machineCode 机台编号
     * @param startDate   开始日期
     * @param endDate     结束日期
     * @return 清洗计划列表
     */
    List<LhCleaningPlan> selectByMachineCode(@Param("machineCode") String machineCode,
                                               @Param("startDate") Date startDate,
                                               @Param("endDate") Date endDate);
}