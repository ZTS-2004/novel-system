package com.novel.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NovelRankVO {
    private Long novelId;
    private String novelTitle;
    private String author;
    private Long viewCount;
    private Long likeCount;
    private Long favoriteCount;
    private Long chapterCount;
}
