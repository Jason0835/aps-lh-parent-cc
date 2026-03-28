package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 工作日历实体类
 * 表名：T_MDM_WORK_CALENDAR
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_MDM_WORK_CALENDAR")
public class MdmWorkCalendar extends BaseEntity {

    /**
     * 分厂编号
     */
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 工序（LH-硫化）
     */
    @TableField(value = "WORK_PROCESS")
    private String workProcess;

    /**
     * 工作日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "WORK_DATE")
    private Date workDate;

    /**
     * 班次（1-早班；2-中班；3-夜班；0-休息）
     */
    @TableField(value = "SHIFT_CLASS")
    private Integer shiftClass;

    /**
     * 工作状态（WORK-生产；REST-休息；HOLIDAY-节假日）
     */
    @TableField(value = "WORK_STATUS")
    private String workStatus;

    /**
     * 班次开始时间
     */
    @TableField(value = "SHIFT_START_TIME")
    private String shiftStartTime;

    /**
     * 班次结束时间
     */
    @TableField(value = "SHIFT_END_TIME")
    private String shiftEndTime;

    /**
     * 可用时间（分钟）
     */
    @TableField(value = "AVAILABLE_MINUTES")
    private Integer availableMinutes;
}