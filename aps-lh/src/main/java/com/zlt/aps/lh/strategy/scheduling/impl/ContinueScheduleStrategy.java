package com.zlt.aps.lh.strategy.scheduling.impl;

import com.zlt.aps.lh.engine.context.ScheduleContext;
import com.zlt.aps.lh.engine.context.ScheduleResult;
import com.zlt.aps.lh.strategy.scheduling.SchedulingStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 续作规格排产策略
 * 策略模式实现：处理前日延续的生产任务
 *
 * 排产逻辑：
 * 1. 匹配前日MES在机信息，确定续作SKU
 * 2. 续作收尾判定：确认SKU是否为收尾状态
 * 3. 班次计划量分配：按T日早班->中班->T+1日夜班->早班->中班->T+2日夜班->早班->中班顺序分配产能
 * 4. 胎胚库存调整：根据库存上限调整计划量
 * 5. 降模排产：让胶囊使用次数少的机台下机
 */
@Component
public class ContinueScheduleStrategy implements SchedulingStrategy {

    private static final Logger logger = LoggerFactory.getLogger(ContinueScheduleStrategy.class);

    private static final String STRATEGY_TYPE = "CONTINUE";

    /**
     * 班次时间配置（小时）
     * 早班：6:00-14:00，时长8小时
     * 中班：14:00-22:00，时长8小时
     * 夜班：22:00-次日6:00，时长8小时
     */
    private static final int SHIFT_DURATION = 8;

    /**
     * 班次顺序定义：按照排产顺序
     * 1: T日早班, 2: T日中班, 3: T+1日夜班, 4: T+1日早班, 5: T+1日中班, 6: T+2日夜班, 7: T+2日早班, 8: T+2日中班
     */
    private static final int[][] SHIFT_SEQUENCE = {
        {0, 1}, // T日早班，日期偏移0，班次1
        {0, 2}, // T日中班，日期偏移0，班次2
        {1, 3}, // T+1日夜班，日期偏移1，班次3
        {1, 1}, // T+1日早班，日期偏移1，班次1
        {1, 2}, // T+1日中班，日期偏移1，班次2
        {2, 3}, // T+2日夜班，日期偏移2，班次3
        {2, 1}, // T+2日早班，日期偏移2，班次1
        {2, 2}  // T+2日中班，日期偏移2，班次2
    };

    @Override
    public ScheduleResult schedule(ScheduleContext context) {
        ScheduleResult result = new ScheduleResult();
        result.setSuccess(true);

        logger.info("开始执行续作规格排产，SKU数量: {}",
            context.getSkuScheduleItems() != null ? context.getSkuScheduleItems().size() : 0);

        long startTime = System.currentTimeMillis();

        try {
            // 0. 验证策略是否可用
            if (!validate(context)) {
                result.setSuccess(false);
                result.setErrorMessage("续作规格排产验证失败");
                return result;
            }

            // 1. 根据前日MES在机信息匹配续作SKU
            matchContinueSku(context);

            // 2. 对续作SKU进行班次计划量分配
            distributeShiftPlan(context, result);

            // 3. 调整胎胚库存
            adjustEmbryoStock(context, result);

            // 4. 记录换模次数（续作不涉及换模，但可能有降模）
            recordMouldChangeCount(result);

            result.setScheduledSkuCount(result.getScheduleResultItems().size());
            result.setTotalPlanQty(calculateTotalPlanQty(context));

        } catch (Exception e) {
            logger.error("续作规格排产异常", e);
            result.setSuccess(false);
            result.setErrorMessage("续作规格排产异常: " + e.getMessage());
        }

        result.setDuration(System.currentTimeMillis() - startTime);
        return result;
    }

    @Override
    public String getStrategyType() {
        return STRATEGY_TYPE;
    }

    @Override
    public boolean validate(ScheduleContext context) {
        // 验证是否有续作SKU
        if (context.getSkuScheduleItems() == null || context.getSkuScheduleItems().isEmpty()) {
            logger.info("无续作SKU需要排产");
            return true;
        }

        return true;
    }

