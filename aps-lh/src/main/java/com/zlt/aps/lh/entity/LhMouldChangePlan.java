package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 模具交替计划实体类
 * 表名：T_LH_MOULD_CHANGE_PLAN
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_LH_MOULD_CHANGE_PLAN")
public class LhMouldChangePlan extends BaseEntity {

    /**
     * 分厂编号
     */
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 硫化排程批次号
     */
    @TableField(value = "BATCH_NO")
    private String batchNo;

    /**
     * 计划日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "PLAN_DATE")
    private Date planDate;

    /**
     * 工单号（规则：CHG+yyyymmdd+3位流水号）
     */
    @TableField(value = "ORDER_NO")
    private String orderNo;

    /**
     * 硫化机台编号
     */
    @TableField(value = "LH_MACHINE_CODE")
    private String lhMachineCode;

    /**
     * 计划顺位
     */
    @TableField(value = "PLAN_SEQUENCE")
    private Integer planSequence;

    /**
     * 左右模（L:左模；R:右模；LR:左右模）
     */
    @TableField(value = "LEFT_RIGHT_MOULD")
    private String leftRightMould;

    /**
     * 前规格物料编码
     */
    @TableField(value = "BEFORE_MATERIAL_CODE")
    private String beforeMaterialCode;

    /**
     * 前规格物料描述
     */
    @TableField(value = "BEFORE_MATERIAL_DESC")
    private String beforeMaterialDesc;

    /**
     * 交替类型（1-正规；2-更换活字块；3-模具干冰清洗；4-模具喷砂清洗）
     */
    @TableField(value = "CHANGE_TYPE")
    private String changeType;

    /**
     * 后规格物料编码
     */
    @TableField(value = "AFTER_MATERIAL_CODE")
    private String afterMaterialCode;

    /**
     * 后规格物料描述
     */
    @TableField(value = "AFTER_MATERIAL_DESC")
    private String afterMaterialDesc;

    /**
     * 模具号
     */
    @TableField(value = "MOULD_NO")
    private String mouldNo;

    /**
     * 计划开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "PLAN_START_TIME")
    private Date planStartTime;

    /**
     * 计划结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "PLAN_END_TIME")
    private Date planEndTime;

    /**
     * 班次（1-早班；2-中班；3-夜班）
     */
    @TableField(value = "SHIFT_CLASS")
    private Integer shiftClass;

    /**
     * 是否发布（0-未发布；1-已发布；2-发布失败）
     */
    @TableField(value = "IS_RELEASE")
    private String isRelease;

    /**
     * 模具交替完成状态（0-未完成；1-已完成）
     */
    @TableField(value = "COMPLETE_STATUS")
    private String completeStatus;

    /**
     * 备注
     */
    @TableField(value = "REMARK")
    private String remark;
}