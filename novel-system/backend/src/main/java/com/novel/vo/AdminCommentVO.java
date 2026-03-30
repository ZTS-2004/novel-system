package com.novel.vo;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class AdminCommentVO {
    private Long id;
    private Long novelId;
    private String novelTitle;
    private Long userId;
    private String username;
    private String avatar;
    private Long parentId;
    private String content;
    private Integer likeCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Boolean isReply;
    private String parentContent;
}