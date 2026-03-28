package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 设备计划停机实体类
 * 表名：T_MDM_DEVICE_PLAN_SHUT
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_MDM_DEVICE_PLAN_SHUT")
public class MdmDevicePlanShut extends BaseEntity {

    /**
     * 分厂编号
     */
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 硫化机台编号
     */
    @TableField(value = "LH_MACHINE_CODE")
    private String lhMachineCode;

    /**
     * 停机类型（PREDICTIVE-预防性维护；ACCURACY-精度校验；REPAIR-计划性维修；MAINTENANCE-保养；M/D-不良反馈）
     */
    @TableField(value = "SHUT_TYPE")
    private String shutType;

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
     * 计划停机时长（小时）
     */
    @TableField(value = "PLAN_DURATION")
    private Integer planDuration;

    /**
     * 停机状态（PENDING-待执行；EXECUTING-执行中；COMPLETED-已完成；CANCELLED-已取消）
     */
    @TableField(value = "STATUS")
    private String status;

    /**
     * 备注
     */
    @TableField(value = "REMARK")
    private String remark;
}