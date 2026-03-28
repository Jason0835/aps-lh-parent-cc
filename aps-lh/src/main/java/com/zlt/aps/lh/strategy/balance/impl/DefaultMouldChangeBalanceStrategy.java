package com.zlt.aps.lh.strategy.balance.impl;

import com.zlt.aps.lh.strategy.balance.MouldChangeBalanceStrategy;
import com.zlt.aps.lh.engine.context.ScheduleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 默认换模均衡策略
 * 策略模式实现：控制每日换模次数，均衡早班/中班换模分布
 *
 * 约束条件：
 * - 每日换模总次数 ≤ 15台（可配置）
 * - 早班换模次数 ≤ 8台
 * - 中班换模次数 ≤ 7台
 * - 夜班不允许换模（20:00-次日6:00不换模）
 */
@Component
public class DefaultMouldChangeBalanceStrategy implements MouldChangeBalanceStrategy {

    private static final Logger logger = LoggerFactory.getLogger(DefaultMouldChangeBalanceStrategy.class);
    private static final String STRATEGY_TYPE = "DEFAULT";

    @Override
    public Map<Integer, List<MouldChangeTask>> balanceMouldChange(
            List<MouldChangeTask> mouldChangeTasks,
            ScheduleContext context) {

        Map<Integer, List<MouldChangeTask>> result = new HashMap<>();
        result.put(1, new ArrayList<>()); // 早班
        result.put(2, new ArrayList<>()); // 中班

        if (mouldChangeTasks == null || mouldChangeTasks.isEmpty()) {
            return result;
        }

        // 获取配置参数
        ScheduleContext.LhParams params = context.getLhParams();
        int dailyLimit = params != null ? params.getDailyMouldChangeLimit() : 15;
        int morningLimit = params != null ? params.getMorningMouldChangeLimit() : 8;
        int afternoonLimit = params != null ? params.getAfternoonMouldChangeLimit() : 7;

        // 获取当前换模次数
        Map<Integer, Integer> shiftCounts = context.getShiftMouldChangeCount();
        int morningUsed = shiftCounts != null ? shiftCounts.getOrDefault(1, 0) : 0;
        int afternoonUsed = shiftCounts != null ? shiftCounts.getOrDefault(2, 0) : 0;
        int totalUsed = morningUsed + afternoonUsed;

        logger.debug("换模均衡分配，当前分布：早班={}/{}，中班={}/{}，总计={}/{}",
            morningUsed, morningLimit, afternoonUsed, afternoonLimit, totalUsed, dailyLimit);

        // 按目标时间排序
        List<MouldChangeTask> sortedTasks = mouldChangeTasks.stream()
            .sorted(Comparator.comparing(MouldChangeTask::getTargetTime))
            .collect(Collectors.toList());

        for (MouldChangeTask task : sortedTasks) {
            // 检查是否超过每日总限制
            if (totalUsed >= dailyLimit) {
                logger.warn("每日换模次数已达上限({})，任务 {} 无法安排", dailyLimit, task.getTaskId());
                continue;
            }

            // 优先分配到换模次数较少的班次
            if (morningUsed <= afternoonUsed && morningUsed < morningLimit) {
                // 优先分配到早班
                result.get(1).add(task);
                morningUsed++;
                totalUsed++;
            } else if (afternoonUsed < afternoonLimit) {
                // 分配到中班
                result.get(2).add(task);
                afternoonUsed++;
                totalUsed++;
            } else {
                // 两个班次都满了，尝试均衡
                if (morningUsed < morningLimit) {
                    result.get(1).add(task);
                    morningUsed++;
                    totalUsed++;
                } else if (afternoonUsed < afternoonLimit) {
                    result.get(2).add(task);
                    afternoonUsed++;
                    totalUsed++;
                } else {
                    logger.warn("换模次数已达限制，任务 {} 无法安排", task.getTaskId());
                }
            }
        }

        // 更新上下文中的换模次数
        if (context.getShiftMouldChangeCount() != null) {
            context.getShiftMouldChangeCount().put(1, morningUsed);
            context.getShiftMouldChangeCount().put(2, afternoonUsed);
        }

        logger.debug("换模均衡分配完成：早班={}，中班={}",
            result.get(1).size(), result.get(2).size());

        return result;
    }

    @Override
    public boolean canMouldChange(int shiftClass, ScheduleContext context) {
        ScheduleContext.LhParams params = context.getLhParams();

        int morningLimit = params != null ? params.getMorningMouldChangeLimit() : 8;
        int afternoonLimit = params != null ? params.getAfternoonMouldChangeLimit() : 7;
        int dailyLimit = params != null ? params.getDailyMouldChangeLimit() : 15;

        Map<Integer, Integer> shiftCounts = context.getShiftMouldChangeCount();
        int morningUsed = shiftCounts != null ? shiftCounts.getOrDefault(1, 0) : 0;
        int afternoonUsed = shiftCounts != null ? shiftCounts.getOrDefault(2, 0) : 0;
        int totalUsed = morningUsed + afternoonUsed;

        if (shiftClass == 1) { // 早班
            return morningUsed < morningLimit && totalUsed < dailyLimit;
        } else if (shiftClass == 2) { // 中班
            return afternoonUsed < afternoonLimit && totalUsed < dailyLimit;
        }

        return false; // 夜班不允许换模
    }

    @Override
    public int getUsedMouldChangeCount(int shiftClass, ScheduleContext context) {
        Map<Integer, Integer> shiftCounts = context.getShiftMouldChangeCount();
        if (shiftCounts == null) {
            return 0;
        }
        return shiftCounts.getOrDefault(shiftClass, 0);
    }

    @Override
    public int getSuggestedShiftClass(ScheduleContext context) {
        Map<Integer, Integer> shiftCounts = context.getShiftMouldChangeCount();

        ScheduleContext.LhParams params = context.getLhParams();
        int morningLimit = params != null ? params.getMorningMouldChangeLimit() : 8;
        int afternoonLimit = params != null ? params.getAfternoonMouldChangeLimit() : 7;

        int morningUsed = shiftCounts != null ? shiftCounts.getOrDefault(1, 0) : 0;
        int afternoonUsed = shiftCounts != null ? shiftCounts.getOrDefault(2, 0) : 0;

        // 优先选择换模次数较少的班次
        if (morningUsed < morningLimit) {
            if (afternoonUsed < afternoonLimit && afternoonUsed < morningUsed) {
                return 2; // 中班
            }
            return 1; // 早班
        } else if (afternoonUsed < afternoonLimit) {
            return 2; // 中班
        }

        // 两个班次都满了，返回-1表示无法安排
        return -1;
    }

    @Override
    public String getStrategyType() {
        return STRATEGY_TYPE;
    }
}