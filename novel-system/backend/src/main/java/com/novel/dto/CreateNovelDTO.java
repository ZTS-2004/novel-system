package com.novel.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateNovelDTO {
    @NotBlank(message = "小说标题不能为空")
    private String title;

    private String cover;

    @NotBlank(message = "小说分类不能为空")
    private String category;

    private String intro;

    @DecimalMin(value = "0", message = "整本定价最低0书币（免费）")
    @DecimalMax(value = "500", message = "整本定价最高500书币")
    private BigDecimal price = BigDecimal.ZERO;
}