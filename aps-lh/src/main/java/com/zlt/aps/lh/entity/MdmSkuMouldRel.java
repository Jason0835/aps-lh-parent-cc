package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * SKU与模具关系实体类
 * 表名：T_MDM_SKU_MOULD_REL
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_MDM_SKU_MOULD_REL")
public class MdmSkuMouldRel extends BaseEntity {

    /**
     * 分厂编号
     */
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 物料编码（SKU）
     */
    @TableField(value = "MATERIAL_CODE")
    private String materialCode;

    /**
     * 物料描述
     */
    @TableField(value = "MATERIAL_DESC")
    private String materialDesc;

    /**
     * 模具号
     */
    @TableField(value = "MOULD_NO")
    private String mouldNo;

    /**
     * 模具大类
     */
    @TableField(value = "MOULD_CATEGORY")
    private String mouldCategory;

    /**
     * 模具状态（NORMAL-正常；CLEANING-清洗中；MAINTENANCE-维保中）
     */
    @TableField(value = "STATUS")
    private String status;

    /**
     * 预计可用时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "AVAILABLE_DATE")
    private Date availableDate;

    /**
     * 是否为共用模具（0-否；1-是）
     */
    @TableField(value = "IS_SHARED")
    private String isShared;

    /**
     * 共用品牌
     */
    @TableField(value = "SHARED_BRANDS")
    private String sharedBrands;

    /**
     * 左/右模标识
     */
    @TableField(value = "LEFT_RIGHT_FLAG")
    private String leftRightFlag;
}