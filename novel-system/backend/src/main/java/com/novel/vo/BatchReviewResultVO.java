package com.novel.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class BatchReviewResultVO {
    private int totalCount;
    private int successCount;
    private int failCount;
    private List<Long> successIds;
    private List<Long> failIds;
    private List<String> failReasons;
}
