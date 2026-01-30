package com.supcon.stuffexam.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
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
public interface IMyFileService {

    /**
     * 校验文件合法性
     * @param files
     * @return
     */
    void isFileValid(MultipartFile[] files);

    /**
     * 文件上传
     * @return
     */
    String fileUpload(MultipartFile file) throws IOException;

    /**
     * 文件上传
     * @return
     */
    String fileUpload(MultipartFile[] files) throws IOException;

    /**
     * 删除文件
     * @param path
     */
    void deleteFile(String path);

    /**
     * 删除文件
     * @param paths
     */
    void deleteFile(List<String> paths);

    /**
     * 上传文件
     */
    String uploadFile(MultipartFile file) throws Exception;

    /**
     * 上传文件
     */
    String uploadFile(MultipartFile[] files) throws Exception;
}
