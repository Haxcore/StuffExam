package com.supcon.stuffexam.service.impl;

import cn.hutool.http.HttpResponse;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.fastjson.JSONObject;
import com.supcon.stuffexam.common.utils.StuffExamRequestUtil;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.service.ISyncService;
import com.supcon.systemcommon.entity.MpPage;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemcommon.entity.SupResult;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import com.supcon.systemmanagerapi.feign.SystemManagerFeign;
import com.supcon.systemmanagerapi.feign.model.PageBindUserFeignReq;
import com.supcon.systemmanagerapi.feign.model.RoleFeignResp;
import com.supcon.systemmanagerapi.vo.UmsRoleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SyncServiceImpl implements ISyncService {

    private final StuffExamYmlConfig stuffExamYmlConfig;

    private final SystemManagerFeign systemManagerFeign;

    //TODO 增量更新角色组
    @Override
    @Scheduled(cron = "${stuff-exam-app.DT.url.expression:0 0/10 * * * ?}")
    public void autoSyncUs() {

        try {
            Map<UmsRoleVO, List<RoleFeignResp>> pageBindUser = this.pageBindUser();

            JSONObject jsonObject = new JSONObject();

            for (Map.Entry<UmsRoleVO, List<RoleFeignResp>> entry : pageBindUser.entrySet()) {

                List<RoleFeignResp> roles = entry.getValue();

                JSONObject inner=new JSONObject();

                inner.put("group",entry.getKey());

                inner.put("users",entry.getValue());

                jsonObject.put(entry.getKey().getId().toString(), inner);
            }

            HttpResponse httpResponse = StuffExamRequestUtil.json(
                stuffExamYmlConfig.getSyncTPTGroup(), jsonObject,null
            );

            log.info("autoSyncUs: " + httpResponse.body());
        } catch (ServerException e) {
            log.error("autoSyncUs error: " + e.getMessage());
        } catch (BlockException e) {
            throw new RuntimeException(e);
        }
        System.out.println("自动运行");

    }

    //查询所有角色组的人员
    public Map<UmsRoleVO, List<RoleFeignResp>> pageBindUser() throws BlockException {

        SupResult<MpPage<UmsRoleVO>> resultMS = systemManagerFeign.queryRolePage(SupRequestBody.allPageData(new HashMap<>()));

        if (Boolean.FALSE.equals(resultMS.getSuccess())) {

            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.roleListUserFailed"));
        }
        MpPage<UmsRoleVO> ums=resultMS.getContent();

        List<UmsRoleVO> ulist=ums.getRecords();

        Map<UmsRoleVO,List<RoleFeignResp>> results=new HashMap<>();

        for (UmsRoleVO vo:ulist) {

            PageBindUserFeignReq req=new PageBindUserFeignReq();

            req.setRoleId(vo.getId());

            SupResult<MpPage<RoleFeignResp>> mpPageSupResult = systemManagerFeign.pageBindUser(SupRequestBody.allPageData(req));

            if (Boolean.FALSE.equals(mpPageSupResult.getSuccess())) {
                throw new ServerException(ServerCodeMessage.serverError("stuff-exam.pageBindUserFailed"));
            }
            List<RoleFeignResp> rfr=mpPageSupResult.getContent().getRecords();

            results.put(vo,rfr);
        }
        return results;
    }
}
