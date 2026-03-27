package com.novel.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentVO {
    private Long id;
    private Long novelId;
    private Long userId;
    private String username;
    private String content;
    private Integer likes;
    private Long replyTo;
    private String replyToUsername;
    private Integer status;
    private Boolean isLiked;
    private Integer replyCount;
    private List<CommentReplyVO> replies;
    private LocalDateTime createTime;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CommentReplyVO {
        private Long id;
        private Long userId;
        private String username;
        private String content;
        private String replyToUsername;
        private Integer likes;
        private Boolean isLiked;
        private LocalDateTime createTime;
    }
}
