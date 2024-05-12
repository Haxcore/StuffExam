package com.supcon.stuffexam.common.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;

import java.io.File;
import java.util.Map;

/**
 * 生成请求体工具
 */
public class RequestBodyUtil {
    private RequestBodyUtil() {}

    /**
     * 生成form表单请求
     */
    public static HttpResponse multipartForm(String url, String userId, File[] files) {
        return HttpUtil.createPost(url).contentType("multipart/form-data")
            .form("files", files)
            .form("user_id", userId).execute();
    }

    /**
     * 生成form表单请求
     */
    public static HttpResponse form(String url, Map<String, Object> args) {
        return HttpUtil.createPost(url)
            .contentType("application/json").body(JSON.toJSONString(args)).execute();
    }

}
