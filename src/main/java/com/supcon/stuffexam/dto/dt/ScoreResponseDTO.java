package com.supcon.stuffexam.dto.dt;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import com.supcon.validatecomponentchecker.common.utils.CommonUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 成绩信息DTO
 */
@Data
public class ScoreResponseDTO {

    private List<Row> rows;

    @Data
    public static class Row {
        private List<String> cell;
    }

    public static ScoreResponseDTO toScoreResponseDTO(String str) {
        return JSONUtil.toBean(str, new TypeReference<ScoreResponseDTO>() {
        }, false);
    }

    /**
     * 获取考试成绩
     * @return
     */
    public BigDecimal score() {
        if (CollUtil.isNotEmpty(rows) && CollUtil.isNotEmpty(rows.get(0).getCell())) {
            final String score = rows.get(0).getCell().get(0);
            return CommonUtil.toBigDecimal(score);
        }
        return null;
    }

    /**
     * 获取answerid
     * @return
     */
    public String answerId() {
        if (CollUtil.isNotEmpty(rows) && CollUtil.isNotEmpty(rows.get(0).getCell())) {
            return rows.get(0).getCell().get(1);
        }
        return null;
    }

}
