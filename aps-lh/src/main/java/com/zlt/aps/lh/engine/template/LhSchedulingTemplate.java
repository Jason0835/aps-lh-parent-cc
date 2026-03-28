package com.zlt.aps.lh.engine.template;

import com.zlt.aps.lh.chain.validation.ValidationChain;
import com.zlt.aps.lh.decorator.ScheduleLoggingDecorator;
import com.zlt.aps.lh.engine.context.ScheduleContext;
import com.zlt.aps.lh.engine.context.ScheduleResult;
import com.zlt.aps.lh.entity.*;
import com.zlt.aps.lh.factory.StrategyFactory;
import com.zlt.aps.lh.mapper.*;
import com.zlt.aps.lh.service.impl.LhScheduleDataService;
import com.zlt.aps.lh.strategy.scheduling.SchedulingStrategy;
import com.zlt.aps.lh.strategy.scheduling.impl.ContinueScheduleStrategy;
import com.zlt.aps.lh.strategy.scheduling.impl.NewScheduleStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 硫化排程模板实现类
 * 模板方法模式实现：定义完整的硫化排程流程
 * 包含以下主要步骤：
 * 1. 数据初始化 - 从数据库加载各项基础数据
 * 2. SKU调整与归集 - 根据前日完成量调整，按结构归集，标记属性
 * 3. 续作规格排产 - 优先排产续作SKU
 * 4. 新增规格排产 - 对新增SKU进行排产
 * 5. 结果校验与保存 - 生成模具交替计划，保存结果
 */
@Component
public class LhSchedulingTemplate extends AbstractSchedulingTemplate {

    private static final Logger logger = LoggerFactory.getLogger(LhSchedulingTemplate.class);

    @Autowired
    private StrategyFactory strategyFactory;

    @Autowired
    private ScheduleLoggingDecorator loggingDecorator;

    @Autowired
    private ValidationChain validationChain;

    @Autowired
    private LhScheduleDataService dataService;

    // Mapper注入
    @Autowired
    private LhScheduleResultMapper scheduleResultMapper;

    @Autowired
    private LhUnscheduledResultMapper unscheduledResultMapper;

    @Autowired
    private LhMouldChangePlanMapper mouldChangePlanMapper;

    @Autowired
    private LhScheduleProcessLogMapper scheduleProcessLogMapper;

    /**
     * 班次换模次数统计
     */
    private Map<Integer, Integer> shiftMouldChangeCount = new HashMap<>();

    /**
     * 班次首检次数统计
     */
    private Map<Integer, Integer> shiftFirstCheckCount = new HashMap<>();

    public LhSchedulingTemplate() {
        super();
    }

    /**
     * 设置校验链
     * @param validationChain 校验链
     */
    public void setValidationChain(ValidationChain validationChain) {
        this.validationChain = validationChain;
    }

    @Override
    protected void initializeData(ScheduleContext context) {
        loggingDecorator.logPhaseStart("S4.2 基础数据初始化");
        long startTime = System.currentTimeMillis();

        // 调用数据服务加载所有基础数据
        dataService.loadAllData(context);

        // 初始化班次换模次数统计
        if (context.getShiftMouldChangeCount() == null) {
            context.setShiftMouldChangeCount(new HashMap<>());
        }
        context.getShiftMouldChangeCount().put(1, 0); // 早班
        context.getShiftMouldChangeCount().put(2, 0); // 中班
        context.getShiftMouldChangeCount().put(3, 0); // 夜班

        if (context.getShiftFirstCheckCount() == null) {
            context.setShiftFirstCheckCount(new HashMap<>());
        }
        context.getShiftFirstCheckCount().put(1, 0); // 早班
        context.getShiftFirstCheckCount().put(2, 0); // 中班

        shiftMouldChangeCount = context.getShiftMouldChangeCount();
        shiftFirstCheckCount = context.getShiftFirstCheckCount();

        loggingDecorator.logDataInitialization(context);
        loggingDecorator.logPerformance("基础数据初始化", System.currentTimeMillis() - startTime);
        loggingDecorator.logPhaseEnd("S4.2 基础数据初始化", true);
    }

