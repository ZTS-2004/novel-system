package com.novel.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SatisfactionDTO {
    @NotNull(message = "评分不能为空")
    private Integer rating;
    private String comment;
    private String tags;
}
