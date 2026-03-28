package com.zlt.aps.lh.chain.validation.impl;

import com.zlt.aps.lh.chain.validation.DataValidator;
import com.zlt.aps.lh.engine.context.ScheduleContext;
import org.springframework.stereotype.Component;

/**
 * 模具可用性校验器
 * 责任链节点：校验SKU与模具关系
 */
@Component
public class MouldValidator implements DataValidator {

    @Override
    public ValidationResult validate(ScheduleContext context) {
        // 检查SKU与模具关系映射是否为空
        if (context.getSkuMouldMapping() == null || context.getSkuMouldMapping().isEmpty()) {
            return ValidationResult.fail(getValidatorName(), "SKU与模具关系映射为空");
        }

        // 检查月度计划中的SKU是否有模具配置
        if (context.getMonthPlanItems() != null) {
            for (ScheduleContext.MonthPlanItem item : context.getMonthPlanItems()) {
                String materialCode = item.getMaterialCode();
                if (materialCode != null) {
                    var mouldList = context.getSkuMouldMapping().get(materialCode);
                    if (mouldList == null || mouldList.isEmpty()) {
                        return ValidationResult.fail(getValidatorName(),
                            "物料" + materialCode + "没有配置模具");
                    }
                }
            }
        }

        return ValidationResult.pass();
    }

    @Override
    public String getValidatorName() {
        return "模具可用性校验器";
    }

    @Override
    public int getOrder() {
        return 30;
    }
}