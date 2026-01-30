package com.supcon.stuffexam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.supcon.stuffexam.dto.faultexamdata.FaultDataIdExamUUIdDTO;
import com.supcon.stuffexam.dto.faultexamdata.FaultExamDataResp;
import com.supcon.stuffexam.service.IFaultExamDataService;
import com.supcon.system.base.entity.basic.BasicController;
import com.supcon.systembase.logapi.annotation.SysServiceLog;
import com.supcon.systembase.logapi.enums.OperateTypeEnum;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemcommon.entity.SupResult;
import com.supcon.validatecomponentchecker.common.annotations.apireqlimit.FlowLimit;
import com.supcon.validatecomponentchecker.common.annotations.apireqlimit.FlowLimitScan;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * <p>
 * 故障用户测验数据表控制器
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-15
 */
@RestController
@RequestMapping("/otsApi/fault-exam-data")
@RequiredArgsConstructor
@Validated
@Api(tags = "故障用户测验数据表")
@FlowLimitScan
public class FaultExamDataController extends BasicController {

    private final IFaultExamDataService faultExamDataService;

    /**
     * <p>Title:多功能查询分页</p>
     *
     * @param body 请求体
     * @author qyf
     * @date 2024-05-15
     */
    @PostMapping("page")
    @ApiOperation("多功能查询分页")
    @ApiOperationSupport(order = 1, author = "qyf")
    @SysServiceLog(moduleName = "故障用户测验数据表-分页列表查询", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public SupResult<Page<FaultExamDataResp>> queryPageList(@Valid @RequestBody SupRequestBody<Map<String, String>> body) throws Exception{
        return data(faultExamDataService.queryPage(body, BasicController.getUser()));
    }

//    /**
//     * <p>Title:查询单条</p>
//     * <p>Description:</p>
//     *
//     * @param id 记录ID
//     * @author qyf
//     * @date 2024-05-15
//     */
//    @GetMapping("get/{id}")
//    @ApiOperation("查询单条")
//    @ApiOperationSupport(order = 2, author = "qyf")
//    @SysServiceLog(moduleName = "故障用户测验数据表-查询单条记录", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
//    public SupResult<FaultExamDataResp> get(@NotNull(message = "{id}：{}") @PathVariable Long id) {
//        return data(faultExamDataService.getObj(id));
//    }

    /**
     * <p>Title:操作考试提交试卷</p>
     * <p>Description:</p>
     *
     * @param body 请求体
     * @author qyf
     * @date 2024-05-15
     */
    @PostMapping("add")
    @ApiOperation("操作考试提交试卷")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "故障用户测验数据表-操作考试提交试卷", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    @FlowLimit
    public SupResult<Long> add(@Valid @RequestBody SupRequestBody<FaultDataIdExamUUIdDTO> body){
        Long id = faultExamDataService.saveObj(body.getData(), BasicController.getUser(), BasicController.getRequest());
        return data(id);
    }

    /**
     * <p>Title:查看详细步骤</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-05-15
     */
    @GetMapping("queryExamDetail/{id}")
    @ApiOperation("查看详细步骤")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "故障用户测验数据表-查看详细步骤", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    public SupResult<String> queryExamDetail(@PathVariable("id") Long id){
        return data(faultExamDataService.queryExamDetail(id, BasicController.getUser(), BasicController.getRequest()));
    }

//    /**
//     * <p>Title:修改</p>
//     * <p>Description:</p>
//     *
//     * @param body 请求体
//     * @author qyf
//     * @date 2024-05-15
//     */
//    @PutMapping("update")
//    @ApiOperation("修改")
//    @ApiOperationSupport(order = 4, author = "qyf")
//    @SysServiceLog(moduleName = "故障用户测验数据表-修改", operateType = OperateTypeEnum.LOG_TYPE_UPDATE)
//    public SupResult<Boolean> update(@Valid @RequestBody SupRequestBody<FaultExamDataUpdateReq> body){
//        boolean isUpdate = faultExamDataService.updateObj(body.getData());
//        return status(isUpdate);
//    }
//
//    /**
//     * <p>Title:删除(默认物理删除)</p>
//     *
//     * @param body 请求体(传入ID集合)
//     * @author qyf
//     * @date 2024-05-15
//     * @since 1.1.0
//     */
//    @DeleteMapping("batchDelete")
//    @ApiOperation("删除")
//    @ApiOperationSupport(order = 5, author = "qyf")
//    @SysServiceLog(moduleName = "故障用户测验数据表-删除多条记录", operateType = OperateTypeEnum.LOG_TYPE_DEL)
//    public SupResult<Boolean> batchDelete(@Valid @RequestBody SupRequestBody<IDList<Long>> body){
//        boolean isRemove = faultExamDataService.removeObjs(body.getData().getIds());
//        return status(isRemove);
//    }

}
