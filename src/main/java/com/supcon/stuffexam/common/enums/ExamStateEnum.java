package com.supcon.stuffexam.common.enums;

import lombok.Getter;

/**
 * 考试配置状态枚举
 */
@Getter
public enum ExamStateEnum {

    // 生成失败
    FAILED(-1),

    // 生成中
    GENERATING(1),

    // 待发布
    TOBE_PUBLISHED(2),

    // 已发布
    PUBLISHED(3);

    private final Integer state;

    ExamStateEnum(Integer state) {
        this.state = state;
    }
}
