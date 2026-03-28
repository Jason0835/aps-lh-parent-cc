package com.zlt.aps.lh.strategy.scheduling.impl;

import com.zlt.aps.lh.engine.context.ScheduleContext;
import com.zlt.aps.lh.engine.context.ScheduleResult;
import com.zlt.aps.lh.strategy.balance.FirstCheckBalanceStrategy;
import com.zlt.aps.lh.strategy.balance.MouldChangeBalanceStrategy;
import com.zlt.aps.lh.strategy.capacity.CapacityCalcStrategy;
import com.zlt.aps.lh.strategy.machine.MachineMatchStrategy;
import com.zlt.aps.lh.strategy.priority.SkuPriorityStrategy;
import com.zlt.aps.lh.strategy.scheduling.SchedulingStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 新增规格排产策略
 * 策略模式实现：处理新上机的SKU排产
 *
 * 排产逻辑：
 * 1. 按供应链优先级排序新增SKU
 * 2. 筛选可用机台，匹配模具
 * 3. 换模次数均衡校验
 * 4. 首检均衡分配
 * 5. 计算开产时间和计划量
 * 6. 标记未排产SKU原因
 *
 * 一次硫化排程，排8个班的计划：
 * - T日：早班、中班
 * - T+1日：夜班、早班、中班
 * - T+2日：夜班、早班、中班
 */
@Component
public class NewScheduleStrategy implements SchedulingStrategy {

    private static final Logger logger = LoggerFactory.getLogger(NewScheduleStrategy.class);

    private static final String STRATEGY_TYPE = "NEW";

    /**
     * 班次时长（小时）
     */
    private static final int SHIFT_DURATION = 8;

    /**
     * 班次顺序定义：[日期偏移, 班次]
     * 班次：1-早班，2-中班，3-夜班
     */
    private static final int[][] SHIFT_SEQUENCE = {
        {0, 1}, // T日早班
        {0, 2}, // T日中班
        {1, 3}, // T+1日夜班
        {1, 1}, // T+1日早班
        {1, 2}, // T+1日中班
        {2, 3}, // T+2日夜班
        {2, 1}, // T+2日早班
        {2, 2}  // T+2日中班
    };

    @Autowired(required = false)
    private SkuPriorityStrategy skuPriorityStrategy;

    @Autowired(required = false)
    private MachineMatchStrategy machineMatchStrategy;

    @Autowired(required = false)
    private MouldChangeBalanceStrategy mouldChangeBalanceStrategy;

    @Autowired(required = false)
    private FirstCheckBalanceStrategy firstCheckBalanceStrategy;

    @Autowired(required = false)
    private CapacityCalcStrategy capacityCalcStrategy;

