package com.zlt.aps.lh.strategy.capacity.impl;

import com.zlt.aps.lh.strategy.capacity.CapacityCalcStrategy;
import com.zlt.aps.lh.engine.context.ScheduleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;

/**
 * 默认产能计算策略
 * 策略模式实现：计算各班次的计划产量
 *
 * 计算公式：
 * 1. 硫化班产 = (班次时间 - 非生产作业时间) / 硫化时间 向下取整 * 模数
 * 2. 首班计划量 = [(首班次结束时间 - 首班次上机时间) / 硫化时间] 向下取整 * 模数
 * 3. 新上班次上机时间 = 前SKU收尾时间 + 换模含预热4小时 + 其他时间4小时（首检+等待交替）
 */
@Component
public class DefaultCapacityCalcStrategy implements CapacityCalcStrategy {

    private static final Logger logger = LoggerFactory.getLogger(DefaultCapacityCalcStrategy.class);
    private static final String STRATEGY_TYPE = "DEFAULT";

    /**
     * 班次可用时间（分钟）
     */
    private static final int MORNING_AVAILABLE_MINUTES = 8 * 60;   // 早班 480分钟
    private static final int AFTERNOON_AVAILABLE_MINUTES = 8 * 60; // 中班 480分钟
    private static final int NIGHT_AVAILABLE_MINUTES = 8 * 60;     // 夜班 480分钟

    @Override
    public int calculateShiftCapacity(int lhTime, int shiftClass, int mouldCount, ScheduleContext context) {
        // 硫化时间转换为分钟
        double lhMinutes = lhTime / 60.0;

        if (lhMinutes <= 0) {
            logger.warn("硫化时间无效: {}", lhTime);
            return 0;
        }

        // 获取班次可用时间
        int availableMinutes = getShiftAvailableMinutes(shiftClass, context);

        // 非生产作业时间（换模、首检等）
        int nonProductionMinutes = getNonProductionMinutes(shiftClass, context);

        // 实际生产可用时间
        int productionMinutes = availableMinutes - nonProductionMinutes;
        if (productionMinutes <= 0) {
            return mouldCount; // 至少可以生产1模
        }

        // 计算班产：可生产次数 * 模数
        int times = (int) (productionMinutes / lhMinutes);
        int capacity = times * mouldCount;

        logger.debug("计算班产：硫化时间={}秒, 班次={}, 模数={}, 可用时间={}分钟, 班产={}",
            lhTime, shiftClass, mouldCount, productionMinutes, capacity);

        return capacity;
    }

    @Override
    public int calculateFirstShiftCapacity(int lhTime, int shiftClass, int mouldCount,
                                            Date shiftEndTime, Date startTime, ScheduleContext context) {
        if (shiftEndTime == null || startTime == null) {
            logger.warn("首班时间参数为空");
            return 0;
        }

        // 计算实际上机到班次结束的时间差（分钟）
        long diffMs = shiftEndTime.getTime() - startTime.getTime();
        if (diffMs <= 0) {
            return 0;
        }

        int availableMinutes = (int) (diffMs / (60 * 1000));
        double lhMinutes = lhTime / 60.0;

        if (lhMinutes <= 0) {
            return 0;
        }

        // 首班时间已经包含了换模和首检时间
        int times = (int) (availableMinutes / lhMinutes);
        int capacity = times * mouldCount;

        logger.debug("计算首班计划量：硫化时间={}秒, 可用时间={}分钟, 计划量={}",
            lhTime, availableMinutes, capacity);

        // 首班默认最少4条
        return Math.max(capacity, 4);
    }

    @Override
    public Date calculateStartTime(Date tailOffTime, ScheduleContext context) {
        ScheduleContext.LhParams params = context.getLhParams();

        // 换模含预热时间（小时）
        int mouldChangeTime = params != null ? params.getMouldChangePreheatTime() : 4;
        // 其他时间（首检+等待交替）
        int otherTime = params != null ? params.getOtherTime() : 4;

        // 总计延迟时间
        int totalDelayHours = mouldChangeTime + otherTime;

        // 计算开产时间
        Calendar cal = Calendar.getInstance();
        cal.setTime(tailOffTime);
        cal.add(Calendar.HOUR_OF_DAY, totalDelayHours);

        return cal.getTime();
    }

    @Override
    public int calculateDailyCapacity(int lhTime, int mouldCount, ScheduleContext context) {
        // 日产能 = 日班产 + 中班产 + 夜班产
        int morningCapacity = calculateShiftCapacity(lhTime, 1, mouldCount, context);
        int afternoonCapacity = calculateShiftCapacity(lhTime, 2, mouldCount, context);
        int nightCapacity = calculateShiftCapacity(lhTime, 3, mouldCount, context);

        return morningCapacity + afternoonCapacity + nightCapacity;
    }

    @Override
    public int getShiftAvailableMinutes(int shiftClass, ScheduleContext context) {
        switch (shiftClass) {
            case 1: // 早班
                return MORNING_AVAILABLE_MINUTES;
            case 2: // 中班
                return AFTERNOON_AVAILABLE_MINUTES;
            case 3: // 夜班
                return NIGHT_AVAILABLE_MINUTES;
            default:
                logger.warn("未知的班次: {}", shiftClass);
                return MORNING_AVAILABLE_MINUTES;
        }
    }

    @Override
    public String getStrategyType() {
        return STRATEGY_TYPE;
    }

    /**
     * 获取非生产作业时间（分钟）
     * 根据班次和上下文配置
     */
    private int getNonProductionMinutes(int shiftClass, ScheduleContext context) {
        // TODO: 根据实际配置计算非生产作业时间
        // 早班和中班可能有首检、洗模等
        return 30; // 默认预留30分钟
    }
}