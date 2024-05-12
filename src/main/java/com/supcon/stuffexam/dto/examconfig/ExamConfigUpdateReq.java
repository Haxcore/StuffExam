package com.supcon.stuffexam.dto.examconfig;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.supcon.system.base.entity.BasicUserEntity;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import org.hibernate.validator.constraints.Length;

import com.supcon.system.base.entity.AutoIdEntity;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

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
@ApiModel(value = "考试配置表-数据更新模型", description = "考试配置表")
public class ExamConfigUpdateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "{数据ID}：{}")
    @ApiModelProperty(value = "数据ID", example = "0", required = true)
    private Long id;

    @ApiModelProperty(value = "考试名称(最大255字符)", example = "考试名称")
    @Length(max = 255, message = "{考试名称}：{}")
    private String examName;

    @ApiModelProperty(value = "题型,选择题-判断题-填空题-主观题(最大255字符)", example = "题型,选择题-判断题-填空题-主观题")
    private String questionTypes;

    @ApiModelProperty(value = "上传文件列表(最大2048字符)", example = "上传文件列表")
    private String fileList;

    @ApiModelProperty(value = "合格分数")
    private Integer passMark;

    @ApiModelProperty(value = "考试限时（min）")
    private Integer timeLimit;

    @ApiModelProperty(value = "考试对象(最大1024字符)", example = "考试对象")
    private String testObjects;

    @ApiModelProperty(value = "状态，1-生成中，2-待发布，3-已发布")
    private Integer testState;

}