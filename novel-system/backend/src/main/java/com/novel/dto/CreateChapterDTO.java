package com.novel.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateChapterDTO {
    private Long novelId;

    @NotBlank(message = "章节标题不能为空")
    private String title;

    @NotBlank(message = "章节内容不能为空")
    private String content;

    private Integer chapterOrder;
}