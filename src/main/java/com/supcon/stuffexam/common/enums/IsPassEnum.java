package com.supcon.stuffexam.common.enums;

import lombok.Getter;

/**
 * 考试配置状态枚举
 */
@Getter
public enum IsPassEnum {

    // 未通过
    NO(0),

    // 通过
    YES(1);

    private final Integer state;

    IsPassEnum(Integer state) {
        this.state = state;
    }
}
