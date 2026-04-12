package com.novel.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BatchReviewDTO {
    @NotNull(message = "审核目标ID列表不能为空")
    private List<Long> targetIds;

    @NotNull(message = "目标类型不能为空")
    private String targetType;

    @NotNull(message = "审核结果不能为空")
    private Integer result;

    private String reason;
}
