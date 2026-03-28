package com.zlt.aps.lh.api.enums;

import lombok.Getter;

/**
 * 发布状态枚举
 */
@Getter
public enum ReleaseStatusEnum {

    /**
     * 未发布
     */
    NOT_RELEASED("0", "未发布"),

    /**
     * 已发布
     */
    RELEASED("1", "已发布"),

    /**
     * 发布失败
     */
    RELEASE_FAILED("2", "发布失败"),

    /**
     * 超时失败
     */
    TIMEOUT_FAILED("3", "超时失败"),

    /**
     * 待发布
     */
    PENDING("4", "待发布");

    private final String code;
    private final String desc;

    ReleaseStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}