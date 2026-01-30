package com.supcon.stuffexam.dto.dt;

import com.alibaba.fastjson2.JSON;
import lombok.Data;

import java.util.List;

/**
 * 数字孪生/TranServer/cloudQueryOTSDiagnose 故障列表请求返回体
 */
@Data
public class FaultInfoResponseDTO {

    private List<FaultInfoDTO> data;

    public static FaultInfoResponseDTO toFaultInfoResponseDTO(String jsonStr) {
        try {
            return JSON.parseObject(jsonStr, FaultInfoResponseDTO.class);
        } catch (Exception e) {
            return JSON.parseObject(jsonStr.substring(1, jsonStr.length() - 1).replace("\\", ""), FaultInfoResponseDTO.class);
        }
    }

}
