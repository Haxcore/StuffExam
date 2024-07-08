package com.supcon.stuffexam.service;

import com.supcon.stuffexam.entity.ExamConfig;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.List;

/**
 * <p>
 * 考试配置表 服务类
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
public interface IAlgService {

    /**
     * 文件上传
     */
    void fileUpload(List<File> files, List<String> filenames, HttpServletRequest httpServletRequest);

    /**
     * 算法数据获取
     */
    void getExamPaper(ExamConfig examConfig, List<String> filePaths, HttpServletRequest httpServletRequest);
}
