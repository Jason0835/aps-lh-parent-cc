package com.zlt.aps.lh.engine.context;

import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 排程结果
 * 承载排程执行后的结果数据
 */
@Data
public class ScheduleResult {

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 硫化排程结果列表
     */
    private List<ScheduleResultItem> scheduleResultItems = new ArrayList<>();

    /**
     * 未排产SKU列表
     */
    private List<UnscheduledItem> unscheduledItems = new ArrayList<>();

    /**
     * 模具交替计划列表
     */
    private List<MouldChangePlanItem> mouldChangePlans = new ArrayList<>();

    /**
     * 排程耗时（毫秒）
     */
    private Long duration;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 班次换模次数统计
     * key: 班次（1-早班，2-中班，3-夜班）
     * value: 换模次数
     */
    private Map<Integer, Integer> mouldChangeCount = new HashMap<>();

    /**
     * 成功排产的SKU数量
     */
    private Integer scheduledSkuCount = 0;

    /**
     * 未排产的SKU数量
     */
    private Integer unscheduledSkuCount = 0;

    /**
     * 总计划量
     */
    private Integer totalPlanQty = 0;

    /**
     * 已分配计划量
     */
    private Integer allocatedPlanQty = 0;

    /**
     * 添加排程结果项
     */
    public void addScheduleResultItem(ScheduleResultItem item) {
        this.scheduleResultItems.add(item);
    }

    /**
     * 添加未排产项
     */
    public void addUnscheduledItem(UnscheduledItem item) {
        this.unscheduledItems.add(item);
    }

    /**
     * 添加模具交替计划
     */
    public void addMouldChangePlan(MouldChangePlanItem item) {
        this.mouldChangePlans.add(item);
    }

    // ==================== 内部类定义 ====================

    @Data
    public static class ScheduleResultItem {
        /**
         * 硫化机台编号
         */
        private String lhMachineCode;

        /**
         * 硫化机台名称
         */
        private String lhMachineName;

        /**
         * 物料编号
         */
        private String materialCode;

        /**
         * 规格代码
         */
        private String specCode;

        /**
         * 产品结构
         */
        private String structureName;

        /**
         * 物料描述
         */
        private String materialDesc;

        /**
         * 胎胚代码
         */
        private String embryoCode;

        /**
         * 左右模
         */
        private String leftRightMould;

        /**
         * 硫化时长（秒）
         */
        private Integer lhTime;

        /**
         * 排程日期
         */
        private java.util.Date scheduleDate;

        /**
         * 生产状态
         */
        private String productionStatus;

        /**
         * 1班计划量
         */
        private Integer class1PlanQty;

        /**
         * 1班计划开始时间
         */
        private java.util.Date class1StartTime;

        /**
         * 1班计划结束时间
         */
        private java.util.Date class1EndTime;

        /**
         * 2班计划量
         */
        private Integer class2PlanQty;

        /**
         * 2班计划开始时间
         */
        private java.util.Date class2StartTime;

        /**
         * 2班计划结束时间
         */
        private java.util.Date class2EndTime;

        /**
         * 3班计划量
         */
        private Integer class3PlanQty;

        /**
         * 3班计划开始时间
         */
        private java.util.Date class3StartTime;

        /**
         * 3班计划结束时间
         */
        private java.util.Date class3EndTime;

        /**
         * 规格结束时间
         */
        private java.util.Date specEndTime;

        /**
         * 胎胚库存
         */
        private Integer embryoStock;

        /**
         * 备注
         */
        private String remark;
    }

    @Data
    public static class UnscheduledItem {
        private String materialCode;
        private String materialDesc;
        private String unscheduledReason;
        private Integer unscheduledQty;
    }

    @Data
    public static class MouldChangePlanItem {
        private String machineCode;
        private String planDate;
        private Integer shiftClass;
        private String beforeMaterialCode;
        private String beforeMaterialDesc;
        private String afterMaterialCode;
        private String afterMaterialDesc;
        private String mouldChangeType;
        private String mouldNo;
        private Integer planSequence;
    }
}