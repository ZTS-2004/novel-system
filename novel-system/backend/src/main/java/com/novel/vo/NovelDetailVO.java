package com.novel.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NovelDetailVO {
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
    private BigDecimal rating;
    private Integer ratingCount;
    private Integer latestChapterOrder;
    private String latestChapterTitle;
    private LocalDateTime updateTime;
    private List<ChapterVO> chapters;
    private Boolean isPurchased;
    private Boolean isSubscribed;
    private Integer subscribeCount;
    private String reviewReason;
}