package com.supcon.stuffexam.common.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 计算工具类
 */
public class StuffExamCalcUtil {
    private StuffExamCalcUtil() {}

    public static final Integer FOUR = 4;

    public static BigDecimal divide100(BigDecimal bigDecimal) {
        return bigDecimal.divide(new BigDecimal(100), FOUR, RoundingMode.HALF_UP);
    }

}
