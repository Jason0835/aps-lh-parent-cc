package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 硫化排程日志实体类
 * 表名：T_LH_SCHEDULE_PROCESS_LOG
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_LH_SCHEDULE_PROCESS_LOG")
public class LhScheduleProcessLog extends BaseEntity {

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
     * 操作类型（INSERT-插入；UPDATE-更新；DELETE-删除；RELEASE-发布；WITHDRAW-撤回）
     */
    @TableField(value = "OPERATION_TYPE")
    private String operationType;

    /**
     * 操作表名
     */
    @TableField(value = "TABLE_NAME")
    private String tableName;

    /**
     * 操作记录ID
     */
    @TableField(value = "RECORD_ID")
    private Long recordId;

    /**
     * 操作前值
     */
    @TableField(value = "BEFORE_VALUE")
    private String beforeValue;

    /**
     * 操作后值
     */
    @TableField(value = "AFTER_VALUE")
    private String afterValue;

    /**
     * 操作人
     */
    @TableField(value = "OPERATOR")
    private String operator;

    /**
     * 操作时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "OPERATE_TIME")
    private Date operateTime;

    /**
     * IP地址
     */
    @TableField(value = "IP_ADDRESS")
    private String ipAddress;
}