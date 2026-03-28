package com.zlt.aps.lh.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * MES硫化在机信息实体类
 * 表名：T_MDM_LH_MACHINE_ONLINE_INFO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "T_MDM_LH_MACHINE_ONLINE_INFO")
public class MdmLhMachineOnlineInfo extends BaseEntity {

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
     * 在机日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "ONLINE_DATE")
    private Date onlineDate;

    /**
     * 在机物料编码
     */
    @TableField(value = "MATERIAL_CODE")
    private String materialCode;

    /**
     * 在机物料描述
     */
    @TableField(value = "MATERIAL_DESC")
    private String materialDesc;

    /**
     * 已生产数量
     */
    @TableField(value = "PRODUCED_QTY")
    private Integer producedQty;

    /**
     * 在产状态（0-已收尾；1-生产中）
     */
    @TableField(value = "ONLINE_STATUS")
    private String onlineStatus;
}