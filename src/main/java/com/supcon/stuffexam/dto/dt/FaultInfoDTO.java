package com.supcon.stuffexam.dto.dt;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson2.JSON;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 由数字孪生/TranServer/cloudQueryOTSDiagnose接口返回的数据的解析DTO
 */
@Slf4j
@Data
public class FaultInfoDTO implements Serializable {

    @JsonAlias(value = {"ID", "id"})
    @NotBlank(message = "{故障ID}:{}")
    private String id;

    @JsonAlias(value = "故障名")
    @NotBlank(message = "{ID}:{}")
    private String name;

    @JsonAlias(value = {"Desc", "desc"})
    private String desc;

    @JsonAlias(value = {"Type", "type"})
    @NotNull(message = "{故障类型}:{}")
    private String type;

    @JsonIgnore
    public static FaultInfoDTO toFaultInfoDTO(String str) {
        if (CharSequenceUtil.isBlank(str)) {
            return new FaultInfoDTO();
        }
        try {
            return JSON.parseObject(str, FaultInfoDTO.class);
        } catch (Exception e) {
            log.error("故障信息解析失败，", e);
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.faultExtractFailed"));
        }
    }
}
