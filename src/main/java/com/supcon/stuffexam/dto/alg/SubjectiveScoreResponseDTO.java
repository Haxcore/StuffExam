package com.supcon.stuffexam.dto.alg;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SubjectiveScoreResponseDTO {

    /**
     * inner data列表中的mark字段
     */
    @Data
    public static class MarkDTO {
        private BigDecimal mark;
    }

    private String code;

    private String msg;

    private List<MarkDTO> data;

    public static SubjectiveScoreResponseDTO toSubjectiveScoreResponseDTO(String str) {
        return JSONUtil.toBean(str, new TypeReference<SubjectiveScoreResponseDTO>() {
        }, false);
    }
}
