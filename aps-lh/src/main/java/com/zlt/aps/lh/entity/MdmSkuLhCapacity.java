package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * SKU日硫化产能实体类
 * 表名：T_MDM_SKU_LH_CAPACITY
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_MDM_SKU_LH_CAPACITY")
public class MdmSkuLhCapacity extends BaseEntity {

    /**
     * 分厂编号
     */
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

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
     * 硫化时间（秒）
     */
    @TableField(value = "LH_TIME")
    private Integer lhTime;

    /**
     * 硫化班产
     */
    @TableField(value = "SHIFT_CAPACITY")
    private Integer shiftCapacity;

    /**
     * 日硫化量
     */
    @TableField(value = "DAILY_CAPACITY")
    private Integer dailyCapacity;

    /**
     * 模台数
     */
    @TableField(value = "MOULD_COUNT")
    private Integer mouldCount;
}