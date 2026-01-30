package com.supcon.stuffexam.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.supcon.stuffexam.dto.examconfig.ExamConfigRespExamDataResp;
import com.supcon.stuffexam.dto.examdata.ExamDataCreateReq;
import com.supcon.stuffexam.dto.examdata.ExamDataResp;
import com.supcon.stuffexam.service.IExamDataService;
import com.supcon.system.base.entity.basic.BasicController;
import com.supcon.systembase.logapi.annotation.SysServiceLog;
import com.supcon.systembase.logapi.enums.OperateTypeEnum;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemcommon.entity.SupResult;
import com.supcon.systemmanagerapi.dto.LoginInfoUserDTO;
import com.supcon.validatecomponentchecker.common.annotations.apireqlimit.FlowLimit;
import com.supcon.validatecomponentchecker.common.annotations.apireqlimit.FlowLimitScan;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 考试数据表控制器
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-12
 */
@RestController
@RequestMapping("/otsApi/exam-data")
@RequiredArgsConstructor
@Validated
@Api(tags = "考试数据表")
@FlowLimitScan
public class ExamDataController extends BasicController {

    private final IExamDataService examDataService;

    /**
     * <p>Title:多功能查询分页</p>
     *
     * @param body 请求体
     * @author qyf
     * @date 2024-05-12
     */
    @PostMapping("page")
    @ApiOperation("多功能查询分页")
    @ApiOperationSupport(order = 1, author = "qyf")
    @SysServiceLog(moduleName = "考试数据表-分页列表查询", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public SupResult<Page<ExamDataResp>> queryPageList(@Valid @RequestBody SupRequestBody<Map<String, String>> body) throws Exception{
        return data(examDataService.queryPage(body, BasicController.getUser()));
    }

    /**
     * <p>Title:查看某考试试题答案（必须先考过试）</p>
     *
     * @author qyf
     * @date 2024-05-12
     */
    @GetMapping("pageExamAnswer/{id}")
    @ApiOperation("查看某考试试题答案（必须先考过试）")
    @ApiOperationSupport(order = 1, author = "qyf")
    @SysServiceLog(moduleName = "考试数据表-查看某考试试题答案（必须先考过试）", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public SupResult<ExamConfigRespExamDataResp> pageExamAnswer(@PathVariable("id") Long id) throws Exception{
        return data(examDataService.pageExamAnswer(id, BasicController.getUser()));
    }

//    /**
//     * <p>Title:查询单条</p>
//     * <p>Description:</p>
//     *
//     * @param id 记录ID
//     * @author qyf
//     * @date 2024-05-12
//     */
//    @GetMapping("get/{id}")
//    @ApiOperation("查询单条")
//    @ApiOperationSupport(order = 2, author = "qyf")
//    @SysServiceLog(moduleName = "考试数据表-查询单条记录", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
//    public SupResult<ExamDataResp> get(@NotNull(message = "{id}：{}") @PathVariable Long id) {
//        return data(examDataService.getObj(id));
//    }

    /**
     * <p>Title:开始考试</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-07-15
     */
    @GetMapping("startExam/{examConfigId}")
    @ApiOperation("开始考试")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "考试数据表-开始考试", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    public SupResult<Boolean> startExam(@PathVariable("examConfigId") Long examConfigId){
        final LoginInfoUserDTO user = BasicController.getUser();
        return status(examDataService.startExam(examConfigId, user));
    }

    /**
     * <p>Title:新增</p>
     * <p>Description:</p>
     *
     * @param body 请求体
     * @author qyf
     * @date 2024-05-12
     */
    @PostMapping("add")
    @ApiOperation("提交试卷")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "考试数据表-新增", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    @FlowLimit
    public SupResult<Long> add(@Valid @RequestBody SupRequestBody<ExamDataCreateReq> body){
        final LoginInfoUserDTO user = BasicController.getUser();
        Long id = examDataService.saveObj(body.getData(), user, BasicController.getRequest());
        return data(id);
    }

    /**
     * <p>Title:计算操作考试总分</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-05-12
     */
    @GetMapping("calcOperateTotal/{examConfigId}")
    @ApiOperation("计算操作考试总分")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "考试数据表-计算操作考试总分", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    public SupResult<Long> calcOperateTotal(@PathVariable("examConfigId") Long examConfigId){
        return data(examDataService.calcOperateTotal(examConfigId, BasicController.getUser()));
    }
//
//    /**
//     * <p>Title:修改</p>
//     * <p>Description:</p>
//     *
//     * @param body 请求体
//     * @author qyf
//     * @date 2024-05-12
//     */
//    @PutMapping("update")
//    @ApiOperation("修改")
//    @ApiOperationSupport(order = 4, author = "qyf")
//    @SysServiceLog(moduleName = "考试数据表-修改", operateType = OperateTypeEnum.LOG_TYPE_UPDATE)
//    public SupResult<Boolean> update(@Valid @RequestBody SupRequestBody<ExamDataUpdateReq> body){
//        boolean isUpdate = examDataService.updateObj(body.getData());
//        return status(isUpdate);
//    }

//    /**
//     * <p>Title:删除(默认物理删除)</p>
//     *
//     * @param body 请求体(传入ID集合)
//     * @author qyf
//     * @date 2024-05-12
//     * @since 1.1.0
//     */
//    @DeleteMapping("batchDelete")
//    @ApiOperation("删除")
//    @ApiOperationSupport(order = 5, author = "qyf")
//    @SysServiceLog(moduleName = "考试数据表-删除多条记录", operateType = OperateTypeEnum.LOG_TYPE_DEL)
//    public SupResult<Boolean> batchDelete(@Valid @RequestBody SupRequestBody<IDList<Long>> body){
//        boolean isRemove = examDataService.removeObjs(body.getData().getIds());
//        return status(isRemove);
//    }

    /**
     * <p>Title:考试错题分析</p>
     * <p>Description:</p>
     *
     * @author lijiaxin
     * @date 2026/01/22
     */
    @PostMapping("analyzeMistakes")
    @ApiOperation("考试错题分析")
    @ApiOperationSupport(order = 3, author = "lijiaxin")
    public SupResult<JSONArray> analyzeMistakes(@RequestBody JSONObject jsonObject, HttpServletRequest httpServletRequest) {
        return data(examDataService.analyzeMistakes(jsonObject, httpServletRequest));
    }

    /**
     * <p>Title:错题分析状态</p>
     * <p>Description:</p>
     *
     * @author lijiaxin
     * @date 2026/01/23
     */
    @PostMapping("getAnalysisStatus")
    @ApiOperation("错题分析状态")
    @ApiOperationSupport(order = 3, author = "lijiaxin")
    public SupResult<String> getAnalysisStatus(@RequestBody List<String> taskIds, HttpServletRequest httpServletRequest) {
        return data(examDataService.getAnalysisStatus(taskIds, httpServletRequest));
    }
}
