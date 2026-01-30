package com.supcon.stuffexam.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.supcon.stuffexam.common.enums.ExamStateEnum;
import com.supcon.stuffexam.common.utils.AuthUtil;
import com.supcon.stuffexam.common.utils.StuffExamCommonUtil;
import com.supcon.stuffexam.common.utils.StuffExamRequestUtil;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.convert.faultdata.FaultDataConvert;
import com.supcon.stuffexam.dto.dt.*;
import com.supcon.stuffexam.dto.faultdata.FaultDataCreateReq;
import com.supcon.stuffexam.dto.faultdata.FaultDataResp;
import com.supcon.stuffexam.dto.faultdata.FaultDataUpdateReq;
import com.supcon.stuffexam.dto.faultexamdata.FaultExamDataToDoResp;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.stuffexam.entity.FaultData;
import com.supcon.stuffexam.entity.FaultExamData;
import com.supcon.stuffexam.mapper.FaultDataMapper;
import com.supcon.stuffexam.service.IExamConfigService;
import com.supcon.stuffexam.service.IFaultDataService;
import com.supcon.stuffexam.service.IFaultExamDataService;
import com.supcon.system.base.entity.basic.impl.BasicServiceImpl;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import com.supcon.systemcomponent.i18n.utils.MessageUtil;
import com.supcon.systemmanagerapi.dto.LoginInfoDTO;
import com.supcon.systemmanagerapi.dto.LoginInfoRoleDTO;
import com.supcon.systemmanagerapi.dto.LoginInfoUserDTO;
import com.supcon.validatecomponentchecker.common.utils.CommonUtil;
import com.supcon.validatecomponentchecker.common.utils.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 故障表 服务实现类
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-15
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FaultDataServiceImpl extends BasicServiceImpl<FaultDataMapper, FaultData> implements IFaultDataService {

    private final FaultDataMapper faultDataMapper;

    private final StuffExamYmlConfig stuffExamYmlConfig;

    private final MessageUtil messageUtil;

    private IFaultExamDataService faultExamDataService;

    private IExamConfigService examConfigService;

    @Lazy
    @Autowired
    public void setExamConfigService(IExamConfigService examConfigService) {
        this.examConfigService = examConfigService;
    }

    @Lazy
    @Autowired
    public void setFaultExamDataService(IFaultExamDataService faultExamDataService) {
        this.faultExamDataService = faultExamDataService;
    }

    @Override
    public FaultDataResp getObj(Long id) {
        FaultData faultData = faultDataMapper.selectById(id);
        return FaultDataConvert.INSTANCE.convert(faultData);
    }

    @Override
    public Boolean saveObjs(Long examConfigId, List<FaultDataCreateReq> faultDataCreateReqS) { //TODO  这里没有考虑重复新增的情况
        if (CollUtil.isNotEmpty(faultDataCreateReqS)) {
            return super.saveBatch(faultDataCreateReqS.stream().map(faultDataCreateReq -> {
                final FaultData faultData = FaultDataConvert.INSTANCE.convert(faultDataCreateReq);
                faultData.setExamConfigId(examConfigId);
                return faultData;
            }).collect(Collectors.toSet()));
        }
        return true;
    }

    @Override
    public void endExam(String uuid, HttpServletRequest httpServletRequest) {
        final String projectName = stuffExamYmlConfig.getProjectName();
        startEndExam(uuid, projectName, 1, "stuff-exam.endExam", httpServletRequest);
    }

    /**
     * 开始考试/结束考试公共调用方法
     * @param examTime
     */
    private void startEndExam(String uuid, String projectName, Integer examTime, String typeStr, HttpServletRequest httpServletRequest) {
        final String startExamUrl = stuffExamYmlConfig.getStartExamUrl();
        final String km = stuffExamYmlConfig.getKm();
        final JSONObject startExamArgsMap = new JSONObject();
        startExamArgsMap.put("subject", km);
        startExamArgsMap.put("projectName", projectName);
        startExamArgsMap.put("examTime", String.valueOf(examTime));
        startExamArgsMap.put("taskID", uuid);
        startExamArgsMap.putAll(stuffExamYmlConfig.getStartExamArgsDTO());
        final Map<String, Object> param = new HashMap<>();
        param.put("param", startExamArgsMap.toJSONString());
        final HttpResponse response;
        try {
            response = StuffExamRequestUtil.json(startExamUrl, param, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.requestSomeApiButServerRefused", messageUtil.get(typeStr)));
        }
        startExamPublishFaultResponseFailed(response, typeStr, "otsResult", "true");

    }

    @Override
    public boolean updateObj(FaultDataUpdateReq faultDataUpdateReq) {
        FaultData faultData = FaultDataConvert.INSTANCE.convert(faultDataUpdateReq);
        return faultDataMapper.updateById(faultData) > 0;
    }

    @Override
    public boolean updateObjs(List<FaultDataUpdateReq> faultDataUpdateReqS) {
        if (CollUtil.isEmpty(faultDataUpdateReqS)) {
            return true;
        }
        return super.updateBatchById(faultDataUpdateReqS.stream().map(FaultDataConvert.INSTANCE::convert)
            .collect(Collectors.toSet()));
    }

    @Override
    public boolean removeObjs(List<Long> ids) {
        if (CollUtil.isNotEmpty(ids)) {
            faultExamDataService.remove(Wrappers.lambdaQuery(FaultExamData.class)
                .in(FaultExamData::getFaultDataId, ids));
        }
        return faultDataMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<FaultInfoDTO> queryFaultS(HttpServletRequest httpServletRequest) {
        final String cloudQueryOTSDiagnoseUrl = stuffExamYmlConfig.getCloudQueryOTSDiagnoseUrl();
        final String body = FaultInfoReqDTO.body(stuffExamYmlConfig.getProjectName());
        final HttpResponse httpResponse;
        try {
            httpResponse = StuffExamRequestUtil.json(cloudQueryOTSDiagnoseUrl, body, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.queryFaultListButServerRefused"));
        }
        if (httpResponse == null || httpResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.queryFaultListFailed"));
        }
        if (CharSequenceUtil.isNotBlank(httpResponse.body())) {
            try {
                final FaultInfoResponseDTO faultInfoResponseDTO = FaultInfoResponseDTO.toFaultInfoResponseDTO(httpResponse.body());
                return faultInfoResponseDTO.getData();
            } catch (Exception e) {
                log.error("故障列表信息解析失败，", e);
                throw new ServerException(ServerCodeMessage.serverError("stuff-exam.faultListExtractFailed"));
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<ApiPicsTypeInfoDTO> queryFlowChartS(HttpServletRequest httpServletRequest) {
        final String apiPicsTypeUrl = stuffExamYmlConfig.getApiPicsTypeUrl();
        final HttpResponse response;
        try {
            response = StuffExamRequestUtil.get(apiPicsTypeUrl, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.queryFlowChartListButServerRefused"));
        }
        if (response == null || response.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.queryFlowChartListFailed"));
        }
        if (CharSequenceUtil.isNotBlank(response.body())) {
            try {
                final ApiPicsTypeInfoResponseDTO apiPicsTypeInfoResponseDTO = ApiPicsTypeInfoResponseDTO.toApiPicsTypeInfoResponseDTO(response.body());
                return apiPicsTypeInfoResponseDTO.getData();
            } catch (Exception e) {
                log.error("流程图列表信息解析失败，", e);
                throw new ServerException(ServerCodeMessage.serverError("stuff-exam.flowChartListExtractFailed"));
            }
        }
        return Collections.emptyList();
    }

    @Override
    public String queryDashboardFlowchart(String flowchartId) {
        return CharSequenceUtil.format(stuffExamYmlConfig.getDashboardFlowchart(), flowchartId);
    }

    @Override
    public String startExam(Long id, HttpServletRequest httpServletRequest) {
        final FaultData faultData = CommonUtil.tryGetById(this, id, "stuff-exam.faultDataDoesNotExist");
        final String projectName = stuffExamYmlConfig.getProjectName();
        final String uuid = UUID.randomUUID().toString().replace("-", "");
        // 开始考试
        startEndExam(uuid, projectName, faultData.getTimeLimit(), "stuff-exam.startExam", httpServletRequest);

        // 下发故障
        final FaultInfoDTO faultInfoDTO = FaultInfoDTO.toFaultInfoDTO(faultData.getFaultInfo());
        final Map<String, Object> publishFaultArgsMap = publishFaultRequestArgs(projectName, faultInfoDTO.getId());
        final HttpResponse publishFaultResponse;
        try {
            publishFaultResponse = StuffExamRequestUtil.json(stuffExamYmlConfig.getPublishFaultUrl(), publishFaultArgsMap, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.sendFaultButServerRefused"));
        }
        startExamPublishFaultResponseFailed(publishFaultResponse, "stuff-exam.sendFault", "result", "success");
        return uuid;
    }

    /**
     * 下发故障构造请求体
     * @param projectName
     * @param faultId
     * @return
     */
    private Map<String, Object> publishFaultRequestArgs(String projectName, String faultId) {
        final Map<String, Object> idMap = new HashMap<>();
        idMap.put("ID", faultId);
        final Map<String, Object> projectMap = new HashMap<>();
        projectMap.put("projectName", projectName);
        projectMap.put("data", Collections.singleton(idMap));
        final Map<String, Object> finalArgsMap = new HashMap<>();
        finalArgsMap.put("param", JSON.toJSONString(projectMap));
        return finalArgsMap;
    }

    @Override
    public String queryHint(Long id) {
        final FaultData faultData = CommonUtil.tryGetById(this, id, "stuff-exam.faultDataDoesNotExist");
        final FaultInfoDTO faultInfoDTO = FaultInfoDTO.toFaultInfoDTO(faultData.getFaultInfo());
        if (Boolean.TRUE.equals(faultData.getIsShowHelp())) {
            return faultInfoDTO.getDesc();
        } else {
            return StringUtil.EMPTY;
        }
    }

    @Override
    public List<FaultExamDataToDoResp> pageToDoExam(Long examConfigId, LoginInfoUserDTO loginInfoUserDTO, LoginInfoDTO loginInfoDTO) {
        final ExamConfig examConfig = CommonUtil.tryGetById(examConfigService, examConfigId, "stuff-exam.configDoesNotExist");
        if (!ExamStateEnum.PUBLISHED.getState().equals(examConfig.getTestState())) {
            log.error("未发布试题无法查看故障考试");
            return Collections.emptyList();
        }
        if (Boolean.TRUE.equals(stuffExamYmlConfig.getIsUseTestObject()) &&
            !AuthUtil.isAdmin(loginInfoUserDTO)) {
            if (loginInfoDTO != null && CollUtil.isNotEmpty(loginInfoDTO.getRoles()) &&
                CharSequenceUtil.isNotBlank(examConfig.getTestObjects())) {
                final String[] split = examConfig.getTestObjects().split(StringUtil.COMMA);
                final Set<String> testObjs = Arrays.stream(split).collect(Collectors.toSet());
                // 目前是用的角色
                final Boolean hasRetain = StuffExamCommonUtil.hasRetain(loginInfoDTO.getRoles().stream()
                    .map(LoginInfoRoleDTO::getName)
                    .collect(Collectors.toSet()), testObjs);
                if (Boolean.FALSE.equals(hasRetain)) {
                    return Collections.emptyList();
                }
            } else {
                return Collections.emptyList();
            }
        }
        List<FaultData> faultDataList = super.list(Wrappers.lambdaQuery(FaultData.class)
            .eq(FaultData::getExamConfigId, examConfigId));
        final List<FaultExamData> faultExamDataS = faultExamDataService.list(Wrappers.lambdaQuery(FaultExamData.class)
            .eq(FaultExamData::getTestMan, loginInfoUserDTO.getUsername()));
        // 已经考过试了的Id列表
        final Set<Long> existExamIdS = faultExamDataS.stream().map(FaultExamData::getFaultDataId).collect(Collectors.toSet());

        return faultDataList.stream().filter(faultData -> !existExamIdS.contains(faultData.getId()))
            .map(FaultExamDataToDoResp::toFaultExamDataToDoResp)
            .collect(Collectors.toList());
    }

    /**
     * 下发故障和开始考试的接口返回体解析
     * 返回体中有result字段，success之后才算成功
     */
    private void startExamPublishFaultResponseFailed(HttpResponse httpResponse, String apiTypeStr, String key, String successValue) {
        if (httpResponse == null || httpResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.somethingFailed", messageUtil.get(apiTypeStr)));
        }
        final String result;
        try {
            result = SuccessResponseDTO.toSuccessResponseDTO(httpResponse.body()).getString(key);
        } catch (Exception e) {
            log.error("解析开始考试接口返回值失败,", e);
            throw new ServerException(ServerCodeMessage.serverError( "stuff-exam.apiFailed", messageUtil.get(apiTypeStr)));
        }
        if (!successValue.equals(result)) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.somethingFailed", messageUtil.get(apiTypeStr)));
        }
    }

}