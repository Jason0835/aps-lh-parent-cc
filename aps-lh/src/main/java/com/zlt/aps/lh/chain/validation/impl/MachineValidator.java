package com.zlt.aps.lh.chain.validation.impl;

import com.zlt.aps.lh.chain.validation.DataValidator;
import com.zlt.aps.lh.engine.context.ScheduleContext;
import org.springframework.stereotype.Component;

/**
 * 机台状态校验器
 * 责任链节点：校验硫化机台数据
 */
@Component
public class MachineValidator implements DataValidator {

    @Override
    public ValidationResult validate(ScheduleContext context) {
        // 检查机台列表是否为空
        if (context.getAvailableMachines() == null || context.getAvailableMachines().isEmpty()) {
            return ValidationResult.fail(getValidatorName(), "可用硫化机台列表为空");
        }

        // 检查机台必要字段
        for (ScheduleContext.MachineInfo machine : context.getAvailableMachines()) {
            if (machine.getMachineCode() == null || machine.getMachineCode().isEmpty()) {
                return ValidationResult.fail(getValidatorName(), "机台编码不能为空");
            }
            if (machine.getStatus() == null || machine.getStatus().isEmpty()) {
                return ValidationResult.fail(getValidatorName(),
                    "机台" + machine.getMachineCode() + "状态不能为空");
            }
            // 检查机台状态是否为可用
            if (!"NORMAL".equals(machine.getStatus()) && !"AVAILABLE".equals(machine.getStatus())) {
                return ValidationResult.fail(getValidatorName(),
                    "机台" + machine.getMachineCode() + "状态不可用：" + machine.getStatus());
            }
        }

        return ValidationResult.pass();
    }

    @Override
    public String getValidatorName() {
        return "机台状态校验器";
    }

    @Override
    public int getOrder() {
        return 20;
    }
}