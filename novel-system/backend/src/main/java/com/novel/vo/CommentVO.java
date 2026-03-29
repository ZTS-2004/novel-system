package com.novel.vo;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CommentVO {
    private Long id;
    private Long novelId;
    private Long userId;
    private String username;
    private String avatar;
    private String penName;
    private Long parentId;
    private String content;
    private Integer likeCount;
    private Boolean isLiked;
    private LocalDateTime createTime;
    private List<CommentVO> replies;
    private Integer replyCount;
}
