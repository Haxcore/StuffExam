package com.supcon.stuffexam.dto.alg;

import lombok.Data;

import java.util.List;

/**
 * 问题答案DTO
 */
@Data
public class QuestionDTO {

    private String type;

    private String question;

    private List<String> answerOptional;

    private String answer;

    private String explain;
}
