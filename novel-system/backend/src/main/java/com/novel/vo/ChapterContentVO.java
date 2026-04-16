package com.novel.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterContentVO {
    private Long id;
    private Long novelId;
    private String novelTitle;
    private String title;
    private String content;
    private Integer wordCount;
    private Integer chapterOrder;
    private Boolean isPurchased;
    private Boolean isFree;
    private Boolean isVip;
    private Boolean canRead;
    private Boolean locked;
    private Boolean needLogin;
    private BigDecimal price;
    private BigDecimal novelPrice;
    private BigDecimal chapterPrice;
    private Boolean isPreview;
}