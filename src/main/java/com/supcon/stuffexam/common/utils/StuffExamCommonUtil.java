package com.supcon.stuffexam.common.utils;

import java.util.Set;

/**
 * 工具类
 */
public class StuffExamCommonUtil {
    private StuffExamCommonUtil() {}

    /**
     * 取交集，看看是否有重合元素
     * @return
     */
    public static <T> Boolean hasRetain(Set<T> s1, Set<T> s2) {
        s1.retainAll(s2);
        return !s1.isEmpty();
    }
}
