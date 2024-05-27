package com.supcon.stuffexam.controller;

import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.supcon.system.base.entity.basic.BasicController;
import com.supcon.systembase.logapi.annotation.SysServiceLog;
import com.supcon.systembase.logapi.enums.OperateTypeEnum;
import com.supcon.systemcommon.entity.MpPage;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemcommon.entity.SupResult;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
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
@RequestMapping("/api/external")
@RequiredArgsConstructor
@Validated
@Api(tags = "外部接口转发")
@Slf4j
public class ExternalController extends BasicController {

    private final SystemManagerFeign systemManagerFeign;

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

}
