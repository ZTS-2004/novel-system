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
public class RecentUpdateVO {
    private Long novelId;
    private String novelTitle;
    private String category;
    private String authorName;
    private Long latestChapterId;
    private String latestChapterTitle;
    private LocalDateTime updateTime;
}
