package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.LhUnscheduledResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 硫化未排结果Mapper接口
 * 表名：T_LH_UNSCHEDULED_RESULT
 */
@Mapper
public interface LhUnscheduledResultMapper extends BaseMapper<LhUnscheduledResult> {

    /**
     * 根据批次号查询未排结果列表
     *
     * @param batchNo 批次号
     * @return 未排结果列表
     */
    List<LhUnscheduledResult> selectByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 根据排程日期查询未排结果列表
     *
     * @param scheduleDate 排程日期
     * @param factoryCode  分厂编号
     * @return 未排结果列表
     */
    List<LhUnscheduledResult> selectByScheduleDate(@Param("scheduleDate") Date scheduleDate,
                                                     @Param("factoryCode") String factoryCode);

    /**
     * 批量插入未排结果
     *
     * @param list 未排结果列表
     * @return 影响行数
     */
    int batchInsert(@Param("list") List<LhUnscheduledResult> list);

    /**
     * 删除未排结果
     *
     * @param batchNo 批次号
     * @return 影响行数
     */
    int deleteByBatchNo(@Param("batchNo") String batchNo);
}