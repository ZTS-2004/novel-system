package com.novel.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 聊天提问DTO
 */
@Data
public class ChatAskDTO {
    /**
     * 问题内容
     */
    @NotBlank(message = "问题不能为空")
    private String question;
    
    /**
     * 问题分类
     */
    private String category;
    
    /**
     * 返回结果数量限制
     */
    @Max(value = 50, message = "返回结果数量不能超过50条")
    private Integer limit;
}
