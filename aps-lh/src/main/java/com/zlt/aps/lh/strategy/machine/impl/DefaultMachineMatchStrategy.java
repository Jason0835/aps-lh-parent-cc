package com.zlt.aps.lh.strategy.machine.impl;

import com.zlt.aps.lh.strategy.machine.MachineMatchStrategy;
import com.zlt.aps.lh.engine.context.ScheduleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 默认机台匹配策略
 * 策略模式实现：为新上机的SKU匹配最优的可用机台
 *
 * 匹配规则（优先级从高到低）：
 * 1. 收尾时间±20分钟内 -> 相同规格优先 -> 相同英寸优先 -> 相近英寸优先 -> 胶囊共用性好
 * 2. 在每个优先级中，胎胚共用多的优先
 */
@Component
public class DefaultMachineMatchStrategy implements MachineMatchStrategy {

    private static final Logger logger = LoggerFactory.getLogger(DefaultMachineMatchStrategy.class);
    private static final String STRATEGY_TYPE = "DEFAULT";

    @Override
    public List<ScheduleContext.MachineInfo> matchMachines(
            ScheduleContext context, String skuCode, String mouldCode) {

        List<ScheduleContext.MachineInfo> availableMachines = context.getAvailableMachines();
        if (availableMachines == null || availableMachines.isEmpty()) {
            return Collections.emptyList();
        }

        // 获取配置参数
        ScheduleContext.LhParams params = context.getLhParams();
        int tolerance = params != null ? params.getTailOffTolerance() : 20;

        // 过滤可用机台（状态为NORMAL或AVAILABLE）
        List<ScheduleContext.MachineInfo> validMachines = availableMachines.stream()
            .filter(m -> "NORMAL".equals(m.getStatus()) || "AVAILABLE".equals(m.getStatus()))
            .collect(Collectors.toList());

        // 计算每个机台的匹配得分
        List<MachineScore> scoredMachines = validMachines.stream()
            .map(machine -> {
                int score = calculateMatchScore(machine, context, skuCode, new Date());
                return new MachineScore(machine, score);
            })
            .sorted((a, b) -> b.score - a.score) // 降序排列
            .collect(Collectors.toList());

        // 返回得分最高的机台列表
        return scoredMachines.stream()
            .map(ms -> ms.machine)
            .collect(Collectors.toList());
    }

    @Override
    public int calculateMatchScore(ScheduleContext.MachineInfo machine,
                                    ScheduleContext context,
                                    String skuCode,
                                    Date targetTailTime) {

        int score = 0;

        // 基础分数
        score += 100;

        // 检查是否为定点机台
        List<String> allowedSpecs = machine.getAllowedSpecs();
        if (allowedSpecs != null && allowedSpecs.contains(skuCode)) {
            score += 50;
        }

        // 检查是否有限制
        List<String> restrictedSpecs = machine.getRestrictedSpecs();
        if (restrictedSpecs != null && restrictedSpecs.contains(skuCode)) {
            score -= 100;
        }

        // 检查胶囊使用次数（使用次数少的优先）
        Map<String, Integer> capsuleUsage = context.getCapsuleUsageCount();
        if (capsuleUsage != null) {
            Integer usage = capsuleUsage.get(machine.getMachineCode());
            if (usage != null) {
                // 使用次数越少，分数越高
                score += Math.max(0, 50 - usage / 10);
            }
        }

        // TODO: 计算胎胚共用性得分
        // 如果机台上正在生产的SKU与当前SKU使用相同的胎胚，增加分数

        logger.debug("机台 {} 匹配SKU {} 得分: {}", machine.getMachineCode(), skuCode, score);

        return score;
    }

    @Override
    public String getStrategyType() {
        return STRATEGY_TYPE;
    }

    /**
     * 机台得分内部类
     */
    private static class MachineScore {
        ScheduleContext.MachineInfo machine;
        int score;

        MachineScore(ScheduleContext.MachineInfo machine, int score) {
            this.machine = machine;
            this.score = score;
        }
    }
}