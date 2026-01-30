package com.supcon.stuffexam.dto.examconfig;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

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
public class ExamConfigQueryReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "考试名称(最大255字符)", example = "考试名称", required = true)
    private String examName;

    @ApiModelProperty(value = "考试类型", example = "1")
    private Integer examType;

    @ApiModelProperty(value = "操作对象，流程图", example = "操作对象，流程图")
    private String dtFlowId;

    @ApiModelProperty(value = "题型(最大1024字符)", example = "题型")
    private String questionTypes;

    @ApiModelProperty(value = "文件来源，0-知识库，1-本地")
    private Integer sourceType;

    @ApiModelProperty(value = "上传文件列表(最大2048字符)", example = "上传文件列表")
    private String fileList;

    @ApiModelProperty(value = "合格分数")
    private BigDecimal passMark;

    @ApiModelProperty(value = "考试限时（min）")
    private Integer timeLimit;

    @ApiModelProperty(value = "考试人员")
    private String examinee;

    @ApiModelProperty(value = "考试对象(最大1024字符)", example = "考试对象")
    private String testObjects;

    @ApiModelProperty(value = "状态，-1-生成失败，1-生成中，2-待发布，3-已发布")
    private Integer testState;

    @ApiModelProperty(value = "算法返回结果")
    private String algResult;

    @ApiModelProperty(value = "算法返回结果")
    private String algTaskId;

    @ApiModelProperty(value = "OTS考试id")
    private String otsExamId;

}