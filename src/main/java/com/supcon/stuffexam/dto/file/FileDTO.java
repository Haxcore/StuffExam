package com.supcon.stuffexam.dto.file;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson2.JSON;
import com.supcon.validatecomponentchecker.common.utils.StringUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件信息DTO
 */
@Data
public class FileDTO implements Serializable {

    @ApiModelProperty(value = "文件名", example = "文件名", required = true)
    private String name;

    @ApiModelProperty(value = "文件路径", example = "文件路径", required = true)
    private String path;

    public FileDTO(String name, String path) {
        this.name = name;
        this.path = path;
    }

    /**
     * 转FileDTO jsonStr
     * @return
     */
    public static String toFileDTOJsonStr(String name, String path) {
        final FileDTO fileDTO = new FileDTO(name, path);
        return JSON.toJSONString(fileDTO);
    }

    /**
     * 转FileDTO
     * @return
     */
    private static FileDTO toFileDTO(String fileDTOJsonStr) {
        return JSON.to(FileDTO.class, fileDTOJsonStr);
    }

    /**
     * 转FileDTO
     * @return
     */
    public static List<FileDTO> toFileDTOS(String fileDTOSJsonStr) {
        final List<FileDTO> fileDTOS = new ArrayList<>();
        if (CharSequenceUtil.isBlank(fileDTOSJsonStr)) {
            return fileDTOS;
        }
        final String[] split = fileDTOSJsonStr.split(StringUtil.SEMICOLON);
        for (String fileDTOJsonStr : split) {
            fileDTOS.add(toFileDTO(fileDTOJsonStr));
        }
        return fileDTOS;
    }
}
