package com.novel.dto;

import lombok.Data;

@Data
public class ChatAskDTO {
    private String question;
    private String category;
    private Integer limit;
}
