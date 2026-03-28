package com.zlt.aps.lh.api.enums;

import lombok.Getter;

/**
 * 供应链优先级枚举
 */
@Getter
public enum SupplyPriorityEnum {

    /**
     * 高优先级
     */
    HIGH("1", "高优先级"),

    /**
     * 周期排产
     */
    PERIODIC("2", "周期排产"),

    /**
     * 中优先级
     */
    MEDIUM("3", "中优先级"),

    /**
     * 搭配排产
     */
    MATCHING("4", "搭配排产");

    private final String code;
    private final String desc;

    SupplyPriorityEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}