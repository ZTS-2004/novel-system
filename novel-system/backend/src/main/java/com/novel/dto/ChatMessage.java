package com.novel.dto;

import lombok.Data;

@Data
public class ChatMessage {
    private String role;
    private String content;
    private Long timestamp;
}