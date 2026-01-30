package com.supcon.stuffexam.dto.faultdata;

import cn.hutool.core.text.CharSequenceUtil;
import com.supcon.stuffexam.dto.dt.FaultInfoDTO;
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
@ApiModel(value = "故障表-数据响应模型", description = "故障表")
public class FaultDataResp extends BasicUserEntity<String, Long> {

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

    @ApiModelProperty(value = "解析后的故障数据")
    private FaultInfoDTO faultInfoDTO;

    /**
     * 解析faultInfo，填入faultInfoDTO
     */
    public FaultDataResp parseFaultInfo() {
        if (CharSequenceUtil.isNotBlank(this.getFaultInfo())) {
            this.setFaultInfoDTO(FaultInfoDTO.toFaultInfoDTO(this.getFaultInfo()));
        }
        return this;
    }

}