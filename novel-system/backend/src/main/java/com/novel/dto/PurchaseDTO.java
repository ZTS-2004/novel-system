package com.novel.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PurchaseDTO {
    @NotNull(message = "小说ID不能为空")
    private Long novelId;

    private Long chapterId;

    private Integer purchaseType;
}