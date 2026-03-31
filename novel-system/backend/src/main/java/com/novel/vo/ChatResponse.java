package com.novel.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ChatResponse {
    private String sessionId;
    private String message;
    private String messageType;
    private String intentType;
    private List<QuickReply> quickReplies;
    private Boolean canTransfer;
    private LocalDateTime timestamp;

    @Data
    public static class QuickReply {
        private String keyword;
        private String content;
    }
}