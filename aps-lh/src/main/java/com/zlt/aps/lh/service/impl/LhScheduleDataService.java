package com.zlt.aps.lh.service.impl;

import com.zlt.aps.lh.engine.context.ScheduleContext;
import com.zlt.aps.lh.entity.*;
import com.zlt.aps.lh.mapper.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 硫化排程数据加载服务
 * 负责从数据库加载排程所需的基础数据
 */
@Service
public class LhScheduleDataService {

    private static final Logger logger = LoggerFactory.getLogger(LhScheduleDataService.class);

    @Autowired
    private MpMonthPlanProdFinalMapper monthPlanMapper;

    @Autowired
    private LhMachineInfoMapper machineInfoMapper;

    @Autowired
    private MdmSkuMouldRelMapper skuMouldRelMapper;

    @Autowired
    private MdmSkuLhCapacityMapper skuLhCapacityMapper;

    @Autowired
    private MdmWorkCalendarMapper workCalendarMapper;

    @Autowired
    private MdmDevicePlanShutMapper devicePlanShutMapper;

    @Autowired
    private LhCleaningPlanMapper cleaningPlanMapper;

    @Autowired
    private LhParamsMapper lhParamsMapper;

    @Autowired
    private MdmLhMachineOnlineInfoMapper machineOnlineInfoMapper;

    /**
     * 加载月生产计划
     *
     * @param context 排程上下文
     */
    public void loadMonthPlan(ScheduleContext context) {
        Date scheduleDate = context.getScheduleDate();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
        String planMonth = sdf.format(scheduleDate);
        String factoryCode = context.getFactoryCode();

        List<MpMonthPlanProdFinal> monthPlans = monthPlanMapper.selectByFactoryAndMonth(factoryCode, planMonth);

        if (monthPlans == null || monthPlans.isEmpty()) {
            logger.warn("未找到月生产计划，factoryCode: {}, planMonth: {}", factoryCode, planMonth);
            context.setMonthPlanItems(new ArrayList<>());
            return;
        }

        List<ScheduleContext.MonthPlanItem> items = monthPlans.stream()
            .map(plan -> {
                ScheduleContext.MonthPlanItem item = new ScheduleContext.MonthPlanItem();
                item.setMaterialCode(plan.getMaterialCode());
                item.setMaterialDesc(plan.getMaterialDesc());
                item.setSpecCode(plan.getSpecCode());
                item.setEmbryoCode(plan.getEmbryoCode());
                item.setStructureName(plan.getStructureName());
                item.setMonthlyPlanQty(plan.getPlanQty());
                item.setCompletedQty(plan.getCompletedQty() != null ? plan.getCompletedQty() : 0);
                item.setSurplusQty(plan.getPlanQty() - (plan.getCompletedQty() != null ? plan.getCompletedQty() : 0));
                item.setSupplyPriority(plan.getSupplyPriority());
                item.setDeliveryLockDate(plan.getDeliveryLockDate());
                return item;
            })
            .collect(Collectors.toList());

        context.setMonthPlanItems(items);
        logger.info("加载月生产计划，factoryCode: {}, planMonth: {}, 条数: {}", factoryCode, planMonth, items.size());
    }

    /**
     * 加载可用硫化机台列表
     *
     * @param context 排程上下文
     */
    public void loadMachineInfo(ScheduleContext context) {
        String factoryCode = context.getFactoryCode();
        List<LhMachineInfo> machines = machineInfoMapper.selectAvailableMachines(factoryCode, "1"); // 1-可用

        if (machines == null || machines.isEmpty()) {
            logger.warn("未找到可用硫化机台，factoryCode: {}", factoryCode);
            context.setAvailableMachines(new ArrayList<>());
            return;
        }

        List<ScheduleContext.MachineInfo> machineInfos = machines.stream()
            .map(machine -> {
                ScheduleContext.MachineInfo info = new ScheduleContext.MachineInfo();
                info.setMachineCode(machine.getLhMachineCode());
                info.setMachineName(machine.getLhMachineName());
                info.setMouldCount(machine.getMouldCount());
                info.setStatus(machine.getStatus());
                // 定点机台信息后续加载
                info.setAllowedSpecs(new ArrayList<>());
                info.setRestrictedSpecs(new ArrayList<>());
                return info;
            })
            .collect(Collectors.toList());

        context.setAvailableMachines(machineInfos);
        logger.info("加载可用硫化机台，factoryCode: {}, 数量: {}", factoryCode, machineInfos.size());
    }

