package com.zlt.aps.lh.chain.validation;

import com.zlt.aps.lh.engine.context.ScheduleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 默认校验链实现
 * 责任链模式：逐个执行校验器，任一失败则终止
 */
public class DefaultValidationChain implements ValidationChain {

    private static final Logger logger = LoggerFactory.getLogger(DefaultValidationChain.class);

    /**
     * 校验器列表
     */
    private final List<DataValidator> validators = new ArrayList<>();

    @Override
    public boolean validate(ScheduleContext context) {
        // 按顺序排序
        validators.sort(Comparator.comparingInt(DataValidator::getOrder));

        logger.info("开始执行数据校验，校验器数量：{}", validators.size());

        for (DataValidator validator : validators) {
            try {
                DataValidator.ValidationResult result = validator.validate(context);
                if (!result.isPassed()) {
                    logger.error("数据校验失败，校验器：{}，原因：{}",
                        result.getValidatorName(), result.getErrorMessage());
                    return false;
                }
                logger.debug("校验器{}通过", validator.getValidatorName());
            } catch (Exception e) {
                logger.error("校验器{}执行异常：{}", validator.getValidatorName(), e.getMessage(), e);
                return false;
            }
        }

        logger.info("数据校验全部通过");
        return true;
    }

    @Override
    public ValidationChain addValidator(DataValidator validator) {
        validators.add(validator);
        return this;
    }

    @Override
    public int size() {
        return validators.size();
    }
}