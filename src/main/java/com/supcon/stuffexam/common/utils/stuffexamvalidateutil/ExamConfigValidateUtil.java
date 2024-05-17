package com.supcon.stuffexam.common.utils.stuffexamvalidateutil;

import cn.hutool.core.text.CharSequenceUtil;
import com.supcon.stuffexam.dto.examconfig.QuestionTypeParseDTO;
import com.supcon.systemcomponent.i18n.utils.SupValidationUtil;

import java.util.List;

/**
 * ExamConfig校验
 */
public class ExamConfigValidateUtil {
    private ExamConfigValidateUtil() {}

    public static boolean isQuestionTypesValid(String questionTypes) {
        if (CharSequenceUtil.isNotBlank(questionTypes)) {
            try {
                final List<QuestionTypeParseDTO.ScoreTypeNumDTO> scoreTypeNumDTOS = QuestionTypeParseDTO.ScoreTypeNumDTO.toScoreTypeNumDTOS(questionTypes);
                for (QuestionTypeParseDTO.ScoreTypeNumDTO scoreTypeNumDTO : scoreTypeNumDTOS) {
                    if (Boolean.FALSE.equals(SupValidationUtil.warpValidate(scoreTypeNumDTO).isSuccess())) {
                        return false;
                    }
                }
            } catch (Exception e) {
                return false;
            }
        }
        return true;
    }
}
