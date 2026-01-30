package com.supcon.stuffexam.controller;

import cn.hutool.http.HttpResponse;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.fastjson2.JSONObject;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.supcon.stuffexam.common.utils.StuffExamRequestUtil;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.system.base.entity.basic.BasicController;
import com.supcon.systembase.logapi.annotation.SysServiceLog;
import com.supcon.systembase.logapi.enums.OperateTypeEnum;
import com.supcon.systemcommon.entity.MpPage;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemcommon.entity.SupResult;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import com.supcon.systemmanagerapi.dto.LoginInfoDTO;
import com.supcon.systemmanagerapi.dto.LoginInfoRoleDTO;
import com.supcon.systemmanagerapi.dto.LoginInfoUserDTO;
import com.supcon.systemmanagerapi.feign.SystemManagerFeign;
import com.supcon.systemmanagerapi.vo.UmsRoleVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * 外部接口转发
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@RestController
@RequestMapping("/otsApi/external")
@RequiredArgsConstructor
@Validated
@Api(tags = "外部接口转发")
@Slf4j
public class ExternalController extends BasicController {

    private final SystemManagerFeign systemManagerFeign;

    private final StuffExamYmlConfig stuffExamYmlConfig;

    /**
     * <p>Title:查询角色列表</p>
     *
     * @author qyf
     * @date 2024-05-11
     */
    @GetMapping("queryRoleList")
    @ApiOperation("查询角色列表")
    @ApiOperationSupport(order = 1, author = "qyf")
    @SysServiceLog(moduleName = "外部接口转发-查询角色列表", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public SupResult<List<UmsRoleVO>> queryRoleList() throws BlockException {
        final SupResult<MpPage<UmsRoleVO>> mpPageSupResult = systemManagerFeign.queryRolePage(SupRequestBody.allPageData(new HashMap<>()));
        if (Boolean.FALSE.equals(mpPageSupResult.getSuccess())) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.roleListFailed"));
        }
        return data(mpPageSupResult.getContent().getRecords());
    }
    /**
     * <p>Title:查询角色组绑定成员</p>
     *
     * @author lyw
     * @date 2024-09-13
     */
    /*@GetMapping("pageAllBindUser")
    @ApiOperation("查询角色列表绑定成员")
    @ApiOperationSupport(order = 1, author = "lyw")
    @SysServiceLog(moduleName = "外部接口转发-查询角色列表绑定成员", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public Map<String, List<RoleFeignResp>> pageBindUser() throws BlockException {

        SupResult<MpPage<UmsRoleVO>> resultMS = systemManagerFeign.queryRolePage(SupRequestBody.allPageData(new HashMap<>()));

        if (Boolean.FALSE.equals(resultMS.getSuccess())) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.roleListUserFailed"));
        }

        MpPage<UmsRoleVO> ums=resultMS.getContent();

        List<UmsRoleVO> ulist=ums.getRecords();

        Map<String,List<RoleFeignResp>> results=new HashMap<>();

        for (UmsRoleVO vo:ulist) {

            PageBindUserFeignReq req=new PageBindUserFeignReq();

            req.setRoleId(vo.getId());

            SupResult<MpPage<RoleFeignResp>> mpPageSupResult = systemManagerFeign.pageBindUser(SupRequestBody.allPageData(req));

            if (Boolean.FALSE.equals(mpPageSupResult.getSuccess())) {
                throw new ServerException(ServerCodeMessage.serverError("stuff-exam.pageBindUser"));
            }
            List<RoleFeignResp> rfr=mpPageSupResult.getContent().getRecords();

            results.put(vo.getId().toString(),rfr);
        }
        return results;
    }*/

    /**
     * <p>Title:查询角色组绑定成员</p>
     *
     * @author lyw
     * @date 2024-09-13
     */
    @GetMapping("userInfo")
    @ApiOperation("查询当前成员")
    @ApiOperationSupport(order = 1, author = "lyw")
    @SysServiceLog(moduleName = "获取当前成员", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public LoginInfoUserDTO userInfo() throws BlockException {

        return BasicController.getUser();
    }
    /**
     * <p>Title:自动注册与登录</p>
     *
     * @author lyw
     * @date 2024-09-13
     */
    @GetMapping("autoLoginAndRegister")
    @ApiOperation("自动注册与登录")
    @ApiOperationSupport(order = 1, author = "lyw")
    @SysServiceLog(moduleName = "自动注册与登录", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public LoginInfoUserDTO autoLoginAndRegister() throws BlockException {

        LoginInfoUserDTO user=BasicController.getUser();

        LoginInfoDTO userInfo =BasicController.getLoginInfo();

        List<LoginInfoRoleDTO> roles=userInfo.getRoles();

        String startExamUrl = stuffExamYmlConfig.getSyncOTSUser();

        JSONObject param = new JSONObject();

        param.put("user", user);

        param.put("roles", roles);

        final HttpResponse response;

        try {
            response = StuffExamRequestUtil.json(startExamUrl, param, BasicController.getRequest());
        } catch (Exception e) {
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.requestSomeApiButServerRefused"));
        }
        return user;
    }

}
