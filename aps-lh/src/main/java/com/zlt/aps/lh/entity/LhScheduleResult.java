package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 硫化排程结果实体类
 * 表名：T_LH_SCHEDULE_RESULT
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_LH_SCHEDULE_RESULT")
public class LhScheduleResult extends BaseEntity {

    /**
     * 分厂编号
     */
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 批次号（规则：LHPC+年月日+3位流水号）
     */
    @TableField(value = "BATCH_NO")
    private String batchNo;

    /**
     * 唯一工单号（规则：LHGD+年月日+3位流水号）
     */
    @TableField(value = "ORDER_NO")
    private String orderNo;

    /**
     * 硫化机台编号
     */
    @TableField(value = "LH_MACHINE_CODE")
    private String lhMachineCode;

    /**
     * 硫化机台名称
     */
    @TableField(value = "LH_MACHINE_NAME")
    private String lhMachineName;

    /**
     * 左右模（L:左模；R:右模；LR:双模）
     */
    @TableField(value = "LEFT_RIGHT_MOULD")
    private String leftRightMould;

    /**
     * 物料编号
     */
    @TableField(value = "MATERIAL_CODE")
    private String materialCode;

    /**
     * 规格代码
     */
    @TableField(value = "SPEC_CODE")
    private String specCode;

    /**
     * 胎胚代码
     */
    @TableField(value = "EMBRYO_CODE")
    private String embryoCode;

    /**
     * 产品结构
     */
    @TableField(value = "STRUCTURE_NAME")
    private String structureName;

    /**
     * 物料描述
     */
    @TableField(value = "MATERIAL_DESC")
    private String materialDesc;

    /**
     * 主物料(胎胚描述)
     */
    @TableField(value = "MAIN_MATERIAL_DESC")
    private String mainMaterialDesc;

    /**
     * 胎胚库存
     */
    @TableField(value = "EMBRYO_STOCK")
    private Integer embryoStock;

    /**
     * 规格描述信息
     */
    @TableField(value = "SPEC_DESC")
    private String specDesc;

    /**
     * 硫化时长 单位：秒
     */
    @TableField(value = "LH_TIME")
    private Integer lhTime;

    /**
     * 日计划数量
     */
    @TableField(value = "DAILY_PLAN_QTY")
    private Integer dailyPlanQty;

    /**
     * 排程日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "SCHEDULE_DATE")
    private Date scheduleDate;

    /**
     * 规格结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "SPEC_END_TIME")
    private Date specEndTime;

    /**
     * 生产状态:0-未生产；1-生产中；2-生产完成
     */
    @TableField(value = "PRODUCTION_STATUS")
    private String productionStatus;

    /**
     * 1班计划量
     */
    @TableField(value = "CLASS1_PLAN_QTY")
    private Integer class1PlanQty;

    /**
     * 1班计划开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "CLASS1_START_TIME")
    private Date class1StartTime;

    /**
     * 1班计划结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "CLASS1_END_TIME")
    private Date class1EndTime;

    /**
     * 1班原因分析
     */
    @TableField(value = "CLASS1_ANALYSIS")
    private String class1Analysis;

    /**
     * 1班完成量
     */
    @TableField(value = "CLASS1_FINISH_QTY")
    private Integer class1FinishQty;

    /**
     * 2班计划量
     */
    @TableField(value = "CLASS2_PLAN_QTY")
    private Integer class2PlanQty;

    /**
     * 2班计划开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "CLASS2_START_TIME")
    private Date class2StartTime;

    /**
     * 2班计划结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "CLASS2_END_TIME")
    private Date class2EndTime;

    /**
     * 2班原因分析
     */
    @TableField(value = "CLASS2_ANALYSIS")
    private String class2Analysis;

    /**
     * 2班完成量
     */
    @TableField(value = "CLASS2_FINISH_QTY")
    private Integer class2FinishQty;

    /**
     * 3班计划量
     */
    @TableField(value = "CLASS3_PLAN_QTY")
    private Integer class3PlanQty;

    /**
     * 3班计划开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "CLASS3_START_TIME")
    private Date class3StartTime;

    /**
     * 3班计划结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "CLASS3_END_TIME")
    private Date class3EndTime;

    /**
     * 3班原因分析
     */
    @TableField(value = "CLASS3_ANALYSIS")
    private String class3Analysis;

    /**
     * 3班完成量
     */
    @TableField(value = "CLASS3_FINISH_QTY")
    private Integer class3FinishQty;

    /**
     * 发布状态：0-未发布；1-已发布；2-发布失败；3-超时失败；4-待发布
     */
    @TableField(value = "RELEASE_STATUS")
    private String releaseStatus;

    /**
     * 发布失败原因
     */
    @TableField(value = "RELEASE_FAIL_REASON")
    private String releaseFailReason;
}