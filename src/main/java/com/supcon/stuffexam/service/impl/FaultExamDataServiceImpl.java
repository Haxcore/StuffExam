package com.supcon.stuffexam.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpResponse;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supcon.stuffexam.common.enums.IsPassEnum;
import com.supcon.stuffexam.common.utils.AuthUtil;
import com.supcon.stuffexam.common.utils.StuffExamCommonUtil;
import com.supcon.stuffexam.common.utils.StuffExamRequestUtil;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.convert.faultexamdata.FaultExamDataConvert;
import com.supcon.stuffexam.dto.dt.FaultInfoDTO;
import com.supcon.stuffexam.dto.dt.ScoreResponseDTO;
import com.supcon.stuffexam.dto.faultexamdata.FaultDataIdExamUUIdDTO;
import com.supcon.stuffexam.dto.faultexamdata.FaultExamDataResp;
import com.supcon.stuffexam.dto.faultexamdata.FaultExamDataUpdateReq;
import com.supcon.stuffexam.entity.FaultData;
import com.supcon.stuffexam.entity.FaultExamData;
import com.supcon.stuffexam.mapper.FaultExamDataMapper;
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
import com.supcon.validatecomponentchecker.common.utils.CommonUtil;
import com.supcon.validatecomponentchecker.common.utils.StringUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 故障用户测验数据表 服务实现类
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-15
 */
@Service
@RequiredArgsConstructor
public class FaultExamDataServiceImpl extends BasicServiceImpl<FaultExamDataMapper, FaultExamData> implements IFaultExamDataService {

    private final FaultExamDataMapper faultExamDataMapper;

    private final StuffExamYmlConfig stuffExamYmlConfig;

    private IFaultDataService faultDataService;

    @Lazy
    @Autowired
    public void setFaultDataService(IFaultDataService faultDataService) {
        this.faultDataService = faultDataService;
    }

