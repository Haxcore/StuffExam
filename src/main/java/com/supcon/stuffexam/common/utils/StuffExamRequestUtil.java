package com.supcon.stuffexam.common.utils;

import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;

import javax.servlet.http.HttpServletRequest;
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
    public static HttpResponse multipartForm(String url, String userId, File[] files, HttpServletRequest httpServletRequest) {
        return StuffExamCommonUtil.setHeaderAcceptLanguage(HttpUtil.createPost(url), httpServletRequest)
            .contentType("multipart/form-data")
            .form(StuffExamCommonUtil.LANGUAGE, httpServletRequest.getHeader(StuffExamCommonUtil.ACCEPT_LANGUAGE))
            .form("files", files)
            .form("user_id", userId).execute();
    }

    /**
     * 生成json请求
     */
    public static HttpResponse json(String url, Map<String, Object> args, HttpServletRequest httpServletRequest) {
        return StuffExamCommonUtil.setHeaderAcceptLanguage(HttpUtil.createPost(url), httpServletRequest)
            .contentType("application/json").body(JSON.toJSONString(args)).execute();
    }

    /**
     * 生成json请求
     */
    public static HttpResponse json(String url, String args, HttpServletRequest httpServletRequest) {
        return StuffExamCommonUtil.setHeaderAcceptLanguage(HttpUtil.createPost(url), httpServletRequest)
            .contentType("application/json").body(args).execute();
    }

    /**
     * 生成get请求
     * @return
     */
    public static HttpResponse get(String url, HttpServletRequest httpServletRequest) {
        return StuffExamCommonUtil.setHeaderAcceptLanguage(HttpUtil.createGet(url), httpServletRequest)
            .execute();
    }

}