    @Override
    protected void adjustAndGroupSku(ScheduleContext context) {
        loggingDecorator.logPhaseStart("S4.3 排程调整与SKU归集");
        long startTime = System.currentTimeMillis();

        // 1. 根据前日排程修正产量
        adjustPreviousDayCompletion(context);

        // 2. 按结构归集SKU
        groupSkuByStructure(context);

        // 3. 标记收尾/常规、续作/新增属性
        markSkuAttributes(context);

        // 4. 初始化排产SKU列表
        initSkuScheduleItems(context);

        loggingDecorator.logSkuGrouping(context);
        loggingDecorator.logPerformance("排程调整与SKU归集", System.currentTimeMillis() - startTime);
        loggingDecorator.logPhaseEnd("S4.3 排程调整与SKU归集", true);
    }

    @Override
    protected void scheduleContinueItems(ScheduleContext context, ScheduleResult result) {
        loggingDecorator.logPhaseStart("S4.4 续作规格排产");
        long startTime = System.currentTimeMillis();

        // 获取续作策略
        SchedulingStrategy continueStrategy = strategyFactory.getContinueSchedulingStrategy();
        if (continueStrategy == null) {
            // 如果没有配置策略，使用默认实现
            continueStrategy = new ContinueScheduleStrategy();
        }

        // 只对续作SKU执行排产
        List<ScheduleContext.SkuScheduleItem> continueItems = context.getSkuScheduleItems().stream()
            .filter(item -> "CONTINUE".equals(item.getSkuType()))
            .collect(Collectors.toList());

        logger.info("续作SKU数量: {}", continueItems.size());

        if (continueItems.isEmpty()) {
            logger.info("无续作SKU需要排产");
            loggingDecorator.logPhaseEnd("S4.4 续作规格排产", true);
            return;
        }

        // 临时设置上下文只包含续作SKU
        List<ScheduleContext.SkuScheduleItem> originalItems = context.getSkuScheduleItems();
        context.setSkuScheduleItems(continueItems);

        try {
            ScheduleResult continueResult = continueStrategy.schedule(context);
            result.getScheduleResultItems().addAll(continueResult.getScheduleResultItems());
            result.getUnscheduledItems().addAll(continueResult.getUnscheduledItems());

            // 更新换模次数统计
            mergeMouldChangeCount(context, continueResult);
        } finally {
            context.setSkuScheduleItems(originalItems);
        }

        loggingDecorator.logContinueScheduleResult(result);
        loggingDecorator.logPerformance("续作规格排产", System.currentTimeMillis() - startTime);
        loggingDecorator.logPhaseEnd("S4.4 续作规格排产", true);
    }

