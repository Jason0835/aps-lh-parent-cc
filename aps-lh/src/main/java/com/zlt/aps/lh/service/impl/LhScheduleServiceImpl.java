package com.zlt.aps.lh.service.impl;

import com.zlt.aps.lh.decorator.ScheduleLoggingDecorator;
import com.zlt.aps.lh.engine.context.ScheduleContext;
import com.zlt.aps.lh.engine.context.ScheduleResult;
import com.zlt.aps.lh.engine.template.AbstractSchedulingTemplate;
import com.zlt.aps.lh.entity.LhScheduleResult;
import com.zlt.aps.lh.mapper.LhScheduleResultMapper;
import com.zlt.aps.lh.observer.ScheduleObserver;
import com.zlt.aps.lh.service.ILhScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 硫化排程服务实现类
 * 实现硫化排程的核心业务逻辑，包括：
 * - 排程执行
 * - 前置校验
 * - 结果查询
 * - 发布/撤回
 * - 调整/插单
 */
@Service
public class LhScheduleServiceImpl implements ILhScheduleService {

    private static final Logger logger = LoggerFactory.getLogger(LhScheduleServiceImpl.class);

    @Autowired
    private AbstractSchedulingTemplate schedulingTemplate;

    @Autowired
    private ScheduleLoggingDecorator loggingDecorator;

    @Autowired
    private LhScheduleResultMapper scheduleResultMapper;

    @Autowired(required = false)
    private List<ScheduleObserver> observers;

    /**
     * 排程执行入口
     */
    @Override
    public ScheduleResult executeSchedule(Date scheduleDate, String factoryCode) {
        // 构建基础上下文
        ScheduleContext context = new ScheduleContext();
        context.setScheduleDate(scheduleDate);
        context.setFactoryCode(factoryCode);
        context.setScheduleType("T+2");

        return executeSchedule(context);
    }

    @Override
    public ScheduleResult executeSchedule(ScheduleContext context) {
        long startTime = System.currentTimeMillis();
        loggingDecorator.logScheduleStart(context);

        // 注册观察者
        if (observers != null) {
            observers.forEach(schedulingTemplate::attachObserver);
        }

        try {
            // 执行排程
            ScheduleResult result = schedulingTemplate.execute(context);

            loggingDecorator.logScheduleComplete(result);
            return result;

        } catch (Exception e) {
            logger.error("硫化排程执行异常", e);
            ScheduleResult errorResult = new ScheduleResult();
            errorResult.setSuccess(false);
            errorResult.setErrorMessage("排程异常: " + e.getMessage());
            return errorResult;
        }
    }

    /**
     * 前置校验
     * 检查MES下发状态、是否正在排程、数据完整性等
     */
    @Override
    public Map<String, Object> validateSchedule(Date scheduleDate, String factoryCode) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();

        try {
            // 1. 检查是否已有未发布的排程正在进行
            // TODO: 查询是否有相同日期的未发布排程正在执行
            List<LhScheduleResult> existingSchedules = scheduleResultMapper.selectByScheduleDate(scheduleDate, factoryCode);
            if (existingSchedules != null && !existingSchedules.isEmpty()) {
                long unpublishedCount = existingSchedules.stream()
                    .filter(s -> "0".equals(s.getReleaseStatus()))
                    .count();
                if (unpublishedCount > 0) {
                    errors.add("存在未发布的排程结果，请先处理后再进行新排程");
                }
            }

            // 2. 检查月生产计划是否存在
            // TODO: 调用dataService检查是否有可用的月生产计划

            // 3. 检查硫化机台是否可用
            // TODO: 查询可用机台数量，如果为0则报错

            // 4. 检查工作日历是否配置
            // TODO: 检查排程日期的工作日历是否存在

            // 5. 检查关键基础数据是否完整
            // TODO: 检查SKU产能、模具关系等数据是否完整

            if (errors.isEmpty()) {
                result.put("valid", true);
                result.put("message", "校验通过");
            } else {
                result.put("valid", false);
                result.put("message", String.join("; ", errors));
                result.put("errors", errors);
            }

        } catch (Exception e) {
            logger.error("校验异常", e);
            result.put("valid", false);
            result.put("message", "校验异常: " + e.getMessage());
        }