    /**
     * 加载SKU与模具关系映射
     *
     * @param context 排程上下文
     */
    public void loadSkuMouldMapping(ScheduleContext context) {
        List<String> materialCodes = context.getMonthPlanItems().stream()
            .map(ScheduleContext.MonthPlanItem::getMaterialCode)
            .distinct()
            .collect(Collectors.toList());

        if (materialCodes.isEmpty()) {
            context.setSkuMouldMapping(new HashMap<>());
            return;
        }

        List<MdmSkuMouldRel> mouldRels = skuMouldRelMapper.selectByMaterialCodeList(materialCodes);

        Map<String, List<String>> mapping = new HashMap<>();
        for (MdmSkuMouldRel rel : mouldRels) {
            String materialCode = rel.getMaterialCode();
            if (!mapping.containsKey(materialCode)) {
                mapping.put(materialCode, new ArrayList<>());
            }
            mapping.get(materialCode).add(rel.getMouldNo());
        }

        context.setSkuMouldMapping(mapping);
        logger.info("加载SKU模具关系，SKU数量: {}, 关系数: {}", materialCodes.size(), mapping.size());
    }

    /**
     * 加载SKU日硫化产能
     *
     * @param context 排程上下文
     */
    public void loadSkuCapacity(ScheduleContext context) {
        List<String> materialCodes = context.getMonthPlanItems().stream()
            .map(ScheduleContext.MonthPlanItem::getMaterialCode)
            .distinct()
            .collect(Collectors.toList());

        if (materialCodes.isEmpty()) {
            context.setSkuCapacityMap(new HashMap<>());
            return;
        }

        List<MdmSkuLhCapacity> capacities = skuLhCapacityMapper.selectByMaterialCodeList(materialCodes);

        Map<String, ScheduleContext.SkuCapacity> capacityMap = capacities.stream()
            .map(cap -> {
                ScheduleContext.SkuCapacity capacity = new ScheduleContext.SkuCapacity();
                capacity.setMaterialCode(cap.getMaterialCode());
                capacity.setLhTime(cap.getLhTime());
                capacity.setShiftCapacity(cap.getShiftCapacity());
                capacity.setDailyCapacity(cap.getDailyCapacity());
                return capacity;
            })
            .collect(Collectors.toMap(ScheduleContext.SkuCapacity::getMaterialCode, c -> c));

        context.setSkuCapacityMap(capacityMap);
        logger.info("加载SKU硫化产能，数量: {}", capacityMap.size());
    }

    /**
     * 加载工作日历
     *
     * @param context 排程上下文
     */
    public void loadWorkCalendar(ScheduleContext context) {
        String factoryCode = context.getFactoryCode();
        Date scheduleDate = context.getScheduleDate();

        // 加载T日、T+1日、T+2日的工作日历
        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduleDate);
        List<Date> dateRange = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            dateRange.add(cal.getTime());
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        List<MdmWorkCalendar> calendars = new ArrayList<>();
        for (Date date : dateRange) {
            List<MdmWorkCalendar> dayCalendars = workCalendarMapper.selectByDate(factoryCode, date);
            if (dayCalendars != null && !dayCalendars.isEmpty()) {
                calendars.addAll(dayCalendars);
            }
        }

        List<ScheduleContext.WorkCalendar> workCalendars = calendars.stream()
            .map(cal2 -> {
                ScheduleContext.WorkCalendar wc = new ScheduleContext.WorkCalendar();
                wc.setWorkDate(cal2.getWorkDate());
                wc.setShiftClass(cal2.getShiftClass());
                wc.setWorkStatus(cal2.getWorkStatus());
                return wc;
            })
            .collect(Collectors.toList());

