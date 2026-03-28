package com.zlt.aps.lh.strategy.balance.impl;

import com.zlt.aps.lh.strategy.balance.FirstCheckBalanceStrategy;
import com.zlt.aps.lh.engine.context.ScheduleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 默认首检均衡策略
 * 策略模式实现：将首检任务均衡分配到早班和中班
 *
 * 规则：
 * 1. 换模、喷砂清洗、机台保养、机台维修后都需要首检
 * 2. 干冰清洗不需要首检
 * 3. 均衡早班和中班的首检次数
 * 4. 中班14:00-20:00可安排首检
 */
@Component
public class DefaultFirstCheckBalanceStrategy implements FirstCheckBalanceStrategy {

    private static final Logger logger = LoggerFactory.getLogger(DefaultFirstCheckBalanceStrategy.class);
    private static final String STRATEGY_TYPE = "DEFAULT";

    /**
     * 早班时间范围
     */
    private static final int MORNING_START = 6 * 60; // 06:00
    private static final int MORNING_END = 14 * 60;  // 14:00

    /**
     * 中班时间范围
     */
    private static final int AFTERNOON_START = 14 * 60; // 14:00
    private static final int AFTERNOON_END = 22 * 60;   // 22:00

    /**
     * 中班首检时间窗口
     */
    private static final int FIRST_CHECK_WINDOW_START = 14 * 60; // 14:00
    private static final int FIRST_CHECK_WINDOW_END = 20 * 60;   // 20:00

    @Override
    public Map<Integer, List<FirstCheckTask>> balanceFirstCheck(
            List<FirstCheckTask> firstCheckTasks,
            ScheduleContext context) {

        Map<Integer, List<FirstCheckTask>> result = new HashMap<>();
        result.put(1, new ArrayList<>()); // 早班
        result.put(2, new ArrayList<>()); // 中班

        if (firstCheckTasks == null || firstCheckTasks.isEmpty()) {
            return result;
        }

        // 获取当前首检次数
        int morningCount = getMorningFirstCheckCount(context);
        int afternoonCount = getAfternoonFirstCheckCount(context);

        logger.debug("首检均衡分配，当前分布：早班={}，中班={}", morningCount, afternoonCount);

        // 按计划时间排序
        List<FirstCheckTask> sortedTasks = firstCheckTasks.stream()
            .sorted(Comparator.comparing(FirstCheckTask::getPlanTime))
            .collect(Collectors.toList());

        for (FirstCheckTask task : sortedTasks) {
            int taskMinutes = getMinutes(task.getPlanTime());

            // 优先尝试分配到首检次数较少的班次
            if (morningCount <= afternoonCount) {
                // 优先分配到早班
                if (morningCount < 5) { // 每班次首检上限
                    result.get(1).add(task);
                    morningCount++;
                    continue;
                }
            }

            // 尝试分配到中班（需在首检时间窗口内）
            if (afternoonCount < 5 && taskMinutes >= FIRST_CHECK_WINDOW_START
                && taskMinutes <= FIRST_CHECK_WINDOW_END) {
                result.get(2).add(task);
                afternoonCount++;
                continue;
            }

            // 无法安排，添加到次日早班（此处简化处理）
            logger.warn("首检任务 {} 无法安排到当前班次，将延后", task.getTaskId());
            // TODO: 添加到次日早班列表
        }

        logger.debug("首检均衡分配完成：早班={}，中班={}",
            result.get(1).size(), result.get(2).size());

        return result;
    }

    @Override
    public int getMorningFirstCheckCount(ScheduleContext context) {
        Map<Integer, Integer> counts = context.getShiftFirstCheckCount();
        return counts != null ? counts.getOrDefault(1, 0) : 0;
    }

    @Override
    public int getAfternoonFirstCheckCount(ScheduleContext context) {
        Map<Integer, Integer> counts = context.getShiftFirstCheckCount();
        return counts != null ? counts.getOrDefault(2, 0) : 0;
    }

    @Override
    public String getStrategyType() {
        return STRATEGY_TYPE;
    }

    /**
     * 将时间转换为分钟数
     */
    private int getMinutes(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
    }
}