        return result;
    }

    /**
     * 查询排程结果
     */
    @Override
    public ScheduleResult getScheduleResult(String batchNo) {
        logger.info("查询排程结果: {}", batchNo);

        ScheduleResult result = new ScheduleResult();
        result.setSuccess(true);

        try {
            List<LhScheduleResult> scheduleResults = scheduleResultMapper.selectByBatchNo(batchNo);

            if (scheduleResults == null || scheduleResults.isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("未找到排程结果: " + batchNo);
                return result;
            }

            // 转换为结果对象
            for (LhScheduleResult entity : scheduleResults) {
                ScheduleResult.ScheduleResultItem item = new ScheduleResult.ScheduleResultItem();
                item.setLhMachineCode(entity.getLhMachineCode());
                item.setLhMachineName(entity.getLhMachineName());
                item.setMaterialCode(entity.getMaterialCode());
                item.setSpecCode(entity.getSpecCode());
                item.setStructureName(entity.getStructureName());
                item.setMaterialDesc(entity.getMaterialDesc());
                item.setEmbryoCode(entity.getEmbryoCode());
                item.setLhTime(entity.getLhTime());
                item.setScheduleDate(entity.getScheduleDate());
                item.setProductionStatus(entity.getProductionStatus());
                item.setClass1PlanQty(entity.getClass1PlanQty());
                item.setClass1StartTime(entity.getClass1StartTime());
                item.setClass1EndTime(entity.getClass1EndTime());
                item.setClass1FinishQty(entity.getClass1FinishQty());
                item.setClass2PlanQty(entity.getClass2PlanQty());
                item.setClass2StartTime(entity.getClass2StartTime());
                item.setClass2EndTime(entity.getClass2EndTime());
                item.setClass2FinishQty(entity.getClass2FinishQty());
                item.setClass3PlanQty(entity.getClass3PlanQty());
                item.setClass3StartTime(entity.getClass3StartTime());
                item.setClass3EndTime(entity.getClass3EndTime());
                item.setClass3FinishQty(entity.getClass3FinishQty());
                item.setEmbryoStock(entity.getEmbryoStock());

                result.addScheduleResultItem(item);
            }

            result.setBatchNo(batchNo);
            logger.info("查询排程结果成功，数量: {}", scheduleResults.size());

        } catch (Exception e) {
            logger.error("查询排程结果异常", e);
            result.setSuccess(false);
            result.setErrorMessage("查询异常: " + e.getMessage());
        }

        return result;
    }

    /**
     * 发布排程结果到MES
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean releaseSchedule(String batchNo) {
        logger.info("发布排程结果: {}", batchNo);

        try {
            List<LhScheduleResult> scheduleResults = scheduleResultMapper.selectByBatchNo(batchNo);

            if (scheduleResults == null || scheduleResults.isEmpty()) {
                logger.warn("未找到排程结果: {}", batchNo);
                return false;
            }

            // 检查是否都已完成校验
            for (LhScheduleResult result : scheduleResults) {
                // TODO: 发布前校验逻辑
            }

            // 批量更新发布状态为"已发布"
            for (LhScheduleResult result : scheduleResults) {
                scheduleResultMapper.updateReleaseStatus(result.getId(), "1");
            }

            // TODO: 调用MES接口推送排程数据

            logger.info("排程结果发布成功: {}", batchNo);
            return true;

        } catch (Exception e) {
            logger.error("发布排程结果异常", e);
            return false;
        }
    }

    /**
     * 撤回排程结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean withdrawSchedule(String batchNo) {
        logger.info("撤回排程结果: {}", batchNo);

        try {
            List<LhScheduleResult> scheduleResults = scheduleResultMapper.selectByBatchNo(batchNo);

            if (scheduleResults == null || scheduleResults.isEmpty()) {
                logger.warn("未找到排程结果: {}", batchNo);
                return false;
            }

            // 检查是否已经发布，已发布不能撤回
            long releasedCount = scheduleResults.stream()
                .filter(s -> "1".equals(s.getReleaseStatus()))
                .count();

            if (releasedCount > 0) {
                logger.warn("排程结果已发布，不能撤回: {}", batchNo);
                return false;
            }

            // 批量更新状态为"未发布"
            for (LhScheduleResult result : scheduleResults) {
                scheduleResultMapper.updateReleaseStatus(result.getId(), "0");
            }

            logger.info("排程结果撤回成功: {}", batchNo);
            return true;

        } catch (Exception e) {
            logger.error("撤回排程结果异常", e);
            return false;
        }
    }

    /**
     * 手动调整排产计划
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean adjustSchedule(Long scheduleId, Integer newPlanQty) {
        logger.info("调整排产计划: id={}, newPlanQty={}", scheduleId, newPlanQty);

        try {
            // 更新计划数量
            // 需要确定是哪个班次的计划量，这里简化为更新早班
            scheduleResultMapper.updatePlanQty(scheduleId, newPlanQty, 1);

            // 记录调整日志
            // TODO: 记录到LhScheduleProcessLog

            logger.info("调整排产计划成功");
            return true;

        } catch (Exception e) {
            logger.error("调整排产计划异常", e);
            return false;
        }
    }

    /**
     * 插单操作
     * 在已有排程中插入新的生产任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertSchedule(String materialCode, Integer planQty, Date insertDate) {
        logger.info("插入计划: materialCode={}, planQty={}, date={}",
            materialCode, planQty, insertDate);

        try {
            // 1. 校验插单条件
            // - 检查物料是否存在
            // - 检查机台是否可用
            // - 检查模具是否可用
            // - 检查是否超过换模能力

            // 2. 查找合适的机台
            // TODO: 调用机台匹配策略

            // 3. 插入排程记录
            // TODO: 创建新的LhScheduleResult记录

            // 4. 记录日志
            // TODO: 记录插单日志

            logger.info("插入计划成功");
            return true;

        } catch (Exception e) {
            logger.error("插单操作异常", e);
            return false;
        }
    }
}