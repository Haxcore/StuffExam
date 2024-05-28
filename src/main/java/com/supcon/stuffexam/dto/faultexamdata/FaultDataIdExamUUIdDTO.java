package com.supcon.stuffexam.dto.faultexamdata;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

/**
 * 操作考试提交试卷时，需要传递FaultData的id以及开始考试时提交的uuid
 */
@Data
@ApiModel(value = "故障用户测验数据表-提交试卷模型", description = "提交试卷模型")
public class FaultDataIdExamUUIdDTO {

    @NotBlank(message = "{stuff-exam.faultDataId}：{}")
    @Length(max = 255, message = "{stuff-exam.faultDataId}：{}")
    @ApiModelProperty(value = "故障表id", example = "1", required = true)
    private Long faultDataId;

    @NotBlank(message = "{uuid}：{}")
    @Length(max = 255, message = "{uuid}：{}")
    @ApiModelProperty(value = "uuid", example = "uuid", required = true)
    private String uuid;
}
