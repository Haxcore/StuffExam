package com.supcon.stuffexam.dto.examconfig;

import com.supcon.stuffexam.dto.file.FileDTO;
import com.supcon.system.base.entity.BasicUserEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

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

    @ApiModelProperty(value = "题型,选择题-判断题-填空题-主观题", example = "题型,选择题-判断题-填空题-主观题")
    private String questionTypes;

    @ApiModelProperty(value = "上传文件列表", example = "上传文件列表")
    private String fileList;

    @ApiModelProperty(value = "合格分数")
    private Integer passMark;

    @ApiModelProperty(value = "考试限时（min）")
    private Integer timeLimit;

    @ApiModelProperty(value = "考试对象", example = "考试对象")
    private String testObjects;

    @ApiModelProperty(value = "状态，1-生成中，2-待发布，3-已发布")
    private Integer testState;

    @ApiModelProperty(value = "文件列表")
    private List<FileDTO> fileDTOList;

}