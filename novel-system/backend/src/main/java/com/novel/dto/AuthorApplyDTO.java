package com.novel.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 作者申请DTO
 */
@Data
public class AuthorApplyDTO {
    /**
     * 笔名
     */
    @NotBlank(message = "笔名不能为空")
    private String penName;
    
    /**
     * 申请理由
     */
    private String reason;
}