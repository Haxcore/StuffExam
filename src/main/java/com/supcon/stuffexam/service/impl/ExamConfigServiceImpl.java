package com.supcon.stuffexam.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supcon.stuffexam.common.enums.ExamStateEnum;
import com.supcon.stuffexam.common.enums.IsPassEnum;
import com.supcon.stuffexam.common.utils.AuthUtil;
import com.supcon.stuffexam.common.utils.ExamConfigRespCommonMethodUtil;
import com.supcon.stuffexam.common.utils.FileUtil;
import com.supcon.stuffexam.common.utils.StuffExamCommonUtil;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.convert.examconfig.ExamConfigConvert;
import com.supcon.stuffexam.dto.alg.AlgResultResponseDTO;
import com.supcon.stuffexam.dto.alg.QuestionResponseDTO;
import com.supcon.stuffexam.dto.common.IdDTO;
import com.supcon.stuffexam.dto.examconfig.*;
import com.supcon.stuffexam.dto.file.FileDTO;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.stuffexam.entity.ExamData;
import com.supcon.stuffexam.mapper.ExamConfigMapper;
import com.supcon.stuffexam.service.IAlgService;
import com.supcon.stuffexam.service.IExamConfigService;
import com.supcon.stuffexam.service.IExamDataService;
import com.supcon.stuffexam.service.IMyFileService;
import com.supcon.system.base.entity.basic.impl.BasicServiceImpl;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemcommon.entity.SupResult;
import com.supcon.systemcommon.exception.ClientException;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ClientCodeMessage;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import com.supcon.systemmanagerapi.dto.LoginInfoDTO;
import com.supcon.systemmanagerapi.dto.LoginInfoRoleDTO;
import com.supcon.systemmanagerapi.dto.LoginInfoUserDTO;
import com.supcon.systemmanagerapi.feign.SystemManagerFeign;
import com.supcon.validatecomponentchecker.common.annotations.colvalcheck.SaveColValCheck;
import com.supcon.validatecomponentchecker.common.annotations.colvalcheck.UpdateColValCheck;
import com.supcon.validatecomponentchecker.common.utils.CommonUtil;
import com.supcon.validatecomponentchecker.common.utils.StringUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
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

    private final SystemManagerFeign systemManagerFeign;

    private IExamDataService examDataService;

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
        updateFiles(examConfig, files);
        examConfig.setTestState(ExamStateEnum.TOBE_PUBLISHED.getState());
        examConfigMapper.insert(examConfig);
        return examConfig.getId();
    }

    @Override
    public boolean updateObj(MultipartFile[] files, @UpdateColValCheck(typeClazz = ExamConfig.class) ExamConfigUpdateReq examConfigUpdateReq) {
        ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigUpdateReq);
        final ExamConfig byId = CommonUtil.tryGetById(this, examConfigUpdateReq.getId());
        final List<FileDTO> fileDTOS = FileDTO.toFileDTOS(byId.getFileList());
        byId.toExamConfig(examConfig);
        if (Boolean.TRUE.equals(examConfigUpdateReq.getIsUpdateFiles())) {
            updateFiles(byId, files);
            supExecutor.execute(() -> myFileService.deleteFile(fileDTOS.stream().map(FileDTO::getPath)
                .collect(Collectors.toList())));
        }
        return examConfigMapper.updateById(byId) > 0;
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
        final List<FileDTO> fileDTOS = FileDTO.toFileDTOS(examConfig.getFileList());
        supExecutor.execute(() -> myFileService.deleteFile(fileDTOS.stream().map(FileDTO::getPath)
            .collect(Collectors.toList())));
        return examConfigMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public Page<ExamConfigResp> queryPage(SupRequestBody<Map<String, String>> body) throws Exception {
        final Page<ExamConfigResp> examConfigRespPage = (Page<ExamConfigResp>) super.pageAutoQuery(body).convert(ExamConfigConvert.INSTANCE::convert);
        examConfigRespPage.getRecords().forEach(examConfigResp -> {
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
        });
        return examConfigRespPage;
    }

    @Override
    public Page<ExamConfigResp> queryPageAuth(SupRequestBody<Map<String, String>> body) throws Exception {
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
        updateExam(byId);
        return examConfigMapper.updateById(byId) > 0;
    }

    @Override
    public List<ExamConfigRespExamDataResp> pageToDoExam(LoginInfoUserDTO loginInfoUserDTO) throws Exception {
        final List<ExamData> examDataList = examDataService.list(Wrappers.lambdaQuery(ExamData.class).eq(ExamData::getTestMan, loginInfoUserDTO.getUsername()));;
        List<ExamConfigResp> examConfigs = this.queryPage(SupRequestBody.allPageData(new HashMap<>())).getRecords();
        if (Boolean.TRUE.equals(stuffExamYmlConfig.getIsUseTestObject())) {
            final SupResult<LoginInfoDTO> loginInfoDTOSupResult = systemManagerFeign.loadUserInfoByUsername(loginInfoUserDTO.getUsername());
            if (loginInfoDTOSupResult == null || Boolean.FALSE.equals(loginInfoDTOSupResult.getSuccess())) {
                throw new ServerException(ServerCodeMessage.serverError("获取用户角色信息失败，请联系管理员"));
            }
            if (CollUtil.isNotEmpty(loginInfoDTOSupResult.getContent().getRoles())) {
                // 找到自己的试题
                examConfigs = examConfigs.stream().filter(examConfig -> {
                    if (CharSequenceUtil.isNotBlank(examConfig.getTestObjects())) {
                        final String[] split = examConfig.getTestObjects().split(StringUtil.COMMA);
                        final Set<String> testObjs = Arrays.stream(split).collect(Collectors.toSet());
                        // 目前是用的角色
                        return StuffExamCommonUtil.hasRetain(loginInfoDTOSupResult.getContent().getRoles().stream()
                            .map(LoginInfoRoleDTO::getName)
                            .collect(Collectors.toSet()), testObjs);
                    }
                    return false;
                }).collect(Collectors.toList());
            } else if (AuthUtil.authCheck(loginInfoUserDTO, stuffExamYmlConfig.getIsEnableAuth())) {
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
