package com.supcon.stuffexam.controller;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.supcon.stuffexam.common.enums.ExamStateEnum;
import com.supcon.stuffexam.common.utils.AuthUtil;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.dto.common.IdDTO;
import com.supcon.stuffexam.dto.examconfig.ExamConfigCreateReq;
import com.supcon.stuffexam.dto.examconfig.ExamConfigOperateCreateReq;
import com.supcon.stuffexam.dto.examconfig.ExamConfigOperateUpdateReq;
import com.supcon.stuffexam.dto.examconfig.ExamConfigResp;
import com.supcon.stuffexam.dto.examconfig.ExamConfigRespExamDataResp;
import com.supcon.stuffexam.dto.examconfig.ExamConfigUpdateReq;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.stuffexam.service.IExamConfigService;
import com.supcon.system.base.entity.basic.BasicController;
import com.supcon.systembase.logapi.annotation.SysServiceLog;
import com.supcon.systembase.logapi.enums.OperateTypeEnum;
import com.supcon.systemcommon.entity.IDList;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemcommon.entity.SupResult;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import com.supcon.validatecomponentchecker.common.annotations.apireqlimit.FlowLimit;
import com.supcon.validatecomponentchecker.common.annotations.apireqlimit.FlowLimitScan;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 考试配置表控制器
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@RestController
@RequestMapping("/otsApi/exam-config")
@RequiredArgsConstructor
@Validated
@Api(tags = "考试配置表")
@Slf4j
@FlowLimitScan
public class ExamConfigController extends BasicController {

    private final IExamConfigService examConfigService;

    private final StuffExamYmlConfig stuffExamYmlConfig;


    /**
     * <p>Title:多功能查询分页</p>
     *
     * @param body 请求体
     * @author qyf
     * @date 2024-05-11
     */
    @PostMapping("page")
    @ApiOperation("多功能查询分页")
    @ApiOperationSupport(order = 1, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-分页列表查询", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public SupResult<Page<ExamConfigResp>> queryPageList(@Valid @RequestBody SupRequestBody<Map<String, String>> body) throws Exception{
        return data(examConfigService.queryPage(body));
    }

    /**
     * <p>Title:多功能查询分页</p>
     *
     * @param body 请求体
     * @author qyf
     * @date 2024-05-11
     */
    @PostMapping("pageAuth")
    @ApiOperation("携带答案和解释的多功能查询分页（仅管理员）")
    @ApiOperationSupport(order = 1, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-分页列表查询", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public SupResult<Page<ExamConfigResp>> pageAuth(@Valid @RequestBody SupRequestBody<Map<String, String>> body) throws Exception{
        final String sort = body.getRequestBase().getSort();
        if (CharSequenceUtil.isBlank(sort)) {
            body.getRequestBase().setSort("-updateTime");
        }
        if (AuthUtil.isNeedAuthCheck(BasicController.getUser(), stuffExamYmlConfig.getIsEnableAuth())) {
            log.error("非管理员请求pageAuth，返回空数据");
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.noPermission"));
        }
        return data(examConfigService.queryPageAuth(body, BasicController.getRequest()));
    }

    /**
     * <p>Title:查询该考生未通过考试科目</p>
     *
     * @author qyf
     * @date 2024-05-11
     */
    @GetMapping("pageToDoExam/{type}")
    @ApiOperation("查询该考生未通过考试科目")
    @ApiOperationSupport(order = 1, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-查询该考生未通过考试科目", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public SupResult<List<ExamConfigRespExamDataResp>> pageToDoExam(@PathVariable("type") Integer type) throws Exception{
        return data(examConfigService.pageToDoExam(type, BasicController.getUser(), BasicController.getLoginInfo()));
    }

    /**
     * <p>Title:重新生成试题</p>
     *
     * @param body 请求体
     * @author qyf
     * @date 2024-05-11
     */
    @PostMapping("regenerate")
    @ApiOperation("重新生成试题")
    @ApiOperationSupport(order = 1, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-重新生成试题", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    @FlowLimit
    public SupResult<Boolean> regenerate(@Valid @RequestBody SupRequestBody<IdDTO> body) throws Exception{
        return data(examConfigService.regenerate(body.getData(), BasicController.getRequest()));
    }

//    /**
//     * <p>Title:查询单条</p>
//     * <p>Description:</p>
//     *
//     * @param id 记录ID
//     * @author qyf
//     * @date 2024-05-11
//     */
//    @GetMapping("get/{id}")
//    @ApiOperation("查询单条")
//    @ApiOperationSupport(order = 2, author = "qyf")
//    @SysServiceLog(moduleName = "考试配置表-查询单条记录", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
//    public SupResult<ExamConfigResp> get(@NotNull(message = "{id}：{}") @PathVariable Long id) {
//        return data(examConfigService.getObj(id));
//    }

    /**
     * <p>Title:新增知识考试</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-05-11
     */
    @PostMapping("add")
    @ApiOperation("新增知识考试")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-新增知识考试", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    @FlowLimit
    public SupResult<Long> add(@Valid ExamConfigCreateReq examConfigCreateReq){
        Long id = examConfigService.saveObj(examConfigCreateReq, BasicController.getRequest());
        return data(id);
    }

    /**
     * <p>Title:新增操作考试</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-05-11
     */
    @PostMapping("addOperateExam")
    @ApiOperation("新增操作考试")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-新增操作考试", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    public SupResult<Long> addOperateExam(@Valid @RequestBody ExamConfigOperateCreateReq examConfigOperateCreateReq){
        Long id = examConfigService.saveObj(examConfigOperateCreateReq);
        return data(id);
    }

