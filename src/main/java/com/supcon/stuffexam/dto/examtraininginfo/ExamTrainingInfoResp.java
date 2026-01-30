package com.supcon.stuffexam.dto.examtraininginfo;

import com.supcon.system.base.entity.BasicUserEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 考试培训信息表
 * @author lijiaxin
 * @date 2026/01/09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "考试培训信息表-数据响应模型", description = "考试培训信息表")
public class ExamTrainingInfoResp extends BasicUserEntity<String, Long> {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "考试id")
    private Long examId;

    @ApiModelProperty(value = "培训对象")
    private String trainingObject;

    @ApiModelProperty(value = "培训时间")
    private String trainingTime;

    @ApiModelProperty(value = "培训内容")
    private String trainingContent;

    @ApiModelProperty(value = "培训人数")
    private Integer trainingNumber;

    @ApiModelProperty(value = "培训地点")
    private String trainingPlace;

    @ApiModelProperty(value = "授课教师")
    private String teacher;

    @ApiModelProperty(value = "培训情况")
    private String trainingSituation;
}
