package com.supcon.stuffexam.common.utils;

import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;

import java.io.File;
import java.util.Map;

/**
 * 生成请求体工具
 */
public class StuffExamRequestUtil {
    private StuffExamRequestUtil() {}

    /**
     * 生成form表单请求
     */
    public static HttpResponse multipartForm(String url, String userId, File[] files) {
        return HttpUtil.createPost(url).contentType("multipart/form-data")
            .form("files", files)
            .form("user_id", userId).execute();
    }

    /**
     * 生成json请求
     */
    public static HttpResponse json(String url, Map<String, Object> args) {
        return HttpUtil.createPost(url)
            .contentType("application/json").body(JSON.toJSONString(args)).execute();
    }

    /**
     * 生成form请求
     */
    public static HttpResponse form(String url, Map<String, Object> args) {
        return HttpUtil.createPost(url).contentType("multipart/form-data")
            .form(args).execute();
    }

    /**
     * 生成json请求
     * @param url
     * @return
     */
    public static HttpResponse json(String url) {
        return HttpUtil.createPost(url).execute();
    }

    /**
     * 生成json请求
     */
    public static HttpResponse json(String url, String args) {
        return HttpUtil.createPost(url)
            .contentType("application/json").body(args).execute();
    }

    /**
     * 生成get请求
     * @return
     */
    public static HttpResponse get(String url) {
        return HttpUtil.createGet(url).execute();
    }

}
