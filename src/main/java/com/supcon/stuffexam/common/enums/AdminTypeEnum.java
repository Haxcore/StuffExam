package com.supcon.stuffexam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author ZRH
 * @version 1.0.0
 * @date 2021/8/24 17:26
 **/
@AllArgsConstructor
@Getter
public enum AdminTypeEnum {

    ROOT(0, "超级管理员"),

    ADMIN(1, "普通管理员"),

    USER(2, "普通用户");

    // 类型
    private final Integer code;

    // 描述
    private final String desc;
}
