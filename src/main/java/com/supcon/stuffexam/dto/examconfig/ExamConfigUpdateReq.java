package com.supcon.stuffexam.dto.examconfig;

import com.supcon.stuffexam.common.utils.StuffExamCommonUtil;
import com.supcon.stuffexam.common.utils.stuffexamvalidateutil.ExamConfigValidateUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 * 考试配置表 知识考试
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@Data
@ApiModel(value = "考试配置表-数据更新模型", description = "考试配置表")
public class ExamConfigUpdateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "{ID}：{}")
    @ApiModelProperty(value = "数据ID", example = "0", required = true)
    private Long id;

    @ApiModelProperty(value = "考试名称(最大255字符)", example = "考试名称")
    @Length(max = 255, message = "{stuff-exam.examName}：{}")
    private String examName;

    @ApiModelProperty(value = "操作对象，流程图", example = "操作对象，流程图")
    @Length(max = 1024, message = "{stuff-exam.dtFlowId}：{}")
    private String dtFlowId;

    @ApiModelProperty(value = "题型(最大1024字符)", example = "题型")
    @Length(max = 1024, message = "{stuff-exam.questionTypes}：{}")
    private String questionTypes;

    @ApiModelProperty(value = "文件来源，0-知识库，1-本地")
    private Integer sourceType;

    @ApiModelProperty(value = "合格分数")
    @Range(message = "{stuff-exam.passMark}:{}", min = 0)
    private BigDecimal passMark;

    @ApiModelProperty(value = "考试限时（min）")
    @Range(message = "{stuff-exam.timeLimit}:{}", min = 1, max = 999)
    private Integer timeLimit;

    @ApiModelProperty(value = "考试人员")
    private String examinee;

    @ApiModelProperty(value = "考试对象(最大1024字符)", example = "考试对象")
    @Length(max = 1024, message = "{stuff-exam.testObjects}：{}")
    private String testObjects;

    @ApiModelProperty(value = "文件列表")
    private String fileList;

    @ApiModelProperty(value = "是否需要更新上传文件")
    @NotNull(message = "{stuff-exam.needUploadFile}: {}")
    private Boolean isUpdateFiles;

    @ApiModelProperty(value = "更新的题目对象")
    private String updateQuestionObj;

    @ApiModelProperty(value = "更新的题目下标")
    @Range(min = 0, max = 99)
    private Integer questionIndex;

    @AssertTrue(message = "{stuff-exam.invalidQuestionType}")
    public boolean isQuestionTypesValid() {
        return ExamConfigValidateUtil.isQuestionTypesValid(questionTypes);
    }

    @AssertTrue(message = "{stuff-exam.questionNum}")
    public boolean isQuestionNumValid() {
        if (isQuestionTypesValid()) {
            return StuffExamCommonUtil.isQuestionNumValid(questionTypes);
        }
        return true;
    }

}