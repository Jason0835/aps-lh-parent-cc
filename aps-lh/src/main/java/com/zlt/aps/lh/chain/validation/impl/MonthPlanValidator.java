package com.zlt.aps.lh.chain.validation.impl;

import com.zlt.aps.lh.chain.validation.DataValidator;
import com.zlt.aps.lh.engine.context.ScheduleContext;
import org.springframework.stereotype.Component;

/**
 * 月计划校验器
 * 责任链节点：校验月度生产计划数据
 */
@Component
public class MonthPlanValidator implements DataValidator {

    @Override
    public ValidationResult validate(ScheduleContext context) {
        // 检查月度计划是否为空
        if (context.getMonthPlanItems() == null || context.getMonthPlanItems().isEmpty()) {
            return ValidationResult.fail(getValidatorName(), "月度生产计划为空");
        }

        // 检查计划项的必要字段
        for (ScheduleContext.MonthPlanItem item : context.getMonthPlanItems()) {
            if (item.getMaterialCode() == null || item.getMaterialCode().isEmpty()) {
                return ValidationResult.fail(getValidatorName(), "物料编码不能为空");
            }
            if (item.getMonthlyPlanQty() == null || item.getMonthlyPlanQty() <= 0) {
                return ValidationResult.fail(getValidatorName(),
                    "物料" + item.getMaterialCode() + "的月计划量必须大于0");
            }
        }

        return ValidationResult.pass();
    }

    @Override
    public String getValidatorName() {
        return "月计划校验器";
    }

    @Override
    public int getOrder() {
        return 10; // 最先执行
    }
}