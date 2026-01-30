package com.supcon.stuffexam.controller;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.dto.dt.ApiPicsTypeInfoDTO;
import com.supcon.stuffexam.dto.dt.FaultInfoDTO;
import com.supcon.stuffexam.dto.faultexamdata.FaultExamDataToDoResp;
import com.supcon.stuffexam.service.IFaultDataService;
import com.supcon.system.base.entity.basic.BasicController;
import com.supcon.systembase.logapi.annotation.SysServiceLog;
import com.supcon.systembase.logapi.enums.OperateTypeEnum;
import com.supcon.systemcommon.entity.IDList;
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
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 故障表控制器
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-15
 */
@RestController
@RequestMapping("/otsApi/fault-data")
@RequiredArgsConstructor
@Validated
@Api(tags = "故障表")
@FlowLimitScan
public class FaultDataController extends BasicController {

    private final IFaultDataService faultDataService;

    private final StuffExamYmlConfig stuffExamYmlConfig;

//    /**
//     * <p>Title:多功能查询分页</p>
//     *
//     * @param body 请求体
//     * @author qyf
//     * @date 2024-05-15
//     */
//    @PostMapping("page")
//    @ApiOperation("多功能查询分页")
//    @ApiOperationSupport(order = 1, author = "qyf")
//    @SysServiceLog(moduleName = "故障表-分页列表查询", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
//    public SupResult<Page<FaultDataResp>> queryPageList(@Valid @RequestBody SupRequestBody<Map<String, String>> body) throws Exception{
//        return data((Page<FaultDataResp>) faultDataService.pageAutoQuery(body).convert(FaultDataConvert.INSTANCE::convert));
//    }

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
//    @SysServiceLog(moduleName = "故障表-查询单条记录", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
//    public SupResult<FaultDataResp> get(@NotNull(message = "{id}：{}") @PathVariable Long id) {
//        return data(faultDataService.getObj(id));
//    }

//    /**
//     * <p>Title:新增</p>
//     * <p>Description:</p>
//     *
//     * @param body 请求体
//     * @author qyf
//     * @date 2024-05-15
//     */
//    @PostMapping("add")
//    @ApiOperation("新增")
//    @ApiOperationSupport(order = 3, author = "qyf")
//    @SysServiceLog(moduleName = "故障表-新增", operateType = OperateTypeEnum.LOG_TYPE_ADD)
//    public SupResult<Long> add(@Valid @RequestBody SupRequestBody<List<FaultDataCreateReq>> body){
//        return status(faultDataService.saveObjs(body.getData()));
//    }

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
//    @SysServiceLog(moduleName = "故障表-修改", operateType = OperateTypeEnum.LOG_TYPE_UPDATE)
//    public SupResult<Boolean> update(@Valid @RequestBody SupRequestBody<List<FaultDataUpdateReq>> body){
//        boolean isUpdate = faultDataService.updateObjs(body.getData());
//        return status(isUpdate);
//    }

    /**
     * <p>Title:查询待考试故障列表</p>
     *
     * @author qyf
     * @date 2024-05-11
     */
    @GetMapping("pageToDoExam/{examConfigId}")
    @ApiOperation("查询待考试故障列表")
    @ApiOperationSupport(order = 1, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-查询待考试故障列表", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public SupResult<List<FaultExamDataToDoResp>> pageToDoExam(@PathVariable("examConfigId") Long examConfigId) throws Exception{
        return data(faultDataService.pageToDoExam(examConfigId, BasicController.getUser(), BasicController.getLoginInfo()));
    }

    /**
     * <p>Title:删除(默认物理删除)</p>
     *
     * @param body 请求体(传入ID集合)
     * @author qyf
     * @date 2024-05-15
     * @since 1.1.0
     */
    @DeleteMapping("batchDelete")
    @ApiOperation("删除")
    @ApiOperationSupport(order = 5, author = "qyf")
    @SysServiceLog(moduleName = "故障表-删除多条记录", operateType = OperateTypeEnum.LOG_TYPE_DEL)
    public SupResult<Boolean> batchDelete(@Valid @RequestBody SupRequestBody<IDList<Long>> body){
        boolean isRemove = faultDataService.removeObjs(body.getData().getIds());
        return status(isRemove);
    }

