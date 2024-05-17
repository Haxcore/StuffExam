package com.supcon.stuffexam.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.supcon.system.base.entity.BasicUserEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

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
@EqualsAndHashCode(callSuper = true)
@TableName("fault_exam_data")
@ApiModel(value = "故障用户测验数据表-数据库基础实体", description = "故障用户测验数据表")
@Accessors(chain = true)
public class FaultExamData extends BasicUserEntity<String, Long> {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "考试人", example = "考试人", required = true)
    private String testMan;

    @ApiModelProperty(value = "故障表id")
    private Long faultDataId;

    @ApiModelProperty(value = "最后一次考试分数")
    private BigDecimal score;

    @ApiModelProperty(value = "最后一次答题的answerid")
    private String answerId;

    @ApiModelProperty(value = "是否通过，0-未通过，1-通过")
    private Integer isPass;

}