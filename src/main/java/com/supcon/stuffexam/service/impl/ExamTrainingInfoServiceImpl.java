package com.supcon.stuffexam.service.impl;

import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.supcon.stuffexam.common.utils.StuffExamCommonUtil;
import com.supcon.stuffexam.common.utils.StuffExamRequestUtil;
import com.supcon.stuffexam.config.StuffExamYmlConfig;
import com.supcon.stuffexam.convert.examtraininginfo.ExamTrainingInfoConvert;
import com.supcon.stuffexam.dto.examtraininginfo.ExamTrainingInfoCreateReq;
import com.supcon.stuffexam.dto.examtraininginfo.ExamTrainingInfoResp;
import com.supcon.stuffexam.dto.examtraininginfo.ExamTrainingInfoUpdateReq;
import com.supcon.stuffexam.entity.ExamConfig;
import com.supcon.stuffexam.entity.ExamTrainingInfo;
import com.supcon.stuffexam.mapper.ExamConfigMapper;
import com.supcon.stuffexam.mapper.ExamTrainingInfoMapper;
import com.supcon.stuffexam.service.IExamTrainingInfoService;
import com.supcon.system.base.entity.basic.impl.BasicServiceImpl;
import com.supcon.systemcommon.exception.ServerException;
import com.supcon.systemcommon.exception.code.ServerCodeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.docx4j.jaxb.XPathBinderAssociationIsPartialException;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.docx4j.openpackaging.parts.WordprocessingML.MainDocumentPart;
import org.docx4j.wml.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import java.io.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考试培训信息表 服务实现类
 * @author lijiaxin
 * @date 2026/01/09
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExamTrainingInfoServiceImpl extends BasicServiceImpl<ExamTrainingInfoMapper, ExamTrainingInfo> implements IExamTrainingInfoService {

    private final ExamTrainingInfoMapper examTrainingInfoMapper;

    private final ExamConfigMapper examConfigMapper;

    private final StuffExamYmlConfig stuffExamYmlConfig;

    @Value("classpath:/templates/training_record.docx")
    private Resource trainingRecordTemplate;

    @Override
    public ExamTrainingInfoResp getObj(Long id) {
        ExamTrainingInfo examTrainingInfo = examTrainingInfoMapper.selectById(id);
        return ExamTrainingInfoConvert.INSTANCE.convert(examTrainingInfo);
    }

    @Override
    public Long saveObj(ExamTrainingInfoCreateReq examTrainingInfoCreateReq) {
        ExamTrainingInfo examTrainingInfo = ExamTrainingInfoConvert.INSTANCE.convert(examTrainingInfoCreateReq);
        examTrainingInfoMapper.insert(examTrainingInfo);

        return examTrainingInfo.getId();
    }

    @Override
    public boolean updateObj(ExamTrainingInfoUpdateReq examTrainingInfoUpdateReq) {
        ExamTrainingInfo examTrainingInfo = ExamTrainingInfoConvert.INSTANCE.convert(examTrainingInfoUpdateReq);

        return examTrainingInfoMapper.updateById(examTrainingInfo) > 0;
    }

    @Override
    public boolean removeObjs(List<Long> ids) {
        return examTrainingInfoMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public ExamTrainingInfoResp queryById(Long id) {
        ExamTrainingInfo examTrainingInfo = examTrainingInfoMapper.selectById(id);

        return ExamTrainingInfoConvert.INSTANCE.convert(examTrainingInfo);
    }

    /**
     * 提取Text对象，兼容JAXBElement和Text
     */
    private Text extractTextFromNode(Object obj) {
        if (obj instanceof Text) {
            return (Text) obj;
        } else if (obj instanceof JAXBElement) {
            JAXBElement jaxbElement = (JAXBElement) obj;
            if (jaxbElement.getValue() instanceof Text) {
                return (Text) jaxbElement.getValue();
            }
        }
        return null; // 无法提取，跳过
    }

    /**
     * 替换文档中的占位符
     */
    private void replacePlaceholders(MainDocumentPart part, Map<String, String> placeholderMap) {
        try {
            List<Object> textNodes = part.getJAXBNodesViaXPath("//w:t", true);
            for (Object obj : textNodes) {
                Text text = extractTextFromNode(obj);
                if (text != null && text.getValue() != null) {
                    String value = text.getValue();
                    for (String placeholder : placeholderMap.keySet()) {
                        String replacement = placeholderMap.get(placeholder);
                        if (value.contains(placeholder)) {
                            text.setValue(value.replace(placeholder, replacement));
                        }
                    }
                }
            }
        } catch (JAXBException | XPathBinderAssociationIsPartialException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 动态填充成绩表格
     * @param table 成绩表格
     * @param jsonArray 成绩数组
     */
    private void fillExamResultsTable(Tbl table, JSONArray jsonArray) {
        List<Object> rows = table.getContent();
        if (rows.isEmpty()) return;
        // 获取表格模板行
        Tr templateRow = (Tr) rows.get(1);
        if (templateRow == null) {
            throw new RuntimeException("成绩表格缺少模板行");
        }

        // 保留第一行（表头）
        Tr headerRow = (Tr) rows.get(0);
        rows.clear(); // 清空所有行
        rows.add(headerRow); // 重新加入表头

        // 为每个成绩添加一行
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            Tr newRow = new Tr();
            newRow.getContent().add(createTableCell(jsonObject.getString("name")));
            newRow.getContent().add(createTableCell(String.valueOf(jsonObject.get("score"))));
            rows.add(newRow);
        }
        // 删除模板行
        rows.remove(templateRow);
    }

    /**
     * 创建一个单元格
     * @param text 文本
     */
    private Tc createTableCell(String text) {
        Tc cell = new Tc();
        P paragraph = new P();
        R run = new R();
        Text txt = new Text();
        txt.setValue(text != null ? text : "");

        run.getContent().add(txt);
        paragraph.getContent().add(run);
        cell.getContent().add(paragraph);

        return cell;
    }

    @Override
    public void exportTrainingInfo(Long id, HttpServletRequest httpServletRequest, HttpServletResponse response) throws IOException {
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setHeader("Content-Disposition", "attachment; filename=\"training_record.docx\"");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        ExamTrainingInfo examTrainingInfo = examTrainingInfoMapper.selectById(id);
        ExamConfig examConfig = examConfigMapper.selectById(examTrainingInfo.getExamId());
        Map<String, String> placeholderMap = new HashMap<>();
        placeholderMap.put("${trainingObject}", StringUtils.isNotBlank(examTrainingInfo.getTrainingObject()) ?
            examTrainingInfo.getTrainingObject() : "");
        placeholderMap.put("${trainingTime}", StringUtils.isNotBlank(examTrainingInfo.getTrainingTime()) ?
            examTrainingInfo.getTrainingTime().replaceAll("\"", "") : "");
        placeholderMap.put("${trainingContent}", StringUtils.isNotBlank(examTrainingInfo.getTrainingContent()) ?
            examTrainingInfo.getTrainingContent() : "");
        placeholderMap.put("${trainingNumber}", examTrainingInfo.getTrainingNumber() != null ?
            String.valueOf(examTrainingInfo.getTrainingNumber()) : "");
        placeholderMap.put("${trainingPlace}", StringUtils.isNotBlank(examTrainingInfo.getTrainingPlace()) ?
            examTrainingInfo.getTrainingPlace() : "");
        placeholderMap.put("${teacher}", StringUtils.isNotBlank(examTrainingInfo.getTeacher()) ?
            examTrainingInfo.getTeacher() : "");
        placeholderMap.put("${trainingSituation}", StringUtils.isNotBlank(examTrainingInfo.getTrainingSituation()) ?
            examTrainingInfo.getTrainingSituation() : "");

        try (InputStream inputStream = trainingRecordTemplate.getInputStream()) {
            // 加载模板
            WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.load(inputStream);
            MainDocumentPart mainDocumentPart = wordMLPackage.getMainDocumentPart();
            // 替换占位符
            replacePlaceholders(mainDocumentPart, placeholderMap);

            // 查询考试成绩
            if (StringUtils.isNotBlank(examConfig.getOtsExamId())) {
                Map<String, Object> map = new HashMap<>();
                map.put("examId", examConfig.getOtsExamId());

                HttpResponse httpResponse;
                try {
                    httpResponse = StuffExamRequestUtil.json(stuffExamYmlConfig.getOTSExamScore(), map, httpServletRequest);
                } catch (Exception e) {
                    throw new ServerException(ServerCodeMessage.serverError("stuff-exam.getOTSExamScoreButServerRefused1:" + e.getMessage()));
                }
                if (httpResponse == null || httpResponse.getStatus() != StuffExamCommonUtil.ALG_SUCCESS) {
                    throw new ServerException(ServerCodeMessage.serverError("stuff-exam.getOTSExamScoreButServerRefused2"));
                } else {
                    JSONObject result = JSONObject.parseObject(httpResponse.body());
                    JSONArray jsonArray = result.getJSONArray("param");

                    List<Object> contentList = mainDocumentPart.getContent();
                    JAXBElement<?> jaxbElement = (JAXBElement<?>) contentList.get(11);
                    if (jaxbElement.getValue() instanceof Tbl) {
                        Tbl scoreTable = (Tbl) jaxbElement.getValue();
                        if (scoreTable != null) {
                            fillExamResultsTable(scoreTable, jsonArray);
                        }
                    }
                }
            }
            // 写入输出流，不经过磁盘
            try (OutputStream outputStream = response.getOutputStream()) {
                wordMLPackage.save(outputStream);
                outputStream.flush();
            }
        } catch (Docx4JException | FileNotFoundException e) {
            log.error("导出失败: {}", e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "导出失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
