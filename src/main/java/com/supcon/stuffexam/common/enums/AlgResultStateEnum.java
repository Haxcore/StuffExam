package com.supcon.stuffexam.common.enums;

import lombok.Getter;

/**
 * 算法试题生成结果状态
 */
@Getter
public enum AlgResultStateEnum {

    // 生成成功
    SUCCESS(200),

    // 生成中
    GENERATING(2001),

    // 生成失败
    FAILED(2002);

    private final Integer state;

    AlgResultStateEnum(Integer state) {
        this.state = state;
    }
}
