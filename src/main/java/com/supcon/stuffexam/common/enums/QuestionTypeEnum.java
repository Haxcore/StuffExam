package com.supcon.stuffexam.common.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * 题型枚举
 */
@Getter
public enum QuestionTypeEnum {

    // 选择题
    MULTIPLE_CHOICE("multiple_choice"),

    // 判断题
    TRUE_FALSE("true_false"),

    // 填空题
    BLANK_FILLING("blank_filling"),

    // 主观题
    SUBJECTIVE("subjective");

    // 合法的题目类型
    public static final List<String> VALID_QUESTION_TYPE = new ArrayList<>();

    static {
        VALID_QUESTION_TYPE.add(MULTIPLE_CHOICE.getCode());
        VALID_QUESTION_TYPE.add(TRUE_FALSE.getCode());
        VALID_QUESTION_TYPE.add(BLANK_FILLING.getCode());
        VALID_QUESTION_TYPE.add(SUBJECTIVE.getCode());
    }

    private final String code;

    QuestionTypeEnum(String code) {
        this.code = code;
    }
}
