package com.supcon.stuffexam.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.supcon.framework.file.enums.FileStorageEnum;
import com.supcon.framework.file.service.FileService;
import com.supcon.stuffexam.config.MinioConfig;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.dto.file.FileDTO;
import com.supcon.stuffexam.service.IMyFileService;
import com.supcon.systemcommon.exception.ClientException;
import com.supcon.systemcommon.exception.code.ClientCodeMessage;
import com.supcon.validatecomponentchecker.common.utils.StringUtil;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * <p>
 * 文件服务类
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MyFileServiceImpl implements IMyFileService {

    private final StuffExamYmlConfig stuffExamYmlConfig;

    private final FileService fileService;

    private final MinioConfig minioConfig;

    @Autowired
    private MinioClient minioClient;

    @Override
    public void isFileValid(MultipartFile[] files) {
        if (files == null || files.length == 0 || files.length > stuffExamYmlConfig.getFileLimit()) {
            throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.mustUploadFileAndFileNumCannotBeTooMany", stuffExamYmlConfig.getFileLimit()));
        }
        for (MultipartFile multipartFile : files) {
            if (multipartFile == null || multipartFile.isEmpty()) {
                throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.existEmptyFile"));
            }
            final String originalFilename = multipartFile.getOriginalFilename();
            final String suffix;
            final String fileName;
            try {
                suffix = originalFilename.substring(originalFilename.lastIndexOf('.'));
                fileName = originalFilename.substring(0, originalFilename.lastIndexOf('.'));
            } catch (Exception e) {
                log.error("上传附件时文件名后缀解析失败，", e);
                throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.invalidFileName"));
            }
            if (!stuffExamYmlConfig.getValidFileType().contains(suffix.toLowerCase(Locale.ROOT))) {
                throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.supportFileType", stuffExamYmlConfig.getValidFileType()));
            }
            if (CharSequenceUtil.isNotBlank(fileName) && fileName.contains(StringUtil.DOT)) {
                throw new ClientException(ClientCodeMessage.userParameterError("stuff-exam.invalidSymbolInFileName"));
            }
        }
    }

    @Override
    public String fileUpload(MultipartFile file) throws IOException {
        try {
            final String path = fileService.uploadFromWeb(FileStorageEnum.MINIO, file);
            final String originalFilename = file.getOriginalFilename();
            return FileDTO.toFileDTOJsonStr(originalFilename, path);
        } catch (Exception e) {
            log.error("上传文件失败，", e);
            throw e;
        }
    }

    @Override
    public String fileUpload(MultipartFile[] files) throws IOException {
        final List<String> fileDTOList = new ArrayList<>();
        for (MultipartFile file : files) {
            fileDTOList.add(fileUpload(file));
        }
        return CharSequenceUtil.join(StringUtil.SEMICOLON, fileDTOList);
    }

    @Override
    public void deleteFile(String path) {
        fileService.delete(FileStorageEnum.MINIO, path);
    }

    @Override
    public void deleteFile(List<String> paths) {
        paths.forEach(path -> {
            try {
                deleteFile(path);
            } catch (Exception e) {
                log.error("删除文件失败，", e);
            }
        });
    }

    @Override
    public String uploadFile(MultipartFile file) throws Exception {
        try {
            if (!minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(minioConfig.getBucket()).build()
            )) {
                // Bucket不存在自动创建
                minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(minioConfig.getBucket()).build()
                );
            }
            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object("/exam_paper/" + file.getOriginalFilename())
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build()
            );

            return minioConfig.getEndpoint() + "/" + minioConfig.getBucket() + "/exam_paper/" +
                file.getOriginalFilename();
        } catch (Exception e) {
            log.error("上传文件失败", e);
            throw e;
        }
    }

    @Override
    public String uploadFile(MultipartFile[] files) throws Exception {
        List<String> fileDTOList = new ArrayList<>();
        for (MultipartFile file : files) {
            fileDTOList.add(uploadFile(file));
        }

        return CharSequenceUtil.join(StringUtil.SEMICOLON, fileDTOList);
    }
}
