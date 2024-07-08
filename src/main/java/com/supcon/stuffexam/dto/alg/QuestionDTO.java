package com.supcon.stuffexam.dto.alg;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import java.util.List;

/**
 * 问题答案DTO
 */
@Data
public class QuestionDTO {

    private String type;

    private String question;

    @JsonAlias(value = {"answer_optional", "answerOptional"})
    private List<String> answerOptional;

    private String answer;

    private String explain;
}
