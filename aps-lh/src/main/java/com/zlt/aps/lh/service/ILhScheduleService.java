package com.zlt.aps.lh.service;

import com.zlt.aps.lh.engine.context.ScheduleContext;
import com.zlt.aps.lh.engine.context.ScheduleResult;

import java.util.Date;
import java.util.Map;

/**
 * 硫化排程服务接口
 * 定义硫化排程的核心业务操作
 */
public interface ILhScheduleService {

    /**
     * 执行硫化排程
     *
     * @param scheduleDate 排程日期
     * @param factoryCode 分厂编号
     * @return 排程结果
     */
    ScheduleResult executeSchedule(Date scheduleDate, String factoryCode);

    /**
     * 执行排程（带完整上下文）
     *
     * @param context 排程上下文
     * @return 排程结果
     */
    ScheduleResult executeSchedule(ScheduleContext context);

    /**
     * 校验是否可以执行排程
     *
     * @param scheduleDate 排程日期
     * @param factoryCode 分厂编号
     * @return 校验结果
     */
    Map<String, Object> validateSchedule(Date scheduleDate, String factoryCode);

    /**
     * 获取排程结果
     *
     * @param batchNo 批次号
     * @return 排程结果
     */
    ScheduleResult getScheduleResult(String batchNo);

    /**
     * 发布排程结果到MES
     *
     * @param batchNo 批次号
     * @return 发布结果
     */
    boolean releaseSchedule(String batchNo);

    /**
     * 撤回排程结果
     *
     * @param batchNo 批次号
     * @return 撤回结果
     */
    boolean withdrawSchedule(String batchNo);

    /**
     * 手动调整排产计划
     *
     * @param scheduleId 排产ID
     * @param newPlanQty 新计划量
     * @return 调整结果
     */
    boolean adjustSchedule(Long scheduleId, Integer newPlanQty);

    /**
     * 插单操作
     *
     * @param materialCode 物料编码
     * @param planQty 计划量
     * @param insertDate 插入日期
     * @return 插单结果
     */
    boolean insertSchedule(String materialCode, Integer planQty, Date insertDate);
}