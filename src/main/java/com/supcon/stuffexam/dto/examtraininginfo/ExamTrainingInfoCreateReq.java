package com.supcon.stuffexam.dto.examtraininginfo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 考试培训信息表
 * @author lijiaxin
 * @date 2026/01/09
 */
@Data
@ApiModel(value = "考试培训信息表-数据创建模型", description = "考试培训信息表")
public class ExamTrainingInfoCreateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull
    @ApiModelProperty(value = "考试id")
    private Long examId;

    @Length(max = 1024)
    @ApiModelProperty(value = "培训对象")
    private String trainingObject;

    @Length(max = 64)
    @ApiModelProperty(value = "培训时间")
    private String trainingTime;

    @Length(max = 1024)
    @ApiModelProperty(value = "培训内容")
    private String trainingContent;

    @Range(min = 0)
    @ApiModelProperty(value = "培训人数")
    private Integer trainingNumber;

    @Length(max = 1024)
    @ApiModelProperty(value = "培训地点")
    private String trainingPlace;

    @Length(max = 1024)
    @ApiModelProperty(value = "授课教师")
    private String teacher;

    @ApiModelProperty(value = "培训情况")
    private String trainingSituation;
}
