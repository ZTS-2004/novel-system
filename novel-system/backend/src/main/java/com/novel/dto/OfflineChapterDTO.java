package com.novel.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 章节下架DTO
 */
@Data
public class OfflineChapterDTO {
    /**
     * 下架原因
     */
    private String reason;
    
    /**
     * 操作人ID
     */
    @NotNull(message = "操作人ID不能为空")
    private Long operatorId;
}