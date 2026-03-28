package com.zlt.aps.lh.strategy.capacity;

import com.zlt.aps.lh.engine.context.ScheduleContext;

import java.util.Date;

/**
 * 产能计算策略接口
 * 策略模式：计算各班次的计划产量
 *
 * 计算公式：
 * 1. 硫化班产 = (班次时间 - 非生产作业时间) / 硫化时间 向下取整 * 模数
 * 2. 首班计划量 = [(首班次结束时间 - 首班次上机时间) / 硫化时间] 向下取整 * 模数
 * 3. 新上班次上机时间 = 前SKU收尾时间 + 换模含预热4小时 + 其他时间4小时（首检+等待交替）
 */
public interface CapacityCalcStrategy {

    /**
     * 计算标准硫化班产
     *
     * @param lhTime 硫化时间（秒）
     * @param shiftClass 班次（1-早班，2-中班，3-夜班）
     * @param mouldCount 模台数（1或2）
     * @param context 排程上下文
     * @return 班产数量
     */
    int calculateShiftCapacity(int lhTime, int shiftClass, int mouldCount, ScheduleContext context);

    /**
     * 计算首班计划量（换模后首班）
     *
     * @param lhTime 硫化时间（秒）
     * @param shiftClass 班次
     * @param mouldCount 模台数
     * @param shiftEndTime 班次结束时间
     * @param startTime 实际上机时间
     * @param context 排程上下文
     * @return 首班计划量
     */
    int calculateFirstShiftCapacity(int lhTime, int shiftClass, int mouldCount,
                                     Date shiftEndTime, Date startTime, ScheduleContext context);

    /**
     * 计算换模后的开产时间
     *
     * @param tailOffTime 收尾结束时间
     * @param context 排程上下文
     * @return 开产时间
     */
    Date calculateStartTime(Date tailOffTime, ScheduleContext context);

    /**
     * 计算日硫化产能
     *
     * @param lhTime 硫化时间（秒）
     * @param mouldCount 模台数
     * @param context 排程上下文
     * @return 日产能
     */
    int calculateDailyCapacity(int lhTime, int mouldCount, ScheduleContext context);

    /**
     * 获取班次可用时间（分钟）
     *
     * @param shiftClass 班次
     * @param context 排程上下文
     * @return 可用时间
     */
    int getShiftAvailableMinutes(int shiftClass, ScheduleContext context);

    /**
     * 策略类型
     *
     * @return 策略类型
     */
    String getStrategyType();
}