package com.supcon.stuffexam.controller;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.supcon.stuffexam.service.IMyFileService;
import com.supcon.system.base.entity.basic.BasicController;
import com.supcon.systembase.logapi.annotation.SysServiceLog;
import com.supcon.systembase.logapi.enums.OperateTypeEnum;
import com.supcon.systemcommon.entity.SupResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件对象操作
 * @author lijiaxin
 * @date 2026/01/06
 */
@RestController
@RequestMapping("/otsApi/exam-file")
@RequiredArgsConstructor
@Validated
@Api(tags = "文件对象操作")
@Slf4j
public class MyFileController extends BasicController {

    private final IMyFileService myFileService;

    /**
     * 文件上传
     * @param files
     */
    @PostMapping("uploadFile")
    @ApiOperation("文件上传")
    @ApiOperationSupport(order = 3, author = "lijiaxin")
    @SysServiceLog(moduleName = "文件上传", operateType = OperateTypeEnum.LOG_TYPE_ADD)
    public SupResult<String> uploadFile(@RequestPart(value = "files") MultipartFile[] files) throws Exception {
        return data(myFileService.uploadFile(files));
    }
}
