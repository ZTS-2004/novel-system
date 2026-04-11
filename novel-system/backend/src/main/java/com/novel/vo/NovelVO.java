package com.novel.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NovelVO {
    private Long id;
    private String title;
    private String cover;
    private String category;
    private String intro;
    private Long authorId;
    private String authorName;
    private String authorAvatar;
    private BigDecimal price;
    private Integer status;
    private Integer readCount;
    private Integer wordCount;
    private Integer chapterCount;
    private Integer collectCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String reviewReason;
    private Integer relevance;
}