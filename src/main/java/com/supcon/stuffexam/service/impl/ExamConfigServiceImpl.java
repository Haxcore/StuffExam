package com.supcon.stuffexam.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supcon.stuffexam.common.enums.ExamStateEnum;
import com.supcon.stuffexam.common.enums.ExamTypeEnum;
import com.supcon.stuffexam.common.enums.IsPassEnum;
import com.supcon.stuffexam.common.utils.AuthUtil;
import com.supcon.stuffexam.common.utils.ExamConfigRespCommonMethodUtil;
import com.supcon.stuffexam.common.utils.FileUtil;
import com.supcon.stuffexam.common.utils.StuffExamCommonUtil;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.convert.examconfig.ExamConfigConvert;
import com.supcon.stuffexam.convert.faultdata.FaultDataConvert;
import com.supcon.stuffexam.dto.alg.AlgResultResponseDTO;
import com.supcon.stuffexam.dto.alg.QuestionResponseDTO;
import com.supcon.stuffexam.dto.common.IdDTO;
import com.supcon.stuffexam.dto.examconfig.*;
import com.supcon.stuffexam.dto.faultdata.FaultDataResp;
import com.supcon.stuffexam.dto.faultdata.FaultDataUpdateReq;
import com.supcon.stuffexam.dto.file.FileDTO;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.stuffexam.entity.ExamData;
import com.supcon.stuffexam.entity.FaultData;
import com.supcon.stuffexam.mapper.ExamConfigMapper;
import com.supcon.stuffexam.service.*;
import com.supcon.system.base.entity.AutoIdEntity;
import com.supcon.system.base.entity.basic.impl.BasicServiceImpl;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemcommon.exception.ClientException;
import com.supcon.systemcommon.exception.code.ClientCodeMessage;
import com.supcon.systemmanagerapi.dto.LoginInfoDTO;
import com.supcon.systemmanagerapi.dto.LoginInfoRoleDTO;
import com.supcon.systemmanagerapi.dto.LoginInfoUserDTO;
import com.supcon.validatecomponentchecker.common.annotations.colvalcheck.SaveColValCheck;
import com.supcon.validatecomponentchecker.common.annotations.colvalcheck.UpdateColValCheck;
import com.supcon.validatecomponentchecker.common.utils.CommonUtil;
import com.supcon.validatecomponentchecker.common.utils.StringUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
public class ExamConfigServiceImpl extends BasicServiceImpl<ExamConfigMapper, ExamConfig> implements IExamConfigService {

    private final ExamConfigMapper examConfigMapper;

    private final IMyFileService myFileService;

    private final IAlgService algService;

    private final Executor supExecutor;

    private final StuffExamYmlConfig stuffExamYmlConfig;

    private IExamDataService examDataService;

    private IFaultDataService faultDataService;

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

    @Override
    public ExamConfigResp getObj(Long id) {
        ExamConfig examConfig = examConfigMapper.selectById(id);
        return ExamConfigConvert.INSTANCE.convert(examConfig);
    }

