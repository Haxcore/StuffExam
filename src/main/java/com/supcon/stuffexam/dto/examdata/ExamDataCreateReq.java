package com.supcon.stuffexam.dto.examdata;

import com.supcon.stuffexam.dto.alg.QuestionTestManDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 考试数据表
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-12
 */
@Data
@ApiModel(value = "考试数据表-数据创建模型", description = "考试数据表")
public class ExamDataCreateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "考试配置表id")
    @NotNull(message = "{stuff-exam.examConfigId}: {}")
    private Long examConfigId;

    @ApiModelProperty(value = "答案集合")
    @NotEmpty(message = "{stuff-exam.answerCollection}: {}")
    @Valid
    private List<QuestionTestManDTO> questionTestManDTOS;

}