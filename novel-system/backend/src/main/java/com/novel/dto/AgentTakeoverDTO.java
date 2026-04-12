package com.novel.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AgentTakeoverDTO {
    @NotBlank(message = "会话ID不能为空")
    private String sessionId;
    private String reason;
}
