package com.zlt.aps.lh.engine.context;

import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 排程上下文
 * 承载排程所需的全部输入数据和中间状态
 */
@Data
public class ScheduleContext {

    /**
     * 排程日期
     */
    private Date scheduleDate;

    /**
     * 排程类型：T+1日调整、T+2日生成
     */
    private String scheduleType;

    /**
     * 分厂编号
     */
    private String factoryCode;

    /**
     * 月度生产计划
     */
    private List<MonthPlanItem> monthPlanItems;

    /**
     * 可用硫化机台列表
     */
    private List<MachineInfo> availableMachines;

    /**
     * SKU与模具关系映射
     */
    private Map<String, List<String>> skuMouldMapping;

    /**
     * SKU日硫化产能
     */
    private Map<String, SkuCapacity> skuCapacityMap;

    /**
     * 工作日历
     */
    private List<WorkCalendar> workCalendars;

    /**
     * 设备计划停机
     */
    private List<DevicePlanShut> devicePlanShuts;

    /**
     * 模具清洗计划
     */
    private List<CleaningPlan> cleaningPlans;

    /**
     * 硫化机胶囊使用次数
     */
    private Map<String, Integer> capsuleUsageCount;

    /**
     * 前日MES硫化在机信息（用于判断续作）
     */
    private List<MachineOnlineInfo> previousDayOnlineInfos;

    /**
     * 硫化参数配置
     */
    private LhParams lhParams;

    /**
     * 胎胚库存映射
     */
    private Map<String, Integer> embryoStockMap;

    /**
     * 班次换模次数统计
     */
    private Map<Integer, Integer> shiftMouldChangeCount;

    /**
     * 班次首检次数统计
     */
    private Map<Integer, Integer> shiftFirstCheckCount;

    /**
     * 排产SKU列表（带属性标记）
     */
    private List<SkuScheduleItem> skuScheduleItems;

    /**
     * 月底计划余量
     */
    private Map<String, Integer> monthSurplusMap;

    // ==================== 内部类定义 ====================

    @Data
    public static class MonthPlanItem {
        private String materialCode;
        private String materialDesc;
        private String specCode;
        private String embryoCode;
        private String structureName;
        private Integer monthlyPlanQty;
        private Integer completedQty;
        private Integer surplusQty;
        private String supplyPriority;
        private Date deliveryLockDate;
    }

    @Data
    public static class MachineInfo {
        private String machineCode;
        private String machineName;
        private Integer mouldCount;
        private String status;
        private List<String> allowedSpecs;
        private List<String> restrictedSpecs;
    }

    @Data
    public static class SkuCapacity {
        private String materialCode;
        private Integer lhTime;
        private Integer shiftCapacity;
        private Integer dailyCapacity;
    }

    @Data
    public static class WorkCalendar {
        private Date workDate;
        private Integer shiftClass;
        private String workStatus;
    }

    @Data
    public static class DevicePlanShut {
        private String machineCode;
        private Date planStartTime;
        private Date planEndTime;
        private String shutType;
    }

    @Data
    public static class CleaningPlan {
        private String mouldNo;
        private String cleaningType;
        private Date planDate;
        private Integer duration;
    }

    @Data
    public static class MachineOnlineInfo {
        private String machineCode;
        private String materialCode;
        private Date onlineDate;
        private Integer onlineQty;
    }

    @Data
    public static class LhParams {
        /**
         * 换模时间（含预热）- 小时
         */
        private Integer mouldChangePreheatTime = 4;

        /**
         * 其他时间（首检+等待交替）- 小时
         */
        private Integer otherTime = 4;

        /**
         * 首检时间 - 小时
         */
        private Integer firstCheckTime = 1;

        /**
         * 成型首检时间 - 小时
         */
        private Integer formingFirstCheckTime = 8;

        /**
         * 换模次数限制（每天）
         */
        private Integer dailyMouldChangeLimit = 15;

        /**
         * 早班换模次数限制
         */
        private Integer morningMouldChangeLimit = 8;

        /**
         * 中班换模次数限制
         */
        private Integer afternoonMouldChangeLimit = 7;

        /**
         * 干冰清洗能力（每天）
         */
        private Integer dryIceCleaningCapacity = 3;

        /**
         * 喷砂清洗能力（每天）
         */
        private Integer sandBlastingCapacity = 1;

        /**
         * 收尾判定天数
         */
        private Integer tailOffDays = 3;

        /**
         * 模具清洗预警提前天数
         */
        private Integer cleaningWarningDays = 7;

        /**
         * 设备停机换机阈值（小时）
         */
        private Integer machineChangeThreshold = 24;

        /**
         * 收尾时间容差（分钟）
         */
        private Integer tailOffTolerance = 20;
    }

    @Data
    public static class SkuScheduleItem {
        private String materialCode;
        private String materialDesc;
        private String specCode;
        private String structureName;
        private Integer totalPlanQty;
        private Integer scheduledQty;
        private Integer surplusQty;
        /**
         * SKU类型：CONTINUE-续作，NEW-新增
         */
        private String skuType;
        /**
         * 生产类型：TAIL_OFF-收尾，NORMAL-常规
         */
        private String productionType;
        /**
         * 供应链优先级
         */
        private String supplyPriority;
        /**
         * 是否有发货锁定
         */
        private Boolean hasDeliveryLock;
        /**
         * 延误上机天数
         */
        private Integer delayDays;
        /**
         * 对应机台
         */
        private String machineCode;
    }
}