    @Override
    public Long saveObj(MultipartFile[] files, @SaveColValCheck(typeClazz = ExamConfig.class) ExamConfigCreateReq examConfigCreateReq) {
        ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigCreateReq);
        examConfig.setExamType(ExamTypeEnum.ACKNOWLEDGE.getType());
        examConfig.setTestState(ExamStateEnum.TOBE_PUBLISHED.getState()); // TODO
        updateFiles(examConfig, files);
        examConfigMapper.insert(examConfig);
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
    public boolean updateObj(MultipartFile[] files, @UpdateColValCheck(typeClazz = ExamConfig.class) ExamConfigUpdateReq examConfigUpdateReq) {
        ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigUpdateReq);
        final ExamConfig byId = CommonUtil.tryGetById(this, examConfigUpdateReq.getId());
        final List<FileDTO> fileDTOS = FileDTO.toFileDTOS(byId.getFileList());
        byId.toExamConfig(examConfig);
        if (Boolean.TRUE.equals(examConfigUpdateReq.getIsUpdateFiles()) &&
            ExamTypeEnum.ACKNOWLEDGE.getType().equals(byId.getExamType())) {
            updateFiles(byId, files);
            supExecutor.execute(() -> myFileService.deleteFile(fileDTOS.stream().map(FileDTO::getPath)
                .collect(Collectors.toList())));
        }
//        byId.setTestState(ExamStateEnum.GENERATING.getState()); TODO
        return examConfigMapper.updateById(byId) > 0;
    }

    @Override
    public boolean updateObj(@UpdateColValCheck(typeClazz = ExamConfig.class) ExamConfigOperateUpdateReq examConfigOperateUpdateReq) {
        ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigOperateUpdateReq);
        final List<FaultDataUpdateReq> faultDataUpdateReqs = examConfigOperateUpdateReq.getFaultDataUpdateReqs();
        if (CollUtil.isNotEmpty(faultDataUpdateReqs)) {
            faultDataService.updateBatchById(faultDataUpdateReqs.stream().map(FaultDataConvert.INSTANCE::convert).collect(Collectors.toSet())); // TODO 这里没有考虑重复的情况
        }
        return examConfigMapper.updateById(examConfig) > 0;
    }

    /**
     * 更新上传文件公共方法
     * @param files
     */
    private void updateFiles(ExamConfig examConfig, MultipartFile[] files) {
        myFileService.isFileValid(files);
        final String fileDTOStr = myFileService.fileUpload(files);
        // 请求算法数据
        final List<FileDTO> fileDTOS = FileDTO.toFileDTOS(fileDTOStr);
        algService.fileUpload(FileUtil.toTempFile(files));
        algService.getExamPaper(examConfig, fileDTOS.stream().map(FileDTO::getName)
            .collect(Collectors.toList()));
        examConfig.setFileList(fileDTOStr);
    }

    /**
     * 不需要重新上传文件，直接重新生成试题
     * @param examConfig
     */
    private void updateExam(ExamConfig examConfig) {
        final List<FileDTO> fileDTOS = FileDTO.toFileDTOS(examConfig.getFileList());
        algService.getExamPaper(examConfig, fileDTOS.stream().map(FileDTO::getName)
            .collect(Collectors.toList()));
        supExecutor.execute(() -> examDataService.remove(Wrappers.lambdaQuery(ExamData.class)
            .eq(ExamData::getExamConfigId, examConfig.getId())));
    }

    @Override
    public boolean removeObjs(List<Long> ids) {
        if (ids.size() > 1) {
            throw new ClientException(ClientCodeMessage.userParameterError("一次只能删除一个考试配置"));
        }
        final ExamConfig examConfig = super.getById(ids.get(0));
        if (examConfig == null) {
            throw new ClientException(ClientCodeMessage.userParameterError("该考试配置不存在"));
        }
        if (ExamStateEnum.PUBLISHED.getState().equals(examConfig.getTestState())) {
            throw new ClientException(ClientCodeMessage.userParameterError("已发布的考试配置无法删除"));
        }
        if (ExamTypeEnum.ACKNOWLEDGE.getType().equals(examConfig.getExamType())) {
            final List<FileDTO> fileDTOS = FileDTO.toFileDTOS(examConfig.getFileList());
            supExecutor.execute(() -> myFileService.deleteFile(fileDTOS.stream().map(FileDTO::getPath)
                .collect(Collectors.toList())));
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
    public Page<ExamConfigResp> queryPageAuth(SupRequestBody<Map<String, String>> body) throws Exception {
        // TODO 刷新考试配置生成状态

        final Page<ExamConfigResp> examConfigRespPage = (Page<ExamConfigResp>) super.pageAutoQuery(body).convert(ExamConfigConvert.INSTANCE::convert);
        examConfigRespPage.getRecords().forEach(examConfigResp -> {
            ExamConfigRespCommonMethodUtil.fillExamConfigResp(examConfigResp);
            final ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigResp);
            examConfigResp.setTotalQuestionNum(QuestionTypeParseDTO.totalQuestionNum(examConfig));
            examConfigResp.setTotalScore(QuestionTypeParseDTO.totalScore(examConfig));
        });
        return examConfigRespPage;
    }

    @Override
    public Boolean regenerate(IdDTO idDTO) {
        final ExamConfig byId = super.getById(idDTO.getId());
        if (byId == null) {
            throw new ClientException(ClientCodeMessage.userParameterError("该考试配置不存在"));
        }
        if (!ExamTypeEnum.ACKNOWLEDGE.getType().equals(byId.getExamType())) {
            throw new ClientException(ClientCodeMessage.userParameterError("非知识型考试无法重新生成试题"));
        }
        updateExam(byId);
//        byId.setTestState(ExamStateEnum.GENERATING.getState()); TODO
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

}
