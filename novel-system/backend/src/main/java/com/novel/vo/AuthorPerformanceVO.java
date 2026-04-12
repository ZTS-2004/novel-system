package com.novel.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AuthorPerformanceVO {
    private Long authorId;
    private String penName;
    private Integer totalNovels;
    private Integer publishedNovels;
    private Integer totalChapters;
    private Long totalWords;
    private Long totalReadCount;
    private BigDecimal totalIncome;
    private Integer totalFavorites;
    private Integer totalComments;
    private BigDecimal avgNovelRating;
    private Integer activeDays;
    private LocalDateTime lastPublishTime;
    private String performanceLevel;
}
