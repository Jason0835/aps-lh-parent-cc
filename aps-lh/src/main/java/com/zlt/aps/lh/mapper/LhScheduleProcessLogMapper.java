package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.LhScheduleProcessLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 硫化排程日志Mapper接口
 * 表名：T_LH_SCHEDULE_PROCESS_LOG
 */
@Mapper
public interface LhScheduleProcessLogMapper extends BaseMapper<LhScheduleProcessLog> {

    /**
     * 根据批次号查询排程日志列表
     *
     * @param batchNo 批次号
     * @return 排程日志列表
     */
    List<LhScheduleProcessLog> selectByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 根据排程日期查询排程日志列表
     *
     * @param scheduleDate 排程日期
     * @param factoryCode  分厂编号
     * @return 排程日志列表
     */
    List<LhScheduleProcessLog> selectByScheduleDate(@Param("scheduleDate") Date scheduleDate,
                                                      @Param("factoryCode") String factoryCode);

    /**
     * 根据操作类型查询排程日志列表
     *
     * @param batchNo     批次号
     * @param operateType 操作类型
     * @return 排程日志列表
     */
    List<LhScheduleProcessLog> selectByOperateType(@Param("batchNo") String batchNo,
                                                     @Param("operateType") String operateType);

    /**
     * 批量插入排程日志
     *
     * @param list 排程日志列表
     * @return 影响行数
     */
    int batchInsert(@Param("list") List<LhScheduleProcessLog> list);

    /**
     * 插入单条排程日志
     *
     * @param log 排程日志
     * @return 影响行数
     */
    int insertOne(@Param("log") LhScheduleProcessLog log);

    /**
     * 删除排程日志
     *
     * @param batchNo 批次号
     * @return 影响行数
     */
    int deleteByBatchNo(@Param("batchNo") String batchNo);
}