package com.supcon.stuffexam.common.utils;

import cn.hutool.core.util.HashUtil;
import com.supcon.validatecomponentchecker.common.utils.DateUtil;
import com.supcon.validatecomponentchecker.common.utils.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件工具
 */
@Slf4j
public class FileUtil {
    private FileUtil() {}

    /**
     * 生成临时文件
     */
    public static File toTempFile(MultipartFile multipartFile) {
        File file = null;
        try {
            String originalFilename = multipartFile.getOriginalFilename();
            String[] filename = originalFilename.split("\\.");
            file = File.createTempFile(filename[0], HashUtil.apHash(DateUtil.toDefaultDatetimeFormatString(LocalDateTime.now())) + StringUtil.DOT + filename[1]);
            multipartFile.transferTo(file);
            file.deleteOnExit();
        } catch (Exception e) {
            log.error("生成临时文件失败，", e);
        }
        return file;
    }

    /**
     * 生成临时文件列表
     */
    public static List<File> toTempFile(MultipartFile[] multipartFiles) {
        final List<File> files = new ArrayList<>();
        for (MultipartFile multipartFile : multipartFiles) {
            files.add(toTempFile(multipartFile));
        }
        return files;
    }
}