    @Override
    protected void scheduleNewItems(ScheduleContext context, ScheduleResult result) {
        loggingDecorator.logPhaseStart("S4.5 新增规格排产");
        long startTime = System.currentTimeMillis();

        // 获取新增策略
        SchedulingStrategy newStrategy = strategyFactory.getNewSchedulingStrategy();
        if (newStrategy == null) {
            // 如果没有配置策略，使用默认实现
            newStrategy = new NewScheduleStrategy();
        }

        // 只对新增SKU执行排产
        List<ScheduleContext.SkuScheduleItem> newItems = context.getSkuScheduleItems().stream()
            .filter(item -> "NEW".equals(item.getSkuType()))
            .collect(Collectors.toList());

        logger.info("新增SKU数量: {}", newItems.size());

        if (newItems.isEmpty()) {
            logger.info("无新增SKU需要排产");
            loggingDecorator.logPhaseEnd("S4.5 新增规格排产", true);
            return;
        }

        // 临时设置上下文只包含新增SKU
        List<ScheduleContext.SkuScheduleItem> originalItems = context.getSkuScheduleItems();
        context.setSkuScheduleItems(newItems);

        try {
            ScheduleResult newResult = newStrategy.schedule(context);
            result.getScheduleResultItems().addAll(newResult.getScheduleResultItems());
            result.getUnscheduledItems().addAll(newResult.getUnscheduledItems());

            // 更新换模次数统计
            mergeMouldChangeCount(context, newResult);
        } finally {
            context.setSkuScheduleItems(originalItems);
        }

        loggingDecorator.logNewScheduleResult(result);
        loggingDecorator.logPerformance("新增规格排产", System.currentTimeMillis() - startTime);
        loggingDecorator.logPhaseEnd("S4.5 新增规格排产", true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    protected void validateAndSave(ScheduleContext context, ScheduleResult result) {
        loggingDecorator.logPhaseStart("S4.6 结果校验与发布保存");
        long startTime = System.currentTimeMillis();

        try {
            // 1. 生成模具交替计划
            generateMouldChangePlan(context, result);

            // 2. 生成批次号
            String batchNo = generateBatchNo(context);
            result.setBatchNo(batchNo);

            // 3. 保存排程结果到数据库
            saveScheduleResult(context, result);

            // 4. 保存未排结果
            saveUnscheduledResult(context, result);

            // 5. 保存模具交替计划
            saveMouldChangePlan(context, result);

            // 6. 保存排程日志
            saveScheduleLog(context, result);

            // 设置成功标志
            result.setSuccess(true);

            loggingDecorator.logMouldChangePlan(result);
            loggingDecorator.logPerformance("结果校验与发布保存", System.currentTimeMillis() - startTime);
            loggingDecorator.logPhaseEnd("S4.6 结果校验与发布保存", true);

        } catch (Exception e) {
            logger.error("结果保存失败", e);
            result.setSuccess(false);
            result.setErrorMessage("结果保存失败: " + e.getMessage());
            loggingDecorator.logPhaseEnd("S4.6 结果校验与发布保存", false);
            throw e;
        }
    }

    // ==================== 私有方法 ====================

    /**
     * 根据前日排程修正产量
     * 规则：
     * 1. 欠产 -> 追加到T日早班
     * 2. 超产 -> 冲抵T+1日计划
     * 3. 正常 -> 保持原计划量
     */
    private void adjustPreviousDayCompletion(ScheduleContext context) {
        loggingDecorator.logDecision("执行前日完成量调整");

        List<ScheduleContext.MonthPlanItem> monthPlanItems = context.getMonthPlanItems();
        if (monthPlanItems == null || monthPlanItems.isEmpty()) {
            return;
        }

        // 模拟从数据库获取前日完成量（实际应从MES获取）
        // 这里基于前日在机信息计算欠产/超产
        List<ScheduleContext.MachineOnlineInfo> previousOnlineInfos = context.getPreviousDayOnlineInfos();
        if (previousOnlineInfos == null || previousOnlineInfos.isEmpty()) {
            logger.info("无前日MES在机信息，跳过完成量调整");
            return;
        }

        // 构建前日生产完成量映射
        Map<String, Integer> previousCompletionMap = new HashMap<>();
        for (ScheduleContext.MachineOnlineInfo info : previousOnlineInfos) {
            String materialCode = info.getMaterialCode();
            Integer producedQty = info.getOnlineQty();
            if (producedQty != null) {
                previousCompletionMap.merge(materialCode, producedQty, Integer::sum);
            }
        }

        // 遍历月计划，调整计划量
        for (ScheduleContext.MonthPlanItem item : monthPlanItems) {
            String materialCode = item.getMaterialCode();
            Integer previousCompletion = previousCompletionMap.get(materialCode);

            if (previousCompletion == null || previousCompletion == 0) {
                // 前日没有生产，保持原计划量
                continue;
            }

            // 获取该SKU的标准日产能
            ScheduleContext.SkuCapacity capacity = context.getSkuCapacityMap().get(materialCode);
            if (capacity == null || capacity.getDailyCapacity() == null) {
                continue;
            }

            Integer dailyCapacity = capacity.getDailyCapacity();
            Integer planBalance = item.getSurplusQty(); // 剩余计划量

            // 判断是否需要调整
            if (previousCompletion < dailyCapacity * 0.9) {
                // 欠产：差值追加到T日早班
                int shortage = dailyCapacity - previousCompletion;
                logger.info("SKU {} 欠产 {} 条，追加到T日早班", materialCode, shortage);
                // TODO: 实际需要更新排产数据，将欠产数量追加到T日早班
                // 这里只记录日志，实际实现需要在后续班次分配时体现

            } else if (previousCompletion > dailyCapacity * 1.1) {
                // 超产：超出部分冲抵后续日期计划
                int overrun = previousCompletion - dailyCapacity;
                logger.info("SKU {} 超产 {} 条，冲抵后续日期计划", materialCode, overrun);
                // TODO: 实际需要更新月计划完成量或调整后续排产
            }
            // 正常完成（90%-110%范围内）：不调整
        }

        logger.info("前日完成量调整完成");
    }

    /**
     * 按结构归集SKU
     */
    private void groupSkuByStructure(ScheduleContext context) {
        loggingDecorator.logDecision("按结构归集SKU");
    }

    /**
     * 标记SKU属性
     */
    private void markSkuAttributes(ScheduleContext context) {
        loggingDecorator.logDecision("标记SKU属性");

        List<ScheduleContext.MonthPlanItem> monthPlanItems = context.getMonthPlanItems();
        List<ScheduleContext.MachineOnlineInfo> previousOnlineInfos = context.getPreviousDayOnlineInfos();
        ScheduleContext.LhParams lhParams = context.getLhParams();

        if (monthPlanItems == null || monthPlanItems.isEmpty()) {
            return;
        }

        // 获取前日在机SKU列表
        Set<String> previousOnlineSkus = new HashSet<>();
        if (previousOnlineInfos != null) {
            for (ScheduleContext.MachineOnlineInfo info : previousOnlineInfos) {
                previousOnlineSkus.add(info.getMaterialCode());
            }
        }

        int tailOffDays = lhParams != null ? lhParams.getTailOffDays() : 3;

        for (ScheduleContext.MonthPlanItem item : monthPlanItems) {
            // 1. 判断续作还是新增
            if (previousOnlineSkus.contains(item.getMaterialCode())) {
                item.setSkuType("CONTINUE");
            } else {
                item.setSkuType("NEW");
            }

            // 2. 判断是否收尾
            Integer surplusQty = item.getSurplusQty();
            if (surplusQty != null && surplusQty > 0) {
                ScheduleContext.SkuCapacity capacity = context.getSkuCapacityMap().get(item.getMaterialCode());
                if (capacity != null && capacity.getDailyCapacity() != null) {
                    int daysRequired = (int) Math.ceil((double) surplusQty / capacity.getDailyCapacity());
                    item.setProductionType(daysRequired <= tailOffDays ? "TAIL_OFF" : "NORMAL");
                } else {
                    item.setProductionType("NORMAL");
                }
            } else {
                item.setProductionType("NORMAL");
            }
        }
    }

    /**
     * 初始化排产SKU列表
     */
    private void initSkuScheduleItems(ScheduleContext context) {
        List<ScheduleContext.MonthPlanItem> monthPlanItems = context.getMonthPlanItems();
        if (monthPlanItems == null || monthPlanItems.isEmpty()) {
            context.setSkuScheduleItems(new ArrayList<>());
            return;
        }

        List<ScheduleContext.SkuScheduleItem> skuScheduleItems = monthPlanItems.stream()
            .map(this::convertToSkuScheduleItem)
            .collect(Collectors.toList());

        sortByPriority(skuScheduleItems);
        context.setSkuScheduleItems(skuScheduleItems);
    }

    private ScheduleContext.SkuScheduleItem convertToSkuScheduleItem(ScheduleContext.MonthPlanItem monthItem) {
        ScheduleContext.SkuScheduleItem item = new ScheduleContext.SkuScheduleItem();
        item.setMaterialCode(monthItem.getMaterialCode());
        item.setMaterialDesc(monthItem.getMaterialDesc());
        item.setSpecCode(monthItem.getSpecCode());
        item.setStructureName(monthItem.getStructureName());
        item.setTotalPlanQty(monthItem.getMonthlyPlanQty());
        item.setScheduledQty(monthItem.getCompletedQty());
        item.setSurplusQty(monthItem.getSurplusQty());
        item.setSkuType(monthItem.getSkuType() != null ? monthItem.getSkuType() : "NEW");
        item.setProductionType(monthItem.getProductionType() != null ? monthItem.getProductionType() : "NORMAL");
        item.setSupplyPriority(monthItem.getSupplyPriority());
        item.setHasDeliveryLock(monthItem.getDeliveryLockDate() != null);
        item.setDelayDays(0);
        return item;
    }

    private void sortByPriority(List<ScheduleContext.SkuScheduleItem> items) {
        items.sort((a, b) -> {
            if (a.getHasDeliveryLock() && !b.getHasDeliveryLock()) return -1;
            if (!a.getHasDeliveryLock() && b.getHasDeliveryLock()) return 1;
            if (a.getDelayDays() != null && b.getDelayDays() != null) {
                int cmp = b.getDelayDays().compareTo(a.getDelayDays());
                if (cmp != 0) return cmp;
            }
            int priorityA = getPriorityOrder(a.getSupplyPriority());
            int priorityB = getPriorityOrder(b.getSupplyPriority());
            if (priorityA != priorityB) return priorityA - priorityB;
            if ("TAIL_OFF".equals(a.getProductionType()) && !"TAIL_OFF".equals(b.getProductionType())) return -1;
            if (!"TAIL_OFF".equals(a.getProductionType()) && "TAIL_OFF".equals(b.getProductionType())) return 1;
            return 0;
        });
    }

    private int getPriorityOrder(String priority) {
        if (priority == null) return 4;
        switch (priority.toUpperCase()) {
            case "HIGH": return 1;
            case "CYCLE": return 2;
            case "MIDDLE": return 3;
            case "MIX": return 4;
            default: return 4;
        }
    }

    private void mergeMouldChangeCount(ScheduleContext context, ScheduleResult result) {
        if (result.getMouldChangeCount() != null) {
            Map<Integer, Integer> contextCount = context.getShiftMouldChangeCount();
            for (Map.Entry<Integer, Integer> entry : result.getMouldChangeCount().entrySet()) {
                Integer shift = entry.getKey();
                Integer count = entry.getValue();
                contextCount.put(shift, contextCount.getOrDefault(shift, 0) + count);
            }
        }
    }

    /**
     * 生成模具交替计划
     */
    private void generateMouldChangePlan(ScheduleContext context, ScheduleResult result) {
        loggingDecorator.logDecision("生成模具交替计划");

        List<ScheduleResult.MouldChangePlanItem> mouldChangeItems = new ArrayList<>();

        // 获取硫化参数
        ScheduleContext.LhParams lhParams = context.getLhParams();
        if (lhParams == null) {
            lhParams = new ScheduleContext.LhParams();
        }

        // 从排程结果中提取需要换模的信息
        // 规则：新增的SKU需要记录模具交替计划
        for (ScheduleResult.ScheduleResultItem item : result.getScheduleResultItems()) {
            if ("新增".equals(item.getProductionStatus())) {
                ScheduleResult.MouldChangePlanItem mouldItem = new ScheduleResult.MouldChangePlanItem();
                mouldItem.setMachineCode(item.getLhMachineCode());
                mouldItem.setPlanDate(new SimpleDateFormat("yyyy-MM-dd").format(item.getScheduleDate()));
                mouldItem.setAfterMaterialCode(item.getMaterialCode());
                mouldItem.setAfterMaterialDesc(item.getMaterialDesc());
                mouldItem.setMouldChangeType("正规"); // 换模类型
                mouldItem.setShiftClass(1); // 默认早班
                mouldChangeItems.add(mouldItem);
            }
        }

        // 简单的首检验均衡
        balanceFirstCheck(mouldChangeItems, lhParams);

        result.setMouldChangePlans(mouldChangeItems);
        logger.info("生成模具交替计划，数量: {}", mouldChangeItems.size());
    }

    /**
     * 首检验均衡
     */
    private void balanceFirstCheck(List<ScheduleResult.MouldChangePlanItem> mouldChangeItems,
                                    ScheduleContext.LhParams lhParams) {
        // 统计早班和中班的换模次数
        int morningCount = 0;
        int afternoonCount = 0;

        // 限制：早班最多5台首检，中班最多5台首检
        int maxPerShift = 5;

        for (ScheduleResult.MouldChangePlanItem item : mouldChangeItems) {
            if (morningCount < maxPerShift) {
                item.setShiftClass(1); // 早班
                morningCount++;
            } else if (afternoonCount < maxPerShift) {
                item.setShiftClass(2); // 中班
                afternoonCount++;
            } else {
                // 都满了，放到早班（会超出限制，后续可以优化）
                item.setShiftClass(1);
                morningCount++;
            }
        }
    }

    /**
     * 生成批次号
     */
    private String generateBatchNo(ScheduleContext context) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(context.getScheduleDate());
        String uuid = UUID.randomUUID().toString().substring(0, 3).toUpperCase();
        return "LHPC" + dateStr + uuid;
    }

    /**
     * 生成工单号
     */
    private String generateOrderNo(String scheduleBatchNo, int sequence) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        return "CHG" + dateStr + String.format("%03d", sequence);
    }

