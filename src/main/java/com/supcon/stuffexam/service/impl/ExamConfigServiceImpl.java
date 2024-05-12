package com.supcon.stuffexam.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supcon.stuffexam.common.utils.FileUtil;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.dto.file.FileDTO;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.stuffexam.mapper.ExamConfigMapper;
import com.supcon.stuffexam.service.IAlgService;
import com.supcon.stuffexam.service.IExamConfigService;
import com.supcon.stuffexam.service.IMyFileService;
import com.supcon.system.base.entity.basic.impl.BasicServiceImpl;
import com.supcon.stuffexam.dto.examconfig.*;
import com.supcon.stuffexam.convert.examconfig.*;
import com.supcon.systemcommon.entity.SupRequestBody;
import com.supcon.validatecomponentchecker.common.annotations.colvalcheck.SaveColValCheck;
import com.supcon.validatecomponentchecker.common.annotations.colvalcheck.UpdateColValCheck;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 考试配置表 服务实现类
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@Service
@RequiredArgsConstructor
public class ExamConfigServiceImpl extends BasicServiceImpl<ExamConfigMapper, ExamConfig> implements IExamConfigService {

    private final ExamConfigMapper examConfigMapper;

    private final IMyFileService myFileService;

    private final IAlgService algService;

    private final StuffExamYmlConfig stuffExamYmlConfig;

    @Override
    public ExamConfigResp getObj(Long id) {
        ExamConfig examConfig = examConfigMapper.selectById(id);
        return ExamConfigConvert.INSTANCE.convert(examConfig);
    }

    @Override
    public Long saveObj(MultipartFile[] files, @SaveColValCheck(typeClazz = ExamConfig.class) ExamConfigCreateReq examConfigCreateReq) {
        myFileService.isFileValid(files);
        final String fileDTOStr = myFileService.fileUpload(files);

        // 请求算法数据
        final List<FileDTO> fileDTOS = FileDTO.toFileDTOS(fileDTOStr);
        algService.fileUpload(FileUtil.toTempFile(files));
        ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigCreateReq);
        algService.getExamPaper(examConfig, fileDTOS.stream().map(FileDTO::getName)
            .collect(Collectors.toList()));

        examConfig.setFileList(fileDTOStr);
        examConfigMapper.insert(examConfig);
        return examConfig.getId();
    }

    @Override
    public boolean updateObj(@UpdateColValCheck(typeClazz = ExamConfig.class) ExamConfigUpdateReq examConfigUpdateReq) {
        ExamConfig examConfig = ExamConfigConvert.INSTANCE.convert(examConfigUpdateReq);
        return examConfigMapper.updateById(examConfig) > 0;
    }

    @Override
    public boolean removeObjs(List<Long> ids) {
        return examConfigMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public Page<ExamConfigResp> queryPage(SupRequestBody<Map<String, String>> body) throws Exception {
        final Page<ExamConfigResp> examConfigRespPage = (Page<ExamConfigResp>) super.pageAutoQuery(body).convert(ExamConfigConvert.INSTANCE::convert);
        examConfigRespPage.getRecords().forEach(examConfigResp -> examConfigResp.setFileDTOList(FileDTO.toFileDTOS(examConfigResp.getFileList())));
        return examConfigRespPage;
    }

}
