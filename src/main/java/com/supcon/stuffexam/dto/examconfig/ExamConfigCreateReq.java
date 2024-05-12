package com.supcon.stuffexam.dto.examconfig;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * <p>
 * 考试配置表
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@Data
@ApiModel(value = "考试配置表-数据创建模型", description = "考试配置表")
public class ExamConfigCreateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "{考试名称}：{}")
    @Length(max = 255, message = "{考试名称}：{}")
    @ApiModelProperty(value = "考试名称(最大255字符)", example = "考试名称", required = true)
    private String examName;

    @ApiModelProperty(value = "题型,选择题-判断题-填空题-主观题(最大255字符)", example = "题型,选择题-判断题-填空题-主观题")
    @Length(max = 255, message = "{题型,选择题-判断题-填空题-主观题(最大255字符)}：{}")
    @Pattern(regexp = "^(\\d+)-(\\d+)-(\\d+)-(\\d+)$", message = "{题型,选择题-判断题-填空题-主观题(最大255字符)}: {}")
    private String questionTypes;

    @ApiModelProperty(value = "合格分数")
    private Integer passMark;

    @ApiModelProperty(value = "考试限时（min）")
    private Integer timeLimit;

    @ApiModelProperty(value = "考试对象(最大1024字符)", example = "考试对象")
    @Length(max = 1024, message = "{考试对象(最大1024字符)}：{}")
    private String testObjects;

}