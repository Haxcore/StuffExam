package com.supcon.stuffexam.dto.alg;

import cn.hutool.core.collection.CollUtil;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 推送给前端的问题答案DTO
 */
@Data
public class QuestionResponseDTO {

    private String type;

    private String question;

    private List<LabelValue> options;

    @Data
    static class LabelValue {
        private Object value;

        public LabelValue(Object value) {
            this.value = value;
        }
    }

    /**
     * 转QuestionResponseDTO
     */
    public static QuestionResponseDTO toQuestionResponseDTO(QuestionDTO questionDTO) {
        final QuestionResponseDTO questionResponseDTO = new QuestionResponseDTO();
        questionResponseDTO.setType(questionDTO.getType());
        questionResponseDTO.setQuestion(questionDTO.getQuestion());
        final List<LabelValue> options = new ArrayList<>();
        if (CollUtil.isNotEmpty(questionDTO.getAnswerOptional())) {
            for (String option : questionDTO.getAnswerOptional()) {
                options.add(new LabelValue(option));
            }
        }
        questionResponseDTO.setOptions(options);
        return questionResponseDTO;
    }
}
