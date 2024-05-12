package com.supcon.stuffexam.dto.examconfig;

import io.swagger.annotations.ApiModel;
import org.springframework.beans.BeanUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import com.supcon.stuffexam.entity.ExamConfig;

/**
 * <p>
 * 考试配置表
 * </p>
 *
 * @author qyf
 * @version 1.0.0
 * @date 2024-05-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@ApiModel(value = "考试配置表-数据模型", description = "考试配置表")
public class ExamConfigDTO extends ExamConfig {

    private static final long serialVersionUID = 1L;


    /**
     * <p>Title:获取entity对象</p>
     * <p>Description:</p>
     * @author qyf
     * @date 2024-05-11
     * @return entity对象
     */
    public ExamConfig toExamConfig() {
        ExamConfig examConfig = new ExamConfig();
        BeanUtils.copyProperties(this, examConfig);
        return examConfig;
    }
}