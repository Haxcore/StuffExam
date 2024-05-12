package com.supcon.stuffexam.dto.examconfig;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.supcon.stuffexam.common.enums.QuestionTypeEnum;
import com.supcon.stuffexam.entity.ExamConfig;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 问题类型解析
 */
@Data
public class QuestionTypeParseDTO {

    private String multipleChoiceNum = "0";
    private String trueFalseNum = "0";
    private String blankFillingNum = "0";
    private String subjectiveNum = "0";

    /**
     * 转QuestionTypeParseDTO
     */
    public static QuestionTypeParseDTO toQuestionTypeParseDTO(ExamConfig examConfig) {
        final QuestionTypeParseDTO questionTypeParseDTO = new QuestionTypeParseDTO();
        final String questionTypes = examConfig.getQuestionTypes();
        if (CharSequenceUtil.isBlank(questionTypes)) {
            return questionTypeParseDTO;
        }
        final List<ScoreTypeNumDTO> scoreTypeNumDTOS = ScoreTypeNumDTO.toScoreTypeNumDTOS(questionTypes);
        for (ScoreTypeNumDTO scoreTypeNumDTO : scoreTypeNumDTOS) {
            if (QuestionTypeEnum.MULTIPLE_CHOICE_NUM.getCode().equals(scoreTypeNumDTO.getType())) {
                questionTypeParseDTO.setMultipleChoiceNum(String.valueOf(scoreTypeNumDTO.getNum()));
            }
            if (QuestionTypeEnum.TRUE_FALSE.getCode().equals(scoreTypeNumDTO.getType())) {
                questionTypeParseDTO.setTrueFalseNum(String.valueOf(scoreTypeNumDTO.getNum()));
            }
            if (QuestionTypeEnum.BLANK_FILLING_NUM.getCode().equals(scoreTypeNumDTO.getType())) {
                questionTypeParseDTO.setBlankFillingNum(String.valueOf(scoreTypeNumDTO.getNum()));
            }
            if (QuestionTypeEnum.SUBJECTIVE.getCode().equals(scoreTypeNumDTO.getType())) {
                questionTypeParseDTO.setSubjectiveNum(String.valueOf(scoreTypeNumDTO.getNum()));
            }
        }
        return questionTypeParseDTO;
    }

    /**
     * 计算总题数
     */
    public static Integer totalQuestionNum(ExamConfig examConfig) {
        final List<ScoreTypeNumDTO> scoreTypeNumDTOS = ScoreTypeNumDTO.toScoreTypeNumDTOS(examConfig.getQuestionTypes());
        Integer ans = 0;
        for (ScoreTypeNumDTO scoreTypeNumDTO : scoreTypeNumDTOS) {
            ans += scoreTypeNumDTO.getNum();
        }
        return ans;
    }

    /**
     * 计算总分
     */
    public static BigDecimal totalScore(ExamConfig examConfig) {
        final List<ScoreTypeNumDTO> scoreTypeNumDTOS = ScoreTypeNumDTO.toScoreTypeNumDTOS(examConfig.getQuestionTypes());
        BigDecimal ans = new BigDecimal(0);
        for (ScoreTypeNumDTO scoreTypeNumDTO : scoreTypeNumDTOS) {
            ans = ans.add(scoreTypeNumDTO.getScore());
        }
        return ans;
    }

    @Data
    public static class ScoreTypeNumDTO {
        private BigDecimal score;

        private String type;

        private Integer num;

        /**
         * 转ScoreTypeNumDTO
         */
        public static ScoreTypeNumDTO toScoreTypeNumDTO(Object jsonObj) {
            return JSON.to(ScoreTypeNumDTO.class, jsonObj);
        }

        /**
         * 转ScoreTypeNumDTO列表
         */
        public static List<ScoreTypeNumDTO> toScoreTypeNumDTOS(String jsonArray) {
            final List<ScoreTypeNumDTO> scoreTypeNumDTOS = new ArrayList<>();
            if (CharSequenceUtil.isBlank(jsonArray)) {
                return scoreTypeNumDTOS;
            }
            final JSONArray questionTypesJsonArray = JSON.parseArray(jsonArray);
            for (Object obj : questionTypesJsonArray) {
                scoreTypeNumDTOS.add(toScoreTypeNumDTO(obj));
            }
            return scoreTypeNumDTOS;
        }
    }
}
