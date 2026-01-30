package com.supcon.stuffexam.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supcon.stuffexam.common.enums.ExamTypeEnum;
import com.supcon.stuffexam.common.enums.IsPassEnum;
import com.supcon.stuffexam.common.enums.QuestionTypeEnum;
import com.supcon.stuffexam.common.utils.*;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.convert.examconfig.ExamConfigConvert;
import com.supcon.stuffexam.convert.examdata.ExamDataConvert;
import com.supcon.stuffexam.dto.alg.AlgResultResponseDTO;
import com.supcon.stuffexam.dto.alg.QuestionDTO;
import com.supcon.stuffexam.dto.alg.QuestionTestManDTO;
import com.supcon.stuffexam.dto.alg.SubjectiveScoreResponseDTO;
import com.supcon.stuffexam.dto.examconfig.ExamConfigResp;
import com.supcon.stuffexam.dto.examconfig.ExamConfigRespExamDataResp;
import com.supcon.stuffexam.dto.examconfig.QuestionTypeParseDTO;
import com.supcon.stuffexam.dto.examdata.ExamDataCreateReq;
import com.supcon.stuffexam.dto.examdata.ExamDataResp;
import com.supcon.stuffexam.dto.examdata.ExamDataUpdateReq;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.stuffexam.entity.ExamData;
import com.supcon.stuffexam.entity.FaultData;
import com.supcon.stuffexam.entity.FaultExamData;
import com.supcon.stuffexam.mapper.ExamDataMapper;
import com.supcon.stuffexam.service.IExamConfigService;
import com.supcon.stuffexam.service.IExamDataService;
import com.supcon.stuffexam.service.IFaultDataService;
import com.supcon.stuffexam.service.IFaultExamDataService;
import com.supcon.system.base.entity.AutoIdEntity;
import com.supcon.system.base.entity.basic.impl.BasicServiceImpl;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemcommon.exception.ClientException;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ClientCodeMessage;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import com.supcon.systemmanagerapi.dto.LoginInfoUserDTO;
import com.supcon.systemmanagerapi.utils.LoginInfoUtil;
import com.supcon.validatecomponentchecker.common.utils.CommonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * <p>
 * 考试数据表 服务实现类
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-12
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExamDataServiceImpl extends BasicServiceImpl<ExamDataMapper, ExamData> implements IExamDataService {

    private final ExamDataMapper examDataMapper;

    private final StuffExamYmlConfig stuffExamYmlConfig;

    private IExamConfigService examConfigService;

    private IExamDataService examDataService;

    private IFaultDataService faultDataService;

    private IFaultExamDataService faultExamDataService;

    // 记录用户开始考试时间
    private static final Map<String, Map<Long, LocalDateTime>> USER_EXAM_CONFIG_ID_TIME_MAP = new ConcurrentHashMap<>();

    private static final int MAX_ATTEMPTS = 60;    // 最大尝试次数

    private static final int WAIT_TIME = 1;    // 请求时间间隔

    @Lazy
    @Autowired
    public void setFaultExamDataService(IFaultExamDataService faultExamDataService) {
        this.faultExamDataService = faultExamDataService;
    }

    @Lazy
    @Autowired
    public void setFaultDataService(IFaultDataService faultDataService) {
        this.faultDataService = faultDataService;
    }

    @Lazy
    @Autowired
    public void setExamDataService(IExamDataService examDataService) {
        this.examDataService = examDataService;
    }

    @Lazy
    @Autowired
    public void setExamConfigService(IExamConfigService examConfigService) {
        this.examConfigService = examConfigService;
    }

    @Override
    public ExamDataResp getObj(Long id) {
        ExamData examData = examDataMapper.selectById(id);
        return ExamDataConvert.INSTANCE.convert(examData);
    }

    @Override
    public Long saveObj(ExamDataCreateReq examDataCreateReq, LoginInfoUserDTO loginInfoUserDTO, HttpServletRequest httpServletRequest) {
        final String username = loginInfoUserDTO.getUsername();
        dropDupAnswer(examDataCreateReq);
        ExamData examData = ExamDataConvert.INSTANCE.convert(examDataCreateReq);
        examData.setStartTime(queryUserStartExamTime(username, examDataCreateReq.getExamConfigId()))
            .setEndTime(LocalDateTime.now());
        final ExamData byQuery = conditionQuery(examDataCreateReq.getExamConfigId(), username);
        // 计算分数
        final ExamConfig examConfig = examConfigService.getById(examDataCreateReq.getExamConfigId());
        if (examConfig == null) {
            throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.configDoesNotExist"));
        }
        final AlgResultResponseDTO algResultResponseDTO = ExamConfigRespCommonMethodUtil.queryAnswer(examConfig.getAlgResult());
        final List<QuestionTypeParseDTO.ScoreTypeNumDTO> scoreTypeNumDTOS = QuestionTypeParseDTO.ScoreTypeNumDTO.toScoreTypeNumDTOS(examConfig.getQuestionTypes());
        log.warn("ExamConfig:{}，username：{}，开始计算知识考试分数", examConfig, username);
        final BigDecimal score = calcScore(examDataCreateReq.getQuestionTestManDTOS(), algResultResponseDTO.getData(), scoreTypeNumDTOS, httpServletRequest);
        if (byQuery == null) {
            examData.setExamType(ExamTypeEnum.ACKNOWLEDGE.getType());
            examData.setScore(score);
            examData.setExamConfigId(examDataCreateReq.getExamConfigId());
            examData.setTestMan(username);
            examData.setAnswer(JSON.toJSONString(examDataCreateReq.getQuestionTestManDTOS()));
            examData.setTestCount(1);
            if (examConfig.getPassMark().compareTo(score) > 0) {
                examData.setIsPass(IsPassEnum.NO.getState());
            } else {
                examData.setIsPass(IsPassEnum.YES.getState());
            }
            examDataMapper.insert(examData);
            return examData.getId();
        } else {
            byQuery.setTestCount(byQuery.getTestCount() + 1)
                .setStartTime(examData.getStartTime())
                .setEndTime(examData.getEndTime());
            if (byQuery.getScore().compareTo(score) < 0) {
                byQuery.setScore(score);
                byQuery.setAnswer(JSON.toJSONString(examDataCreateReq.getQuestionTestManDTOS()));
            }
            if (examConfig.getPassMark().compareTo(byQuery.getScore()) > 0) {
                byQuery.setIsPass(IsPassEnum.NO.getState());
            } else {
                byQuery.setIsPass(IsPassEnum.YES.getState());
            }
            byQuery.setUpdateTime(LocalDateTime.now());
            examDataMapper.updateById(byQuery);
            return byQuery.getId();
        }

    }

    @Override
    public LocalDateTime queryUserStartExamTime(String username, Long examConfigId) {
        final LocalDateTime localDateTime = USER_EXAM_CONFIG_ID_TIME_MAP.computeIfAbsent(username, x -> new ConcurrentHashMap<>()).remove(examConfigId);
        return localDateTime == null ? LocalDateTime.now() : localDateTime;
    }

    @Override
    public Boolean startExam(Long examConfigId, LoginInfoUserDTO loginInfoUserDTO) {
        final String username = loginInfoUserDTO.getUsername();
        USER_EXAM_CONFIG_ID_TIME_MAP.computeIfAbsent(username, x -> new ConcurrentHashMap<>())
            .put(examConfigId, LocalDateTime.now());
        return true;
    }

    @Override
    public Long calcOperateTotal(Long examConfigId, LoginInfoUserDTO loginInfoUserDTO) {
        final String username = loginInfoUserDTO.getUsername();
        final ExamConfig examConfig = CommonUtil.tryGetById(examConfigService, examConfigId, "stuff-exam.configDoesNotExist");

        final List<FaultData> faultDataS = faultDataService.list(Wrappers.lambdaQuery(FaultData.class)
            .eq(FaultData::getExamConfigId, examConfigId));

        // 筛选这个考试的所有故障配置的id
        final Set<Long> faultDataIdSet = faultDataS.stream()
            .map(AutoIdEntity::getId)
            .collect(Collectors.toSet());

        // 查询该考生所有的考试记录
        List<FaultExamData> faultExamDataS = faultExamDataService.list(Wrappers.lambdaQuery(FaultExamData.class)
            .eq(FaultExamData::getTestMan, username));

        // 查找这个考试配置下的所有的故障考试记录，用于计算考试总分数
        final Set<FaultExamData> otherFaultExamDataS = faultExamDataS.stream().filter(faultExamData -> faultDataIdSet.contains(faultExamData.getFaultDataId()))
            .collect(Collectors.toSet());

        // 计算总分
        BigDecimal total = BigDecimal.ZERO;
        for (FaultExamData faultExamData : otherFaultExamDataS) {
            final FaultData existFaultData = faultDataS.stream().filter(faultData -> faultData.getId().equals(faultExamData.getFaultDataId()))
                .findFirst().orElse(null);
            if (ObjectUtil.isNotNull(existFaultData)) {
                total = total.add(StuffExamCalcUtil.divide100(existFaultData.getScoreWeight()).multiply(faultExamData.getScore()));
            }
        }

        // 获取
        final ExamData examData = new ExamData();
        examData.setExamConfigId(examConfigId)
            .setStartTime(queryUserStartExamTime(username, examConfigId))
            .setEndTime(LocalDateTime.now())
            .setScore(total);
        return examDataService.operateSaveObj(examConfig, examData, loginInfoUserDTO);
    }

    /**
     * 根据examConfigId和username查询
     * @return
     */
    private ExamData conditionQuery(Long examConfigId, String username) {
        final List<ExamData> byQueryS = super.list(Wrappers.lambdaQuery(ExamData.class)
            .eq(ExamData::getExamConfigId, examConfigId)
            .eq(ExamData::getTestMan, username));
        ExamData byQuery = null;
        if (CollUtil.isNotEmpty(byQueryS)) {
            byQuery = byQueryS.get(0);
        }
        return byQuery;
    }

    @Override
    public Long operateSaveObj(ExamConfig examConfig, ExamData examData, LoginInfoUserDTO loginInfoUserDTO) {
        final ExamData byQuery = conditionQuery(examData.getExamConfigId(), loginInfoUserDTO.getUsername());
        if (byQuery == null) {
            examData.setExamType(ExamTypeEnum.OPERATE.getType());
            examData.setTestMan(loginInfoUserDTO.getUsername());
            examData.setTestCount(1);
            if (examConfig.getPassMark().compareTo(examData.getScore()) > 0) {
                examData.setIsPass(IsPassEnum.NO.getState());
            } else {
                examData.setIsPass(IsPassEnum.YES.getState());
            }
            examDataMapper.insert(examData);
            return examData.getId();
        } else {
            byQuery.setTestCount(byQuery.getTestCount() + 1)
                .setStartTime(examData.getStartTime())
                .setEndTime(examData.getEndTime());
            if (byQuery.getScore().compareTo(examData.getScore()) < 0) {
                byQuery.setScore(examData.getScore());
            }
            if (examConfig.getPassMark().compareTo(byQuery.getScore()) > 0) {
                byQuery.setIsPass(IsPassEnum.NO.getState());
            } else {
                byQuery.setIsPass(IsPassEnum.YES.getState());
            }
            byQuery.setUpdateTime(LocalDateTime.now());
            examDataMapper.updateById(byQuery);
            return byQuery.getId();
        }
    }

    /**
     * 答案去重
     * @param examDataCreateReq
     */
    private void dropDupAnswer(ExamDataCreateReq examDataCreateReq) {
        final List<QuestionTestManDTO> questionTestManDTOS = new ArrayList<>();
        for (QuestionTestManDTO questionTestManDTO : examDataCreateReq.getQuestionTestManDTOS()) {
            final QuestionTestManDTO existQuestionTestMan = questionTestManDTOS.stream().filter(existQuestionTestManDTO -> existQuestionTestManDTO.getType().equals(questionTestManDTO.getType()) &&
                existQuestionTestManDTO.getQuestion().equals(questionTestManDTO.getQuestion()))
                .findFirst().orElse(null);
            if (existQuestionTestMan == null) {
                questionTestManDTOS.add(questionTestManDTO);
            }
        }
        examDataCreateReq.setQuestionTestManDTOS(questionTestManDTOS);
    }

    /**
     * 计算分数
     * @param questionTestManDTOS 用户作答
     * @param answer 正确答案
     * @param scoreTypeNumDTOS 每一题的分数
     * @return 总分
     */
    private BigDecimal calcScore(List<QuestionTestManDTO> questionTestManDTOS, List<QuestionDTO> answer, List<QuestionTypeParseDTO.ScoreTypeNumDTO> scoreTypeNumDTOS, HttpServletRequest httpServletRequest) {
        BigDecimal ans = new BigDecimal(0);
        final List<Map<String, Object>> subjectiveScoreReqArgsMapList = new ArrayList<>();
        // 主观题题目，用于后续赋分用
        List<QuestionTestManDTO> subjectiveQuestionS = new ArrayList<>();
        for (QuestionTestManDTO questionTestManDTO : questionTestManDTOS) {
            // 找到答案
            final QuestionDTO questionDTO = answer.stream().filter(questionAns -> questionAns.getType().equals(questionTestManDTO.getType()) &&
                questionAns.getQuestion().equals(questionTestManDTO.getQuestion()))
                .findFirst().orElse(null);
            if (questionDTO == null) {
                continue;
            }
            // 找到这题的分数
            final QuestionTypeParseDTO.ScoreTypeNumDTO typeNumDTO = scoreTypeNumDTOS.stream().filter(scoreTypeNumDTO -> scoreTypeNumDTO.getType().equals(questionTestManDTO.getType()))
                .findFirst().orElse(null);
            if (typeNumDTO == null) {
                log.error("没有{}的题型", questionTestManDTO.getType());
                continue;
            }
            questionTestManDTO.setQuestionScore(typeNumDTO.getScore());
            if (QuestionTypeEnum.MULTIPLE_CHOICE.getCode().equals(questionTestManDTO.getType()) ||
                QuestionTypeEnum.TRUE_FALSE.getCode().equals(questionTestManDTO.getType()) ||
                QuestionTypeEnum.BLANK_FILLING.getCode().equals(questionTestManDTO.getType())) {
                if (testManAnswerOk(questionTestManDTO.getAnswer(), questionDTO.getAnswer())) {
                    ans = ans.add(typeNumDTO.getScore());
                    questionTestManDTO.setAnswerScore(typeNumDTO.getScore());
                } else {
                    questionTestManDTO.setAnswerScore(BigDecimal.ZERO);
                }
            } else if (QuestionTypeEnum.SUBJECTIVE.getCode().equals(questionTestManDTO.getType())) {
                final JSONArray trueAnswerArray = JSON.parseArray(questionDTO.getAnswer());
                String trueAnswer = CharSequenceUtil.EMPTY;
                if (CollUtil.isNotEmpty(trueAnswerArray) && CharSequenceUtil.isNotBlank(trueAnswerArray.getString(0))) {
                    trueAnswer = trueAnswerArray.getString(0);
                }
                final JSONArray testManAnswerArray = JSON.parseArray(questionTestManDTO.getAnswer());
                String testManAnswer = CharSequenceUtil.EMPTY;
                if (CollUtil.isNotEmpty(testManAnswerArray) && CharSequenceUtil.isNotBlank(testManAnswerArray.getString(0))) {
                    testManAnswer = testManAnswerArray.getString(0);
                }
                final Map<String, Object> dataMap = new HashMap<>();
                dataMap.put("total_mark", typeNumDTO.getScore());
                dataMap.put("question", questionDTO.getQuestion());
                dataMap.put("answer", trueAnswer);
                dataMap.put("user_answer", testManAnswer);
                subjectiveScoreReqArgsMapList.add(dataMap);
                subjectiveQuestionS.add(questionTestManDTO);
            }
        }
        if (CollUtil.isNotEmpty(subjectiveScoreReqArgsMapList)) {
            final String getMarkUrl = stuffExamYmlConfig.getGetMarkUrl();
            final Map<String, Object> argsMap = new HashMap<>();
            argsMap.put("data", subjectiveScoreReqArgsMapList);
            final HttpResponse httpResponse;
            try {
                httpResponse = StuffExamRequestUtil.json(getMarkUrl, argsMap, httpServletRequest);
            } catch (Exception e) {
                throw new ServerException(ServerCodeMessage.serverError("stuff-exam.algQuerySubjectiveScoreButServerRefused"));
            }
            if (httpResponse == null || httpResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
                throw new ServerException(ServerCodeMessage.serverError("stuff-exam.querySubjectiveScoreApiFailed"));
            }
            final SubjectiveScoreResponseDTO subjectiveScoreResponseDTO = SubjectiveScoreResponseDTO.toSubjectiveScoreResponseDTO(httpResponse.body());
            if (!String.valueOf(StuffExamCommonUtil.ALG_SUCCESS).equals(subjectiveScoreResponseDTO.getCode())) {
                throw new ServerException(ServerCodeMessage.serverError("stuff-exam.querySubjectiveScoreFailed"));
            }
            if (CollUtil.isNotEmpty(subjectiveScoreResponseDTO.getData())) {
                log.warn("获取主观题得分：{}", subjectiveScoreResponseDTO);
                for (int idx = 0; idx < subjectiveScoreResponseDTO.getData().size(); ++idx) {
                    final SubjectiveScoreResponseDTO.MarkDTO dataDTO = subjectiveScoreResponseDTO.getData().get(idx);
                    ans = ans.add(dataDTO.getMark());
                    subjectiveQuestionS.get(idx).setAnswerScore(dataDTO.getMark());
                }
            }
        }
        return ans;
    }

    /**
     * 测试人员答案是否正确
     * @return
     */
    private boolean testManAnswerOk(String testManAnswer, String trueAnswer) {
        if (CharSequenceUtil.isBlank(testManAnswer) || CharSequenceUtil.isBlank(trueAnswer)) {
            return false;
        }
        final JSONArray testManAnswerArray = JSON.parseArray(testManAnswer);
        final JSONArray trueAnswerArray = JSON.parseArray(trueAnswer);
        if ((CollUtil.isEmpty(testManAnswerArray) && CollUtil.isNotEmpty(trueAnswerArray)) ||
            (CollUtil.isNotEmpty(testManAnswerArray) && CollUtil.isEmpty(trueAnswerArray))) {
            return false;
        }
        if (CollUtil.isNotEmpty(testManAnswerArray) && CollUtil.isNotEmpty(trueAnswerArray) &&
            testManAnswerArray.size() != trueAnswerArray.size()) {
            return false;
        }
        int length = testManAnswerArray.size();
        for (int i = 0; i < length; ++i) {
            final Object obj = testManAnswerArray.get(i);
            final Object trueAnsObj = trueAnswerArray.get(i);
            if (!obj.equals(trueAnsObj)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean updateObj(ExamDataUpdateReq examDataUpdateReq) {
        ExamData examData = ExamDataConvert.INSTANCE.convert(examDataUpdateReq);
        return examDataMapper.updateById(examData) > 0;
    }

    @Override
    public boolean removeObjs(List<Long> ids) {
        return examDataMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public Page<ExamDataResp> queryPage(SupRequestBody<Map<String, String>> body, LoginInfoUserDTO loginInfoUserDTO) throws Exception {
        final String isShowAll = body.getData().get("isShowAll");
        final List<ExamConfig> examConfigs = examConfigService.list();

        final boolean needAuthCheck = AuthUtil.isNeedAuthCheck(loginInfoUserDTO, stuffExamYmlConfig.getIsEnableAuth());
        if (needAuthCheck) {
            body.getData().put("testMan", loginInfoUserDTO.getUsername());
        } else {
            if (CharSequenceUtil.isBlank(isShowAll) || !"true".equals(isShowAll)) {
                body.getData().put("testMan", loginInfoUserDTO.getUsername());
            }
        }
        final Page<ExamDataResp> examDataRespPage = (Page<ExamDataResp>) super.pageAutoQuery(body).convert(ExamDataConvert.INSTANCE::convert);
        examDataRespPage.getRecords().forEach(examDataResp -> examConfigs.stream().filter(examConfig -> examConfig.getId().equals(examDataResp.getExamConfigId()))
            .findFirst().ifPresent(examConfig -> examDataResp.setExamName(examConfig.getExamName())));
        return examDataRespPage;
    }


    @Override
    public ExamConfigRespExamDataResp pageExamAnswer(Long id, LoginInfoUserDTO loginInfoUserDTO) {
        final ExamData byId = CommonUtil.tryGetById(this, id, "stuff-exam.examDataDoesNotExist");
        if (!ExamTypeEnum.ACKNOWLEDGE.getType().equals(byId.getExamType())) {
            throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.cannotQueryNonKnowledgeExamAnswer"));
        }
        if (!AuthUtil.hasAuth(byId.getTestMan(), loginInfoUserDTO)) {
            // 需要过滤自己的，如果不是自己的直接报错
            throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.cannotQueryOtherPersonInfo"));
        }
        final ExamConfig examConfig = CommonUtil.tryGetById(examConfigService, byId.getExamConfigId(), "stuff-exam.configDoesNotExist");
        final ExamConfigResp examConfigResp = ExamConfigConvert.INSTANCE.convert(examConfig);
        ExamConfigRespCommonMethodUtil.fillExamConfigResp(examConfigResp);
        examConfigResp.setTotalQuestionNum(QuestionTypeParseDTO.totalQuestionNum(examConfig));
        examConfigResp.setTotalScore(QuestionTypeParseDTO.totalScore(examConfig));
        return ExamConfigRespExamDataResp.toExamConfigExamDataResp(examConfigResp, byId);
    }

    @Override
    public JSONArray analyzeMistakes(JSONObject jsonObject, HttpServletRequest httpServletRequest) {
        final Map<String, Object> analyzeMap = new HashMap<>();
        analyzeMap.put("task_id", jsonObject.getString("id"));
        analyzeMap.put("mistakes", jsonObject.getJSONArray("mistakes"));
        final HttpResponse analyzeResponse;
        try {
            analyzeResponse = StuffExamRequestUtil.json(stuffExamYmlConfig.getAnalyzeMistakes(), analyzeMap, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.sendAnalyzeMistakesButServerRefused"));
        }
        if (analyzeResponse == null || analyzeResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.sendAnalyzeMistakesButServerRefused"));
        }
        // 任务ID，用于查询分析结果
        String taskId = JSONObject.parseObject(analyzeResponse.body()).getString("task_id");
        JSONArray taskIds = new JSONArray();
        taskIds.add(taskId);

//        final Map<String, Object> statusMap = new HashMap<>();
//        statusMap.put("task_ids", taskIds);
//        HttpResponse statusResponse;
//        try {
//            statusResponse = StuffExamRequestUtil.json(stuffExamYmlConfig.getGetAnalysisStatus(), statusMap, httpServletRequest);
//        } catch (Exception e) {
//            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.getAnalysisStatusButServerRefused"));
//        }
//        // 状态可能还在生成中，需要持续请求
//        int count = 0;
//        while (true) {
//            try {
//                TimeUnit.SECONDS.sleep(WAIT_TIME);
//            } catch (InterruptedException e) {
////					Thread.currentThread().interrupt();    // 恢复中断状态
//                log.error(e.getMessage());
//                break;
//            }
//            statusResponse = StuffExamRequestUtil.json(stuffExamYmlConfig.getGetAnalysisStatus(), statusMap, httpServletRequest);
//            if (count >= MAX_ATTEMPTS || statusResponse.getStatus() == AlgResultStateEnum.SUCCESS.getState()) {
//                break;
//            }
//            count++;
//        }

        return taskIds;
    }

    @Override
    public String getAnalysisStatus(List<String> taskIds, HttpServletRequest httpServletRequest) {
        final Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("task_ids", taskIds);
        HttpResponse statusResponse;
        try {
            statusResponse = StuffExamRequestUtil.json(stuffExamYmlConfig.getGetAnalysisStatus(), statusMap, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.getAnalysisStatusButServerRefused"));
        }
        if (statusResponse == null) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.getAnalysisStatusButServerRefused"));
        }

        return statusResponse.body();
    }
}
