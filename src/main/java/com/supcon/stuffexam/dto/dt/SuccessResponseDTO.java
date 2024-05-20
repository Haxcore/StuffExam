package com.supcon.stuffexam.dto.dt;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.Data;

/**
 * 开始考试接口/故障下发接口返回体
 */
@Data
public class SuccessResponseDTO {

    public static JSONObject toSuccessResponseDTO(String jsonStr) {
        try {
            return JSON.parseObject(jsonStr);
        } catch (Exception e) {
            return JSON.parseObject(jsonStr.substring(1, jsonStr.length() - 1).replace("\\", ""));
        }
    }
}
