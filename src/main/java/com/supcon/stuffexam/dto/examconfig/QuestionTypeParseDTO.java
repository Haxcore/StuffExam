package com.supcon.stuffexam.dto.examconfig;

import cn.hutool.core.text.CharSequenceUtil;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.validatecomponentchecker.common.utils.StringUtil;
import lombok.Data;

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
        final String[] splits = questionTypes.split(StringUtil.DASH);
        if (splits.length > 0) {
            questionTypeParseDTO.setMultipleChoiceNum(splits[0]);
        }
        if (splits.length > 1) {
            questionTypeParseDTO.setTrueFalseNum(splits[1]);
        }
        if (splits.length > 2) {
            questionTypeParseDTO.setBlankFillingNum(splits[2]);
        }
        if (splits.length > 3) {
            questionTypeParseDTO.setSubjectiveNum(splits[3]);
        }
        return questionTypeParseDTO;
    }
}
