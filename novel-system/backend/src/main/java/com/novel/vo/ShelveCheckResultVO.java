package com.novel.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShelveCheckResultVO {
    private Boolean canShelve;
    private String reason;
    private Integer novelStatus;
    private Integer approvedChapterCount;
    private Integer pendingChapterCount;
    private Integer rejectedChapterCount;
    private Integer totalChapterCount;
}