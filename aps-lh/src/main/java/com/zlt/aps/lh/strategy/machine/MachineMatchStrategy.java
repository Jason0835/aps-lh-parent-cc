package com.zlt.aps.lh.strategy.machine;

import com.zlt.aps.lh.engine.context.ScheduleContext;

import java.util.List;

/**
 * 机台匹配策略接口
 * 策略模式：为新上机的SKU匹配最优的可用机台
 */
public interface MachineMatchStrategy {

    /**
     * 执行机台匹配
     *
     * @param context 排程上下文
     * @param skuCode SKU编码
     * @param mouldCode 模具编码
     * @return 匹配到的机台列表（按优先级排序）
     */
    List<ScheduleContext.MachineInfo> matchMachines(ScheduleContext context, String skuCode, String mouldCode);

    /**
     * 计算机台匹配得分
     *
     * @param machine 机台信息
     * @param context 排程上下文
     * @param skuCode SKU编码
     * @param targetTailTime 目标收尾时间
     * @return 匹配得分（越高越优先）
     */
    int calculateMatchScore(ScheduleContext.MachineInfo machine, ScheduleContext context,
                           String skuCode, java.util.Date targetTailTime);

    /**
     * 策略标识
     *
     * @return 策略类型
     */
    String getStrategyType();
}