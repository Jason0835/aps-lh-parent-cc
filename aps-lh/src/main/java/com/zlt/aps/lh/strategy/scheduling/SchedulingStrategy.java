package com.zlt.aps.lh.strategy.scheduling;

import com.zlt.aps.lh.engine.context.ScheduleContext;
import com.zlt.aps.lh.engine.context.ScheduleResult;

import java.util.List;

/**
 * 排产策略接口
 * 策略模式：定义排产算法的统一接口
 *
 * 使用场景：
 * - 续作规格排产
 * - 新增规格排产
 */
public interface SchedulingStrategy {

    /**
     * 执行排产
     *
     * @param context 排程上下文
     * @return 排程结果
     */
    ScheduleResult schedule(ScheduleContext context);

    /**
     * 策略类型标识
     *
     * @return 策略类型
     */
    String getStrategyType();

    /**
     * 校验排产前置条件
     *
     * @param context 排程上下文
     * @return 是否满足排产条件
     */
    boolean validate(ScheduleContext context);

    /**
     * 获取支持的产品结构列表
     *
     * @return 支持的结构列表
     */
    List<String> getSupportedStructures();
}