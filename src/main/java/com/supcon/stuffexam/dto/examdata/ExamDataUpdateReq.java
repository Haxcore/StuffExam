package com.supcon.stuffexam.dto.examdata;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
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
@ApiModel(value = "考试数据表-数据更新模型", description = "考试数据表")
public class ExamDataUpdateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "{数据ID}：{}")
    @ApiModelProperty(value = "数据ID", example = "0", required = true)
    private Long id;

    @ApiModelProperty(value = "考试类型", example = "1")
    @Range(message = "{考试类型}:{}", min = 1, max = 2)
    private Integer examType;

    @ApiModelProperty(value = "考试人(最大255字符)", example = "考试人")
    @Length(max = 255, message = "{考试人}：{}")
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