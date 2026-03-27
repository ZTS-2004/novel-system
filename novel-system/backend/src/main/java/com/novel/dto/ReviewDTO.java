package com.novel.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewDTO {
    @NotNull(message = "审核结果不能为空")
    private Integer result;

    private String reason;
}