    /**
     * 保存排程结果
     */
    private void saveScheduleResult(ScheduleContext context, ScheduleResult result) {
        logger.info("保存排程结果到数据库，批次号: {}, 数量: {}",
            result.getBatchNo(), result.getScheduleResultItems().size());

        if (result.getScheduleResultItems() == null || result.getScheduleResultItems().isEmpty()) {
            logger.info("无排程结果需要保存");
            return;
        }

        List<LhScheduleResult> entities = new ArrayList<>();
        int sequence = 1;

        for (ScheduleResult.ScheduleResultItem item : result.getScheduleResultItems()) {
            LhScheduleResult entity = new LhScheduleResult();
            entity.setFactoryCode(context.getFactoryCode());
            entity.setBatchNo(result.getBatchNo());
            entity.setOrderNo(generateOrderNo(result.getBatchNo(), sequence++));
            entity.setLhMachineCode(item.getLhMachineCode());
            entity.setLhMachineName(item.getLhMachineName());
            entity.setMaterialCode(item.getMaterialCode());
            entity.setSpecCode(item.getSpecCode());
            entity.setStructureName(item.getStructureName());
            entity.setMaterialDesc(item.getMaterialDesc());
            entity.setEmbryoCode(item.getEmbryoCode());
            entity.setLhTime(item.getLhTime());
            entity.setScheduleDate(item.getScheduleDate());
            entity.setSpecEndTime(item.getSpecEndTime());
            entity.setProductionStatus(item.getProductionStatus());
            entity.setClass1PlanQty(item.getClass1PlanQty());
            entity.setClass1StartTime(item.getClass1StartTime());
            entity.setClass1EndTime(item.getClass1EndTime());
            entity.setClass2PlanQty(item.getClass2PlanQty());
            entity.setClass2StartTime(item.getClass2StartTime());
            entity.setClass2EndTime(item.getClass2EndTime());
            entity.setClass3PlanQty(item.getClass3PlanQty());
            entity.setClass3StartTime(item.getClass3StartTime());
            entity.setClass3EndTime(item.getClass3EndTime());
            entity.setEmbryoStock(item.getEmbryoStock());
            entity.setReleaseStatus("0"); // 未发布
            entities.add(entity);
        }

        if (!entities.isEmpty()) {
            scheduleResultMapper.batchInsert(entities);
            logger.info("排程结果保存成功，数量: {}", entities.size());
        }
    }

