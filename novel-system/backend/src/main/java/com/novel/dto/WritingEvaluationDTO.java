package com.novel.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 写作评价DTO
 */
@Data
public class WritingEvaluationDTO {
    /**
     * 写作评分（0-100分）
     */
    @Min(value = 0, message = "评分最低为0分")
    @Max(value = 100, message = "评分最高为100分")
    private Integer writingScore;
    
    /**
     * 评价内容
     */
    private String writingComment;
}
