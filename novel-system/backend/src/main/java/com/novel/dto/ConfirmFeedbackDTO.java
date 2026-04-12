package com.novel.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConfirmFeedbackDTO {
    @NotNull(message = "确认结果不能为空")
    private Boolean satisfied;
    private String userComment;
}