    /**
     * 发布
     * @param id
     * @return
     */
    @GetMapping("publish/{id}")
    @ApiOperation("发布")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-新增", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    public SupResult<Boolean> publish(@PathVariable("id") Long id){
        if (AuthUtil.isNeedAuthCheck(BasicController.getUser(), stuffExamYmlConfig.getIsEnableAuth())) {
            log.error("非管理员请求publish/{id}，返回空数据");
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.noPermission"));
        }
        LambdaUpdateWrapper<ExamConfig> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.eq(ExamConfig::getId, id).set(ExamConfig::getTestState, ExamStateEnum.PUBLISHED.getState())
            .set(ExamConfig::getUpdateTime, LocalDateTime.now());
        examConfigService.update(null, lambdaUpdateWrapper);
        return status(true);
    }

    /**
     * 撤销发布
     * @param id
     * @return
     */
    @GetMapping("unPublish/{id}")
    @ApiOperation("撤回发布")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-新增", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    public SupResult<Boolean> unPublish(@PathVariable("id") Long id){
        if (AuthUtil.isNeedAuthCheck(BasicController.getUser(), stuffExamYmlConfig.getIsEnableAuth())) {
            log.error("非管理员请求unPublish/{id}，返回空数据");
            throw new ServerException(ServerCodeMessage.serverError("stuff-exam.noPermission"));
        }
        LambdaUpdateWrapper<ExamConfig> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.eq(ExamConfig::getId, id).set(ExamConfig::getTestState, ExamStateEnum.TOBE_PUBLISHED.getState())
            .set(ExamConfig::getUpdateTime, LocalDateTime.now());
        examConfigService.update(null, lambdaUpdateWrapper);
        return status(true);
    }

    /**
     * <p>Title:修改知识型考试</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-05-11
     */
    @PutMapping("update")
    @ApiOperation("修改知识型考试")
    @ApiOperationSupport(order = 4, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-修改知识型考试", operateType = OperateTypeEnum.LOG_TYPE_UPDATE)
    @FlowLimit
    public SupResult<Boolean> update( @Valid ExamConfigUpdateReq examConfigUpdateReq){
        boolean isUpdate = examConfigService.updateObj(examConfigUpdateReq, BasicController.getRequest());
        return status(isUpdate);
    }

    /**
     * <p>Title:修改操作型考试</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-05-11
     */
    @PutMapping("updateOperateExam")
    @ApiOperation("修改操作型考试")
    @ApiOperationSupport(order = 4, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-修改操作型考试", operateType = OperateTypeEnum.LOG_TYPE_UPDATE)
    @FlowLimit
    public SupResult<Boolean> updateOperateExam(@Valid @RequestBody ExamConfigOperateUpdateReq examConfigOperateUpdateReq){
        boolean isUpdate = examConfigService.updateObj(examConfigOperateUpdateReq);
        return status(isUpdate);
    }

    /**
     * <p>Title:删除(默认物理删除)</p>
     *
     * @param body 请求体(传入ID集合)
     * @author qyf
     * @date 2024-05-11
     * @since 1.1.0
     */
    @DeleteMapping("batchDelete")
    @ApiOperation("删除")
    @ApiOperationSupport(order = 5, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-删除多条记录", operateType = OperateTypeEnum.LOG_TYPE_DEL)
    public SupResult<Boolean> batchDelete(@Valid @RequestBody SupRequestBody<IDList<Long>> body){
        boolean isRemove = examConfigService.removeObjs(body.getData().getIds(),BasicController.getRequest());
        return status(isRemove);
    }

    /**
     * <p>Title:转为OTSWeb考试</p>
     * <p>Description</p>
     * @author lijiaxin
     * @date 2024-08-02
     * @return
     */
    @PostMapping("changeToOTSExam")
    @ApiOperation("转为OTSWeb考试")
    @ApiOperationSupport(order = 3, author = "lijiaxin")
    @SysServiceLog(moduleName = "考试配置表——转为OTSWeb考试", operateType = OperateTypeEnum.LOG_TYPE_LOOK)
    public SupResult<String> changeToOTSExam(@Valid @RequestBody SupRequestBody<Map<String, String>> body) {
        return data(examConfigService.changeToOTSExam(body, BasicController.getRequest()));
    }

}
