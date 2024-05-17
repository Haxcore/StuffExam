package com.supcon.stuffexam.common.enums;

import lombok.Getter;

/**
 * 考试类型枚举
 */
@Getter
public enum ExamTypeEnum {

    // 知识考试
    ACKNOWLEDGE(1),

    // 操作考试
    OPERATE(2);

    private final Integer type;

    ExamTypeEnum(Integer type) {
        this.type = type;
    }
}
