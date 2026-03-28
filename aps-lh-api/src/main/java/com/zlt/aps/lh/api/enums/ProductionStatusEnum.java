package com.zlt.aps.lh.api.enums;

import lombok.Getter;

/**
 * 生产状态枚举
 */
@Getter
public enum ProductionStatusEnum {

    /**
     * 未生产
     */
    NOT_PRODUCED("0", "未生产"),

    /**
     * 生产中
     */
    IN_PRODUCTION("1", "生产中"),

    /**
     * 生产完成
     */
    COMPLETED("2", "生产完成");

    private final String code;
    private final String desc;

    ProductionStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}