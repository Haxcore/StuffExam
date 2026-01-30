package com.supcon.stuffexam.service.impl;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.supcon.stuffexam.common.utils.StuffExamCommonUtil;
import com.supcon.stuffexam.common.utils.StuffExamRequestUtil;
import com.supcon.stuffexam.config.MinioConfig;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.dto.alg.AlgGetExamPaperResponseDTO;
import com.supcon.stuffexam.dto.examconfig.QuestionTypeParseDTO;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.stuffexam.service.IAlgService;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 算法服务类
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AlgServiceImpl implements IAlgService {

    private final StuffExamYmlConfig stuffExamYmlConfig;

    private final MinioConfig minioConfig;

    @Override
    public void fileUpload(List<File> files, List<String> filenames, HttpServletRequest httpServletRequest) {
        final HttpResponse httpResponse;
        try {
            httpResponse = StuffExamRequestUtil.multipartForm(stuffExamYmlConfig.getUploadFilesUrl(), stuffExamYmlConfig.getUserId(), files.toArray(new File[0]), filenames, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.algUploadFileButServerRefused"));
        }
        try {
            if (httpResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
                throw new Exception();
            }
            final JSONObject jsonObject = JSON.parseObject(httpResponse.body());
            final Integer ansCode = jsonObject.getInteger("code");
            if (!StuffExamCommonUtil.ALG_SUCCESS.equals(ansCode)) {
                throw new Exception();
            }
        } catch (Exception e) {
            log.error("算法服务器上传文件失败，", e);
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.algUploadFileFailed"));
        }
    }

    @Override
    public void getExamPaper(ExamConfig examConfig, List<String> filePaths, HttpServletRequest httpServletRequest) {
        final Map<String, Object> reqBody = new HashMap<>();
        final QuestionTypeParseDTO questionTypeParseDTO = QuestionTypeParseDTO.toQuestionTypeParseDTO(examConfig);
        reqBody.put("user_id", stuffExamYmlConfig.getUserId());
        reqBody.put("multiple_choice_num", questionTypeParseDTO.getMultipleChoiceNum());
        reqBody.put("true_false_num", questionTypeParseDTO.getTrueFalseNum());
        reqBody.put("blank_filling_num", questionTypeParseDTO.getBlankFillingNum());
        reqBody.put("subjective_num", questionTypeParseDTO.getSubjectiveNum());
        reqBody.put("bucket", examConfig.getSourceType() == 1 ? minioConfig.getBucket() : "recommend");
        reqBody.put("object", filePaths);    // 具体转化成Object类型的数组

        final HttpResponse response;
        try {
            response = StuffExamRequestUtil.json(stuffExamYmlConfig.getGetExamPaperUrl(), reqBody, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.sendAlgGenerateQuestionSignalButServerRefused"));
        }
        if (response == null || response.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.sendAlgGenerateQuestionSignalRequestFailed"));
        }
        final AlgGetExamPaperResponseDTO algGetExamPaperResponseDTO;
        try {
            algGetExamPaperResponseDTO = JSONUtil.toBean(response.body(), new TypeReference<AlgGetExamPaperResponseDTO>() {}, false);
        } catch (Exception e) {
            log.error("解析算法生成题目信号接口返回数据失败，", e);
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.algGenerateQuestionExtractFailed"));
        }
        if (!StuffExamCommonUtil.ALG_SUCCESS.equals(algGetExamPaperResponseDTO.getCode())) {
            // 目前不处理这里的异常，因为会影响展示
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.sendAlgGenerateQuestionSignalResponseFailed"));
        }
        if (CharSequenceUtil.isBlank(algGetExamPaperResponseDTO.getTaskId())) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.sendAlgGenerateQuestionSignalResponseTaskIdIsBlank"));
        }
        examConfig.setAlgTaskId(algGetExamPaperResponseDTO.getTaskId());
    }
}