    @Override
    public List<String> getSupportedStructures() {
        // 续作策略支持所有结构
        return Arrays.asList("*");
    }

    // ==================== 私有方法 ====================

    /**
     * 根据前日MES在机信息匹配续作SKU
     * 将context中的SKU与前日在机信息进行匹配
     */
    private void matchContinueSku(ScheduleContext context) {
        List<ScheduleContext.MachineOnlineInfo> previousOnlineInfos = context.getPreviousDayOnlineInfos();
        if (previousOnlineInfos == null || previousOnlineInfos.isEmpty()) {
            logger.warn("无前日MES在机信息，无法匹配续作SKU");
            return;
        }

        // 构建前日在机SKU映射
        Map<String, String> previousOnlineMap = new HashMap<>();
        for (ScheduleContext.MachineOnlineInfo info : previousOnlineInfos) {
            previousOnlineMap.put(info.getMaterialCode(), info.getMachineCode());
        }

        // 更新SKU的机台信息
        List<ScheduleContext.SkuScheduleItem> skuItems = context.getSkuScheduleItems();
        for (ScheduleContext.SkuScheduleItem item : skuItems) {
            if ("CONTINUE".equals(item.getSkuType())) {
                String machineCode = previousOnlineMap.get(item.getMaterialCode());
                item.setMachineCode(machineCode);
                logger.debug("续作SKU {} 匹配到机台 {}", item.getMaterialCode(), machineCode);
            }
        }
    }

    /**
     * 分配班次计划量
     * 对每个续作SKU，分配8个班次的计划量
     */
    private void distributeShiftPlan(ScheduleContext context, ScheduleResult result) {
        List<ScheduleContext.SkuScheduleItem> skuItems = context.getSkuScheduleItems();
        if (skuItems == null || skuItems.isEmpty()) {
            return;
        }

        // 获取硫化参数
        ScheduleContext.LhParams lhParams = context.getLhParams();
        if (lhParams == null) {
            lhParams = new ScheduleContext.LhParams();
        }

        // 处理每个续作SKU
        for (ScheduleContext.SkuScheduleItem skuItem : skuItems) {
            if (!"CONTINUE".equals(skuItem.getSkuType())) {
                continue;
            }

            // 计算硫化产能
            ScheduleContext.SkuCapacity capacity = getSkuCapacity(context, skuItem.getMaterialCode());
            if (capacity == null) {
                logger.warn("SKU {} 没有产能信息，跳过排产", skuItem.getMaterialCode());
                addUnscheduledItem(result, skuItem, "暂无产能信息");
                continue;
            }

            // 获取该SKU在前日分配的机台
            String machineCode = skuItem.getMachineCode();
            ScheduleContext.MachineInfo machineInfo = getMachineInfo(context, machineCode);

            // 计算剩余待排产量
            int surplusQty = skuItem.getSurplusQty() != null ? skuItem.getSurplusQty() : 0;
            if (surplusQty <= 0) {
                logger.debug("SKU {} 已无剩余量，跳过", skuItem.getMaterialCode());
                continue;
            }

            // 按班次顺序分配计划量
            distributeToShifts(context, result, skuItem, capacity, machineInfo, surplusQty);
        }
    }

    /**
     * 获取SKU的硫化产能
     */
    private ScheduleContext.SkuCapacity getSkuCapacity(ScheduleContext context, String materialCode) {
        if (context.getSkuCapacityMap() == null) {
            return null;
        }
        return context.getSkuCapacityMap().get(materialCode);
    }

    /**
     * 获取机台信息
     */
    private ScheduleContext.MachineInfo getMachineInfo(ScheduleContext context, String machineCode) {
        if (machineCode == null || context.getAvailableMachines() == null) {
            return null;
        }
        return context.getAvailableMachines().stream()
            .filter(m -> machineCode.equals(m.getMachineCode()))
            .findFirst()
            .orElse(null);
    }