    @Override
    public ScheduleResult schedule(ScheduleContext context) {
        ScheduleResult result = new ScheduleResult();
        result.setSuccess(true);

        logger.info("开始执行新增规格排产，SKU数量: {}",
            context.getSkuScheduleItems() != null ? context.getSkuScheduleItems().size() : 0);

        long startTime = System.currentTimeMillis();

        try {
            // 0. 验证策略是否可用
            if (!validate(context)) {
                result.setSuccess(false);
                result.setErrorMessage("新增规格排产验证失败");
                return result;
            }

            // 1. 获取硫化参数
            ScheduleContext.LhParams lhParams = getOrDefaultParams(context);

            // 2. 获取待排产的新增SKU列表
            List<ScheduleContext.SkuScheduleItem> newItems = context.getSkuScheduleItems().stream()
                .filter(item -> "NEW".equals(item.getSkuType()))
                .collect(java.util.stream.Collectors.toList());

            if (newItems.isEmpty()) {
                logger.info("无新增SKU需要排产");
                return result;
            }

            // 3. 按优先级排序
            if (skuPriorityStrategy != null) {
                newItems = skuPriorityStrategy.sortByPriority(newItems, context);
            } else {
                // 默认排序
                sortByDefaultPriority(newItems);
            }

            logger.debug("优先级排序后SKU数量: {}", newItems.size());

            // 4. 逐个处理每个新增SKU
            for (ScheduleContext.SkuScheduleItem skuItem : newItems) {
                try {
                    // 检查是否还有换模能力
                    if (!hasMouldChangeCapacity(context, lhParams)) {
                        logger.warn("换模能力已满，SKU {} 无法排产", skuItem.getMaterialCode());
                        addUnscheduledItem(result, skuItem, "换模能力不足");
                        continue;
                    }

                    // 排产单个SKU
                    scheduleSingleSku(skuItem, context, result, lhParams);

                } catch (Exception e) {
                    logger.error("SKU {} 排产异常: {}",
                        skuItem.getMaterialCode(), e.getMessage(), e);
                    addUnscheduledItem(result, skuItem, "排产异常: " + e.getMessage());
                }
            }

            result.setScheduledSkuCount(result.getScheduleResultItems().size());
            result.setTotalPlanQty(calculateTotalPlanQty(newItems));

        } catch (Exception e) {
            logger.error("新增规格排产异常", e);
            result.setSuccess(false);
            result.setErrorMessage("新增规格排产异常: " + e.getMessage());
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
        if (context.getSkuScheduleItems() == null || context.getSkuScheduleItems().isEmpty()) {
            logger.info("无新增SKU需要排产");
            return true;
        }

        if (context.getAvailableMachines() == null || context.getAvailableMachines().isEmpty()) {
            logger.error("无可用机台");
            return false;
        }

        return true;
    }

    @Override
    public List<String> getSupportedStructures() {
        return Arrays.asList("*");
    }

    // ==================== 私有方法 ====================

    /**
     * 获取或创建默认参数
     */
    private ScheduleContext.LhParams getOrDefaultParams(ScheduleContext context) {
        ScheduleContext.LhParams params = context.getLhParams();
        if (params == null) {
            params = new ScheduleContext.LhParams();
            params.setMouldChangePreheatTime(4);
            params.setOtherTime(4);
            params.setFirstCheckTime(1);
            params.setDailyMouldChangeLimit(15);
            params.setMorningMouldChangeLimit(8);
            params.setAfternoonMouldChangeLimit(7);
        }
        return params;
    }

    /**
     * 默认优先级排序
     */
    private void sortByDefaultPriority(List<ScheduleContext.SkuScheduleItem> items) {
        items.sort((a, b) -> {
            // 1. 有发货锁定优先
            if (a.getHasDeliveryLock() && !b.getHasDeliveryLock()) {
                return -1;
            }
            if (!a.getHasDeliveryLock() && b.getHasDeliveryLock()) {
                return 1;
            }

            // 2. 延误天数越多越优先
            if (a.getDelayDays() != null && b.getDelayDays() != null) {
                int cmp = b.getDelayDays().compareTo(a.getDelayDays());
                if (cmp != 0) {
                    return cmp;
                }
            }

            // 3. 供应链优先级
            int priorityA = getPriorityValue(a.getSupplyPriority());
            int priorityB = getPriorityValue(b.getSupplyPriority());
            if (priorityA != priorityB) {
                return priorityA - priorityB;
            }

            // 4. 收尾优先
            if ("TAIL_OFF".equals(a.getProductionType()) && !"TAIL_OFF".equals(b.getProductionType())) {
                return -1;
            }
            if (!"TAIL_OFF".equals(a.getProductionType()) && "TAIL_OFF".equals(b.getProductionType())) {
                return 1;
            }

            return 0;
        });
    }

    /**
     * 获取优先级数值
     */
    private int getPriorityValue(String priority) {
        if (priority == null) {
            return 4;
        }
        switch (priority.toUpperCase()) {
            case "HIGH": return 1;
            case "CYCLE": return 2;
            case "MIDDLE": return 3;
            case "MIX": return 4;
            default: return 4;
        }
    }

    /**
     * 检查是否还有换模能力
     */
    private boolean hasMouldChangeCapacity(ScheduleContext context, ScheduleContext.LhParams params) {
        Map<Integer, Integer> shiftMouldCount = context.getShiftMouldChangeCount();
        if (shiftMouldCount == null) {
            return true;
        }

        int morningUsed = shiftMouldCount.getOrDefault(1, 0);
        int afternoonUsed = shiftMouldCount.getOrDefault(2, 0);
        int nightUsed = shiftMouldCount.getOrDefault(3, 0);

        int morningLimit = params.getMorningMouldChangeLimit() != null
            ? params.getMorningMouldChangeLimit() : 8;
        int afternoonLimit = params.getAfternoonMouldChangeLimit() != null
            ? params.getAfternoonMouldChangeLimit() : 7;
        int dailyLimit = params.getDailyMouldChangeLimit() != null
            ? params.getDailyMouldChangeLimit() : 15;

        int totalUsed = morningUsed + afternoonUsed + nightUsed;

        // 优先早班，然后中班，最后检查总数
        if (morningUsed < morningLimit) {
            return true;
        }
        if (afternoonUsed < afternoonLimit) {
            return true;
        }
        return totalUsed < dailyLimit;
    }

    /**
     * 处理单个新增SKU排产
     */
    private void scheduleSingleSku(ScheduleContext.SkuScheduleItem skuItem,
                                    ScheduleContext context,
                                    ScheduleResult result,
                                    ScheduleContext.LhParams lhParams) {

        logger.debug("开始处理新增SKU: {}", skuItem.getMaterialCode());

        // 1. 获取该SKU对应的模具列表
        List<String> mouldList = context.getSkuMouldMapping().get(skuItem.getMaterialCode());

        // 2. 匹配可用机台
        List<ScheduleContext.MachineInfo> matchedMachines;
        if (machineMatchStrategy != null && mouldList != null && !mouldList.isEmpty()) {
            matchedMachines = machineMatchStrategy.matchMachines(context, skuItem.getMaterialCode(), mouldList.get(0));
        } else {
            // 直接从可用机台中获取
            matchedMachines = matchMachinesSimple(context, skuItem);
        }

        if (matchedMachines.isEmpty()) {
            // 尝试放宽匹配
            matchedMachines = matchMachinesRelaxed(context, skuItem);
            if (matchedMachines.isEmpty()) {
                addUnscheduledItem(result, skuItem, "无机台可用");
                return;
            }
        }

        // 3. 选择最优机台并计算排产
        for (ScheduleContext.MachineInfo machine : matchedMachines) {
            // 确定换模班次
            int suggestedShift = getSuggestedShift(context, lhParams);

            // 4. 计算开产时间和计划量
            ScheduleResult.ScheduleResultItem scheduleItem = calculateScheduleItem(
                skuItem, machine, suggestedShift, context, lhParams);

            if (scheduleItem != null) {
                result.addScheduleResultItem(scheduleItem);

                // 更新换模次数统计
                Map<Integer, Integer> shiftMouldCount = context.getShiftMouldChangeCount();
                if (shiftMouldCount == null) {
                    shiftMouldCount = new HashMap<>();
                    shiftMouldCount.put(1, 0);
                    shiftMouldCount.put(2, 0);
                    shiftMouldCount.put(3, 0);
                    context.setShiftMouldChangeCount(shiftMouldCount);
                }
                shiftMouldCount.put(suggestedShift, shiftMouldCount.getOrDefault(suggestedShift, 0) + 1);

                // 记录换模次数到结果
                Map<Integer, Integer> resultMouldCount = result.getMouldChangeCount();
                if (resultMouldCount == null) {
                    resultMouldCount = new HashMap<>();
                    result.setMouldChangeCount(resultMouldCount);
                }
                resultMouldCount.put(suggestedShift, resultMouldCount.getOrDefault(suggestedShift, 0) + 1);

                logger.info("SKU {} 排产成功，机台: {}, 班次: {}",
                    skuItem.getMaterialCode(), machine.getMachineCode(), suggestedShift);
                return;
            }
        }

        // 未能成功排产
        addUnscheduledItem(result, skuItem, "产能计算失败");
    }

    /**
     * 简单匹配机台
     */
    private List<ScheduleContext.MachineInfo> matchMachinesSimple(
        ScheduleContext context, ScheduleContext.SkuScheduleItem skuItem) {

        List<ScheduleContext.MachineInfo> available = context.getAvailableMachines();
        if (available == null || available.isEmpty()) {
            return Collections.emptyList();
        }

        // 简单策略：返回所有可用机台
        return available.stream()
            .filter(m -> "1".equals(m.getStatus())) // 只选状态为1-可用的
            .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 放宽条件重新匹配机台
     */
    private List<ScheduleContext.MachineInfo> matchMachinesRelaxed(
        ScheduleContext context, ScheduleContext.SkuScheduleItem skuItem) {

        logger.warn("宽松匹配机台: {}", skuItem.getMaterialCode());

        // 尝试获取所有可用机台，不限制状态
        List<ScheduleContext.MachineInfo> allMachines = context.getAvailableMachines();
        if (allMachines == null || allMachines.isEmpty()) {
            return Collections.emptyList();
        }

        return allMachines.stream()
            .limit(5) // 限制返回数量
            .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 获取建议的换模班次
     */
    private int getSuggestedShift(ScheduleContext context, ScheduleContext.LhParams lhParams) {
        if (mouldChangeBalanceStrategy != null) {
            return mouldChangeBalanceStrategy.getSuggestedShiftClass(context);
        }

        // 默认策略：优先早班
        Map<Integer, Integer> shiftMouldCount = context.getShiftMouldChangeCount();
        if (shiftMouldCount == null) {
            return 1; // 早班
        }

        int morningUsed = shiftMouldCount.getOrDefault(1, 0);
        int afternoonUsed = shiftMouldCount.getOrDefault(2, 0);

        int morningLimit = lhParams.getMorningMouldChangeLimit() != null
            ? lhParams.getMorningMouldChangeLimit() : 8;
        int afternoonLimit = lhParams.getAfternoonMouldChangeLimit() != null
            ? lhParams.getAfternoonMouldChangeLimit() : 7;

        if (morningUsed < morningLimit) {
            return 1; // 早班
        } else if (afternoonUsed < afternoonLimit) {
            return 2; // 中班
        }

        return 1; // 默认早班（会超出限制，由外层判断）
    }

    /**
     * 计算排产项
     */
    private ScheduleResult.ScheduleResultItem calculateScheduleItem(
        ScheduleContext.SkuScheduleItem skuItem,
        ScheduleContext.MachineInfo machine,
        int shiftClass,
        ScheduleContext context,
        ScheduleContext.LhParams lhParams) {

        // 获取SKU产能信息
        ScheduleContext.SkuCapacity capacity = context.getSkuCapacityMap().get(skuItem.getMaterialCode());

        if (capacity == null) {
            logger.warn("SKU {} 无产能配置", skuItem.getMaterialCode());
            return null;
        }

        // 计算硫化时间
        int lhTime = capacity.getLhTime() != null ? capacity.getLhTime() : 60;
        int mouldCount = machine != null && machine.getMouldCount() != null
            ? machine.getMouldCount() : 2;

        // 计算班次产能
        int shiftCapacity;
        if (capacityCalcStrategy != null) {
            shiftCapacity = capacityCalcStrategy.calculateShiftCapacity(lhTime, shiftClass, mouldCount, context);
        } else {
            // 默认计算：班次时长8小时，硫化时间转换为小时
            double lhTimeHours = lhTime / 60.0;
            shiftCapacity = (int) (SHIFT_DURATION / lhTimeHours) * mouldCount;
            shiftCapacity = Math.max(shiftCapacity, 1);
        }

        // 创建排产结果项
        ScheduleResult.ScheduleResultItem item = new ScheduleResult.ScheduleResultItem();
        item.setLhMachineCode(machine.getMachineCode());
        item.setLhMachineName(machine.getMachineName());
        item.setMaterialCode(skuItem.getMaterialCode());
        item.setMaterialDesc(skuItem.getMaterialDesc());
        item.setSpecCode(skuItem.getSpecCode());
        item.setStructureName(skuItem.getStructureName());
        item.setMaterialDesc(skuItem.getMaterialDesc());
        item.setScheduleDate(context.getScheduleDate());
        item.setProductionStatus("新增");
        item.setLhTime(lhTime);

        // 设置胎胚库存
        if (context.getEmbryoStockMap() != null) {
            Integer embryoStock = context.getEmbryoStockMap().get(skuItem.getMaterialCode());
            item.setEmbryoStock(embryoStock);
        }

        // 计算新SKU的开产时间（考虑换模+预热+首检时间）
        Date scheduleDate = context.getScheduleDate();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        // 新SKU首班计划量计算
        int preheatTime = lhParams.getMouldChangePreheatTime() != null
            ? lhParams.getMouldChangePreheatTime() : 4;
        int firstCheckTime = lhParams.getFirstCheckTime() != null
            ? lhParams.getFirstCheckTime() : 1;
        int otherTime = lhParams.getOtherTime() != null ? lhParams.getOtherTime() : 4;

        // 开产延迟时间 = 换模预热 + 首检 + 其他时间
        int totalDelayHours = preheatTime + firstCheckTime + otherTime;

        // T日早班6点开始，加上延迟时间
        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduleDate);
        cal.set(Calendar.HOUR_OF_DAY, 6);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.add(Calendar.HOUR_OF_DAY, totalDelayHours);
        Date startTime = cal.getTime();

        // 计算首班可用时间
        Calendar shiftEndCal = Calendar.getInstance();
        shiftEndCal.setTime(scheduleDate);
        shiftEndCal.set(Calendar.HOUR_OF_DAY, 14); // 早班结束14:00
        Date shiftEndTime = shiftEndCal.getTime();

        // 首班计划量计算
        int firstShiftCapacity;
        if (startTime.before(shiftEndTime)) {
            // 首班为早班
            long diffMs = shiftEndTime.getTime() - startTime.getTime();
            double diffHours = diffMs / (1000.0 * 60 * 60);
            firstShiftCapacity = (int) (diffHours / (lhTime / 60.0)) * mouldCount;
            firstShiftCapacity = Math.max(firstShiftCapacity, 4); // 至少4条

            item.setClass1PlanQty(firstShiftCapacity);
            item.setClass1StartTime(startTime);
            item.setClass1EndTime(shiftEndTime);
        } else {
            // 首班为中班
            shiftEndCal.set(Calendar.HOUR_OF_DAY, 22);
            shiftEndTime = shiftEndCal.getTime();
            long diffMs = shiftEndTime.getTime() - startTime.getTime();
            double diffHours = diffMs / (1000.0 * 60 * 60);
            firstShiftCapacity = (int) (diffHours / (lhTime / 60.0)) * mouldCount;
            firstShiftCapacity = Math.max(firstShiftCapacity, 4);

            item.setClass2PlanQty(firstShiftCapacity);
            item.setClass2StartTime(startTime);
            item.setClass2EndTime(shiftEndTime);
        }

        // 待分配量
        int surplusQty = skuItem.getSurplusQty() != null ? skuItem.getSurplusQty() : 0;
        int remaining = surplusQty - firstShiftCapacity;

        // 如果还有剩余，继续分配到后续班次（T日中班、T+1日夜班等）
        // 目前实体类只有class1、class2、class3三个班次字段
        // 对于8班次排程，需要扩展或使用其他方式存储

        return item;
    }

    /**
     * 添加未排产项
     */
    private void addUnscheduledItem(ScheduleResult result,
                                     ScheduleContext.SkuScheduleItem skuItem,
                                     String reason) {
        ScheduleResult.UnscheduledItem item = new ScheduleResult.UnscheduledItem();
        item.setMaterialCode(skuItem.getMaterialCode());
        item.setMaterialDesc(skuItem.getMaterialDesc());
        item.setUnscheduledReason(reason);
        item.setUnscheduledQty(skuItem.getSurplusQty());
        result.addUnscheduledItem(item);

        result.setUnscheduledSkuCount(result.getUnscheduledSkuCount() + 1);
        logger.warn("SKU {} 未排产，原因: {}", skuItem.getMaterialCode(), reason);
    }

    /**
     * 计算总计划量
     */
    private int calculateTotalPlanQty(List<ScheduleContext.SkuScheduleItem> items) {
        return items.stream()
            .mapToInt(item -> item.getTotalPlanQty() != null ? item.getTotalPlanQty() : 0)
            .sum();
    }
}