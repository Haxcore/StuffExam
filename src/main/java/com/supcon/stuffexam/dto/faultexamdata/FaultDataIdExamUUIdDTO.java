package com.supcon.stuffexam.dto.faultexamdata;

import lombok.Data;

/**
 * 操作考试提交试卷时，需要传递FaultData的id以及开始考试时提交的uuid
 */
@Data
public class FaultDataIdExamUUIdDTO {
    private Long faultDataId;

    private String uuid;
}
