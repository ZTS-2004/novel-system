package com.novel.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class ChatAskVO {
    private String answer;
    private List<Map<String, Object>> novels;
    private Map<String, Object> stats;
}
