package com.zlt.aps.lh.api.enums;

import lombok.Getter;

/**
 * 换模类型枚举
 */
@Getter
public enum MouldChangeTypeEnum {

    /**
     * 正规换模
     */
    NORMAL("1", "正规"),

    /**
     * 更换活字块
     */
    CHANGE_BLOCK("2", "更换活字块"),

    /**
     * 模具干冰清洗
     */
    DRY_ICE_CLEANING("3", "模具干冰清洗"),

    /**
     * 模具喷砂清洗
     */
    SAND_BLASTING("4", "模具喷砂清洗");

    private final String code;
    private final String desc;

    MouldChangeTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}