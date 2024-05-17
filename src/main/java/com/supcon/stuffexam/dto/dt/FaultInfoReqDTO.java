package com.supcon.stuffexam.dto.dt;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson2.JSON;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 数字孪生/TranServer/cloudQueryOTSDiagnose接口请求体DTO
 */
@Slf4j
@Data
public class FaultInfoReqDTO {

    /**
     * 生成请求体
     * @param projectName
     * @return
     */
    public static String body(String projectName) {
        final String param = CharSequenceUtil.format("{\"projectName\":\"{}\"}", projectName);
        final Map<String, Object> req = new HashMap<>();
        req.put("param", param);
        return JSON.toJSONString(req);
    }

}
