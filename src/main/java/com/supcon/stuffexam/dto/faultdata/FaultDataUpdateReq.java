package com.supcon.stuffexam.dto.faultdata;

import com.supcon.stuffexam.common.utils.stuffexamvalidateutil.FaultDataValidateUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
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
@ApiModel(value = "故障表-数据更新模型", description = "故障表")
public class FaultDataUpdateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "{数据ID}：{}")
    @ApiModelProperty(value = "数据ID", example = "0", required = true)
    private Long id;

    @ApiModelProperty(value = "故障数据(最大1024字符)", example = "故障数据")
    @Length(max = 1024, message = "{故障数据(最大1024字符)}：{}")
    @NotBlank(message = "{故障数据}:{}")
    private String faultInfo;

    @ApiModelProperty(value = "是否显示帮助，0-不展示，1-展示")
    private Boolean isShowHelp;

    @ApiModelProperty(value = "考试限时（min）")
    @Range(message = "{考试限时（min）}:{}", min = 1, max = 999)
    private Integer timeLimit;

    @ApiModelProperty(value = "分值权重")
    @Range(message = "{分值权重}:{}", min = 0, max = 100)
    private BigDecimal scoreWeight;

    @AssertTrue(message = "{faultInfo格式不合法}")
    public boolean isFaultInfoValid() {
        return FaultDataValidateUtil.isFaultInfoValid(faultInfo);
    }

}