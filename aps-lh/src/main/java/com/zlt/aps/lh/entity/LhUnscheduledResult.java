package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 硫化未排结果实体类
 * 表名：T_LH_UNSCHEDULED_RESULT
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_LH_UNSCHEDULED_RESULT")
public class LhUnscheduledResult extends BaseEntity {

    /**
     * 分厂编号
     */
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 批次号
     */
    @TableField(value = "BATCH_NO")
    private String batchNo;

    /**
     * 排程日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "SCHEDULE_DATE")
    private Date scheduleDate;

    /**
     * 物料编号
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
     * 产品结构
     */
    @TableField(value = "STRUCTURE_NAME")
    private String structureName;

    /**
     * 未排产原因
     */
    @TableField(value = "UNSCHEDULED_REASON")
    private String unscheduledReason;

    /**
     * 未排产数量
     */
    @TableField(value = "UNSCHEDULED_QTY")
    private Integer unscheduledQty;

    /**
     * 优先级
     */
    @TableField(value = "PRIORITY")
    private Integer priority;
}