package com.novel.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private Boolean canRead;
}