    /**
     * 按班次顺序分配计划量
     */
    private void distributeToShifts(ScheduleContext context, ScheduleResult result,
                                     ScheduleContext.SkuScheduleItem skuItem,
                                     ScheduleContext.SkuCapacity capacity,
                                     ScheduleContext.MachineInfo machineInfo,
                                     int surplusQty) {
        Date scheduleDate = context.getScheduleDate();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        // 硫化时间（小时）
        int lhTime = capacity.getLhTime() != null ? capacity.getLhTime() : 60;
        // 班次产能 = (8小时 * 3600秒 / 硫化时间秒) * 模数
        int shiftCapacity = calculateShiftCapacity(lhTime, machineInfo);

        // 创建班次计划结果
        ScheduleResult.ScheduleResultItem resultItem = new ScheduleResult.ScheduleResultItem();
        resultItem.setMaterialCode(skuItem.getMaterialCode());
        resultItem.setSpecCode(skuItem.getSpecCode());
        resultItem.setStructureName(skuItem.getStructureName());
        resultItem.setMaterialDesc(skuItem.getMaterialDesc());
        resultItem.setEmbryoCode(skuItem.getMaterialCode()); // TODO: 实际应该查mapping
        resultItem.setLhTime(lhTime);

        if (machineInfo != null) {
            resultItem.setLhMachineCode(machineInfo.getMachineCode());
            resultItem.setLhMachineName(machineInfo.getMachineName());
        }

        resultItem.setScheduleDate(scheduleDate);
        resultItem.setProductionStatus("续作");

        // 计算每个班次的计划量
        int remainingQty = surplusQty;
        int totalAllocated = 0;

        // 班次信息数组 [早班计划量, 中班计划量, 夜班计划量]
        Integer[] shiftPlanQty = new Integer[8];
        Date[] shiftStartTimes = new Date[8];
        Date[] shiftEndTimes = new Date[8];

        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduleDate);

        for (int i = 0; i < 8 && remainingQty > 0; i++) {
            int[] shiftInfo = SHIFT_SEQUENCE[i];
            int dayOffset = shiftInfo[0];
            int shiftClass = shiftInfo[1]; // 1-早班，2-中班，3-夜班

            // 计算班次日期
            Calendar shiftCal = (Calendar) cal.clone();
            shiftCal.add(Calendar.DAY_OF_MONTH, dayOffset);

            // 计算班次开始和结束时间
            Date shiftStartTime = calculateShiftStartTime(shiftCal.getTime(), shiftClass);
            Date shiftEndTime = calculateShiftEndTime(shiftCal.getTime(), shiftClass);

            // 判断该班次是否需要设备停机
            if (isShiftOnDeviceShut(context, machineInfo, shiftStartTime, shiftEndTime)) {
                // 该班次有机台停机，计划量为0
                shiftPlanQty[i] = 0;
                shiftStartTimes[i] = shiftStartTime;
                shiftEndTimes[i] = shiftEndTime;
                logger.debug("班次{}-{}有机台停机，计划量为0", dateFormat.format(shiftCal.getTime()), getShiftName(shiftClass));
                continue;
            }

            // 计算该班次的计划量
            int planQty = Math.min(remainingQty, shiftCapacity);

            shiftPlanQty[i] = planQty;
            shiftStartTimes[i] = shiftStartTime;
            shiftEndTimes[i] = shiftEndTime;

            remainingQty -= planQty;
            totalAllocated += planQty;

            logger.debug("SKU {} 班次{}-{} 分配计划量: {}",
                skuItem.getMaterialCode(), dateFormat.format(shiftCal.getTime()), getShiftName(shiftClass), planQty);
        }

        // 设置班次计划量到结果项
        setShiftPlanToResult(resultItem, shiftPlanQty, shiftStartTimes, shiftEndTimes);

        // 设置规格结束时间（取最后一个有计划量的班次结束时间）
        for (int i = 7; i >= 0; i--) {
            if (shiftPlanQty[i] != null && shiftPlanQty[i] > 0) {
                resultItem.setSpecEndTime(shiftEndTimes[i]);
                break;
            }
        }

