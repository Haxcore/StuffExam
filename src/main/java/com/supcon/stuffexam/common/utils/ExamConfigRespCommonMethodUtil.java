package com.supcon.stuffexam.common.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.supcon.stuffexam.dto.alg.AlgResultResponseDTO;
import com.supcon.stuffexam.dto.examconfig.ExamConfigResp;
import com.supcon.stuffexam.dto.file.FileDTO;

/**
 * ExamConfigResp公共方法类
 */
public class ExamConfigRespCommonMethodUtil {
    private ExamConfigRespCommonMethodUtil() {}


    /**
     * 公共方法
     * 填充ExamConfigResp中的setFileDTOList、setAlgResult、setQuestionTypes
     */
    public static void fillExamConfigResp(ExamConfigResp examConfigResp) {
        examConfigResp.setFileDTOList(FileDTO.toFileDTOS(examConfigResp.getFileList()));
        if (CharSequenceUtil.isNotBlank(examConfigResp.getAlgResult())) {
            final AlgResultResponseDTO algResultResponseDTO = queryAnswer(examConfigResp.getAlgResult());
            if (CollUtil.isNotEmpty(algResultResponseDTO.getData())) {
                examConfigResp.setAlgResult(JSON.toJSONString(algResultResponseDTO.getData()));
            }
        }
    }

    /**
     * 解析字符串的算法数据algResult为AlgResultResponseDTO
     * @param algResult
     * @return
     */
    public static AlgResultResponseDTO queryAnswer(String algResult) {
        if (CharSequenceUtil.isNotBlank(algResult)) {
            return JSONUtil.toBean(algResult, new TypeReference<AlgResultResponseDTO>() {
            }, false);
        }
        return new AlgResultResponseDTO();
    }
}
