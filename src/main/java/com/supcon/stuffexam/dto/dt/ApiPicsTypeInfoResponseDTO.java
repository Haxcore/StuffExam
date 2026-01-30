package com.supcon.stuffexam.dto.dt;

import com.alibaba.fastjson2.JSON;
import lombok.Data;

import java.util.List;

/**
 * 数字孪生/api/pics/type?id=1 流程图列表请求返回体
 */
@Data
public class ApiPicsTypeInfoResponseDTO {

    private List<ApiPicsTypeInfoDTO> data;

    public static ApiPicsTypeInfoResponseDTO toApiPicsTypeInfoResponseDTO(String jsonStr) {
        return JSON.parseObject(jsonStr, ApiPicsTypeInfoResponseDTO.class);
    }

}
