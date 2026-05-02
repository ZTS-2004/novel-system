package com.novel.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 更新小说封面DTO
 */
@Data
public class UpdateNovelCoverDTO {
    /**
     * 封面图片URL
     */
    @NotBlank(message = "封面图片不能为空")
    private String cover;
}
