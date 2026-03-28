package com.zlt.aps.lh.strategy.balance;

import com.zlt.aps.lh.engine.context.ScheduleContext;

import java.util.List;

/**
 * 首检均衡处理策略接口
 * 策略模式：将首检任务均衡分配到早班和中班
 *
 * 规则说明：
 * 1. 换模、喷砂清洗、机台保养、机台维修后都需要首检
 * 2. 干冰清洗不需要首检
 * 3. 均衡早班和中班的首检次数
 * 4. 中班14:00-20:00可安排首检
 */
public interface FirstCheckBalanceStrategy {

    /**
     * 执行首检均衡分配
     *
     * @param firstCheckTasks 需要首检的任务列表
     * @param context 排程上下文
     * @return 分配结果 - 班次到任务列表的映射
     */
    java.util.Map<Integer, List<FirstCheckTask>> balanceFirstCheck(
            List<FirstCheckTask> firstCheckTasks,
            ScheduleContext context);

    /**
     * 获取早班首检次数
     *
     * @param context 排程上下文
     * @return 早班首检次数
     */
    int getMorningFirstCheckCount(ScheduleContext context);

    /**
     * 获取中班首检次数
     *
     * @param context 排程上下文
     * @return 中班首检次数
     */
    int getAfternoonFirstCheckCount(ScheduleContext context);

    /**
     * 策略类型
     *
     * @return 策略类型
     */
    String getStrategyType();

    /**
     * 首检任务定义
     */
    class FirstCheckTask {
        /**
         * 任务ID
         */
        private String taskId;

        /**
         * 机台编码
         */
        private String machineCode;

        /**
         * SKU编码
         */
        private String materialCode;

        /**
         * 首检类型
         */
        private String firstCheckType;

        /**
         * 计划时间
         */
        private java.util.Date planTime;

        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }
        public String getMachineCode() { return machineCode; }
        public void setMachineCode(String machineCode) { this.machineCode = machineCode; }
        public String getMaterialCode() { return materialCode; }
        public void setMaterialCode(String materialCode) { this.materialCode = materialCode; }
        public String getFirstCheckType() { return firstCheckType; }
        public void setFirstCheckType(String firstCheckType) { this.firstCheckType = firstCheckType; }
        public java.util.Date getPlanTime() { return planTime; }
        public void setPlanTime(java.util.Date planTime) { this.planTime = planTime; }
    }
}