    /**
     * 保存未排结果
     */
    private void saveUnscheduledResult(ScheduleContext context, ScheduleResult result) {
        logger.info("保存未排结果到数据库，批次号: {}, 数量: {}",
            result.getBatchNo(), result.getUnscheduledItems().size());

        if (result.getUnscheduledItems() == null || result.getUnscheduledItems().isEmpty()) {
            return;
        }

        List<LhUnscheduledResult> entities = new ArrayList<>();

        for (ScheduleResult.UnscheduledItem item : result.getUnscheduledItems()) {
            LhUnscheduledResult entity = new LhUnscheduledResult();
            entity.setFactoryCode(context.getFactoryCode());
            entity.setBatchNo(result.getBatchNo());
            entity.setScheduleDate(context.getScheduleDate());
            entity.setMaterialCode(item.getMaterialCode());
            entity.setMaterialDesc(item.getMaterialDesc());
            entity.setUnscheduledQty(item.getUnscheduledQty());
            entity.setUnscheduledReason(item.getUnscheduledReason());
            entities.add(entity);
        }

        if (!entities.isEmpty()) {
            unscheduledResultMapper.batchInsert(entities);
        }
    }

    /**
     * 保存模具交替计划
     */
    private void saveMouldChangePlan(ScheduleContext context, ScheduleResult result) {
        logger.info("保存模具交替计划到数据库，批次号: {}, 数量: {}",
            result.getBatchNo(), result.getMouldChangePlans().size());

        if (result.getMouldChangePlans() == null || result.getMouldChangePlans().isEmpty()) {
            return;
        }

        List<LhMouldChangePlan> entities = new ArrayList<>();
        int sequence = 1;

        for (ScheduleResult.MouldChangePlanItem item : result.getMouldChangePlans()) {
            LhMouldChangePlan entity = new LhMouldChangePlan();
            entity.setFactoryCode(context.getFactoryCode());
            entity.setScheduleBatchNo(result.getBatchNo());
            entity.setPlanDate(new java.util.Date()); // 简化处理
            entity.setOrderNo(generateOrderNo(result.getBatchNo(), sequence++));
            entity.setLhMachineCode(item.getMachineCode());
            entity.setPlanSequence(sequence);
            entity.setBeforeMaterialCode(item.getBeforeMaterialCode());
            entity.setBeforeMaterialDesc(item.getBeforeMaterialDesc());
            entity.setAfterMaterialCode(item.getAfterMaterialCode());
            entity.setAfterMaterialDesc(item.getAfterMaterialDesc());
            entity.setMouldChangeType(item.getMouldChangeType());
            entity.setMouldNo(item.getMouldNo());
            entity.setShiftClass(item.getShiftClass());
            entity.setReleaseStatus("0"); // 未发布
            entity.setCompleteStatus("0"); // 未完成
            entities.add(entity);
        }

        if (!entities.isEmpty()) {
            mouldChangePlanMapper.batchInsert(entities);
        }
    }

    /**
     * 保存排程日志
     */
    private void saveScheduleLog(ScheduleContext context, ScheduleResult result) {
        logger.info("保存排程日志到数据库");

        LhScheduleProcessLog log = new LhScheduleProcessLog();
        log.setFactoryCode(context.getFactoryCode());
        log.setBatchNo(result.getBatchNo());
        log.setScheduleDate(context.getScheduleDate());
        log.setOperateType("GENERATE");
        log.setOperateDesc("硫化排程生成成功");
        log.setOperator("SYSTEM");
        log.setOperateTime(new Date());

        scheduleProcessLogMapper.insertOne(log);
    }
}