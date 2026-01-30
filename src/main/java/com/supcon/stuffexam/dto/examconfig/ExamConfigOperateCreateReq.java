package com.supcon.stuffexam.dto.examconfig;

import com.supcon.stuffexam.dto.faultdata.FaultDataCreateReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 考试配置表 操作考试
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@Data
@ApiModel(value = "考试配置表-数据创建模型", description = "考试配置表")
public class ExamConfigOperateCreateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "{stuff-exam.examName}：{}")
    @Length(max = 255, message = "{stuff-exam.examName}：{}")
    @ApiModelProperty(value = "考试名称(最大255字符)", example = "考试名称", required = true)
    private String examName;

    @ApiModelProperty(value = "操作对象，流程图", example = "操作对象，流程图")
    @Length(max = 1024, message = "{stuff-exam.dtFlowId}：{}")
    @NotBlank(message = "{stuff-exam.dtFlowId}:{}")
    private String dtFlowId;

    @ApiModelProperty(value = "合格分数")
    @Range(message = "{stuff-exam.passMark}:{}", min = 0)
    private BigDecimal passMark;

    @ApiModelProperty(value = "考试对象(最大1024字符)", example = "考试对象")
    @Length(max = 1024, message = "{stuff-exam.testObjects}：{}")
    private String testObjects;

    @ApiModelProperty(value = "故障集合", example = "故障集合")
    @NotEmpty(message = "{stuff-exam.faultCollection}:{}")
    @Valid
    private List<FaultDataCreateReq> faultDataCreateReqs;

}