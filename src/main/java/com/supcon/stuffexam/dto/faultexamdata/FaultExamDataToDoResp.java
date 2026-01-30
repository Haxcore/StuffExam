package com.supcon.stuffexam.dto.faultexamdata;

import cn.hutool.core.text.CharSequenceUtil;
import com.supcon.stuffexam.dto.dt.FaultInfoDTO;
import com.supcon.stuffexam.entity.FaultData;
import com.supcon.system.base.entity.BasicUserEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 故障待考试数据表
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "故障待考试数据表-数据响应模型", description = "故障待考试数据表")
public class FaultExamDataToDoResp extends BasicUserEntity<String, Long> {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "考试配置表id")
    private Long examConfigId;

    @ApiModelProperty(value = "考试限时（min）")
    private Integer timeLimit;

    @ApiModelProperty(value = "故障名", example = "故障名")
    private String faultName;

    /**
     * 解析faultInfo，填入faultInfoDTO
     */
    public static FaultExamDataToDoResp toFaultExamDataToDoResp(FaultData faultData) {
        final FaultExamDataToDoResp faultExamDataToDoResp = new FaultExamDataToDoResp();
        faultExamDataToDoResp.setExamConfigId(faultData.getExamConfigId());
        faultExamDataToDoResp.setTimeLimit(faultData.getTimeLimit());
        faultExamDataToDoResp.setId(faultData.getId());
        faultExamDataToDoResp.setCreateTime(faultData.getCreateTime());
        faultExamDataToDoResp.setUpdateTime(faultData.getUpdateTime());
        faultExamDataToDoResp.setCreateBy(faultData.getCreateBy());
        faultExamDataToDoResp.setUpdateBy(faultData.getUpdateBy());
        final String faultInfo = faultData.getFaultInfo();
        if (CharSequenceUtil.isNotBlank(faultInfo)) {
            faultExamDataToDoResp.setFaultName(FaultInfoDTO.toFaultInfoDTO(faultInfo).getName());
        }
        return faultExamDataToDoResp;
    }

}