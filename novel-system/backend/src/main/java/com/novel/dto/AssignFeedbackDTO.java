package com.novel.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignFeedbackDTO {
    @NotNull(message = "处理人ID不能为空")
    private Long handlerId;
    private String handlerName;
    private String department;
    private String assignNote;
}
