package com.supcon.stuffexam.dto.dt;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson2.JSON;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

/**
 * 由数字孪生/api/pics/type?id=1接口返回的数据的解析DTO
 */
@Slf4j
@Data
public class ApiPicsTypeInfoDTO implements Serializable {

    private String id;

    private String name;

    @JsonIgnore
    public static ApiPicsTypeInfoDTO toFaultInfoDTO(String str) {
        if (CharSequenceUtil.isBlank(str)) {
            return new ApiPicsTypeInfoDTO();
        }
        try {
            return JSON.parseObject(str, ApiPicsTypeInfoDTO.class);
        } catch (Exception e) {
            log.error("流程图信息解析失败，", e);
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.flowChartExtractFailed"));
        }
    }
}