    @Override
    public FaultExamDataResp getObj(Long id) {
        FaultExamData faultExamData = faultExamDataMapper.selectById(id);
        return FaultExamDataConvert.INSTANCE.convert(faultExamData);
    }

//    @Override // 计算总分
//    public Long saveObj(FaultDataIdExamUUIdDTO faultDataIdExamUUIdDTO, LoginInfoUserDTO loginInfoUserDTO) {
//        // 提交试卷的时候先结束考试
//        faultDataService.endExam();
//
//        final List<FaultData> faultDataS = faultDataService.list();
//        final FaultData existFaultData = faultDataS.stream().filter(faultData -> faultData.getId().equals(faultDataIdExamUUIdDTO.getFaultDataId()))
//            .findFirst().orElse(null);
//        if (existFaultData == null) {
//            throw new ClientException(ClientCodeMessage.userParameterError("该故障信息不存在"));
//        }
//        final ExamConfig examConfig = CommonUtil.tryGetById(examConfigService, existFaultData.getExamConfigId(), "该考试配置不存在");
//        // 筛选这个考试的所有故障配置的id
//        final Set<Long> faultDataIdSet = faultDataS.stream()
//            .filter(faultData -> faultData.getExamConfigId().equals(examConfig.getId()))
//            .map(AutoIdEntity::getId)
//            .collect(Collectors.toSet());
//
//        // 查询该考生所有的考试记录
//        List<FaultExamData> faultExamDataS = super.list(Wrappers.lambdaQuery(FaultExamData.class)
//            .eq(FaultExamData::getTestMan, loginInfoUserDTO.getUsername()));
//        FaultExamData curFaultExamData = faultExamDataS.stream()
//            .filter(faultExamData -> faultExamData.getFaultDataId().equals(existFaultData.getId())).findFirst().orElse(null);
//
//        // 查找这个考试配置下的所有其他的故障考试记录，用于更新考试记录的总分数
//        final Set<FaultExamData> otherFaultExamDataS = faultExamDataS.stream().filter(faultExamData -> faultDataIdSet.contains(faultExamData.getFaultDataId()))
//            .collect(Collectors.toSet());
//
//        // 获取管理员token
//        final String adminToken = StuffExamCommonUtil.getAdminToken(stuffExamYmlConfig.getAdminTokenUrl(), stuffExamYmlConfig.getAdminTokenDefaultValue());
//
//        final Map<String, Object> queryExamResultArgsMap = new HashMap<>();
//        final Map<String, Object> queryExamResultArgsDTO = stuffExamYmlConfig.getQueryExamResultArgsDTO();
//        queryExamResultArgsMap.put("querycolumn", "[\"score\", \"answerid\"]");
//        queryExamResultArgsMap.put("taskid", faultDataIdExamUUIdDTO.getUuid());
//        queryExamResultArgsMap.put("project", stuffExamYmlConfig.getProjectName());
//        queryExamResultArgsMap.put("km", stuffExamYmlConfig.getKm());
//        queryExamResultArgsMap.put("token", adminToken);
//        queryExamResultArgsMap.putAll(queryExamResultArgsDTO);
//
//        final String queryExamResultUrl = stuffExamYmlConfig.getQueryExamResult();
//        final HttpResponse httpResponse = StuffExamRequestUtil.form(queryExamResultUrl, queryExamResultArgsMap);
//        if (httpResponse == null || httpResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
//            throw new ServerException(ServerCodeMessage.serverError("考试结果获取失败，请联系管理员"));
//        }
//        final ScoreResponseDTO scoreResponseDTO;
//        try {
//            scoreResponseDTO = ScoreResponseDTO.toScoreResponseDTO(httpResponse.body());
//        } catch (Exception e) {
//            throw new ServerException(ServerCodeMessage.serverError("考试结果解析失败，请联系管理员"));
//        }
//        final BigDecimal score = scoreResponseDTO.score();
//        if (score == null) {
//            throw new ServerException(ServerCodeMessage.serverError("考试成绩为空，请联系管理员"));
//        }
//        final String answerId = scoreResponseDTO.answerId();
//        if (CharSequenceUtil.isBlank(answerId)) {
//            throw new ServerException(ServerCodeMessage.serverError("考试answerid为空，请联系管理员"));
//        }
//        final BigDecimal dtPassMask = stuffExamYmlConfig.getDtPassMask();
//        if (curFaultExamData == null) {
//            // 新增
//            final FaultExamData faultExamData = new FaultExamData();
//            faultExamData.setFaultDataId(faultDataIdExamUUIdDTO.getFaultDataId())
//                .setTestMan(loginInfoUserDTO.getUsername())
//                .setScore(score)
//                .setAnswerId(answerId)
//                .setIsPass(dtPassMask.compareTo(score) <= 0 ? IsPassEnum.YES.getState() : IsPassEnum.NO.getState());
//            faultExamDataMapper.insert(faultExamData);
//
//            // 更新ExamData表
//            final FaultInfoDTO faultInfoDTO = FaultInfoDTO.toFaultInfoDTO(existFaultData.getFaultInfo());
//            final BigDecimal scoreWeight = existFaultData.getScoreWeight();
//
//            // 计算其他故障考试的总分
//            BigDecimal total = BigDecimal.ZERO;
//            for (FaultExamData otherFaultExamData : otherFaultExamDataS) {
//                final FaultData faultDataById = faultDataS.stream().filter(faultData -> faultData.getId().equals(otherFaultExamData.getFaultDataId()))
//                    .findFirst().orElse(null);
//                if (faultDataById != null) {
//                    total = total.add(StuffExamCalcUtil.divide100(faultDataById.getScoreWeight()).multiply(otherFaultExamData.getScore()));
//                }
//            }
//            total = total.add(StuffExamCalcUtil.divide100(scoreWeight).multiply(score));
//
//            // 获取
//            final ExamData examData = new ExamData();
//            examData.setExamConfigId(existFaultData.getExamConfigId())
//                .setFaultName(faultInfoDTO.getName())
//                .setScore(total);
//            examDataService.operateSaveObj(examConfig, examData, loginInfoUserDTO);
//            return faultExamData.getId();
//        } else {
//            // 更新
//            curFaultExamData.setScore(score)
//                .setAnswerId(answerId)
//                .setIsPass(dtPassMask.compareTo(score) <= 0 ? IsPassEnum.YES.getState() : IsPassEnum.NO.getState());
//            super.updateById(curFaultExamData);
//
//            // 更新ExamData表
//            final FaultInfoDTO faultInfoDTO = FaultInfoDTO.toFaultInfoDTO(existFaultData.getFaultInfo());
//            final BigDecimal scoreWeight = existFaultData.getScoreWeight();
//
//            // 计算其他故障考试的总分
//            BigDecimal total = BigDecimal.ZERO;
//            for (FaultExamData otherFaultExamData : otherFaultExamDataS) {
//                if (otherFaultExamData.getId().equals(curFaultExamData.getId())) {
//                    // 由于是更新，所以要排除自己
//                    continue;
//                }
//                final FaultData faultDataById = faultDataS.stream().filter(faultData -> faultData.getId().equals(otherFaultExamData.getFaultDataId()))
//                    .findFirst().orElse(null);
//                if (faultDataById != null) {
//                    total = total.add(StuffExamCalcUtil.divide100(faultDataById.getScoreWeight()).multiply(otherFaultExamData.getScore()));
//                }
//            }
//            total = total.add(StuffExamCalcUtil.divide100(scoreWeight).multiply(score));
//
//            // 获取
//            final ExamData examData = new ExamData();
//            examData.setExamConfigId(existFaultData.getExamConfigId())
//                .setFaultName(faultInfoDTO.getName())
//                .setScore(total);
//            examDataService.operateSaveObj(examConfig, examData, loginInfoUserDTO);
//
//            return curFaultExamData.getId();
//        }
//    }