        context.setWorkCalendars(workCalendars);
        logger.info("加载工作日历，数量: {}", workCalendars.size());
    }

    /**
     * 加载设备计划停机
     *
     * @param context 排程上下文
     */
    public void loadDevicePlanShut(ScheduleContext context) {
        String factoryCode = context.getFactoryCode();
        Date scheduleDate = context.getScheduleDate();

        // 加载T日、T+1日、T+2日的设备停机计划
        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduleDate);
        Date startDate = cal.getTime();
        cal.add(Calendar.DAY_OF_MONTH, 3);
        Date endDate = cal.getTime();

        List<MdmDevicePlanShut> deviceShuts = devicePlanShutMapper.selectByDateRange(factoryCode, startDate, endDate);

        List<ScheduleContext.DevicePlanShut> shuts = deviceShuts.stream()
            .map(ds -> {
                ScheduleContext.DevicePlanShut shut = new ScheduleContext.DevicePlanShut();
                shut.setMachineCode(ds.getLhMachineCode());
                shut.setPlanStartTime(ds.getPlanStartTime());
                shut.setPlanEndTime(ds.getPlanEndTime());
                shut.setShutType(ds.getShutType());
                return shut;
            })
            .collect(Collectors.toList());

        context.setDevicePlanShuts(shuts);
        logger.info("加载设备计划停机，数量: {}", shuts.size());
    }

    /**
     * 加载模具清洗计划
     *
     * @param context 排程上下文
     */
    public void loadCleaningPlan(ScheduleContext context) {
        String factoryCode = context.getFactoryCode();
        Date scheduleDate = context.getScheduleDate();

        // 加载T日、T+1日、T+2日的清洗计划
        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduleDate);
        Date startDate = cal.getTime();
        cal.add(Calendar.DAY_OF_MONTH, 3);
        Date endDate = cal.getTime();

        List<LhCleaningPlan> cleaningPlans = cleaningPlanMapper.selectByDateRange(factoryCode, startDate, endDate);

        List<ScheduleContext.CleaningPlan> plans = cleaningPlans.stream()
            .map(cp -> {
                ScheduleContext.CleaningPlan plan = new ScheduleContext.CleaningPlan();
                plan.setMouldNo(cp.getMouldNo());
                plan.setCleaningType(cp.getCleaningType());
                plan.setPlanDate(cp.getPlanDate());
                plan.setDuration(cp.getDuration());
                return plan;
            })
            .collect(Collectors.toList());

        context.setCleaningPlans(plans);
        logger.info("加载模具清洗计划，数量: {}", plans.size());
    }

    /**
     * 加载硫化参数配置
     *
     * @param context 排程上下文
     */
    public void loadLhParams(ScheduleContext context) {
        // 参数编码列表
        List<String> paramCodes = Arrays.asList(
            "MOULD_CHANGE_PREHEAT_TIME",       // 换模预热时间
            "OTHER_TIME",                      // 其他时间
            "FIRST_CHECK_TIME",                // 首检时间
            "FORMING_FIRST_CHECK_TIME",        // 成型首检时间
            "DAILY_MOULD_CHANGE_LIMIT",        // 每日换模限制
            "MORNING_MOULD_CHANGE_LIMIT",      // 早班换模限制
            "AFTERNOON_MOULD_CHANGE_LIMIT",    // 中班换模限制
            "DRY_ICE_CLEANING_CAPACITY",       // 干冰清洗能力
            "SAND_BLASTING_CAPACITY",          // 喷砂清洗能力
            "TAIL_OFF_DAYS",                   // 收尾判定天数
            "CLEANING_WARNING_DAYS",          // 清洗预警天数
            "MACHINE_CHANGE_THRESHOLD",       // 换机阈值
            "TAIL_OFF_TOLERANCE",             // 收尾时间容差
            "SHIFT1_START_TIME",              // 早班开始时间
            "SHIFT1_END_TIME",                // 早班结束时间
            "SHIFT2_START_TIME",              // 中班开始时间
            "SHIFT2_END_TIME",                // 中班结束时间
            "SHIFT3_START_TIME",              // 夜班开始时间
            "SHIFT3_END_TIME",                // 夜班结束时间
            "NEW_SKU_FIRST_SHIFT_QTY",        // 新规格首班计划量
            "NEW_SKU_FIRST_QTY"               // 新规格首条数
        );

        List<LhParams> params = lhParamsMapper.selectByParamCodeList(paramCodes);
        Map<String, String> paramMap = params.stream()
            .collect(Collectors.toMap(LhParams::getParamCode, LhParams::getParamValue, (v1, v2) -> v1));

        ScheduleContext.LhParams lhParams = new ScheduleContext.LhParams();

        // 解析参数值
        if (paramMap.containsKey("MOULD_CHANGE_PREHEAT_TIME")) {
            lhParams.setMouldChangePreheatTime(Integer.parseInt(paramMap.get("MOULD_CHANGE_PREHEAT_TIME")));
        }
        if (paramMap.containsKey("OTHER_TIME")) {
            lhParams.setOtherTime(Integer.parseInt(paramMap.get("OTHER_TIME")));
        }
        if (paramMap.containsKey("FIRST_CHECK_TIME")) {
            lhParams.setFirstCheckTime(Integer.parseInt(paramMap.get("FIRST_CHECK_TIME")));
        }
        if (paramMap.containsKey("FORMING_FIRST_CHECK_TIME")) {
            lhParams.setFormingFirstCheckTime(Integer.parseInt(paramMap.get("FORMING_FIRST_CHECK_TIME")));
        }
        if (paramMap.containsKey("DAILY_MOULD_CHANGE_LIMIT")) {
            lhParams.setDailyMouldChangeLimit(Integer.parseInt(paramMap.get("DAILY_MOULD_CHANGE_LIMIT")));
        }
        if (paramMap.containsKey("MORNING_MOULD_CHANGE_LIMIT")) {
            lhParams.setMorningMouldChangeLimit(Integer.parseInt(paramMap.get("MORNING_MOULD_CHANGE_LIMIT")));
        }
        if (paramMap.containsKey("AFTERNOON_MOULD_CHANGE_LIMIT")) {
            lhParams.setAfternoonMouldChangeLimit(Integer.parseInt(paramMap.get("AFTERNOON_MOULD_CHANGE_LIMIT")));
        }
        if (paramMap.containsKey("DRY_ICE_CLEANING_CAPACITY")) {
            lhParams.setDryIceCleaningCapacity(Integer.parseInt(paramMap.get("DRY_ICE_CLEANING_CAPACITY")));
        }
        if (paramMap.containsKey("SAND_BLASTING_CAPACITY")) {
            lhParams.setSandBlastingCapacity(Integer.parseInt(paramMap.get("SAND_BLASTING_CAPACITY")));
        }
        if (paramMap.containsKey("TAIL_OFF_DAYS")) {
            lhParams.setTailOffDays(Integer.parseInt(paramMap.get("TAIL_OFF_DAYS")));
        }
        if (paramMap.containsKey("CLEANING_WARNING_DAYS")) {
            lhParams.setCleaningWarningDays(Integer.parseInt(paramMap.get("CLEANING_WARNING_DAYS")));
        }
        if (paramMap.containsKey("MACHINE_CHANGE_THRESHOLD")) {
            lhParams.setMachineChangeThreshold(Integer.parseInt(paramMap.get("MACHINE_CHANGE_THRESHOLD")));
        }
        if (paramMap.containsKey("TAIL_OFF_TOLERANCE")) {
            lhParams.setTailOffTolerance(Integer.parseInt(paramMap.get("TAIL_OFF_TOLERANCE")));
        }

        // 如果参数不存在，使用默认值
        if (lhParams.getMouldChangePreheatTime() == null) {
            lhParams.setMouldChangePreheatTime(4);
        }
        if (lhParams.getOtherTime() == null) {
            lhParams.setOtherTime(4);
        }
        if (lhParams.getFirstCheckTime() == null) {
            lhParams.setFirstCheckTime(1);
        }
        if (lhParams.getDailyMouldChangeLimit() == null) {
            lhParams.setDailyMouldChangeLimit(15);
        }
        if (lhParams.getMorningMouldChangeLimit() == null) {
            lhParams.setMorningMouldChangeLimit(8);
        }
        if (lhParams.getAfternoonMouldChangeLimit() == null) {
            lhParams.setAfternoonMouldChangeLimit(7);
        }
        if (lhParams.getTailOffDays() == null) {
            lhParams.setTailOffDays(3);
        }

        context.setLhParams(lhParams);
        logger.info("加载硫化参数配置");
    }

    /**
     * 加载前日MES硫化在机信息
     *
     * @param context 排程上下文
     */
    public void loadPreviousDayOnlineInfo(ScheduleContext context) {
        String factoryCode = context.getFactoryCode();
        Date scheduleDate = context.getScheduleDate();

        // 查询前一日的在机信息
        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduleDate);
        cal.add(Calendar.DAY_OF_MONTH, -1);
        Date queryDate = cal.getTime();

        List<MdmLhMachineOnlineInfo> onlineInfos = machineOnlineInfoMapper.selectLatestOnlineInfo(factoryCode, queryDate);

        List<ScheduleContext.MachineOnlineInfo> infos = onlineInfos.stream()
            .map(oi -> {
                ScheduleContext.MachineOnlineInfo info = new ScheduleContext.MachineOnlineInfo();
                info.setMachineCode(oi.getLhMachineCode());
                info.setMaterialCode(oi.getMaterialCode());
                info.setOnlineDate(oi.getOnlineDate());
                info.setOnlineQty(oi.getProducedQty());
                return info;
            })
            .collect(Collectors.toList());

        context.setPreviousDayOnlineInfos(infos);
        logger.info("加载前日MES硫化在机信息，数量: {}", infos.size());
    }

    /**
     * 加载月底计划余量
     *
     * @param context 排程上下文
     */
    public void loadMonthSurplusMap(ScheduleContext context) {
        // 月底计划余量 = 月度计划量 - 已完成数量
        Map<String, Integer> surplusMap = new HashMap<>();

        if (context.getMonthPlanItems() != null) {
            for (ScheduleContext.MonthPlanItem item : context.getMonthPlanItems()) {
                surplusMap.put(item.getMaterialCode(), item.getSurplusQty());
            }
        }

        context.setMonthSurplusMap(surplusMap);
        logger.info("加载月底计划余量，数量: {}", surplusMap.size());
    }

    /**
     * 加载胎胚库存
     * 此方法需要调用成型排程接口获取实时胎胚库存
     *
     * @param context 排程上下文
     */
    public void loadEmbryoStock(ScheduleContext context) {
        // 方式1: 从上下文获取（如果有预设置的胎胚库存）
        Map<String, Integer> embryoStockMap = context.getEmbryoStockMap();
        if (embryoStockMap == null) {
            embryoStockMap = new HashMap<>();
        }

        // 方式2: TODO - 从成型排程接口获取实时胎胚库存
        // 接口路径示例: /api/forming/embryo-stock
        // 请求参数: factoryCode, scheduleDate
        // 返回格式: Map<materialCode, stockQty>
        try {
            // 模拟调用接口（实际需要通过HTTP或Feign调用）
            // ResponseEntity<Map> response = restTemplate.getForObject(
            //     "http://aps-forming-service/api/embryo-stock?factoryCode={factoryCode}&date={date}",
            //     Map.class, context.getFactoryCode(), context.getScheduleDate());

            // 如果接口调用成功，合并到embryoStockMap
            // if (response != null && response.getBody() != null) {
            //     embryoStockMap.putAll(response.getBody());
            // }

            logger.info("胎胚库存加载完成，预留接口等待调用成型系统");
        } catch (Exception e) {
            logger.warn("调用成型排程接口获取胎胚库存失败，将使用内存数据: {}", e.getMessage());
        }

        // 设置到上下文
        context.setEmbryoStockMap(embryoStockMap);
        logger.info("加载胎胚库存，数量: {}", embryoStockMap.size());
    }

    /**
     * 加载硫化机胶囊使用次数
     * 数据从MES获取，用于判断胶囊使用状态
     *
     * @param context 排程上下文
     */
    public void loadCapsuleUsageCount(ScheduleContext context) {
        Map<String, Integer> capsuleUsageCount = new HashMap<>();

        if (context.getAvailableMachines() != null) {
            // 初始化默认值为0
            for (ScheduleContext.MachineInfo machine : context.getAvailableMachines()) {
                capsuleUsageCount.put(machine.getMachineCode(), 0);
            }

            // TODO - 从MES接口获取实际胶囊使用次数
            // 接口路径示例: /api/mes/capsule-usage
            // 请求参数: factoryCode, machineCodes
            // 返回格式: List<CapsuleUsageDTO>
            try {
                // 模拟调用接口
                // ResponseEntity<List<CapsuleUsage>> response = restTemplate.exchange(
                //     "http://mes-service/api/capsule-usage",
                //     HttpMethod.POST, entity, new ParameterizedTypeReference<List<CapsuleUsage>>() {});

                // 如果接口调用成功，更新实际使用次数
                // for (CapsuleUsage usage : response.getBody()) {
                //     capsuleUsageCount.put(usage.getMachineCode(), usage.getUsageCount());
                // }

                logger.info("胶囊使用次数加载完成，预留接口等待调用MES系统");
            } catch (Exception e) {
                logger.warn("调用MES接口获取胶囊使用次数失败，将使用默认值: {}", e.getMessage());
            }
        }

        context.setCapsuleUsageCount(capsuleUsageCount);
        logger.info("加载硫化机胶囊使用次数，数量: {}",
            context.getCapsuleUsageCount() != null ? context.getCapsuleUsageCount().size() : 0);
    }

    /**
     * 获取胎胚库存（供外部服务调用）
     *
     * @param factoryCode   分厂编号
     * @param scheduleDate  排程日期
     * @return 胎胚库存映射
     */
    public Map<String, Integer> getEmbryoStock(String factoryCode, Date scheduleDate) {
        Map<String, Integer> stockMap = new HashMap<>();
        // TODO: 调用成型排程接口获取
        logger.info("获取胎胚库存: factoryCode={}, date={}", factoryCode, scheduleDate);
        return stockMap;
    }

    /**
     * 获取硫化机胶囊使用次数（供外部服务调用）
     *
     * @param factoryCode  分厂编号
     * @param machineCodes 机台编号列表
     * @return 机台胶囊使用次数映射
     */
    public Map<String, Integer> getCapsuleUsageCount(String factoryCode, List<String> machineCodes) {
        Map<String, Integer> usageMap = new HashMap<>();
        // TODO: 调用MES接口获取
        logger.info("获取胶囊使用次数: factoryCode={}, machines={}", factoryCode, machineCodes);
        return usageMap;
    }

    /**
     * 加载所有基础数据
     *
     * @param context 排程上下文
     */
    public void loadAllData(ScheduleContext context) {
        logger.info("开始加载硫化排程基础数据...");
        long startTime = System.currentTimeMillis();

        loadMonthPlan(context);
        loadMachineInfo(context);
        loadSkuMouldMapping(context);
        loadSkuCapacity(context);
        loadWorkCalendar(context);
        loadDevicePlanShut(context);
        loadCleaningPlan(context);
        loadLhParams(context);
        loadPreviousDayOnlineInfo(context);
        loadMonthSurplusMap(context);
        loadEmbryoStock(context);
        loadCapsuleUsageCount(context);

        long endTime = System.currentTimeMillis();
        logger.info("硫化排程基础数据加载完成，耗时: {} ms", endTime - startTime);
    }
}