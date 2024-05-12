package com.supcon.stuffexam.dto.examdata;

import io.swagger.annotations.ApiModel;
import org.springframework.beans.BeanUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import com.supcon.stuffexam.entity.ExamData;

/**
 * <p>
 * 考试数据表
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@ApiModel(value = "考试数据表-数据模型", description = "考试数据表")
public class ExamDataDTO extends ExamData {

    private static final long serialVersionUID = 1L;


    /**
     * <p>Title:获取entity对象</p>
     * <p>Description:</p>
     * @author qyf
     * @date 2024-05-12
     * @return entity对象
     */
    public ExamData toExamData() {
        ExamData examData = new ExamData();
        BeanUtils.copyProperties(this, examData);
        return examData;
    }
}