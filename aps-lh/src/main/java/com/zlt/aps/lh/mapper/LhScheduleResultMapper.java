package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.LhScheduleResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 硫化排程结果Mapper接口
 * 表名：T_LH_SCHEDULE_RESULT
 */
@Mapper
public interface LhScheduleResultMapper extends BaseMapper<LhScheduleResult> {

    /**
     * 根据批次号查询排程结果列表
     *
     * @param batchNo 批次号
     * @return 排程结果列表
     */
    List<LhScheduleResult> selectByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 根据排程日期查询排程结果列表
     *
     * @param scheduleDate 排程日期
     * @param factoryCode  分厂编号
     * @return 排程结果列表
     */
    List<LhScheduleResult> selectByScheduleDate(@Param("scheduleDate") Date scheduleDate,
                                                  @Param("factoryCode") String factoryCode);

    /**
     * 根据硫化机台查询排程结果
     *
     * @param machineCode 硫化机台编号
     * @param scheduleDate 排程日期
     * @return 排程结果列表
     */
    List<LhScheduleResult> selectByMachineCode(@Param("machineCode") String machineCode,
                                                 @Param("scheduleDate") Date scheduleDate);

    /**
     * 批量插入排程结果
     *
     * @param list 排程结果列表
     * @return 影响行数
     */
    int batchInsert(@Param("list") List<LhScheduleResult> list);

    /**
     * 更新发布状态
     *
     * @param id            排程结果ID
     * @param releaseStatus 发布状态
     * @return 影响行数
     */
    int updateReleaseStatus(@Param("id") Long id, @Param("releaseStatus") String releaseStatus);

    /**
     * 更新班次完成量
     *
     * @param id           排程结果ID
     * @param finishQty    完成数量
     * @param analysis     原因分析
     * @param shiftClass   班次（1-早班，2-中班，3-夜班）
     * @return 影响行数
     */
    int updateFinishQty(@Param("id") Long id,
                         @Param("finishQty") Integer finishQty,
                         @Param("analysis") String analysis,
                         @Param("shiftClass") Integer shiftClass);

    /**
     * 更新计划数量
     *
     * @param id        排程结果ID
     * @param planQty   计划数量
     * @param shiftClass 班次
     * @return 影响行数
     */
    int updatePlanQty(@Param("id") Long id,
                       @Param("planQty") Integer planQty,
                       @Param("shiftClass") Integer shiftClass);

    /**
     * 删除排程结果
     *
     * @param batchNo 批次号
     * @return 影响行数
     */
    int deleteByBatchNo(@Param("batchNo") String batchNo);
}