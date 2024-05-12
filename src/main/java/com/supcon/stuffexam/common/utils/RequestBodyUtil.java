package com.supcon.stuffexam.common.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;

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
        final HttpRequest post = HttpUtil.createPost(url);
        post.header("content-type", "multipart/form-data");
        post.form("files", files);
        post.form("user_id", userId);
        return post.execute();
    }

    /**
     * 生成form表单请求
     */
    public static HttpResponse form(String url, Map<String, Object> args) {
        final HttpRequest post = HttpUtil.createPost(url);
        post.form(args);
        return post.execute();
    }

}
