package com.zlt.aps.lh.chain.validation;

import com.zlt.aps.lh.engine.context.ScheduleContext;

/**
 * 数据校验器接口
 * 责任链模式：定义单个校验器的接口
 */
public interface DataValidator {

    /**
     * 执行校验
     *
     * @param context 排程上下文
     * @return 校验结果
     */
    ValidationResult validate(ScheduleContext context);

    /**
     * 获取校验器名称
     *
     * @return 校验器名称
     */
    String getValidatorName();

    /**
     * 获取校验器顺序
     *
     * @return 顺序（越小越先执行）
     */
    default int getOrder() {
        return 100;
    }

    /**
     * 校验结果
     */
    class ValidationResult {
        private boolean passed;
        private String errorMessage;
        private String validatorName;

        public static ValidationResult pass() {
            ValidationResult result = new ValidationResult();
            result.setPassed(true);
            return result;
        }

        public static ValidationResult fail(String validatorName, String errorMessage) {
            ValidationResult result = new ValidationResult();
            result.setPassed(false);
            result.setValidatorName(validatorName);
            result.setErrorMessage(errorMessage);
            return result;
        }

        public boolean isPassed() { return passed; }
        public void setPassed(boolean passed) { this.passed = passed; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        public String getValidatorName() { return validatorName; }
        public void setValidatorName(String validatorName) { this.validatorName = validatorName; }
    }
}