package com.supcon.stuffexam.common.utils;

import com.supcon.stuffexam.dto.examconfig.QuestionTypeParseDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Set;

/**
 * 工具类
 */
@Slf4j
public class StuffExamCommonUtil {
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
