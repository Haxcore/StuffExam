package com.supcon.stuffexam.dto.alg;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 测验人提交的问题答案DTO
 */
@Data
public class QuestionTestManDTO {

    @ApiModelProperty(value = "题目类型")
    @NotBlank(message = "{题目类型}: {}")
    private String type;

    @ApiModelProperty(value = "问题")
    @NotBlank(message = "{问题}: {}")
    private String question;

    @ApiModelProperty(value = "答案")
    @NotBlank(message = "{答案}: {}")
    private String answer;

}
