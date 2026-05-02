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
public class ChapterVO {
    private Long id;
    private Long novelId;
    private String novelTitle;
    private String authorName;
    private String title;
    private String content;
    private Integer chapterOrder;
    private String volumeName;
    private Integer wordCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String reviewReason;
    private Boolean isFree;
    private Boolean isPurchased;
    private Boolean isVip;
    private BigDecimal price;
    private BigDecimal novelPrice;
    private BigDecimal remainingPrice;
}