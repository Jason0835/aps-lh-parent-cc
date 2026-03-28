package com.zlt.aps.lh.strategy.priority;

import com.zlt.aps.lh.engine.context.ScheduleContext;

import java.util.Comparator;
import java.util.List;

/**
 * SKU排产优先级策略接口
 * 策略模式：根据多维度规则对SKU进行排序
 */
public interface SkuPriorityStrategy {

    /**
     * 对SKU列表进行优先级排序
     *
     * @param skuItems SKU列表
     * @param context 排程上下文
     * @return 排序后的SKU列表
     */
    List<ScheduleContext.SkuScheduleItem> sortByPriority(
            List<ScheduleContext.SkuScheduleItem> skuItems,
            ScheduleContext context);

    /**
     * 获取排序比较器
     *
     * @param context 排程上下文
     * @return 比较器
     */
    Comparator<ScheduleContext.SkuScheduleItem> getComparator(ScheduleContext context);

    /**
     * 获取策略类型
     *
     * @return 策略类型
     */
    String getStrategyType();

    /**
     * 优先级规则说明
     *
     * @return 规则描述
     */
    String getPriorityRules();
}