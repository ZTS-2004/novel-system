package com.novel.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AuthorApplyVO {
    private Long id;
    private Long userId;
    private String username;
    private String penName;
    private String avatar;
    private String email;
    private Integer status;
    private String statusText;
    private String reason;
    private String rejectReason;
    private String adminName;
    private LocalDateTime createTime;
    private LocalDateTime handleTime;
}
