package com.supcon.stuffexam.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.supcon.system.base.entity.BasicUserEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * <p>
 * 故障表
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fault_data")
@ApiModel(value = "故障表-数据库基础实体", description = "故障表")
public class FaultData extends BasicUserEntity<String, Long> {

    private static final long serialVersionUID = 1L;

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