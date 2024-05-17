package com.supcon.stuffexam.dto.dt;

import com.alibaba.fastjson2.JSON;
import lombok.Data;

/**
 * 开始考试接口/故障下发接口返回体
 */
@Data
public class SuccessResponseDTO {

    private String result;

    public static SuccessResponseDTO toSuccessResponseDTO(String jsonStr) {
        return JSON.parseObject(jsonStr, SuccessResponseDTO.class);
    }
}