        // 设置胎胚库存
        if (context.getEmbryoStockMap() != null) {
            Integer embryoStock = context.getEmbryoStockMap().get(skuItem.getMaterialCode());
            resultItem.setEmbryoStock(embryoStock);
        }

        // 添加到结果列表
        result.addScheduleResultItem(resultItem);

        // 记录已分配量
        result.setAllocatedPlanQty(result.getAllocatedPlanQty() + totalAllocated);

        // 如果还有剩余未分配，记录到未排列表
        if (remainingQty > 0) {
            logger.warn("SKU {} 还有 {} 件未分配计划量（产能不足）",
                skuItem.getMaterialCode(), remainingQty);
            // 不添加到未排列表，因为续作会顺延到后续排程
        }
    }

    /**
     * 计算班次产能
     */
    private int calculateShiftCapacity(int lhTimeMinutes, ScheduleContext.MachineInfo machineInfo) {
        // 硫化时间转换为小时
        double lhTimeHours = lhTimeMinutes / 60.0;
        // 班次时长8小时
        double shiftDuration = SHIFT_DURATION;
        // 模数（默认2，取决于机台）
        int mouldCount = machineInfo != null && machineInfo.getMouldCount() != null
            ? machineInfo.getMouldCount() : 2;

        // 班次产能 = 班次时长 / 硫化时间 * 模数
        int capacity = (int) (shiftDuration / lhTimeHours) * mouldCount;

        return Math.max(capacity, 1); // 至少1条
    }

    /**
     * 计算班次开始时间
     */
    private Date calculateShiftStartTime(Date date, int shiftClass) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);

        switch (shiftClass) {
            case 1: // 早班 6:00
                cal.set(Calendar.HOUR_OF_DAY, 6);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                break;
            case 2: // 中班 14:00
                cal.set(Calendar.HOUR_OF_DAY, 14);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                break;
            case 3: // 夜班 22:00
                cal.set(Calendar.HOUR_OF_DAY, 22);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                break;
        }

        return cal.getTime();
    }

    /**
     * 计算班次结束时间
     */
    private Date calculateShiftEndTime(Date date, int shiftClass) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);

        switch (shiftClass) {
            case 1: // 早班 14:00
                cal.set(Calendar.HOUR_OF_DAY, 14);
                break;
            case 2: // 中班 22:00
                cal.set(Calendar.HOUR_OF_DAY, 22);
                break;
            case 3: // 夜班 次日6:00
                cal.add(Calendar.DAY_OF_MONTH, 1);
                cal.set(Calendar.HOUR_OF_DAY, 6);
                break;
        }
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);

        return cal.getTime();
    }

    /**
     * 判断班次是否有机台停机
     */
    private boolean isShiftOnDeviceShut(ScheduleContext context, ScheduleContext.MachineInfo machineInfo,
                                         Date shiftStart, Date shiftEnd) {
        if (machineInfo == null || context.getDevicePlanShuts() == null) {
            return false;
        }

        String machineCode = machineInfo.getMachineCode();

        for (ScheduleContext.DevicePlanShut shut : context.getDevicePlanShuts()) {
            if (machineCode.equals(shut.getMachineCode())) {
                // 检查时间是否有重叠
                if (shut.getPlanStartTime() != null && shut.getPlanEndTime() != null) {
                    if (!(shiftEnd.before(shut.getPlanStartTime()) || shiftStart.after(shut.getPlanEndTime()))) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * 设置班次计划量到结果项
     */
    private void setShiftPlanToResult(ScheduleResult.ScheduleResultItem resultItem,
                                       Integer[] shiftPlanQty,
                                       Date[] shiftStartTimes,
                                       Date[] shiftEndTimes) {
        // 0-早班，T+0
        resultItem.setClass1PlanQty(shiftPlanQty[0] != null ? shiftPlanQty[0] : 0);
        resultItem.setClass1StartTime(shiftStartTimes[0]);
        resultItem.setClass1EndTime(shiftEndTimes[0]);

        // 1-中班，T+0
        resultItem.setClass2PlanQty(shiftPlanQty[1] != null ? shiftPlanQty[1] : 0);
        resultItem.setClass2StartTime(shiftStartTimes[1]);
        resultItem.setClass2EndTime(shiftEndTimes[1]);

        // 2-夜班，T+1
        resultItem.setClass3PlanQty(shiftPlanQty[2] != null ? shiftPlanQty[2] : 0);
        resultItem.setClass3StartTime(shiftStartTimes[2]);
        resultItem.setClass3EndTime(shiftEndTimes[2]);

        // TODO: T+1日和T+2日的班次需要扩展字段，目前先用备注或扩展字段存储
        // 目前的设计只包含3个班次字段，需要跟实体对应
    }

    /**
     * 调整胎胚库存
     */
    private void adjustEmbryoStock(ScheduleContext context, ScheduleResult result) {
        // 胎胚库存调整逻辑：
        // 1. 检查胎胚库存是否充足
        // 2. 如果库存不足，根据库存上限调整计划量

        Map<String, Integer> embryoStockMap = context.getEmbryoStockMap();
        if (embryoStockMap == null || embryoStockMap.isEmpty()) {
            return;
        }

        for (ScheduleResult.ScheduleResultItem item : result.getScheduleResultItems()) {
            String materialCode = item.getMaterialCode();
            Integer stock = embryoStockMap.get(materialCode);

            if (stock == null || stock <= 0) {
                // 胎胚库存为0，需要记录异常
                logger.warn("SKU {} 胎胚库存为0", materialCode);
                continue;
            }

            // 计算总计划量
            int totalPlan = 0;
            if (item.getClass1PlanQty() != null) totalPlan += item.getClass1PlanQty();
            if (item.getClass2PlanQty() != null) totalPlan += item.getClass2PlanQty();
            if (item.getClass3PlanQty() != null) totalPlan += item.getClass3PlanQty();

            // 如果计划量超过库存，需要调整
            if (totalPlan > stock) {
                logger.info("SKU {} 计划量{}超过库存{}，需要调整",
                    materialCode, totalPlan, stock);
                // TODO: 调整逻辑，根据优先级调整后续班次
            }

            // 更新胎胚库存到结果
            item.setEmbryoStock(stock);
        }
    }

    /**
     * 记录换模次数
     * 续作不涉及换模，但可能有降模
     */
    private void recordMouldChangeCount(ScheduleResult result) {
        // 续作不增加换模次数
        result.setMouldChangeCount(new HashMap<>());
    }

    /**
     * 添加未排产项
     */
    private void addUnscheduledItem(ScheduleResult result, ScheduleContext.SkuScheduleItem skuItem, String reason) {
        ScheduleResult.UnscheduledItem item = new ScheduleResult.UnscheduledItem();
        item.setMaterialCode(skuItem.getMaterialCode());
        item.setMaterialDesc(skuItem.getMaterialDesc());
        item.setUnscheduledReason(reason);
        item.setUnscheduledQty(skuItem.getSurplusQty());
        result.addUnscheduledItem(item);

        result.setUnscheduledSkuCount(result.getUnscheduledSkuCount() + 1);
    }

    /**
     * 计算总计划量
     */
    private int calculateTotalPlanQty(ScheduleContext context) {
        if (context.getSkuScheduleItems() == null) {
            return 0;
        }
        return context.getSkuScheduleItems().stream()
            .filter(item -> "CONTINUE".equals(item.getSkuType()))
            .mapToInt(item -> item.getTotalPlanQty() != null ? item.getTotalPlanQty() : 0)
            .sum();
    }

    /**
     * 获取班次名称
     */
    private String getShiftName(int shiftClass) {
        switch (shiftClass) {
            case 1:
                return "早班";
            case 2:
                return "中班";
            case 3:
                return "夜班";
            default:
                return "未知";
        }
    }
}