package com.zlt.aps.lh.chain.validation;

import com.zlt.aps.lh.engine.context.ScheduleContext;

/**
 * 校验链接口
 * 责任链模式：定义数据校验链的统一接口
 *
 * 校验项包括：
 * - 月计划校验
 * - 机台状态校验
 * - 模具可用性校验
 * - 日历配置校验
 * - 产能数据校验
 */
public interface ValidationChain {

    /**
     * 执行校验
     *
     * @param context 排程上下文
     * @return 校验结果
     */
    boolean validate(ScheduleContext context);

    /**
     * 添加校验器到链尾
     *
     * @param validator 校验器
     * @return 校验链
     */
    ValidationChain addValidator(DataValidator validator);

    /**
     * 校验器数量
     *
     * @return 校验器数量
     */
    int size();
}