    /**
     * <p>Title:查询故障列表</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-05-15
     */
    @GetMapping("queryFaultS")
    @ApiOperation("查询故障列表")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "故障表-查询故障列表", operateType = OperateTypeEnum.LOG_TYPE_LOOK)
    public SupResult<List<FaultInfoDTO>> queryFaultS(){
//        List<FaultInfoDTO> faultInfoDTOS = new ArrayList<>();
//        final FaultInfoDTO faultInfoDTO = new FaultInfoDTO();
//        faultInfoDTO.setId("1231231123");
//        faultInfoDTO.setDesc("fqqwdq");
//        faultInfoDTO.setType(0);
//        faultInfoDTO.setName("nasda");
//        faultInfoDTOS.add(faultInfoDTO);
//        return data(faultInfoDTOS);
        return data(faultDataService.queryFaultS(BasicController.getRequest()));
    }

    /**
     * <p>Title:查询流程图展示软链接</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-05-15
     */
    @GetMapping("queryDashboardFlowchart/{flowchartId}")
    @ApiOperation("查询流程图展示软链接")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "故障表-查询流程图展示软链接", operateType = OperateTypeEnum.LOG_TYPE_LOOK)
    public SupResult<String> queryDashboardFlowchart(@PathVariable("flowchartId") String flowchartId){
        return data(faultDataService.queryDashboardFlowchart(flowchartId));
    }

    /**
     * <p>Title:查询流程图列表</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-05-15
     */
    @GetMapping("queryFlowChartS")
    @ApiOperation("查询流程图列表")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "故障表-查询流程图列表", operateType = OperateTypeEnum.LOG_TYPE_LOOK)
    public SupResult<List<ApiPicsTypeInfoDTO>> queryFlowChartS(){
        if (Boolean.TRUE.equals(stuffExamYmlConfig.getUseFake())) {
            List<ApiPicsTypeInfoDTO> apiPicsTypeInfoDTOS = new ArrayList<>();
            final ApiPicsTypeInfoDTO apiPicsTypeInfoDTO = new ApiPicsTypeInfoDTO();
            apiPicsTypeInfoDTO.setId("70093199-b0de-4f42-adec-3ce253742074");
            apiPicsTypeInfoDTO.setName("膜预处理");
            final ApiPicsTypeInfoDTO apiPicsTypeInfoDTO1 = new ApiPicsTypeInfoDTO();
            apiPicsTypeInfoDTO1.setId("de73c764-90d1-41f9-bf5f-700e89c917d1");
            apiPicsTypeInfoDTO1.setName("盐水脱氯");
            apiPicsTypeInfoDTOS.add(apiPicsTypeInfoDTO);
            apiPicsTypeInfoDTOS.add(apiPicsTypeInfoDTO1);
            return data(apiPicsTypeInfoDTOS);
        }
        return data(faultDataService.queryFlowChartS(BasicController.getRequest()));
    }

    /**
     * <p>Title:操作考试开始考试</p>
     * <p>Description:</p>
     *
     * @param id FaultData的主键id
     * @author qyf
     * @date 2024-05-11
     */
    @GetMapping("startExam/{id}")
    @ApiOperation("操作考试开始考试")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-操作考试开始考试", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    @FlowLimit
    public SupResult<String> startExam(@PathVariable("id") Long id){
        return data(faultDataService.startExam(id, BasicController.getRequest()));
    }

    /**
     * <p>Title:查询故障提示</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-05-15
     */
    @GetMapping("queryHint/{id}")
    @ApiOperation("查询故障提示")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "故障表-查询故障提示", operateType = OperateTypeEnum.LOG_TYPE_LOOK)
    public SupResult<String> queryHint(@PathVariable("id") Long id){
        return data(faultDataService.queryHint(id));
    }

}
