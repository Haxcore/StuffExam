package com.supcon.stuffexam.dto.examdata;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作考试提交试卷DTO
 */
@Data
@ApiModel(value = "考试数据表-操作考试数据创建模型", description = "考试数据表")
public class OperateExamDataCreateReq implements Serializable {

    @ApiModelProperty(value = "考试配置表id")
    @NotNull(message = "{stuff-exam.examConfigId}: {}")
    private Long examConfigId;

    @ApiModelProperty(value = "开始时间")
    @NotNull(message = "{stuff-exam.startTime}: {}")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "结束时间")
    @NotNull(message = "{stuff-exam.endTime}: {}")
    private LocalDateTime endTime;

    @AssertTrue(message = "{stuff-exam.startTimeEndTimeInValid}")
    public boolean isTimeValid() {
        if (startTime != null && endTime != null) {
            return !startTime.isAfter(endTime);
        }
        return true;
    }
}
