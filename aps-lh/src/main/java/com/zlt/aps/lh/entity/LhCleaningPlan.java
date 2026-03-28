package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 模具清洗计划实体类
 * 表名：T_LH_CLEANING_PLAN
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_LH_CLEANING_PLAN")
public class LhCleaningPlan extends BaseEntity {

    /**
     * 分厂编号
     */
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 模具号
     */
    @TableField(value = "MOULD_NO")
    private String mouldNo;

    /**
     * 清洗类型（DRY_ICE-干冰清洗；SAND_BLASTING-喷砂清洗）
     */
    @TableField(value = "CLEANING_TYPE")
    private String cleaningType;

    /**
     * 计划清洗日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "PLAN_DATE")
    private Date planDate;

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
     * 计划清洗时长（小时）
     */
    @TableField(value = "PLAN_DURATION")
    private Integer planDuration;

    /**
     * 损失产量
     */
    @TableField(value = "LOSS_QTY")
    private Integer lossQty;

    /**
     * 清洗状态（PENDING-待清洗；CLEANING-清洗中；COMPLETED-已完成； Cancelled-已取消）
     */
    @TableField(value = "STATUS")
    private String status;

    /**
     * 关联机台编号
     */
    @TableField(value = "LH_MACHINE_CODE")
    private String lhMachineCode;

    /**
     * 备注
     */
    @TableField(value = "REMARK")
    private String remark;
}