package com.supcon.stuffexam.dto.alg;

import com.alibaba.fastjson2.JSON;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotBlank;

/**
 * 测验人提交的问题答案DTO
 */
@Data
public class QuestionTestManDTO {

    @ApiModelProperty(value = "题目类型")
    @NotBlank(message = "{stuff-exam.questionType}: {}")
    private String type;

    @ApiModelProperty(value = "问题")
    @NotBlank(message = "{stuff-exam.question}: {}")
    private String question;

    @ApiModelProperty(value = "答案")
    @NotBlank(message = "{stuff-exam.answer}: {}")
    private String answer;

    @AssertTrue(message = "{stuff-exam.invalidAnswer}")
    public boolean isAnswerValid() {
        try {
            JSON.parseArray(answer);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

}
