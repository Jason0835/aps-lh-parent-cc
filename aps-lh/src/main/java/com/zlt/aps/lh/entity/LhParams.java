package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 硫化参数实体类
 * 表名：T_LH_PARAMS
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_LH_PARAMS")
public class LhParams extends BaseEntity {

    /**
     * 参数编码
     */
    @TableField(value = "PARAM_CODE")
    private String paramCode;

    /**
     * 参数名称
     */
    @TableField(value = "PARAM_NAME")
    private String paramName;

    /**
     * 参数值
     */
    @TableField(value = "PARAM_VALUE")
    private String paramValue;

    /**
     * 参数类型（INTEGER-整数；DECIMAL-小数；STRING-字符串；BOOLEAN-布尔）
     */
    @TableField(value = "PARAM_TYPE")
    private String paramType;

    /**
     * 参数说明
     */
    @TableField(value = "PARAM_DESC")
    private String paramDesc;

    /**
     * 排序号
     */
    @TableField(value = "SORT_ORDER")
    private Integer sortOrder;

    /**
     * 是否启用（0-未启用；1-已启用）
     */
    @TableField(value = "IS_ENABLED")
    private String isEnabled;
}