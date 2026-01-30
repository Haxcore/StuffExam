package com.supcon.stuffexam.dto.alg;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import java.util.List;

@Data
public class AlgGetTaskStatusResponseDTO {
    private List<Integer> codes;

    @JsonAlias(value = {"task_ids", "taskIds"})
    private List<String> taskIds;

    private List<String> msg;

    private List<List<String>> data;

    private String bucket;

    private String object;
}
