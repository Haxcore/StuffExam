package com.supcon.stuffexam.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.supcon.system.base.entity.BasicUserEntity;
import com.supcon.validatecomponentchecker.common.annotations.colvalcheck.UniqueCV;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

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
    @UniqueCV(message = "考试名称")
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

    @ApiModelProperty(value = "逻辑删除标志位")
    @TableLogic
    private Integer delFlag;

}