package com.supcon.stuffexam.common.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.http.HttpRequest;
import com.supcon.stuffexam.dto.examconfig.QuestionTypeParseDTO;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 工具类
 */
@Slf4j
public class StuffExamCommonUtil {

    public static final String ACCEPT_LANGUAGE = "Accept-Language";
    public static final String LANGUAGE = "language";

    private StuffExamCommonUtil() {}

    // 算法接口返回code成功码
    public static final Integer ALG_SUCCESS = 200;

    /**
     * 取交集，看看是否有重合元素
     * @return
     */
    public static <T> Boolean hasRetain(Set<T> s1, Set<T> s2) {
        s1.retainAll(s2);
        return !s1.isEmpty();
    }

    /**
     * 判断是否是英文环境
     */
    public static HttpRequest setHeaderAcceptLanguage(HttpRequest httpRequest, HttpServletRequest httpServletRequest) {
        if (httpServletRequest == null) {
            return httpRequest;
        }
        String lang = httpServletRequest.getHeader(ACCEPT_LANGUAGE);
        httpRequest.header(ACCEPT_LANGUAGE, lang);
        log.warn("当前语言：{},httpRequest.headers:{}", lang, httpRequest.headers());
        return httpRequest;
    }

    /**
     * 判断题数是否合法
     * @param questionTypes
     * @return
     */
    public static boolean isQuestionNumValid(String questionTypes) {
        final List<QuestionTypeParseDTO.ScoreTypeNumDTO> scoreTypeNumDTOS = QuestionTypeParseDTO.ScoreTypeNumDTO.toScoreTypeNumDTOS(questionTypes);
        int totalQuestionNum = 0;
        for (QuestionTypeParseDTO.ScoreTypeNumDTO scoreTypeNumDTO : scoreTypeNumDTOS) {
            totalQuestionNum += scoreTypeNumDTO.getNum();
        }
        return totalQuestionNum >= 1 && totalQuestionNum <= 100;
    }

    /**
     * 截取第skipBatch批次的数据
     * @param originList 原数组
     * @param skipBatch 跳过若干批次
     * @param batchSize 批次大小
     * @param <T>
     * @return
     */
    public static <T> List<T> partition(List<T> originList, int skipBatch, int batchSize) {
        final List<T> resList = new ArrayList<>();
        if (CollUtil.isNotEmpty(originList)) {
            int startIdx = skipBatch * batchSize;
            int endIdx = startIdx + batchSize;
            while (startIdx < endIdx && startIdx < originList.size()) {
                resList.add(originList.get(startIdx));
                ++startIdx;
            }
        }
        return resList;
    }

    /**
     * 计算总批次数
     * @param listSize 列表大小
     * @param batchSize 单批次大小
     * @return
     */
    public static int calcTotalBatchNum(int listSize, int batchSize) {
        int x = listSize / batchSize;
        final int m = listSize % batchSize;
        if (m != 0) {
            x += 1;
        }
        return x;
    }

//    /**
//     * 获取管理员token
//     * @return
//     */
//    public static String getAdminToken(String url, String defaultValue) {
//        if (CharSequenceUtil.isNotBlank(defaultValue)) {
//            return defaultValue;
//        }
//        final HttpResponse adminTokenResponse = StuffExamRequestUtil.json(url);
//        if (adminTokenResponse == null || adminTokenResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
//            throw new ServerException(ServerCodeMessage.serverError("获取管理员token失败，请联系管理员"));
//        }
//        final String body = adminTokenResponse.body();
//        if (CharSequenceUtil.isNotBlank(body)) {
//            try {
//                final JSONObject jsonObject = JSON.parseObject(body);
//                return jsonObject.getString("token");
//            } catch (Exception e) {
//                log.error("解析管理员token失败，", e);
//                throw new ServerException(ServerCodeMessage.serverError("解析管理员token失败，请联系管理员"));
//            }
//        }
//        throw new ServerException(ServerCodeMessage.serverError("获取管理员token为空，请联系管理员"));
//    }
}
