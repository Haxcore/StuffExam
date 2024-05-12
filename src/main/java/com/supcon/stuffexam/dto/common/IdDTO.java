package com.supcon.stuffexam.dto.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * id DTO
 */
@Data
public class IdDTO {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "ID", required = true, example = "1")
    @NotNull(message = "{ID}：{}")
    private Long id;

}
