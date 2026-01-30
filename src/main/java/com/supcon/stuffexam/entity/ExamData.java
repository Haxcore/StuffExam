package com.supcon.stuffexam.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.supcon.system.base.entity.BasicUserEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
@EqualsAndHashCode(callSuper = true)
@TableName("exam_data")
@ApiModel(value = "考试数据表-数据库基础实体", description = "考试数据表")
@Accessors(chain = true)
public class ExamData extends BasicUserEntity<String, Long> {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "考试类型", example = "1")
    private Integer examType;

    @ApiModelProperty(value = "考试人", example = "考试人", required = true)
    private String testMan;

    @ApiModelProperty(value = "考试配置表id")
    private Long examConfigId;

    @ApiModelProperty(value = "考试次数")
    private Integer testCount;

    @ApiModelProperty(value = "最后一次考试分数")
    private BigDecimal score;

    @ApiModelProperty(value = "用户作答")
    private String answer;

    @ApiModelProperty(value = "开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "是否通过，0-未通过，1-通过")
    private Integer isPass;

}