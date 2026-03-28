package com.zlt.aps.lh.api.enums;

import lombok.Getter;

/**
 * 班次枚举
 */
@Getter
public enum ShiftClassEnum {

    /**
     * 早班
     */
    MORNING(1, "早班", "06:00", "14:00"),

    /**
     * 中班
     */
    AFTERNOON(2, "中班", "14:00", "22:00"),

    /**
     * 夜班
     */
    NIGHT(3, "夜班", "22:00", "06:00");

    private final Integer code;
    private final String desc;
    private final String startTime;
    private final String endTime;

    ShiftClassEnum(Integer code, String desc, String startTime, String endTime) {
        this.code = code;
        this.desc = desc;
        this.startTime = startTime;
        this.endTime = endTime;
    }
}