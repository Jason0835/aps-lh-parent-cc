package com.zlt.aps.lh.decorator;

import com.zlt.aps.lh.engine.context.ScheduleContext;
import com.zlt.aps.lh.engine.context.ScheduleResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 排程日志记录装饰器
 * 装饰器模式：为排程过程添加详细日志记录
 *
 * 使用场景：
 * - 记录排程每个阶段的开始和结束时间
 * - 记录关键决策点的详细信息
 * - 记录异常堆栈和性能指标
 */
public class ScheduleLoggingDecorator {

    private static final Logger logger = LoggerFactory.getLogger(ScheduleLoggingDecorator.class);

    /**
     * 记录排程开始
     *
     * @param context 排程上下文
     */
    public void logScheduleStart(ScheduleContext context) {
        logger.info("========== 硫化排程开始 ==========");
        logger.info("排程日期: {}", context.getScheduleDate());
        logger.info("分厂编号: {}", context.getFactoryCode());
        logger.info("月度计划SKU数量: {}",
            context.getMonthPlanItems() != null ? context.getMonthPlanItems().size() : 0);
        logger.info("可用机台数量: {}",
            context.getAvailableMachines() != null ? context.getAvailableMachines().size() : 0);
    }

    /**
     * 记录数据初始化
     *
     * @param context 排程上下文
     */
    public void logDataInitialization(ScheduleContext context) {
        logger.info("---------- 数据初始化 ----------");
        logger.info("工作日历配置: {} 条",
            context.getWorkCalendars() != null ? context.getWorkCalendars().size() : 0);
        logger.info("SKU产能配置: {} 条",
            context.getSkuCapacityMap() != null ? context.getSkuCapacityMap().size() : 0);
        logger.info("设备停机计划: {} 条",
            context.getDevicePlanShuts() != null ? context.getDevicePlanShuts().size() : 0);
        logger.info("模具清洗计划: {} 条",
            context.getCleaningPlans() != null ? context.getCleaningPlans().size() : 0);
    }

    /**
     * 记录SKU归集结果
     *
     * @param context 排程上下文
     */
    public void logSkuGrouping(ScheduleContext context) {
        logger.info("---------- SKU归集结果 ----------");
        if (context.getSkuScheduleItems() != null) {
            long continueCount = context.getSkuScheduleItems().stream()
                .filter(item -> "CONTINUE".equals(item.getSkuType()))
                .count();
            long newCount = context.getSkuScheduleItems().stream()
                .filter(item -> "NEW".equals(item.getSkuType()))
                .count();
            long tailOffCount = context.getSkuScheduleItems().stream()
                .filter(item -> "TAIL_OFF".equals(item.getProductionType()))
                .count();

            logger.info("续作SKU: {} 个", continueCount);
            logger.info("新增SKU: {} 个", newCount);
            logger.info("收尾SKU: {} 个", tailOffCount);
        }
    }

    /**
     * 记录续作排产结果
     *
     * @param result 排程结果
     */
    public void logContinueScheduleResult(ScheduleResult result) {
        logger.info("---------- 续作排产完成 ----------");
        logger.info("续作排产数量: {}", result.getScheduleResultItems().size());
    }

    /**
     * 记录新增排产结果
     *
     * @param result 排程结果
     */
    public void logNewScheduleResult(ScheduleResult result) {
        logger.info("---------- 新增排产完成 ----------");
        logger.info("总排产数量: {}", result.getScheduleResultItems().size());
        logger.info("未排产数量: {}", result.getUnscheduledItems().size());

        if (!result.getUnscheduledItems().isEmpty()) {
            logger.warn("未排产SKU列表:");
            result.getUnscheduledItems().forEach(item ->
                logger.warn("  - {}: {} (原因: {})",
                    item.getMaterialCode(), item.getMaterialDesc(), item.getUnscheduledReason()));
        }
    }

    /**
     * 记录模具交替计划
     *
     * @param result 排程结果
     */
    public void logMouldChangePlan(ScheduleResult result) {
        logger.info("---------- 模具交替计划 ----------");
        logger.info("模具交替计划数量: {}", result.getMouldChangePlans().size());
    }

    /**
     * 记录排程完成
     *
     * @param result 排程结果
     */
    public void logScheduleComplete(ScheduleResult result) {
        logger.info("========== 硫化排程完成 ==========");
        logger.info("排程结果: {}", result.isSuccess() ? "成功" : "失败");
        if (result.isSuccess()) {
            logger.info("排产SKU数: {}", result.getScheduleResultItems().size());
            logger.info("未排产SKU数: {}", result.getUnscheduledItems().size());
            logger.info("模具交替计划数: {}", result.getMouldChangePlans().size());
            logger.info("批次号: {}", result.getBatchNo());
        } else {
            logger.error("失败原因: {}", result.getErrorMessage());
        }
        logger.info("排程耗时: {} ms", result.getDuration());
    }

    /**
     * 记录阶段开始
     *
     * @param phaseName 阶段名称
     */
    public void logPhaseStart(String phaseName) {
        logger.info(">>>>>> 阶段开始: {}", phaseName);
    }

    /**
     * 记录阶段结束
     *
     * @param phaseName 阶段名称
     * @param success 是否成功
     */
    public void logPhaseEnd(String phaseName, boolean success) {
        if (success) {
            logger.info("<<<<<< 阶段完成: {}", phaseName);
        } else {
            logger.error("<<<<<< 阶段失败: {}", phaseName);
        }
    }

    /**
     * 记录详细决策信息
     *
     * @param message 决策信息
     */
    public void logDecision(String message) {
        logger.debug("决策: {}", message);
    }

    /**
     * 记录性能指标
     *
     * @param operation 操作名称
     * @param duration 耗时（毫秒）
     */
    public void logPerformance(String operation, long duration) {
        logger.info("性能指标 - {}: {} ms", operation, duration);
    }
}