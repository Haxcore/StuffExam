package com.supcon.stuffexam.dto.alg;

import lombok.Data;

import java.util.List;

/**
 * 算法返回DTO
 */
@Data
public class AlgResultResponseDTO {

    private Integer code;

    private String msg;

    private List<QuestionDTO> data;
}
