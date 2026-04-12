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
    private String realName;
    private String idCard;
    private String idCardFront;
    private String idCardBack;
    private String qualificationDocs;
    private Integer identityVerified;
    private String writingSample;
    private Integer writingScore;
    private String writingComment;
    private String category;
    private String contractNo;
    private LocalDateTime contractDate;
}
