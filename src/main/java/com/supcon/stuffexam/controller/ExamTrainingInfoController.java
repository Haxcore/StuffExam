package com.supcon.stuffexam.controller;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.supcon.stuffexam.dto.examtraininginfo.ExamTrainingInfoCreateReq;
import com.supcon.stuffexam.dto.examtraininginfo.ExamTrainingInfoResp;
import com.supcon.stuffexam.dto.examtraininginfo.ExamTrainingInfoUpdateReq;
import com.supcon.stuffexam.service.IExamTrainingInfoService;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.IOException;

/**
 * 考试培训信息表控制器
 * @author lijiaxin
 * @date 2026/01/09
 */
@RestController
@RequestMapping("/otsApi/exam-training-info")
@RequiredArgsConstructor
@Validated
@Api(tags = "考试培训信息表")
@Slf4j
@FlowLimitScan
public class ExamTrainingInfoController extends BasicController {

    private final IExamTrainingInfoService examTrainingInfoService;

    /**
     * <p>Title:新增考试培训信息</p>
     * <p>Description:</p>
     */
    @PostMapping("add")
    @ApiOperation("新增考试培训信息")
    @ApiOperationSupport(order = 3, author = "lijiaxin")
    @SysServiceLog(moduleName = "考试培训信息表-新增考试培训信息", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    @FlowLimit
    public SupResult<Long> add(@Valid @RequestBody ExamTrainingInfoCreateReq examTrainingInfoCreateReq){
        Long id = examTrainingInfoService.saveObj(examTrainingInfoCreateReq);
        return data(id);
    }

    /**
     * <p>Title:修改考试培训信息</p>
     * <p>Description:</p>
     */
    @PutMapping("update")
    @ApiOperation("修改考试培训信息")
    @ApiOperationSupport(order = 4, author = "lijiaxin")
    @SysServiceLog(moduleName = "考试培训信息表-修改考试培训信息", operateType = OperateTypeEnum.LOG_TYPE_UPDATE)
    @FlowLimit
    public SupResult<Boolean> update(@Valid @RequestBody ExamTrainingInfoUpdateReq examTrainingInfoUpdateReq){
        boolean isUpdate = examTrainingInfoService.updateObj(examTrainingInfoUpdateReq);
        return status(isUpdate);
    }

    /**
     * <p>Title:删除(默认物理删除)</p>
     *
     * @param body 请求体(传入ID集合)
     */
    @DeleteMapping("batchDelete")
    @ApiOperation("删除")
    @ApiOperationSupport(order = 5, author = "lijiaxin")
    @SysServiceLog(moduleName = "考试培训信息表-删除多条记录", operateType = OperateTypeEnum.LOG_TYPE_DEL)
    public SupResult<Boolean> batchDelete(@Valid @RequestBody SupRequestBody<IDList<Long>> body){
        boolean isRemove = examTrainingInfoService.removeObjs(body.getData().getIds());
        return status(isRemove);
    }

    /**
     * <p>Title:查询</p>
     *
     * @param id 培训信息id
     */
    @GetMapping("queryById/{id}")
    @ApiOperation("查询")
    @ApiOperationSupport(order = 1, author = "lijiaxin")
    @SysServiceLog(moduleName = "考试培训信息表-查询", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public SupResult<ExamTrainingInfoResp> queryById(@NotNull @PathVariable("id") Long id) {
        return data(examTrainingInfoService.queryById(id));
    }

    /**
     * <p>Title:导出培训信息</p>
     *
     * @param id 培训信息id
     */
    @GetMapping("exportTrainingInfo/{id}")
    @ApiOperation("导出培训信息")
    @ApiOperationSupport(order = 1, author = "lijiaxin")
    public void exportTrainingInfo(@NotNull @PathVariable("id") Long id, HttpServletResponse response) throws IOException {
        examTrainingInfoService.exportTrainingInfo(id, BasicController.getRequest(), response);
    }
}
