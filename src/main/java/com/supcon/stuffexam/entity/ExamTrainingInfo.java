package com.supcon.stuffexam.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.supcon.system.base.entity.BasicUserEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 考试培训信息表
 * @author lijiaxin
 * @date 2026/01/09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_training_info")
@ApiModel(value = "考试培训信息表-数据库基础实体", description = "考试培训信息表")
@Accessors(chain = true)
public class ExamTrainingInfo extends BasicUserEntity<String, Long> {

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

    @ApiModelProperty(value = "逻辑删除标志位")
    @TableLogic
    private Integer delFlag;
}
