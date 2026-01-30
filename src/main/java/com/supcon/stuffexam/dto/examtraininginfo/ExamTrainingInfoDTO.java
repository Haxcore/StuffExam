package com.supcon.stuffexam.dto.examtraininginfo;

import com.supcon.stuffexam.entity.ExamTrainingInfo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.beans.BeanUtils;

/**
 * 考试培训信息表
 * @author lijiaxin
 * @date 2026/01/09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@ApiModel(value = "考试培训信息表-数据模型", description = "考试培训信息表")
public class ExamTrainingInfoDTO extends ExamTrainingInfo {

    private static final long serialVersionUID = 1L;

    /**
     * <p>Title:获取entity对象</p>
     * <p>Description:</p>
     */
    public ExamTrainingInfo toExamTrainingInfo() {
        ExamTrainingInfo examTrainingInfo = new ExamTrainingInfo();
        BeanUtils.copyProperties(this, examTrainingInfo);

        return examTrainingInfo;
    }
}
