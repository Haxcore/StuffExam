package com.supcon.stuffexam.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supcon.stuffexam.common.enums.AlgResultStateEnum;
import com.supcon.stuffexam.common.enums.ExamStateEnum;
import com.supcon.stuffexam.common.enums.ExamTypeEnum;
import com.supcon.stuffexam.common.enums.IsPassEnum;
import com.supcon.stuffexam.common.utils.AuthUtil;
import com.supcon.stuffexam.common.utils.ExamConfigRespCommonMethodUtil;
import com.supcon.stuffexam.common.utils.FileUtil;
import com.supcon.stuffexam.common.utils.StuffExamCommonUtil;
import com.supcon.stuffexam.common.utils.StuffExamRequestUtil;
import com.supcon.stuffexam.config.MinioConfig;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.convert.examconfig.ExamConfigConvert;
import com.supcon.stuffexam.convert.faultdata.FaultDataConvert;
import com.supcon.stuffexam.dto.alg.AlgGetTaskStatusResponseDTO;
import com.supcon.stuffexam.dto.alg.AlgResultResponseDTO;
import com.supcon.stuffexam.dto.alg.QuestionDTO;
import com.supcon.stuffexam.dto.alg.QuestionResponseDTO;
import com.supcon.stuffexam.dto.common.IdDTO;
import com.supcon.stuffexam.dto.examconfig.ExamConfigCreateReq;
import com.supcon.stuffexam.dto.examconfig.ExamConfigOperateCreateReq;
import com.supcon.stuffexam.dto.examconfig.ExamConfigOperateUpdateReq;
import com.supcon.stuffexam.dto.examconfig.ExamConfigResp;
import com.supcon.stuffexam.dto.examconfig.ExamConfigRespExamDataResp;
import com.supcon.stuffexam.dto.examconfig.ExamConfigUpdateReq;
import com.supcon.stuffexam.dto.examconfig.QuestionTypeParseDTO;
import com.supcon.stuffexam.dto.faultdata.FaultDataResp;
import com.supcon.stuffexam.dto.faultdata.FaultDataUpdateReq;
import com.supcon.stuffexam.dto.file.FileDTO;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.stuffexam.entity.ExamData;
import com.supcon.stuffexam.entity.ExamTrainingInfo;
import com.supcon.stuffexam.entity.FaultData;
import com.supcon.stuffexam.mapper.ExamConfigMapper;
import com.supcon.stuffexam.mapper.ExamTrainingInfoMapper;
import com.supcon.stuffexam.netty.IWSMessageHandler;
import com.supcon.stuffexam.service.IAlgService;
import com.supcon.stuffexam.service.IExamConfigService;
import com.supcon.stuffexam.service.IExamDataService;
import com.supcon.stuffexam.service.IFaultDataService;
import com.supcon.stuffexam.service.IMyFileService;
import com.supcon.system.base.entity.AutoIdEntity;
import com.supcon.system.base.entity.basic.impl.BasicServiceImpl;
import com.supcon.systemcommon.entity.MpPage;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemcommon.entity.SupResult;
import com.supcon.systemcommon.exception.ClientException;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ClientCodeMessage;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import com.supcon.systemcomponent.i18n.utils.MessageUtil;
import com.supcon.systemmanagerapi.dto.LoginInfoDTO;
import com.supcon.systemmanagerapi.dto.LoginInfoRoleDTO;
import com.supcon.systemmanagerapi.dto.LoginInfoUserDTO;
import com.supcon.systemmanagerapi.feign.SystemManagerFeign;
import com.supcon.systemmanagerapi.vo.UmsRoleVO;
import com.supcon.validatecomponentchecker.common.annotations.colvalcheck.SaveColValCheck;
import com.supcon.validatecomponentchecker.common.annotations.colvalcheck.UpdateColValCheck;
import com.supcon.validatecomponentchecker.common.utils.CommonUtil;
import com.supcon.validatecomponentchecker.common.utils.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * <p>
 * 考试配置表 服务实现类
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExamConfigServiceImpl extends BasicServiceImpl<ExamConfigMapper, ExamConfig> implements IExamConfigService {

    private final ExamConfigMapper examConfigMapper;

    private final IMyFileService myFileService;

    private final IAlgService algService;

    private final Executor supExecutor;

    private final StuffExamYmlConfig stuffExamYmlConfig;

    private final MessageUtil messageUtil;

    private final MinioConfig minioConfig;

    private IExamDataService examDataService;

    private IFaultDataService faultDataService;

    private IWSMessageHandler wsMessageHandler;

    private SystemManagerFeign systemManagerFeign;

    private final ExamTrainingInfoMapper examTrainingInfoMapper;

    // task_id对应系统时间，用于记录开始生成考题时间，超过n分钟则超时
    private static final Map<String, LocalDateTime> TASK_ID_START_TIME_MAP = new ConcurrentHashMap<>();

    // 算法超时国际化编码
    private static final String ALG_TIMEOUT_MESSAGE_CODE = "stuff-exam.modelNoResponse";

    /**
     * 追加taskId，表时申请算法服务生成考题
     * @param taskId
     * @param startTime
     */
    private void appendTaskId(String oldTaskId, String taskId, LocalDateTime startTime) {
        if (CharSequenceUtil.isNotBlank(oldTaskId)) {
            TASK_ID_START_TIME_MAP.remove(oldTaskId);
        }
        TASK_ID_START_TIME_MAP.put(taskId, startTime);
    }

    /**
     * 是否超时
     * @param taskId
     * @param systemNowTime
     */
    private boolean isTimeout(String taskId, LocalDateTime systemNowTime, Integer timeoutSeconds) {
        final LocalDateTime startTime = TASK_ID_START_TIME_MAP.computeIfAbsent(taskId, x -> LocalDateTime.now());
        final boolean isTimeout = startTime.plusSeconds(timeoutSeconds).isBefore(systemNowTime);
        if (isTimeout) {
            TASK_ID_START_TIME_MAP.remove(taskId);
        }
        return isTimeout;
    }

    /**
     * 生成成功或失败都需要删除taskId记录
     */
    private void clearTaskId(String taskId) {
        if (CharSequenceUtil.isNotBlank(taskId)) {
            TASK_ID_START_TIME_MAP.remove(taskId);
        }
    }

    @Lazy
    @Autowired
    public void setWsMessageHandler(IWSMessageHandler wsMessageHandler) {
        this.wsMessageHandler = wsMessageHandler;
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

    @Autowired
    public void setSystemManagerFeign(SystemManagerFeign systemManagerFeign) {
        this.systemManagerFeign = systemManagerFeign;
    }

    @Override
    public ExamConfigResp getObj(Long id) {
        ExamConfig examConfig = examConfigMapper.selectById(id);
        return ExamConfigConvert.INSTANCE.convert(examConfig);
    }

    @Override
    public Long saveObj(@SaveColValCheck(typeClazz = ExamConfig.class) ExamConfigCreateReq examConfigCreateReq,
                        HttpServletRequest httpServletRequest) {
        final LocalDateTime localDateTime = LocalDateTime.now();
        ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigCreateReq);
        examConfig.setExamType(ExamTypeEnum.ACKNOWLEDGE.getType());
        examConfig.setTestState(ExamStateEnum.GENERATING.getState());
        examConfig.setSourceType(examConfigCreateReq.getSourceType() != null ? examConfigCreateReq.getSourceType() : 0);
        updateFiles(examConfig, examConfigCreateReq.getFileList(), httpServletRequest);
        examConfigMapper.insert(examConfig);
        appendTaskId(null, examConfig.getAlgTaskId(), localDateTime);
        wsMessageHandler.startListening();
        return examConfig.getId();
    }

    @Override
    public Long saveObj(@SaveColValCheck(typeClazz = ExamConfig.class) ExamConfigOperateCreateReq examConfigOperateCreateReq) {
        ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigOperateCreateReq);
        examConfig.setExamType(ExamTypeEnum.OPERATE.getType());
        examConfig.setTestState(ExamStateEnum.TOBE_PUBLISHED.getState());
        examConfigMapper.insert(examConfig);

        faultDataService.saveObjs(examConfig.getId(), examConfigOperateCreateReq.getFaultDataCreateReqs());

        return examConfig.getId();
    }

    @Override
    public boolean updateObj(@UpdateColValCheck(typeClazz = ExamConfig.class) ExamConfigUpdateReq examConfigUpdateReq, HttpServletRequest httpServletRequest) {
        final LocalDateTime localDateTime = LocalDateTime.now();
        ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigUpdateReq);
        final ExamConfig byId = CommonUtil.tryGetById(this, examConfigUpdateReq.getId());
        final List<FileDTO> fileDTOS = FileDTO.toFileDTOS(byId.getFileList());
        byId.toExamConfig(examConfig);
        boolean hasUpdated = false; // 新增一个标志位
        // 根据数组下标编辑主观题
        if (StringUtils.isNotBlank(examConfigUpdateReq.getUpdateQuestionObj()) &&
            examConfigUpdateReq.getQuestionIndex() != null && examConfigUpdateReq.getQuestionIndex() != -1) {
            JSONObject newQuestion = JSONObject.parseObject(examConfigUpdateReq.getUpdateQuestionObj());
            JSONObject algResult = JSONObject.parseObject(byId.getAlgResult());
            JSONArray questionArray = algResult.getJSONArray("data");

            // 理论上，新题目会替换掉旧题目，因此需要判断是否真相等
            if (!byId.judgeSubtiveQuestionChange(examConfigUpdateReq.getQuestionIndex(),newQuestion)) {
                questionArray.set(examConfigUpdateReq.getQuestionIndex(), newQuestion);
                algResult.put("data", questionArray);
                byId.setAlgResult(algResult.toJSONString());
                hasUpdated = true; // 题目内容有更新
            }
        }
        if (Boolean.TRUE.equals(examConfigUpdateReq.getIsUpdateFiles()) &&
            ExamTypeEnum.ACKNOWLEDGE.getType().equals(byId.getExamType())) {
            final String oldAlgTaskId = byId.getAlgTaskId();
            updateFiles(byId, examConfigUpdateReq.getFileList(), httpServletRequest);
            byId.setTestState(ExamStateEnum.GENERATING.getState());
            appendTaskId(oldAlgTaskId, byId.getAlgTaskId(), localDateTime);
            wsMessageHandler.startListening();
            supExecutor.execute(() -> myFileService.deleteFile(fileDTOS.stream().map(FileDTO::getPath)
                .collect(Collectors.toList())));
        }
        // 只有真的有更新时才设置 hasUpdate
        if (hasUpdated) {
            byId.setHasUpdate(1);
        }
        byId.setUpdateTime(localDateTime);
        return examConfigMapper.updateById(byId) > 0;
    }

    @Override
    public boolean updateObj(@UpdateColValCheck(typeClazz = ExamConfig.class) ExamConfigOperateUpdateReq examConfigOperateUpdateReq) {
        ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigOperateUpdateReq);
        final List<FaultDataUpdateReq> faultDataUpdateReqs = examConfigOperateUpdateReq.getFaultDataUpdateReqs();
        if (CollUtil.isNotEmpty(faultDataUpdateReqs)) {
            faultDataService.updateBatchById(faultDataUpdateReqs.stream().map(FaultDataConvert.INSTANCE::convert).collect(Collectors.toSet())); // TODO 这里没有考虑重复的情况
        }
        examConfig.setUpdateTime(LocalDateTime.now());
        return examConfigMapper.updateById(examConfig) > 0;
    }

    /**
     * 更新上传文件公共方法
     * @param paths
     */
    private void updateFiles(ExamConfig examConfig, String paths, HttpServletRequest httpServletRequest) {
        String[] pathList = paths.split(";");
        // 请求算法数据
        final List<String> fileNameList = new ArrayList<>();
        final List<String> fileDTOList = new ArrayList<>();
        String bucket = minioConfig.getBucket();
        for (String path : pathList) {
            String name = "";
            if (examConfig.getSourceType() == 0) {
                // 知识库
                name = path;
            } else if (examConfig.getSourceType() == 1) {
                // 本地
                int bucketIndex = path.indexOf("/" + bucket + "/");
                if (bucketIndex == -1 || bucketIndex + bucket.length() + 2 > path.length()) {
                    log.error("未找到Bucket下的文件:" + path);
                    continue;
                }
                name = path.substring(bucketIndex + bucket.length() + 2);
            }
            fileNameList.add(name);
            fileDTOList.add(FileDTO.toFileDTOJsonStr(name, path));
        }
        final String fileDTOStr = CharSequenceUtil.join(StringUtil.SEMICOLON, fileDTOList);
        examConfig.setFileList(fileDTOStr);
        algService.getExamPaper(examConfig, fileNameList, httpServletRequest);
    }

    /**
     * 不需要重新上传文件，直接重新生成试题
     * @param examConfig
     */
    private void updateExam(ExamConfig examConfig, HttpServletRequest httpServletRequest) {
        final List<FileDTO> fileDTOS = FileDTO.toFileDTOS(examConfig.getFileList());
        algService.getExamPaper(examConfig, fileDTOS.stream().map(FileDTO::getName)
            .collect(Collectors.toList()), httpServletRequest);
        supExecutor.execute(() -> examDataService.remove(Wrappers.lambdaQuery(ExamData.class)
            .eq(ExamData::getExamConfigId, examConfig.getId())));
    }

    @Override
    public boolean removeObjs(List<Long> ids,HttpServletRequest httpServletRequest) {
        if (ids.size() > 1) {
            throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.onlyOneConfigCanBeDeletedAtATime"));
        }
        final ExamConfig examConfig = super.getById(ids.get(0));
        if (examConfig == null) {
            throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.configDoesNotExist"));
        }
//        if (ExamStateEnum.PUBLISHED.getState().equals(examConfig.getTestState())) {
////            throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.publishedConfigCannotBeDeleted"));
//
//        }
        //同步删除OTS考试
        if(StringUtils.isNotBlank(examConfig.getOtsExamId())){
            syncDeleteOTSExam(examConfig.getOtsExamId(),httpServletRequest);

        }

        if (ExamTypeEnum.ACKNOWLEDGE.getType().equals(examConfig.getExamType())) {
            final List<FileDTO> fileDTOS = FileDTO.toFileDTOS(examConfig.getFileList());
            supExecutor.execute(() -> myFileService.deleteFile(fileDTOS.stream().map(FileDTO::getPath)
                .collect(Collectors.toList())));
            clearTaskId(examConfig.getAlgTaskId());
        } else if (ExamTypeEnum.OPERATE.getType().equals(examConfig.getExamType())) {
            // 删除所有故障项
            supExecutor.execute(() -> {
                final List<FaultData> faultDataList = faultDataService.list(Wrappers.lambdaQuery(FaultData.class)
                    .eq(FaultData::getExamConfigId, examConfig.getId()));
                if (CollUtil.isNotEmpty(faultDataList)) {
                    faultDataService.removeObjs(faultDataList.stream()
                        .map(AutoIdEntity::getId).collect(Collectors.toList()));
                }
            });
        }
        examDataService.remove(Wrappers.lambdaQuery(ExamData.class)
            .eq(ExamData::getExamConfigId, examConfig.getId()));
        return examConfigMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public Page<ExamConfigResp> queryPage(SupRequestBody<Map<String, String>> body) throws Exception {
        final Page<ExamConfigResp> examConfigRespPage = (Page<ExamConfigResp>) super.pageAutoQuery(body).convert(ExamConfigConvert.INSTANCE::convert);
        examConfigRespPage.getRecords().forEach(examConfigResp -> {
            if (ExamTypeEnum.ACKNOWLEDGE.getType().equals(examConfigResp.getExamType())) {
                examConfigResp.setFileDTOList(FileDTO.toFileDTOS(examConfigResp.getFileList()));
                if (CharSequenceUtil.isNotBlank(examConfigResp.getAlgResult())) {
                    final AlgResultResponseDTO algResultResponseDTO = ExamConfigRespCommonMethodUtil.queryAnswer(examConfigResp.getAlgResult());
                    if (CollUtil.isNotEmpty(algResultResponseDTO.getData())) {
                        final List<QuestionResponseDTO> questionResponseDTOS = algResultResponseDTO.getData().stream().map(QuestionResponseDTO::toQuestionResponseDTO)
                            .collect(Collectors.toList());
                        examConfigResp.setAlgResult(JSON.toJSONString(questionResponseDTOS));
                    }
                }
                final ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigResp);
                examConfigResp.setTotalQuestionNum(QuestionTypeParseDTO.totalQuestionNum(examConfig));
                examConfigResp.setTotalScore(QuestionTypeParseDTO.totalScore(examConfig));
            } else if (ExamTypeEnum.OPERATE.getType().equals(examConfigResp.getExamType())) {
                // 查出关联的故障集合
                final List<FaultData> faultDataS = faultDataService.list();
                final List<FaultData> faultDataList = faultDataS.stream().filter(faultData -> examConfigResp.getId().equals(faultData.getExamConfigId()))
                    .collect(Collectors.toList());
                List<FaultDataResp> faultDataRespS = faultDataList.stream().map(faultData -> {
                    final FaultDataResp faultDataResp = FaultDataConvert.INSTANCE.convert(faultData);
                    return faultDataResp.parseFaultInfo();
                }).collect(Collectors.toList());
                examConfigResp.setFaultDataRespList(faultDataRespS);
            }
        });
        return examConfigRespPage;
    }

    @Override
    public Page<ExamConfigResp> queryPageAuth(SupRequestBody<Map<String, String>> body, HttpServletRequest httpServletRequest) throws Exception {
        final Page<ExamConfigResp> examConfigRespPage = (Page<ExamConfigResp>) super.pageAutoQuery(body).convert(ExamConfigConvert.INSTANCE::convert);
        final List<ExamConfigResp> records = examConfigRespPage.getRecords();

        for (ExamConfigResp examConfigResp : records) {
            ExamTrainingInfo examTrainingInfo = examTrainingInfoMapper.queryByExamId(examConfigResp.getId());
            if (examTrainingInfo != null) {
                examConfigResp.setTrainingInfoId(examTrainingInfo.getId());
            }
        }
        final List<ExamConfigResp> generatingExamConfigRespS = records.stream()
            .filter(examConfigResp -> ExamStateEnum.GENERATING.getState().equals(examConfigResp.getTestState()) &&
                CharSequenceUtil.isNotBlank(examConfigResp.getAlgTaskId())) // 有校验，taskId不可能为空
            .collect(Collectors.toList());
        final List<ExamConfig> updatingExamConfigS = new ArrayList<>();
        // 是否成功更新算法数据
        boolean updateSuccess = false;
        if (CollUtil.isNotEmpty(generatingExamConfigRespS)) {
            // 计算总批次数
//            final int totalBatchNum = StuffExamCommonUtil.calcTotalBatchNum(generatingExamConfigRespS.size(), stuffExamYmlConfig.getTaskStatusBatchSize());
//            for (int batchIdx = 0; batchIdx < totalBatchNum; ++batchIdx) {
//                final List<ExamConfigResp> partitionExamConfigRespS = StuffExamCommonUtil.partition(generatingExamConfigRespS, batchIdx, stuffExamYmlConfig.getTaskStatusBatchSize());
            updatingExamConfigS.addAll(batchReqTaskStatus(generatingExamConfigRespS, httpServletRequest));
//            }
            if (CollUtil.isNotEmpty(updatingExamConfigS)) {
                updateSuccess = super.updateBatchById(updatingExamConfigS);
                log.info("pageAuth-ExamConfig,generatingExamConfigRespS：{}，updatingExamConfigS:{}", generatingExamConfigRespS, updatingExamConfigS);
                if (!updateSuccess) {
                    log.error("pageAuth-ExamConfig列表失败,updatingExamConfigS:{}", updatingExamConfigS);
                }
            }
        }

        boolean finalUpdateSuccess = updateSuccess;
        records.forEach(examConfigResp -> {
            if (finalUpdateSuccess) {
                updatingExamConfigS.stream().filter(updatingExamConfig -> updatingExamConfig.getId().equals(examConfigResp.getId()))
                    .findFirst().ifPresent(updatingExamConfig -> {
                    // 更新algRes以及testState
                    examConfigResp.setAlgResult(updatingExamConfig.getAlgResult());
                    examConfigResp.setTestState(updatingExamConfig.getTestState());
                    examConfigResp.setAlgFailReason(updatingExamConfig.getAlgFailReason());
                });
            }
            if (ALG_TIMEOUT_MESSAGE_CODE.equals(examConfigResp.getAlgFailReason())) {
                final String msg = messageUtil.get(ALG_TIMEOUT_MESSAGE_CODE);
                examConfigResp.setAlgFailReason(msg);
            }
            ExamConfigRespCommonMethodUtil.fillExamConfigResp(examConfigResp);
            final ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigResp);
            examConfigResp.setTotalQuestionNum(QuestionTypeParseDTO.totalQuestionNum(examConfig));
            examConfigResp.setTotalScore(QuestionTypeParseDTO.totalScore(examConfig));
        });
        return examConfigRespPage;
    }

    /**
     * 批处理请求算法生成数据
     */
    private List<ExamConfig> batchReqTaskStatus(List<ExamConfigResp> examConfigRespS, HttpServletRequest httpServletRequest) {
        final LocalDateTime localDateTime = LocalDateTime.now();
        // 生成完毕的ExamConfig列表
        final List<ExamConfig> updatingExamConfigList = new ArrayList<>();

        final List<String> generatingExamConfigRespAlgTaskIdS = examConfigRespS.stream()
            .map(ExamConfigResp::getAlgTaskId).collect(Collectors.toList());
        final Map<String, Object> args = new HashMap<>();
        args.put("task_ids", generatingExamConfigRespAlgTaskIdS);
        final HttpResponse httpResponse;
        try {
            httpResponse = StuffExamRequestUtil.json(stuffExamYmlConfig.getGetTaskStatusUrl(), args, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.requestAlgResultButServerRefused"));
        }
        if (httpResponse == null || httpResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.queryAlgResultApiFailed"));
        }
        AlgGetTaskStatusResponseDTO algGetTaskStatusResponseDTO;
        try {
            algGetTaskStatusResponseDTO = JSONUtil.toBean(
                httpResponse.body(), new TypeReference<AlgGetTaskStatusResponseDTO>() {
            }, false);
        } catch (Exception e) {
            log.error("解析算法返回数据失败，", e);
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.algResultExtractFailed"));
        }
        final List<Long> stillGeneratingExamConfigIdS = new ArrayList<>();
        final List<Integer> codes = algGetTaskStatusResponseDTO.getCodes();
        final List<String> taskIds = algGetTaskStatusResponseDTO.getTaskIds();
        final List<String> msgList = algGetTaskStatusResponseDTO.getMsg();
        final List<List<String>> algGetTaskStatusResponseDTOData = algGetTaskStatusResponseDTO.getData();
        if (CollUtil.isNotEmpty(codes)) {
            for (int idx = 0; idx < codes.size(); ++idx) {
                final Integer code = codes.get(idx);
                final String taskId = taskIds.get(idx);
                final String msg = msgList.get(idx);
                if (AlgResultStateEnum.SUCCESS.getState().equals(code)) {
                    List<QuestionDTO> questionDTOList = new ArrayList<>();
                    final List<String> questionDTOS = algGetTaskStatusResponseDTOData.get(idx);
                    for (String questionStr : questionDTOS) {
                        questionDTOList.add(JSONUtil.toBean(questionStr, QuestionDTO.class));
                    }
                    examConfigRespS.stream().filter(examConfigResp -> examConfigResp.getAlgTaskId().equals(taskId))
                        .findFirst().ifPresent(examConfigResp -> {
                        final ExamConfig convertExamConfig = ExamConfigConvert.INSTANCE.convert(examConfigResp);
                        // 说明生成完毕了
                        final AlgResultResponseDTO algResultResponseDTO = new AlgResultResponseDTO();
                        algResultResponseDTO.setCode(StuffExamCommonUtil.ALG_SUCCESS);
                        algResultResponseDTO.setMsg("success");
                        algResultResponseDTO.setData(questionDTOList);
                        convertExamConfig.setAlgResult(JSON.toJSONString(algResultResponseDTO));
                        convertExamConfig.setTestState(ExamStateEnum.TOBE_PUBLISHED.getState());
                        convertExamConfig.setAlgFailReason(msg);
                        updatingExamConfigList.add(convertExamConfig);
                    });
                } else if (AlgResultStateEnum.FAILED.getState().equals(code)) {
                    examConfigRespS.stream().filter(examConfigResp -> examConfigResp.getAlgTaskId().equals(taskId))
                        .findFirst().ifPresent(examConfigResp -> {
                        final ExamConfig convertExamConfig = ExamConfigConvert.INSTANCE.convert(examConfigResp);
                        // 说明生成失败了
                        convertExamConfig.setTestState(ExamStateEnum.FAILED.getState());
                        convertExamConfig.setAlgFailReason(msg);
                        updatingExamConfigList.add(convertExamConfig);
                    });
                } else if (AlgResultStateEnum.GENERATING.getState().equals(code) &&
                    isTimeout(taskId, localDateTime, stuffExamYmlConfig.getAlgTimeoutSeconds())) {
                    examConfigRespS.stream().filter(examConfigResp -> examConfigResp.getAlgTaskId().equals(taskId))
                        .findFirst().ifPresent(examConfigResp -> {
                        final ExamConfig convertExamConfig = ExamConfigConvert.INSTANCE.convert(examConfigResp);
                        // 说明超时了
                        convertExamConfig.setTestState(ExamStateEnum.FAILED.getState());
                        convertExamConfig.setAlgFailReason(ALG_TIMEOUT_MESSAGE_CODE);
                        updatingExamConfigList.add(convertExamConfig);
                    });
                } else {
                    examConfigRespS.stream().filter(examConfigResp -> examConfigResp.getAlgTaskId().equals(taskId))
                        .findFirst().ifPresent(examConfigResp -> stillGeneratingExamConfigIdS.add(examConfigResp.getId()));
                }
            }
        }
//        if (!StuffExamCommonUtil.ALG_SUCCESS.equals(algGetTaskStatusResponseDTO.getCode())) {
//            if (algGetTaskStatusResponseDTO.getCode().equals(2002)) {
//                throw new ServerException(ServerCodeMessage.serverError("stuff-exam.algUploadFileInsufficient"));
//            }
//            // 目前不处理这里的异常，因为会影响展示
////            throw new ServerException(ServerCodeMessage.serverError("获取算法数据接口返回码异常，请联系管理员"));
//            final List<Long> examConfigIdS = examConfigRespS.stream()
//                .map(AutoIdEntity::getId).collect(Collectors.toList());
//            log.error("获取算法数据接口返回码异常,ExamConfigIdS:{},请求体：{}，接口返回：{}", examConfigIdS, args, httpResponse.body());
//            stillGeneratingExamConfigIdS.addAll(examConfigIdS);
//        } else {
//            if (CollUtil.isEmpty(algGetTaskStatusResponseDTO.getData())) {
//                // 目前不处理这里的异常，因为会影响展示
////            throw new ServerException(ServerCodeMessage.serverError("获取算法数据接口返回空数据，请联系管理员"));
//                final List<Long> examConfigIdS = examConfigRespS.stream()
//                    .map(AutoIdEntity::getId).collect(Collectors.toList());
//                log.error("获取算法数据接口返回空数据,ExamConfigIdS:{},请求体：{}，接口返回：{}", examConfigIdS, args, httpResponse.body());
//                stillGeneratingExamConfigIdS.addAll(examConfigIdS);
//            } else {
//                for (int i = 0; i < examConfigRespS.size(); ++i) {
//                    final ExamConfig convertExamConfig = ExamConfigConvert.INSTANCE.convert(examConfigRespS.get(i));
//                    final List<QuestionDTO> questionDTOS = algGetTaskStatusResponseDTO.getData().get(i);
//                    if (CollUtil.isNotEmpty(questionDTOS)) {
//                        // 说明生成完毕了
//                        final AlgResultResponseDTO algResultResponseDTO = new AlgResultResponseDTO();
//                        algResultResponseDTO.setCode(StuffExamCommonUtil.ALG_SUCCESS);
//                        algResultResponseDTO.setMsg("success");
//                        algResultResponseDTO.setData(questionDTOS);
//                        convertExamConfig.setAlgResult(JSON.toJSONString(algResultResponseDTO));
//                        convertExamConfig.setTestState(ExamStateEnum.TOBE_PUBLISHED.getState());
//                        updatingExamConfigList.add(convertExamConfig);
//                    } else {
//                        stillGeneratingExamConfigIdS.add(convertExamConfig.getId());
//                    }
//                }
//            }
//        }
        if (CollUtil.isNotEmpty(stillGeneratingExamConfigIdS)) {
            log.warn("ExamConfigIdS:{}仍然在生成中，请求taskId列表大小：{}，接口返回data列表大小：{}", stillGeneratingExamConfigIdS,
                examConfigRespS.size(), algGetTaskStatusResponseDTO.getData().size());
        }
        return updatingExamConfigList;
    }

    @Override
    public Boolean regenerate(IdDTO idDTO, HttpServletRequest httpServletRequest) {
        final LocalDateTime localDateTime = LocalDateTime.now();
        final ExamConfig byId = super.getById(idDTO.getId());
        if (byId == null) {
            throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.configDoesNotExist"));
        }
        if (!ExamTypeEnum.ACKNOWLEDGE.getType().equals(byId.getExamType())) {
            throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.cannotRegenerate"));
        }
        final String oldAlgTaskId = byId.getAlgTaskId();
        updateExam(byId, httpServletRequest);
        byId.setTestState(ExamStateEnum.GENERATING.getState());
//        byId.setOtsExamId("");
        byId.setHasUpdate(1);
        appendTaskId(oldAlgTaskId, byId.getAlgTaskId(), localDateTime);
        wsMessageHandler.startListening();
        byId.setUpdateTime(localDateTime);
        return examConfigMapper.updateById(byId) > 0;
    }

    @Override
    public List<ExamConfigRespExamDataResp> pageToDoExam(Integer type, LoginInfoUserDTO loginInfoUserDTO, LoginInfoDTO loginInfoDTO) throws Exception {
        final List<ExamData> examDataList = examDataService.list(Wrappers.lambdaQuery(ExamData.class)
            .eq(ExamData::getExamType, type)
            .eq(ExamData::getTestMan, loginInfoUserDTO.getUsername()));
        List<ExamConfigResp> examConfigs = this.queryPage(SupRequestBody.allPageData(MapUtil.builder("examType", String.valueOf(type)).build()))
            .getRecords();
        examConfigs = examConfigs.stream().filter(examConfigResp -> ExamStateEnum.PUBLISHED.getState().equals(examConfigResp.getTestState())).collect(Collectors.toList());
        if (Boolean.TRUE.equals(stuffExamYmlConfig.getIsUseTestObject()) &&
            !AuthUtil.isAdmin(loginInfoUserDTO)) {
            if (loginInfoDTO != null && CollUtil.isNotEmpty(loginInfoDTO.getRoles())) {
                // 找到自己的试题
                examConfigs = examConfigs.stream().filter(examConfig -> {
                    if (CharSequenceUtil.isNotBlank(examConfig.getTestObjects())) {
                        final String[] split = examConfig.getTestObjects().split(StringUtil.COMMA);
                        final Set<String> testObjs = Arrays.stream(split).collect(Collectors.toSet());
                        // 目前是用的角色
                        return StuffExamCommonUtil.hasRetain(loginInfoDTO.getRoles().stream()
                            .map(LoginInfoRoleDTO::getName)
                            .collect(Collectors.toSet()), testObjs);
                    }
                    return false;
                }).collect(Collectors.toList());
            } else {
                examConfigs.clear();
            }
        }
        final List<Long> successIdS = examDataList.stream().filter(examData -> IsPassEnum.YES.getState().equals(examData.getIsPass()))
            .map(ExamData::getExamConfigId)
            .collect(Collectors.toList());
        final List<ExamData> failed = examDataList.stream().filter(examData -> IsPassEnum.NO.getState().equals(examData.getIsPass()))
            .collect(Collectors.toList());
        examConfigs = examConfigs.stream().filter(examConfig -> !successIdS.contains(examConfig.getId())).collect(Collectors.toList());
        return examConfigs.stream().map(examConfig -> {
            final ExamData failedExamData = failed.stream().filter(examData -> examData.getExamConfigId().equals(examConfig.getId()))
                .findFirst().orElse(null);
            return ExamConfigRespExamDataResp.toExamConfigExamDataResp(examConfig, failedExamData);
        }).collect(Collectors.toList());
    }

    @Override
    public String changeToOTSExam(SupRequestBody<Map<String, String>> body, HttpServletRequest httpServletRequest) {
        ExamConfig examConfig = examConfigMapper.selectById(body.getData().get("examConfigId"));
        Map<String, Object> map = new HashMap<>();
        map.put("type", "changeToOTSExam");
        map.put("examObj", examConfig);
        map.put("employeeId", body.getData().get("employeeId"));
        map.put("roleName", examConfig.getTestObjects());
        if (StringUtils.isNotBlank(examConfig.getExaminee())) {
            map.put("examinee", examConfig.getExaminee());
        }

        HttpResponse httpResponse;
        if (StringUtils.isNotBlank(examConfig.getTestObjects())) {
            try {
                boolean syncSuccess=syncRole(map);
            } catch (Exception e) {
                throw new ServerException(ServerCodeMessage.serverError("stuff-exam.getChangeExamButServerRefused1:"+e.getMessage()));
            }
        }

        try {
             httpResponse = StuffExamRequestUtil.json(stuffExamYmlConfig.getChangeExam(), map, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.getChangeExamButServerRefused2:"+e.getMessage()));
        }

        if (httpResponse == null || httpResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.getChangeExamButServerRefused3"));
        } else {
            JSONObject resultObj = JSONObject.parseObject(httpResponse.body());
            String otsExamId = resultObj.getString("param");
            if(StringUtils.isNotBlank(otsExamId)){
                examConfig.setOtsExamId(otsExamId);
                examConfig.setHasUpdate(0);
                examConfig.setTestState(ExamStateEnum.PUBLISHED.getState());

            }
            examConfigMapper.updateById(examConfig);
        }

        return httpResponse.body();
    }
    public boolean syncRole(Map<String, Object> map) throws BlockException {
        //获取角色组信息
        SupResult<MpPage<UmsRoleVO>> resultMS = systemManagerFeign.queryRolePage(SupRequestBody.allPageData(new HashMap<>()));
        if (Boolean.FALSE.equals(resultMS.getSuccess())) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.roleListUserFailed"));
        }
        String name=map.get("roleName").toString();

        MpPage<UmsRoleVO> ums=resultMS.getContent();

        List<UmsRoleVO> ulist=ums.getRecords();

        Optional<UmsRoleVO> uvo=ulist.stream().filter(x->x.getName().equals(name)).findFirst();
        if(uvo.isPresent()){
            UmsRoleVO vo=ulist.stream().filter(x->x.getName().equals(name)).findFirst().get();
            map.put("role",vo);
            HttpResponse httpResponse = StuffExamRequestUtil.json(stuffExamYmlConfig.getSyncTPTGroup(), map,null);
            return httpResponse.isOk();
        }
        return false;
    }


    public void syncDeleteOTSExam(String otsExamId,HttpServletRequest httpServletRequest) {
        Map<String, Object> map = new HashMap<>();
        map.put("otsExamId", otsExamId);
        map.put("type", "syncDeleteOTSExam");

        HttpResponse httpResponse;
        try {
            httpResponse = StuffExamRequestUtil.json(stuffExamYmlConfig.getChangeExam(), map, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.syncDeleteOTSExam1:"+e.getMessage()));
        }

        if (httpResponse == null || httpResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.gsyncDeleteOTSExam2"));
        }
    }


}