    @Override
    public Long saveObj(FaultDataIdExamUUIdDTO faultDataIdExamUUIdDTO, LoginInfoUserDTO loginInfoUserDTO, HttpServletRequest httpServletRequest) {
        // 提交试卷的时候先结束考试
        faultDataService.endExam(faultDataIdExamUUIdDTO.getUuid(), httpServletRequest);

        final FaultData existFaultData = CommonUtil.tryGetById(faultDataService, faultDataIdExamUUIdDTO.getFaultDataId(), "stuff-exam.faultDataDoesNotExist");

        // 查询该考生所有的考试记录
        List<FaultExamData> faultExamDataS = super.list(Wrappers.lambdaQuery(FaultExamData.class)
            .eq(FaultExamData::getTestMan, loginInfoUserDTO.getUsername()));
        FaultExamData curFaultExamData = faultExamDataS.stream()
            .filter(faultExamData -> faultExamData.getFaultDataId().equals(existFaultData.getId())).findFirst().orElse(null);

        final Map<String, Object> finalArgs = new HashMap<>();
        final String paramStr = "{'employeeids':'','filters':[{'km':['{}'],'project':'{}'}],'page':0,'sord':'desc','rows':2147483647,'taskid':'{}','sidx':'start'}";
        final String formatArgsStr = CharSequenceUtil.format(paramStr, stuffExamYmlConfig.getKm(), stuffExamYmlConfig.getProjectName(), faultDataIdExamUUIdDTO.getUuid());
        finalArgs.put("param", formatArgsStr);
        int tryCount = 0;
        ScoreResponseDTO.Wrapper finalWrapper = null;
        while (tryCount < stuffExamYmlConfig.getCusTryCount()) {
            finalWrapper = tryToGetScoreAnswerId(finalArgs, httpServletRequest);
            if (finalWrapper.isValid()) {
                break;
            }
            try {
                Thread.sleep(stuffExamYmlConfig.getCusMillTime());
            } catch (Exception ignored) {
            }
            ++tryCount;
        }
        if (finalWrapper == null) {
            throw new ServerException("stuff-exam.queryExamResultInfoFailed");
        }
        if (!finalWrapper.isValid()) {
            throw new ServerException(ServerCodeMessage.serverError(finalWrapper.getErrorMsg()));
        }
        final BigDecimal score = finalWrapper.getScoreResponseDTO().score();
        final String answerId = finalWrapper.getScoreResponseDTO().answerId();
        final BigDecimal dtPassMask = stuffExamYmlConfig.getDtPassMask();
        if (curFaultExamData == null) {
            // 新增
            final FaultExamData faultExamData = new FaultExamData();
            faultExamData.setFaultDataId(faultDataIdExamUUIdDTO.getFaultDataId())
                .setTestMan(loginInfoUserDTO.getUsername())
                .setScore(score)
                .setAnswerId(answerId)
                .setIsPass(dtPassMask.compareTo(score) <= 0 ? IsPassEnum.YES.getState() : IsPassEnum.NO.getState());
            faultExamDataMapper.insert(faultExamData);

            return faultExamData.getId();
        } else {
            // 更新
            curFaultExamData.setScore(score)
                .setAnswerId(answerId)
                .setIsPass(dtPassMask.compareTo(score) <= 0 ? IsPassEnum.YES.getState() : IsPassEnum.NO.getState());
            super.updateById(curFaultExamData);

            return curFaultExamData.getId();
        }
    }

