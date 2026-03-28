package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 硫化机台信息实体类
 * 表名：T_LH_MACHINE_INFO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_LH_MACHINE_INFO")
public class LhMachineInfo extends BaseEntity {

    /**
     * 分厂编号
     */
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 硫化机台编号
     */
    @TableField(value = "MACHINE_CODE")
    private String machineCode;

    /**
     * 硫化机台名称
     */
    @TableField(value = "MACHINE_NAME")
    private String machineName;

    /**
     * 硫化机类型
     */
    @TableField(value = "MACHINE_TYPE")
    private String machineType;

    /**
     * 模台数（1-单模；2-双模）
     */
    @TableField(value = "MOULD_COUNT")
    private Integer mouldCount;

    /**
     * 机台状态（NORMAL-正常；MAINTAIN-维保；FAULT-故障；SCRAP-报废）
     */
    @TableField(value = "STATUS")
    private String status;

    /**
     * 所在硫化线
     */
    @TableField(value = "PRODUCTION_LINE")
    private String productionLine;

    /**
     * 胶囊使用次数
     */
    @TableField(value = "CAPSULE_USAGE_COUNT")
    private Integer capsuleUsageCount;

    /**
     * 是否为定点机台（0-否；1-是）
     */
    @TableField(value = "IS_SPECIFY")
    private String isSpecify;
}