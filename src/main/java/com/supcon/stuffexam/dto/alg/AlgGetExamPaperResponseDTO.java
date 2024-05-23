package com.supcon.stuffexam.dto.alg;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

/**
 * http://10.16.11.25:8098/api/exam/get_exam_paper接口返回体
 */
@Data
public class AlgGetExamPaperResponseDTO {
    private Integer code;

    private String msg;

    @JsonAlias(value = {"task_id", "taskId"})
    private String taskId;
}