    /**
     * 尝试获取成绩和answerId
     * 如果返回为空字符串则表示成功，反之不成功且字符串为报错信息
     * @return
     */
    private ScoreResponseDTO.Wrapper tryToGetScoreAnswerId(Map<String, Object> finalArgs, HttpServletRequest httpServletRequest) {
        final ScoreResponseDTO.Wrapper wrapper = new ScoreResponseDTO.Wrapper();
        final HttpResponse httpResponse;
        try {
            httpResponse = StuffExamRequestUtil.json(stuffExamYmlConfig.getQueryExamResult(), finalArgs, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.queryScoreButServerRefused"));
        }
        if (httpResponse == null || httpResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
            wrapper.setErrorMsg("stuff-exam.queryExamResultFailed");
            return wrapper;
        }
        final ScoreResponseDTO scoreResponseDTO;
        try {
            scoreResponseDTO = ScoreResponseDTO.toScoreResponseDTO(httpResponse.body());
        } catch (Exception e) {
            wrapper.setErrorMsg("stuff-exam.examResultExtractFailed");
            return wrapper;
        }
        final BigDecimal score = scoreResponseDTO.score();
        if (score == null) {
            wrapper.setErrorMsg("stuff-exam.examResultEmpty");
            return wrapper;
        }
        final String answerId = scoreResponseDTO.answerId();
        if (CharSequenceUtil.isBlank(answerId)) {
            wrapper.setErrorMsg("stuff-exam.examAnswerIdBlank");
            return wrapper;
        }
        wrapper.setScoreResponseDTO(scoreResponseDTO);
        return wrapper;
    }

    @Override
    public boolean updateObj(FaultExamDataUpdateReq faultExamDataUpdateReq) {
        FaultExamData faultExamData = FaultExamDataConvert.INSTANCE.convert(faultExamDataUpdateReq);
        return faultExamDataMapper.updateById(faultExamData) > 0;
    }

    @Override
    public boolean removeObjs(List<Long> ids) {
        return faultExamDataMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public Page<FaultExamDataResp> queryPage(SupRequestBody<Map<String, String>> body, LoginInfoUserDTO loginInfoUserDTO) throws Exception {
        final List<FaultData> faultDataS = faultDataService.list();
        final String examConfigIdStr = body.getData().get("examConfigId");
        final Long examConfigIdLong = CommonUtil.toLong(examConfigIdStr);
        if (examConfigIdLong != null) {
            final List<FaultData> faultDataList = faultDataS.stream()
                .filter(faultData -> examConfigIdLong.equals(faultData.getExamConfigId())).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(faultDataList)) {
                final Set<Long> faultDataIds = faultDataList.stream()
                    .map(AutoIdEntity::getId).collect(Collectors.toSet());
                body.getData().put("faultDataId_in", CharSequenceUtil.join(StringUtil.COMMA, faultDataIds));
            }
        }
//        if (AuthUtil.authCheck(loginInfoUserDTO, stuffExamYmlConfig.getIsEnableAuth())) {
        body.getData().put("testMan", loginInfoUserDTO.getUsername());
//        }
        final Page<FaultExamDataResp> faultExamDataRespPage = (Page<FaultExamDataResp>) super.pageAutoQuery(body).convert(FaultExamDataConvert.INSTANCE::convert);
        faultExamDataRespPage.getRecords().forEach(faultExamDataResp -> faultDataS.stream().filter(faultData -> faultData.getId().equals(faultExamDataResp.getFaultDataId()))
            .findFirst().ifPresent(faultData -> {
                final FaultInfoDTO faultInfoDTO = FaultInfoDTO.toFaultInfoDTO(faultData.getFaultInfo());
                faultExamDataResp.setFaultDataName(faultInfoDTO.getName());
                faultExamDataResp.setExamConfigId(faultData.getExamConfigId());
                faultExamDataResp.setFaultInfo(faultData.getFaultInfo());
                faultExamDataResp.setIsShowHelp(faultData.getIsShowHelp());
                faultExamDataResp.setTimeLimit(faultData.getTimeLimit());
                faultExamDataResp.setScoreWeight(faultData.getScoreWeight());
            }));
        return faultExamDataRespPage;
    }

    @Override
    public String queryExamDetail(Long id, LoginInfoUserDTO loginInfoUserDTO, HttpServletRequest httpServletRequest) {
        final FaultExamData faultExamData = CommonUtil.tryGetById(this, id, "stuff-exam.faultExamDataDoesNotExist");
        if (!AuthUtil.hasAuth(faultExamData.getTestMan(), loginInfoUserDTO)) {
            throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.noPermissionQueryDetail"));
        }
        final String answerId = faultExamData.getAnswerId();
        if (CharSequenceUtil.isBlank(answerId)) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.examRecordAnswerIdBlank"));
        }
//        final String adminToken = StuffExamCommonUtil.getAdminToken(stuffExamYmlConfig.getAdminTokenUrl(), stuffExamYmlConfig.getAdminTokenDefaultValue());
        final Map<String, Object> args = new HashMap<>();
        final String answerIdStr = CharSequenceUtil.format("{'examids':\"['{}']\"}", answerId);
        args.put("param", answerIdStr);
        final HttpResponse httpResponse;
        try {
            httpResponse = StuffExamRequestUtil.json(stuffExamYmlConfig.getQueryStepDetail(), args, httpServletRequest);
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.queryFaultDetailButServerRefused"));
        }
        if (httpResponse == null || httpResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.queryOperateDetailFailed"));
        }
        return httpResponse.body();

    }

}
