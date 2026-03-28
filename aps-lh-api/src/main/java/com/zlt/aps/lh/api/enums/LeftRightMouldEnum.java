package com.zlt.aps.lh.api.enums;

import lombok.Getter;

/**
 * 左右模枚举
 */
@Getter
public enum LeftRightMouldEnum {

    /**
     * 左模
     */
    LEFT("L", "左模"),

    /**
     * 右模
     */
    RIGHT("R", "右模"),

    /**
     * 双模
     */
    DOUBLE("LR", "双模");

    private final String code;
    private final String desc;

    LeftRightMouldEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}