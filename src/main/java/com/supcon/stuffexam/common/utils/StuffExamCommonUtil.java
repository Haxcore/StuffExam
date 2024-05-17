package com.supcon.stuffexam.common.utils;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

/**
 * 工具类
 */
@Slf4j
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

    /**
     * 获取管理员token
     * @return
     */
    public static String getAdminToken(String url, String defaultValue) {
        if (CharSequenceUtil.isNotBlank(defaultValue)) {
            return defaultValue;
        }
        final HttpResponse adminTokenResponse = StuffExamRequestUtil.json(url);
        if (adminTokenResponse == null || adminTokenResponse.getStatus() != 200) {
            throw new ServerException(ServerCodeMessage.serverError("获取管理员token失败，请联系管理员"));
        }
        final String body = adminTokenResponse.body();
        if (CharSequenceUtil.isNotBlank(body)) {
            try {
                final JSONObject jsonObject = JSON.parseObject(body);
                return jsonObject.getString("token");
            } catch (Exception e) {
                log.error("解析管理员token失败，", e);
                throw new ServerException(ServerCodeMessage.serverError("解析管理员token失败，请联系管理员"));
            }
        }
        throw new ServerException(ServerCodeMessage.serverError("获取管理员token为空，请联系管理员"));
    }
}
