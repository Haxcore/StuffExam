package com.supcon.stuffexam.dto.examconfig;

import com.supcon.stuffexam.convert.examconfig.ExamConfigConvert;
import com.supcon.stuffexam.dto.file.FileDTO;
import com.supcon.stuffexam.entity.ExamData;
import com.supcon.system.base.entity.BasicUserEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 考试数据表
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class ExamConfigRespExamDataResp extends BasicUserEntity<String, Long> {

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

    // examData字段
    @ApiModelProperty(value = "考试数据id", example = "1")
    private Long examDataId;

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

    /**
     * 转ExamConfigExamDataResp
     * @param examConfigResp
     * @param examData
     * @return
     */
    public static ExamConfigRespExamDataResp toExamConfigExamDataResp(ExamConfigResp examConfigResp, ExamData examData) {
        final ExamConfigRespExamDataResp examConfigRespExamDataResp = ExamConfigConvert.INSTANCE.convertExamConfigExamDataResp(examConfigResp);
        if (examData != null) {
            examConfigRespExamDataResp.setExamDataId(examData.getId())
                .setTestMan(examData.getTestMan())
                .setExamConfigId(examData.getExamConfigId())
                .setTestCount(examData.getTestCount())
                .setScore(examData.getScore())
                .setAnswer(examData.getAnswer())
                .setStartTime(examData.getStartTime())
                .setEndTime(examData.getEndTime())
                .setIsPass(examData.getIsPass());
        }
        return examConfigRespExamDataResp;
    }

}