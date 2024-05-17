package com.supcon.stuffexam.dto.faultexamdata;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.supcon.system.base.entity.BasicUserEntity;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 故障用户测验数据表
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-15
 */
@Data
@ApiModel(value = "故障用户测验数据表-数据创建模型", description = "故障用户测验数据表")
public class FaultExamDataCreateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "{考试人}：{}")
    @Length(max = 255, message = "{考试人}：{}")
    @ApiModelProperty(value = "考试人(最大255字符)", example = "考试人", required = true)
    private String testMan;

    @ApiModelProperty(value = "故障表id")
    private Long faultDataId;

    @ApiModelProperty(value = "最后一次考试分数")
    private BigDecimal score;

    @ApiModelProperty(value = "是否通过，0-未通过，1-通过")
    private Integer isPass;

}