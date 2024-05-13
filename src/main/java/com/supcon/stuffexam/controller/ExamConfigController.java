package com.supcon.stuffexam.controller;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.supcon.stuffexam.common.enums.AdminTypeEnum;
import com.supcon.stuffexam.common.enums.ExamStateEnum;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.dto.common.IdDTO;
import com.supcon.stuffexam.dto.examconfig.ExamConfigCreateReq;
import com.supcon.stuffexam.dto.examconfig.ExamConfigRespExamDataResp;
import com.supcon.stuffexam.dto.examconfig.ExamConfigResp;
import com.supcon.stuffexam.dto.examconfig.ExamConfigUpdateReq;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.stuffexam.service.IExamConfigService;
import com.supcon.system.base.entity.basic.BasicController;
import com.supcon.systembase.logapi.annotation.SysServiceLog;
import com.supcon.systembase.logapi.enums.OperateTypeEnum;
import com.supcon.systemcommon.entity.IDList;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.systemcommon.entity.SupResult;
import com.supcon.systemmanagerapi.dto.LoginInfoUserDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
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
@RequestMapping("/api/exam-config")
@RequiredArgsConstructor
@Validated
@Api(tags = "考试配置表")
@Slf4j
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
     * <p>Title:查询该考生未通过考试科目</p>
     *
     * @author qyf
     * @date 2024-05-11
     */
    @GetMapping("pageToDoExam")
    @ApiOperation("查询该考生未通过考试科目")
    @ApiOperationSupport(order = 1, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-分页列表查询", operateType = OperateTypeEnum.LOG_TYPE_LOOK, onlyExceptions = true)
    public SupResult<List<ExamConfigRespExamDataResp>> pageToDoExam() throws Exception{
        return data(examConfigService.pageToDoExam(BasicController.getUser()));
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
        if (authCheck(BasicController.getUser(), stuffExamYmlConfig.getIsEnableAuth())) {
            log.error("非管理源请求pageAuth，返回空数据");
            return SupResult.success();
        }
        return data(examConfigService.queryPageAuth(body));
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
    public SupResult<Boolean> regenerate(@Valid @RequestBody SupRequestBody<IdDTO> body) throws Exception{
        return data(examConfigService.regenerate(body.getData()));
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
     * <p>Title:新增</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-05-11
     */
    @PostMapping("add")
    @ApiOperation("新增")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-新增", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    public SupResult<Long> add(@RequestPart(value = "files")MultipartFile[] files, @Valid ExamConfigCreateReq examConfigCreateReq){
        if (Boolean.TRUE.equals(stuffExamYmlConfig.getIsUseFake())) {
            examConfigCreateReq.setQuestionTypes("[    {        \"score\":5,        \"type\": \"multiple_choice\",        \"num\": 6    },    {        \"score\":10,        \"type\": \"true_false\",        \"num\": 0    },    {        \"score\":10,        \"type\": \"blank_filling\",        \"num\": 0    },    {        \"score\":10,        \"type\": \"subjective\",        \"num\": 0    }]");
        }
        Long id = examConfigService.saveObj(files, examConfigCreateReq);
        return data(id);
    }

    /**
     * 发布
     * @param id
     * @return
     */
    @PostMapping("publish/{id}")
    @ApiOperation("发布")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-新增", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    public SupResult<Boolean> publish(@PathVariable("id") Long id){
        if (authCheck(BasicController.getUser(), stuffExamYmlConfig.getIsEnableAuth())) {
            log.error("非管理源请求publish/{id}，返回空数据");
            return status(false);
        }
        LambdaUpdateWrapper<ExamConfig> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.eq(ExamConfig::getId, id).set(ExamConfig::getTestState, ExamStateEnum.PUBLISHED.getState());
        examConfigService.update(null, lambdaUpdateWrapper);
        return status(true);
    }

    /**
     * 撤销发布
     * @param id
     * @return
     */
    @PostMapping("unPublish/{id}")
    @ApiOperation("撤回发布")
    @ApiOperationSupport(order = 3, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-新增", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    public SupResult<Boolean> unPublish(@PathVariable("id") Long id){
        if (authCheck(BasicController.getUser(), stuffExamYmlConfig.getIsEnableAuth())) {
            log.error("非管理源请求unPublish/{id}，返回空数据");
            return status(false);
        }
        LambdaUpdateWrapper<ExamConfig> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.eq(ExamConfig::getId, id).set(ExamConfig::getTestState, ExamStateEnum.TOBE_PUBLISHED.getState());
        examConfigService.update(null, lambdaUpdateWrapper);
        return status(true);
    }

    /**
     * <p>Title:修改</p>
     * <p>Description:</p>
     *
     * @author qyf
     * @date 2024-05-11
     */
    @PutMapping("update")
    @ApiOperation("修改")
    @ApiOperationSupport(order = 4, author = "qyf")
    @SysServiceLog(moduleName = "考试配置表-修改", operateType = OperateTypeEnum.LOG_TYPE_UPDATE)
    public SupResult<Boolean> update(@RequestPart(value = "files")MultipartFile[] files, @Valid ExamConfigUpdateReq examConfigUpdateReq){
        boolean isUpdate = examConfigService.updateObj(files, examConfigUpdateReq);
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
        boolean isRemove = examConfigService.removeObjs(body.getData().getIds());
        return status(isRemove);
    }

    /**
     * 检测是否需要权限过滤
     */
    public static boolean authCheck(LoginInfoUserDTO userDTO, Boolean isEnableAuth) {
        // 没有权限认证或者当前用户为超管，直接放行
        // 普通用户需要做数据过滤
        return Boolean.TRUE.equals(isEnableAuth) &&
            userDTO != null && userDTO.getType() != null &&
            !AdminTypeEnum.ROOT.getCode().equals(userDTO.getType());
    }
}
