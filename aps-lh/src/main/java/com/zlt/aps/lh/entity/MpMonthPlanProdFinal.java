package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 月生产计划实体类
 * 表名：T_MP_MONTH_PLAN_PROD_FINAL
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_MP_MONTH_PLAN_PROD_FINAL")
public class MpMonthPlanProdFinal extends BaseEntity {

    /**
     * 分厂编号
     */
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 计划月份
     */
    @TableField(value = "PLAN_MONTH")
    private String planMonth;

    /**
     * 物料编码
     */
    @TableField(value = "MATERIAL_CODE")
    private String materialCode;

    /**
     * 物料描述
     */
    @TableField(value = "MATERIAL_DESC")
    private String materialDesc;

    /**
     * 规格代码
     */
    @TableField(value = "SPEC_CODE")
    private String specCode;

    /**
     * 胎胚编码
     */
    @TableField(value = "EMBRYO_CODE")
    private String embryoCode;

    /**
     * 产品结构
     */
    @TableField(value = "STRUCTURE_NAME")
    private String structureName;

    /**
     * 月计划量
     */
    @TableField(value = "MONTHLY_PLAN_QTY")
    private Integer monthlyPlanQty;

    /**
     * 已完成合格量
     */
    @TableField(value = "COMPLETED_QTY")
    private Integer completedQty;

    /**
     * 硫化余量
     */
    @TableField(value = "LH_SURPLUS_QTY")
    private Integer lhSurplusQty;

    /**
     * 供应链优先级（1-高；2-周期；3-中；4-搭配）
     */
    @TableField(value = "SUPPLY_PRIORITY")
    private String supplyPriority;

    /**
     * 销售优先级
     */
    @TableField(value = "SALES_PRIORITY")
    private String salesPriority;

    /**
     * 是否有发货锁定（0-否；1-是）
     */
    @TableField(value = "HAS_DELIVERY_LOCK")
    private String hasDeliveryLock;

    /**
     * 锁定上机日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "LOCK_DATE")
    private Date lockDate;
}