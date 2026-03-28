package com.zlt.aps.lh.strategy.priority.impl;

import com.zlt.aps.lh.strategy.priority.SkuPriorityStrategy;
import com.zlt.aps.lh.engine.context.ScheduleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 默认SKU优先级策略
 * 策略模式实现：基于多维度规则对SKU进行优先级排序
 *
 * 排序规则：
 * 1. 有发货要求的优先（周程滚动调整有锁定上机日期）
 * 2. 延误上机的优先（延误越久越优先上机）
 * 3. 未来5天结构要收尾的，该结构下的SKU收尾日越晚的优先上机
 * 4. 供应链优先级（高优先级 -> 周期排产 -> 中优先级 -> 搭配排产）
 */
@Component
public class DefaultSkuPriorityStrategy implements SkuPriorityStrategy {

    private static final Logger logger = LoggerFactory.getLogger(DefaultSkuPriorityStrategy.class);
    private static final String STRATEGY_TYPE = "DEFAULT";

    @Override
    public List<ScheduleContext.SkuScheduleItem> sortByPriority(
            List<ScheduleContext.SkuScheduleItem> skuItems,
            ScheduleContext context) {

        logger.debug("开始优先级排序，SKU数量: {}", skuItems.size());

        return skuItems.stream()
            .sorted(getComparator(context))
            .collect(Collectors.toList());
    }

    @Override
    public Comparator<ScheduleContext.SkuScheduleItem> getComparator(ScheduleContext context) {
        return (item1, item2) -> {
            // 规则1: 有发货要求的优先
            Boolean hasLock1 = item1.getHasDeliveryLock() != null ? item1.getHasDeliveryLock() : false;
            Boolean hasLock2 = item2.getHasDeliveryLock() != null ? item2.getHasDeliveryLock() : false;
            if (hasLock1 != hasLock2) {
                return hasLock1 ? -1 : 1;
            }

            // 规则2: 延误上机的优先
            Integer delay1 = item1.getDelayDays() != null ? item1.getDelayDays() : 0;
            Integer delay2 = item2.getDelayDays() != null ? item2.getDelayDays() : 0;
            if (!delay1.equals(delay2)) {
                return delay2.compareTo(delay1); // 延误越久越优先
            }

            // 规则3: 供应链优先级
            String priority1 = item1.getSupplyPriority() != null ? item1.getSupplyPriority() : "3";
            String priority2 = item2.getSupplyPriority() != null ? item2.getSupplyPriority() : "3";
            int priorityCompare = priority1.compareTo(priority2);
            if (priorityCompare != 0) {
                return priorityCompare; // 数字越小优先级越高
            }

            // 默认按物料编码排序（保证稳定性）
            return item1.getMaterialCode().compareTo(item2.getMaterialCode());
        };
    }

    @Override
    public String getStrategyType() {
        return STRATEGY_TYPE;
    }

    @Override
    public String getPriorityRules() {
        return "1.有发货要求优先 -> 2.延误上机优先 -> 3.供应链优先级(高>周期>中>搭配)";
    }
}