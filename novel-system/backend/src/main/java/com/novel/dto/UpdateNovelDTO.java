package com.novel.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class UpdateNovelDTO {
    @NotBlank(message = "小说标题不能为空")
    private String title;

    private String cover;

    @NotBlank(message = "小说分类不能为空")
    private String category;

    private String intro;

    private BigDecimal price;
}