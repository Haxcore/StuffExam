package com.supcon.stuffexam.dto.dt;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.text.CharSequenceUtil;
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

    private List<Row> data;

    @Data
    public static class Row {
        private String id;
        private String score;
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
        if (CollUtil.isNotEmpty(data) && CharSequenceUtil.isNotBlank(data.get(0).getScore())) {
            final String score = data.get(0).getScore();
            return CommonUtil.toBigDecimal(score);
        }
        return null;
    }

    /**
     * 获取answerid
     * @return
     */
    public String answerId() {
        if (CollUtil.isNotEmpty(data) && CharSequenceUtil.isNotBlank(data.get(0).getId())) {
            return data.get(0).getId();
        }
        return null;
    }

    @Data
    public static class Wrapper {
        private ScoreResponseDTO scoreResponseDTO;
        private String errorMsg = CharSequenceUtil.EMPTY;
        public boolean isValid() {
            return CharSequenceUtil.isBlank(errorMsg);
        }
    }
}
