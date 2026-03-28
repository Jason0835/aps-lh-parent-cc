package com.zlt.aps.lh.engine.template;

import com.zlt.aps.lh.chain.validation.ValidationChain;
import com.zlt.aps.lh.engine.context.ScheduleContext;
import com.zlt.aps.lh.engine.context.ScheduleResult;
import com.zlt.aps.lh.observer.ScheduleObserver;
import com.zlt.aps.lh.observer.ScheduleSubject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * 硫化排程模板类
 * 模板方法模式：定义排程的标准流程框架，子类可以实现特定步骤
 *
 * 流程步骤：
 * 1. S4.1 前置校验与数据清理
 * 2. S4.2 基础数据初始化
 * 3. S4.3 排程调整与SKU归集
 * 4. S4.4 续作规格排产
 * 5. S4.5 新增规格排产
 * 6. S4.6 结果校验与发布保存
 */
public abstract class AbstractSchedulingTemplate implements ScheduleSubject {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 观察者列表
     */
    private final List<ScheduleObserver> observers = new ArrayList<>();

    /**
     * 校验链
     */
    protected ValidationChain validationChain;

    /**
     * 执行排程
     * 模板方法：定义完整的排程流程
     *
     * @param context 排程上下文
     * @return 排程结果
     */
    public ScheduleResult execute(ScheduleContext context) {
        long startTime = System.currentTimeMillis();
        ScheduleResult result = new ScheduleResult();

        try {
            logger.info("开始硫化排程，日期：{}", context.getScheduleDate());

            // ========== 步骤1: 前置校验与数据清理 ==========
            if (!preValidation(context)) {
                result.setSuccess(false);
                result.setErrorMessage("前置校验未通过");
                return result;
            }

            // ========== 步骤2: 基础数据初始化 ==========
            initializeData(context);

            // ========== 步骤3: 数据校验链 ==========
            if (!runValidationChain(context)) {
                result.setSuccess(false);
                result.setErrorMessage("数据校验未通过");
                return result;
            }

            // ========== 步骤4: 排程调整与SKU归集 ==========
            adjustAndGroupSku(context);

            // ========== 步骤5: 续作规格排产 ==========
            scheduleContinueItems(context, result);

            // ========== 步骤6: 新增规格排产 ==========
            scheduleNewItems(context, result);

            // ========== 步骤7: 结果校验与发布保存 ==========
            validateAndSave(context, result);

            result.setSuccess(true);
            result.setDuration(System.currentTimeMillis() - startTime);

            // 通知观察者排程完成
            notifyObservers(result);

            logger.info("硫化排程完成，耗时：{}ms", result.getDuration());

        } catch (Exception e) {
            logger.error("硫化排程异常", e);
            result.setSuccess(false);
            result.setErrorMessage("排程异常: " + e.getMessage());
        }

        return result;
    }

    /**
     * 前置校验与数据清理
     * 子类可以重写此方法实现特定的前置校验逻辑
     *
     * @param context 排程上下文
     * @return 是否通过校验
     */
    protected boolean preValidation(ScheduleContext context) {
        logger.debug("执行前置校验与数据清理");
        // 检查排程日期
        if (context.getScheduleDate() == null) {
            logger.error("排程日期不能为空");
            return false;
        }
        // 检查分厂编号
        if (context.getFactoryCode() == null || context.getFactoryCode().isEmpty()) {
            logger.error("分厂编号不能为空");
            return false;
        }
        return true;
    }

    /**
     * 基础数据初始化
     * 子类必须实现此方法，加载排程所需的基础数据
     *
     * @param context 排程上下文
     */
    protected abstract void initializeData(ScheduleContext context);

    /**
     * 执行数据校验链
     *
     * @param context 排程上下文
     * @return 校验是否通过
     */
    protected boolean runValidationChain(ScheduleContext context) {
        if (validationChain != null) {
            return validationChain.validate(context);
        }
        return true;
    }

    /**
     * 排程调整与SKU归集
     * 子类可以重写此方法实现特定的调整逻辑
     *
     * @param context 排程上下文
     */
    protected abstract void adjustAndGroupSku(ScheduleContext context);

    /**
     * 续作规格排产
     * 子类必须实现此方法
     *
     * @param context 排程上下文
     * @param result 排程结果
     */
    protected abstract void scheduleContinueItems(ScheduleContext context, ScheduleResult result);

    /**
     * 新增规格排产
     * 子类必须实现此方法
     *
     * @param context 排程上下文
     * @param result 排程结果
     */
    protected abstract void scheduleNewItems(ScheduleContext context, ScheduleResult result);

    /**
     * 结果校验与发布保存
     * 子类必须实现此方法
     *
     * @param context 排程上下文
     * @param result 排程结果
     */
    protected abstract void validateAndSave(ScheduleContext context, ScheduleResult result);

    // ==================== 观察者模式实现 ====================

    @Override
    public void attachObserver(ScheduleObserver observer) {
        observers.add(observer);
    }

    @Override
    public void detachObserver(ScheduleObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(ScheduleResult result) {
        for (ScheduleObserver observer : observers) {
            try {
                observer.onScheduleComplete(result);
            } catch (Exception e) {
                logger.error("通知观察者异常: {}", observer.getClass().getSimpleName(), e);
            }
        }
    }

    /**
     * 设置校验链
     *
     * @param validationChain 校验链
     */
    public void setValidationChain(ValidationChain validationChain) {
        this.validationChain = validationChain;
    }
}