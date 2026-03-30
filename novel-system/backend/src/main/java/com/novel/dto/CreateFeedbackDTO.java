package com.novel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateFeedbackDTO {
    @NotBlank(message = "反馈类型不能为空")
    private String type;

    @NotNull(message = "反馈对象ID不能为空")
    private Long targetId;

    @NotBlank(message = "反馈对象标题不能为空")
    private String targetTitle;

    private Integer priority = 2;

    @NotBlank(message = "反馈内容不能为空")
    private String content;

    private String images;
}
