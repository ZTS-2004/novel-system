package com.novel.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadingHistoryVO {
    private Long id;
    private Long novelId;
    private String novelTitle;
    private String novelCover;
    private String authorName;
    private Long chapterId;
    private String chapterTitle;
    private Integer chapterOrder;
    private Integer progress;
    private LocalDateTime updateTime;
}
