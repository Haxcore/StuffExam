package com.supcon.stuffexam.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpResponse;
import com.supcon.stuffexam.common.utils.StuffExamCommonUtil;
import com.supcon.stuffexam.common.utils.StuffExamRequestUtil;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.convert.faultdata.FaultDataConvert;
import com.supcon.stuffexam.dto.dt.*;
import com.supcon.stuffexam.dto.faultdata.FaultDataCreateReq;
import com.supcon.stuffexam.dto.faultdata.FaultDataResp;
import com.supcon.stuffexam.dto.faultdata.FaultDataUpdateReq;
import com.supcon.stuffexam.entity.FaultData;
import com.supcon.stuffexam.mapper.FaultDataMapper;
import com.supcon.stuffexam.service.IFaultDataService;
import com.supcon.system.base.entity.basic.impl.BasicServiceImpl;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import com.supcon.validatecomponentchecker.common.utils.CommonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

        String uuid = UUID.randomUUID().toString().replace("-", "");

        final String startExamUrl = stuffExamYmlConfig.getStartExamUrl();
        final String projectName = stuffExamYmlConfig.getProjectName();
        final String km = stuffExamYmlConfig.getKm();
        final Map<String, Object> startExamArgsMap = new HashMap<>();
        final String adminToken = StuffExamCommonUtil.getAdminToken(stuffExamYmlConfig.getAdminTokenUrl());
        startExamArgsMap.put("taskid", uuid);
        startExamArgsMap.put("token", adminToken);
        startExamArgsMap.put("subject", km);
        startExamArgsMap.put("project", projectName);
        startExamArgsMap.put("projectName", projectName);
        startExamArgsMap.put("examTime", faultData.getTimeLimit());
        startExamArgsMap.putAll(stuffExamYmlConfig.getStartExamArgsDTO());

        final HttpResponse response = StuffExamRequestUtil.form(startExamUrl, startExamArgsMap);
        if (response == null || response.getStatus() != 200) {
            throw new ServerException(ServerCodeMessage.serverError("开始考试失败，请联系管理员"));
        }
        // 获取管理员token
        // TODO 下发故障


        return (String) startExamArgsMap.get("taskid");
    }

    @Override
    public String endExam(String hashId) {
        return null;
    }

}