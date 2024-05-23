package com.supcon.stuffexam.dto.alg;

import lombok.Data;

import java.util.List;

@Data
public class AlgGetTaskStatusResponseDTO {
    private Integer code;

    private String msg;

    private Integer status;

    private List<List<QuestionDTO>> data;
}
