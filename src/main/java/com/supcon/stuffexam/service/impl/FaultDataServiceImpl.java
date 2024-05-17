package com.supcon.stuffexam.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpResponse;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.supcon.stuffexam.common.enums.ExamStateEnum;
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
    public void endExam() {
        final String adminToken = StuffExamCommonUtil.getAdminToken(stuffExamYmlConfig.getAdminTokenUrl(), stuffExamYmlConfig.getAdminTokenDefaultValue());
        final String projectName = stuffExamYmlConfig.getProjectName();
        startEndExam(projectName, adminToken, 1, "结束考试");
    }

    /**
     * 开始考试/结束考试公共调用方法
     * @param examTime
     */
    private Map<String, Object> startEndExam(String projectName, String adminToken, Integer examTime, String typeStr) {
        final String startExamUrl = stuffExamYmlConfig.getStartExamUrl();
        final String km = stuffExamYmlConfig.getKm();
        final Map<String, Object> startExamArgsMap = new HashMap<>();
        startExamArgsMap.put("token", adminToken);
        startExamArgsMap.put("subject", km);
        startExamArgsMap.put("project", projectName);
        startExamArgsMap.put("projectName", projectName);
        startExamArgsMap.put("examTime", examTime);
        startExamArgsMap.putAll(stuffExamYmlConfig.getStartExamArgsDTO());

        final HttpResponse response = StuffExamRequestUtil.form(startExamUrl, startExamArgsMap);
        startExamPublishFaultResponseFailed(response, typeStr);
        return startExamArgsMap;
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
        return faultDataMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<FaultInfoDTO> queryFaultS() {
        final String cloudQueryOTSDiagnoseUrl = stuffExamYmlConfig.getCloudQueryOTSDiagnoseUrl();
        final String body = FaultInfoReqDTO.body(stuffExamYmlConfig.getProjectName());
        final HttpResponse httpResponse = StuffExamRequestUtil.json(cloudQueryOTSDiagnoseUrl, body);
        if (httpResponse == null || httpResponse.getStatus() != 200) {
            throw new ServerException(ServerCodeMessage.serverError("故障列表信息请求失败，请联系管理员"));
        }
        if (CharSequenceUtil.isNotBlank(httpResponse.body())) {
            try {
                final FaultInfoResponseDTO faultInfoResponseDTO = FaultInfoResponseDTO.toFaultInfoResponseDTO(httpResponse.body());
                return faultInfoResponseDTO.getData();
            } catch (Exception e) {
                log.error("故障列表信息解析失败，", e);
                throw new ServerException(ServerCodeMessage.serverError("故障列表信息解析失败,请联系管理员"));
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<ApiPicsTypeInfoDTO> queryFlowChartS() {
        final String apiPicsTypeUrl = stuffExamYmlConfig.getApiPicsTypeUrl();
        final HttpResponse response = StuffExamRequestUtil.get(apiPicsTypeUrl);
        if (response == null || response.getStatus() != 200) {
            throw new ServerException(ServerCodeMessage.serverError("流程图列表请求失败，请联系管理员"));
        }
        if (CharSequenceUtil.isNotBlank(response.body())) {
            try {
                final ApiPicsTypeInfoResponseDTO apiPicsTypeInfoResponseDTO = ApiPicsTypeInfoResponseDTO.toApiPicsTypeInfoResponseDTO(response.body());
                return apiPicsTypeInfoResponseDTO.getData();
            } catch (Exception e) {
                log.error("流程图列表信息解析失败，", e);
                throw new ServerException(ServerCodeMessage.serverError("流程图列表信息解析失败,请联系管理员"));
            }
        }
        return Collections.emptyList();
    }

    @Override
    public String queryDashboardFlowchart(String flowchartId) {
        return CharSequenceUtil.format(stuffExamYmlConfig.getDashboardFlowchart(), flowchartId);
    }

    @Override
    public String startExam(Long id) {
        final FaultData faultData = CommonUtil.tryGetById(this, id, "该故障考试不存在");
        final String adminToken = StuffExamCommonUtil.getAdminToken(stuffExamYmlConfig.getAdminTokenUrl(), stuffExamYmlConfig.getAdminTokenDefaultValue());
        final String projectName = stuffExamYmlConfig.getProjectName();

        // 开始考试
        final Map<String, Object> startExamArgsMap = startEndExam(projectName, adminToken, faultData.getTimeLimit(), "开始考试");

        // 开始考试后调用的接口
        final Map<String, Object> configStudentStationIpArgsDTO = stuffExamYmlConfig.getConfigStudentStationIpArgsDTO();
        final Map<String, Object> configStudentStationIpArgsMap = new HashMap<>();
        configStudentStationIpArgsMap.put("token", adminToken);
        configStudentStationIpArgsMap.putAll(configStudentStationIpArgsDTO);
        final HttpResponse configStudentStationIpResponse = StuffExamRequestUtil.form(stuffExamYmlConfig.getConfigStudentStationIpUrl(), configStudentStationIpArgsMap);
        startExamPublishFaultResponseFailed(configStudentStationIpResponse, "配置学生状态");

        // 下发故障
        final Map<String, Object> publishFaultArgsMap = new HashMap<>();
        publishFaultArgsMap.put("token", adminToken);
        publishFaultArgsMap.put("projectname", projectName);
        final Map<String, Object> publishFaultArgsDTO = stuffExamYmlConfig.getPublishFaultArgsDTO();
        publishFaultArgsMap.putAll(publishFaultArgsDTO);
        final String eids = (String) publishFaultArgsDTO.get("eids");
        publishFaultArgsMap.put("eids", CharSequenceUtil.format("[\"{}\"]", eids));

        publishFaultArgsMap.put("groups", CharSequenceUtil.format("[{}]", faultData.getFaultInfo()));
        final HttpResponse publishFaultResponse = StuffExamRequestUtil.form(stuffExamYmlConfig.getPublishFaultUrl(), publishFaultArgsMap);
        startExamPublishFaultResponseFailed(publishFaultResponse, "下发故障");

        return (String) startExamArgsMap.get("taskid");
    }

    @Override
    public String queryHint(Long id) {
        final FaultData faultData = CommonUtil.tryGetById(this, id, "该故障配置不存在");
        final FaultInfoDTO faultInfoDTO = FaultInfoDTO.toFaultInfoDTO(faultData.getFaultInfo());
        if (Boolean.TRUE.equals(faultData.getIsShowHelp())) {
            return faultInfoDTO.getDesc();
        } else {
            return StringUtil.EMPTY;
        }
    }

    @Override
    public List<FaultExamDataToDoResp> pageToDoExam(Long examConfigId, LoginInfoUserDTO loginInfoUserDTO, LoginInfoDTO loginInfoDTO) {
        final ExamConfig examConfig = CommonUtil.tryGetById(examConfigService, examConfigId, "该考试配置不存在");
        if (!ExamStateEnum.PUBLISHED.getState().equals(examConfig.getTestState())) {
            log.error("未发布试题无法查看故障考试");
            return Collections.emptyList();
        }
        if (Boolean.TRUE.equals(stuffExamYmlConfig.getIsUseTestObject())) {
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
    private void startExamPublishFaultResponseFailed(HttpResponse httpResponse, String apiTypeStr) {
        if (httpResponse == null || httpResponse.getStatus() != 200) {
            throw new ServerException(ServerCodeMessage.serverError(apiTypeStr + "失败，请联系管理员"));
        }
        final String result;
        try {
            result = SuccessResponseDTO.toSuccessResponseDTO(httpResponse.body()).getResult();
        } catch (Exception e) {
            log.error("解析开始考试接口返回值失败,", e);
            throw new ServerException(ServerCodeMessage.serverError(apiTypeStr + "接口解析失败，请联系管理员"));
        }
        if (!"success".equals(result)) {
            throw new ServerException(ServerCodeMessage.serverError(apiTypeStr + "失败，请联系管理员"));
        }
    }

}