package com.zlt.aps.lh.controller;

import com.zlt.aps.lh.engine.context.ScheduleContext;
import com.zlt.aps.lh.engine.context.ScheduleResult;
import com.zlt.aps.lh.service.ILhScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 硫化排程控制器
 */
@RestController
@RequestMapping("/lh/schedule")
public class LhScheduleController {

    private static final Logger logger = LoggerFactory.getLogger(LhScheduleController.class);

    @Autowired
    private ILhScheduleService scheduleService;

    /**
     * 执行硫化排程
     *
     * @param scheduleDate 排程日期
     * @param factoryCode 分厂编号
     * @return 排程结果
     */
    @PostMapping("/execute")
    public Map<String, Object> execute(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date scheduleDate,
            @RequestParam String factoryCode) {

        Map<String, Object> response = new HashMap<>();

        try {
            logger.info("接收排程请求 - 日期: {}, 分厂: {}", scheduleDate, factoryCode);

            // 前置校验
            Map<String, Object> validateResult = scheduleService.validateSchedule(scheduleDate, factoryCode);
            if (!(Boolean) validateResult.get("valid")) {
                response.put("success", false);
                response.put("message", validateResult.get("message"));
                return response;
            }

            // 执行排程
            ScheduleResult result = scheduleService.executeSchedule(scheduleDate, factoryCode);

            response.put("success", result.isSuccess());
            response.put("batchNo", result.getBatchNo());
            response.put("data", result);
            response.put("message", result.isSuccess() ? "排程成功" : result.getErrorMessage());

        } catch (Exception e) {
            logger.error("排程请求处理异常", e);
            response.put("success", false);
            response.put("message", "系统异常: " + e.getMessage());
        }

        return response;
    }

    /**
     * 执行排程（带完整上下文）
     *
     * @param context 排程上下文
     * @return 排程结果
     */
    @PostMapping("/executeWithContext")
    public Map<String, Object> executeWithContext(@RequestBody ScheduleContext context) {

        Map<String, Object> response = new HashMap<>();

        try {
            logger.info("接收排程请求（带上下文）- 日期: {}", context.getScheduleDate());

            ScheduleResult result = scheduleService.executeSchedule(context);

            response.put("success", result.isSuccess());
            response.put("batchNo", result.getBatchNo());
            response.put("data", result);
            response.put("message", result.isSuccess() ? "排程成功" : result.getErrorMessage());

        } catch (Exception e) {
            logger.error("排程请求处理异常", e);
            response.put("success", false);
            response.put("message", "系统异常: " + e.getMessage());
        }

        return response;
    }

    /**
     * 查询排程结果
     *
     * @param batchNo 批次号
     * @return 排程结果
     */
    @GetMapping("/result/{batchNo}")
    public Map<String, Object> getResult(@PathVariable String batchNo) {

        Map<String, Object> response = new HashMap<>();

        try {
            ScheduleResult result = scheduleService.getScheduleResult(batchNo);

            if (result != null) {
                response.put("success", true);
                response.put("data", result);
            } else {
                response.put("success", false);
                response.put("message", "未找到排程结果");
            }

        } catch (Exception e) {
            logger.error("查询排程结果异常", e);
            response.put("success", false);
            response.put("message", "系统异常: " + e.getMessage());
        }

        return response;
    }

    /**
     * 发布排程结果
     *
     * @param batchNo 批次号
     * @return 发布结果
     */
    @PostMapping("/release/{batchNo}")
    public Map<String, Object> release(@PathVariable String batchNo) {

        Map<String, Object> response = new HashMap<>();

        try {
            boolean success = scheduleService.releaseSchedule(batchNo);

            response.put("success", success);
            response.put("message", success ? "发布成功" : "发布失败");

        } catch (Exception e) {
            logger.error("发布排程结果异常", e);
            response.put("success", false);
            response.put("message", "系统异常: " + e.getMessage());
        }

        return response;
    }

    /**
     * 撤回排程结果
     *
     * @param batchNo 批次号
     * @return 撤回结果
     */
    @PostMapping("/withdraw/{batchNo}")
    public Map<String, Object> withdraw(@PathVariable String batchNo) {

        Map<String, Object> response = new HashMap<>();

        try {
            boolean success = scheduleService.withdrawSchedule(batchNo);

            response.put("success", success);
            response.put("message", success ? "撤回成功" : "撤回失败");

        } catch (Exception e) {
            logger.error("撤回排程结果异常", e);
            response.put("success", false);
            response.put("message", "系统异常: " + e.getMessage());
        }

        return response;
    }

    /**
     * 手动调整排产计划
     *
     * @param scheduleId 排产ID
     * @param newPlanQty 新计划量
     * @return 调整结果
     */
    @PostMapping("/adjust")
    public Map<String, Object> adjust(
            @RequestParam Long scheduleId,
            @RequestParam Integer newPlanQty) {

        Map<String, Object> response = new HashMap<>();

        try {
            boolean success = scheduleService.adjustSchedule(scheduleId, newPlanQty);

            response.put("success", success);
            response.put("message", success ? "调整成功" : "调整失败");

        } catch (Exception e) {
            logger.error("调整排产计划异常", e);
            response.put("success", false);
            response.put("message", "系统异常: " + e.getMessage());
        }

        return response;
    }

    /**
     * 插单操作
     *
     * @param materialCode 物料编码
     * @param planQty 计划量
     * @param insertDate 插入日期
     * @return 插单结果
     */
    @PostMapping("/insert")
    public Map<String, Object> insert(
            @RequestParam String materialCode,
            @RequestParam Integer planQty,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date insertDate) {

        Map<String, Object> response = new HashMap<>();

        try {
            boolean success = scheduleService.insertSchedule(materialCode, planQty, insertDate);

            response.put("success", success);
            response.put("message", success ? "插单成功" : "插单失败");

        } catch (Exception e) {
            logger.error("插单操作异常", e);
            response.put("success", false);
            response.put("message", "系统异常: " + e.getMessage());
        }

        return response;
    }
}