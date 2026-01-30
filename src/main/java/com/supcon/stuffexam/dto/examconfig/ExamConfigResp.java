package com.supcon.stuffexam.dto.examconfig;

import com.supcon.stuffexam.dto.faultdata.FaultDataResp;
import com.supcon.stuffexam.dto.file.FileDTO;
import com.supcon.system.base.entity.BasicUserEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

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
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "考试配置表-数据响应模型", description = "考试配置表")
public class ExamConfigResp extends BasicUserEntity<String, Long> {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "考试名称", example = "考试名称", required = true)
    private String examName;

    @ApiModelProperty(value = "考试类型", example = "1")
    private Integer examType;

    @ApiModelProperty(value = "操作对象，流程图", example = "操作对象，流程图")
    private String dtFlowId;

    @ApiModelProperty(value = "题型", example = "题型")
    private String questionTypes;

    @ApiModelProperty(value = "文件来源，0-知识库，1-本地")
    private Integer sourceType;

    @ApiModelProperty(value = "上传文件列表", example = "上传文件列表")
    private String fileList;

    @ApiModelProperty(value = "合格分数")
    private BigDecimal passMark;

    @ApiModelProperty(value = "考试限时（min）")
    private Integer timeLimit;

    @ApiModelProperty(value = "考试人员")
    private String examinee;

    @ApiModelProperty(value = "考试对象", example = "考试对象")
    private String testObjects;

    @ApiModelProperty(value = "状态，-1-生成失败，1-生成中，2-待发布，3-已发布")
    private Integer testState;

    @ApiModelProperty(value = "算法试题生成失败原因")
    private String algFailReason;

    @ApiModelProperty(value = "算法返回结果(无答案的)")
    private String algResult;

    @ApiModelProperty(value = "算法返回结果")
    private String algTaskId;

    @ApiModelProperty(value = "OTS考试id")
    private String otsExamId;

    @ApiModelProperty(value = "总题数")
    private Integer totalQuestionNum;

    @ApiModelProperty(value = "总分")
    private BigDecimal totalScore;

    @ApiModelProperty(value = "文件列表")
    private List<FileDTO> fileDTOList;

    @ApiModelProperty(value = "故障考试信息")
    private List<FaultDataResp> faultDataRespList;

    @ApiModelProperty(value = "OTS考试配置是否有更新")
    private Integer hasUpdate;

    @ApiModelProperty(value = "培训信息id")
    private Long trainingInfoId;
}