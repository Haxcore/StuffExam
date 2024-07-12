package com.supcon.stuffexam.entity;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.supcon.system.base.entity.BasicUserEntity;
import com.supcon.validatecomponentchecker.common.annotations.colvalcheck.UniqueCV;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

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
@EqualsAndHashCode(callSuper = true)
@TableName("exam_config")
@ApiModel(value = "考试配置表-数据库基础实体", description = "考试配置表")
public class ExamConfig extends BasicUserEntity<String, Long> {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "考试名称", example = "考试名称", required = true)
    @UniqueCV(message = "stuff-exam.examName")
    private String examName;

    @ApiModelProperty(value = "考试类型", example = "1")
    private Integer examType;

    @ApiModelProperty(value = "操作对象，流程图", example = "操作对象，流程图")
    private String dtFlowId;

    @ApiModelProperty(value = "题型", example = "题型")
    private String questionTypes;

    @ApiModelProperty(value = "上传文件列表", example = "上传文件列表")
    private String fileList;

    @ApiModelProperty(value = "合格分数")
    private BigDecimal passMark;

    @ApiModelProperty(value = "考试限时（min）")
    private Integer timeLimit;

    @ApiModelProperty(value = "考试对象", example = "考试对象")
    private String testObjects;

    @ApiModelProperty(value = "状态，-1-生成失败，1-生成中，2-待发布，3-已发布")
    private Integer testState;

    @ApiModelProperty(value = "算法试题生成失败原因")
    private String algFailReason;

    @ApiModelProperty(value = "算法返回结果")
    private String algResult;

    @ApiModelProperty(value = "算法返回结果")
    private String algTaskId;

    @ApiModelProperty(value = "逻辑删除标志位")
    @TableLogic
    private Integer delFlag;

    /**
     * 把入参中字段不为空的值覆盖到自己这边
     */
    public ExamConfig toExamConfig(ExamConfig examConfig) {
        if (CharSequenceUtil.isNotBlank(examConfig.getExamName())) {
            this.setExamName(examConfig.getExamName());
        }
        if (CharSequenceUtil.isNotBlank(examConfig.getQuestionTypes())) {
            this.setQuestionTypes(examConfig.getQuestionTypes());
        }
        if (CharSequenceUtil.isNotBlank(examConfig.getFileList())) {
            this.setFileList(examConfig.getFileList());
        }
        if (ObjectUtil.isNotNull(examConfig.getPassMark())) {
            this.setPassMark(examConfig.getPassMark());
        }
        if (ObjectUtil.isNotNull(examConfig.getTimeLimit())) {
            this.setTimeLimit(examConfig.getTimeLimit());
        }
        if (CharSequenceUtil.isNotBlank(examConfig.getTestObjects())) {
            this.setTestObjects(examConfig.getTestObjects());
        }
        return this;
    }

}