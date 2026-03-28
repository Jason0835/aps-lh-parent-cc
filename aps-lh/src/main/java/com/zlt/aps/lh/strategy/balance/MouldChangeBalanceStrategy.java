package com.zlt.aps.lh.strategy.balance;

import com.zlt.aps.lh.engine.context.ScheduleContext;

import java.util.List;

/**
 * 换模均衡处理策略接口
 * 策略模式：控制每日换模次数，均衡早班/中班换模分布
 *
 * 约束条件：
 * - 每日换模总次数 ≤ 15台（可配置）
 * - 早班换模次数 ≤ 8台
 * - 中班换模次数 ≤ 7台
 * - 夜班不允许换模（20:00-次日6:00不换模）
 */
public interface MouldChangeBalanceStrategy {

    /**
     * 执行换模均衡分配
     *
     * @param mouldChangeTasks 需要换模的任务列表
     * @param context 排程上下文
     * @return 分配结果 - 班次到任务列表的映射
     */
    java.util.Map<Integer, List<MouldChangeTask>> balanceMouldChange(
            List<MouldChangeTask> mouldChangeTasks,
            ScheduleContext context);

    /**
     * 校验是否超过换模次数限制
     *
     * @param shiftClass 班次（1-早班，2-中班）
     * @param context 排程上下文
     * @return 是否可以换模
     */
    boolean canMouldChange(int shiftClass, ScheduleContext context);

    /**
     * 获取当前班次已用换模次数
     *
     * @param shiftClass 班次
     * @param context 排程上下文
     * @return 已用换模次数
     */
    int getUsedMouldChangeCount(int shiftClass, ScheduleContext context);

    /**
     * 获取建议分配的班次
     *
     * @param context 排程上下文
     * @return 建议分配的班次
     */
    int getSuggestedShiftClass(ScheduleContext context);

    /**
     * 策略类型
     *
     * @return 策略类型
     */
    String getStrategyType();

    /**
     * 换模任务定义
     */
    class MouldChangeTask {
        /**
         * 任务ID
         */
        private String taskId;

        /**
         * 机台编码
         */
        private String machineCode;

        /**
         * 前规格物料编码
         */
        private String beforeMaterialCode;

        /**
         * 后规格物料编码
         */
        private String afterMaterialCode;

        /**
         * 换模类型
         */
        private String mouldChangeType;

        /**
         * 预估换模时间（分钟）
         */
        private Integer estimatedTime;

        /**
         * 目标上机时间
         */
        private java.util.Date targetTime;

        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }
        public String getMachineCode() { return machineCode; }
        public void setMachineCode(String machineCode) { this.machineCode = machineCode; }
        public String getBeforeMaterialCode() { return beforeMaterialCode; }
        public void setBeforeMaterialCode(String beforeMaterialCode) { this.beforeMaterialCode = beforeMaterialCode; }
        public String getAfterMaterialCode() { return afterMaterialCode; }
        public void setAfterMaterialCode(String afterMaterialCode) { this.afterMaterialCode = afterMaterialCode; }
        public String getMouldChangeType() { return mouldChangeType; }
        public void setMouldChangeType(String mouldChangeType) { this.mouldChangeType = mouldChangeType; }
        public Integer getEstimatedTime() { return estimatedTime; }
        public void setEstimatedTime(Integer estimatedTime) { this.estimatedTime = estimatedTime; }
        public java.util.Date getTargetTime() { return targetTime; }
        public void setTargetTime(java.util.Date targetTime) { this.targetTime = targetTime; }
    }
}