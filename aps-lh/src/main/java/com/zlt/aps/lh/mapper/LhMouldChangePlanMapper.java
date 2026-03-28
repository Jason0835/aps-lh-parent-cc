package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.LhMouldChangePlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 模具交替计划Mapper接口
 * 表名：T_LH_MOULD_CHANGE_PLAN
 */
@Mapper
public interface LhMouldChangePlanMapper extends BaseMapper<LhMouldChangePlan> {

    /**
     * 根据硫化排程批次号查询模具交替计划列表
     *
     * @param scheduleBatchNo 硫化排程批次号
     * @return 模具交替计划列表
     */
    List<LhMouldChangePlan> selectByScheduleBatchNo(@Param("scheduleBatchNo") String scheduleBatchNo);

    /**
     * 根据硫化机台查询模具交替计划
     *
     * @param machineCode  硫化机台编号
     * @param scheduleDate 计划日期
     * @return 模具交替计划列表
     */
    List<LhMouldChangePlan> selectByMachineCode(@Param("machineCode") String machineCode,
                                                  @Param("scheduleDate") Date scheduleDate);

    /**
     * 根据硫化机台和日期范围查询模具交替计划
     *
     * @param machineCode   硫化机台编号
     * @param startDate     开始日期
     * @param endDate       结束日期
     * @return 模具交替计划列表
     */
    List<LhMouldChangePlan> selectByMachineCodeAndDateRange(@Param("machineCode") String machineCode,
                                                              @Param("startDate") Date startDate,
                                                              @Param("endDate") Date endDate);

    /**
     * 根据工单号查询模具交替计划
     *
     * @param orderNo 工单号
     * @return 模具交替计划
     */
    LhMouldChangePlan selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 批量插入模具交替计划
     *
     * @param list 模具交替计划列表
     * @return 影响行数
     */
    int batchInsert(@Param("list") List<LhMouldChangePlan> list);

    /**
     * 更新发布状态
     *
     * @param id            模具交替计划ID
     * @param releaseStatus 发布状态
     * @return 影响行数
     */
    int updateReleaseStatus(@Param("id") Long id, @Param("releaseStatus") String releaseStatus);

    /**
     * 更新完成状态
     *
     * @param id                模具交替计划ID
     * @param completeStatus    完成状态
     * @return 影响行数
     */
    int updateCompleteStatus(@Param("id") Long id, @Param("completeStatus") String completeStatus);

    /**
     * 删除排程结果
     *
     * @param scheduleBatchNo 硫化排程批次号
     * @return 影响行数
     */
    int deleteByScheduleBatchNo(@Param("scheduleBatchNo") String scheduleBatchNo);

    /**
     * 统计某天的换模次数
     *
     * @param planDate 计划日期
     * @param shiftClass 班次（1-早班，2-中班）
     * @return 换模次数
     */
    int countByPlanDateAndShift(@Param("planDate") Date planDate, @Param("shiftClass") Integer shiftClass);
}