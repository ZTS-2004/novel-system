package com.novel.service;

import com.novel.common.PageResult;
import com.novel.vo.CommentVO;
import java.util.Map;

public interface CommentService {
    PageResult<CommentVO> getCommentsByNovelId(Long novelId, Integer page, Integer size, String sort, Long userId);
    CommentVO addComment(Long userId, String username, Long novelId, String content);
    CommentVO replyComment(Long userId, String username, Long novelId, Long commentId, String content);
    void deleteComment(Long userId, Long commentId, String role);
    Map<String, Object> toggleLike(Long commentId, Long userId);
    PageResult<CommentVO.CommentReplyVO> getReplies(Long commentId, Integer page, Integer size, Long userId);
}
