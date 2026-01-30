package com.supcon.stuffexam.dto.faultexamdata;

import com.supcon.system.base.entity.BasicUserEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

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
@ApiModel(value = "故障用户测验数据表-数据响应模型", description = "故障用户测验数据表")
public class FaultExamDataResp extends BasicUserEntity<String, Long> {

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

    @ApiModelProperty(value = "故障名")
    private String faultDataName;

    @ApiModelProperty(value = "考试配置表id")
    private Long examConfigId;

    @ApiModelProperty(value = "故障数据", example = "故障数据")
    private String faultInfo;

    @ApiModelProperty(value = "是否显示帮助，0-不展示，1-展示")
    private Boolean isShowHelp;

    @ApiModelProperty(value = "考试限时（min）")
    private Integer timeLimit;

    @ApiModelProperty(value = "分值权重")
    private BigDecimal scoreWeight;

}