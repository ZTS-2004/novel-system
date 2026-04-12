package com.novel.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ContentCheckResultVO {
    private boolean passed;
    private String riskLevel;
    private List<String> riskItems;
    private String suggestion;

    public static ContentCheckResultVO pass() {
        return ContentCheckResultVO.builder()
                .passed(true)
                .riskLevel("NONE")
                .riskItems(List.of())
                .suggestion("内容合规，可进入审核流程")
                .build();
    }

    public static ContentCheckResultVO reject(String riskLevel, List<String> riskItems, String suggestion) {
        return ContentCheckResultVO.builder()
                .passed(false)
                .riskLevel(riskLevel)
                .riskItems(riskItems)
                .suggestion(suggestion)
                .build();
    }
}
