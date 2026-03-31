package com.novel.dto;

import lombok.Data;
import java.util.List;

@Data
public class ChatRequest {
    private String sessionId;
    private String message;
    private String intentType;
    private List<ChatMessage> history;
}