package com.novel.service;

import com.novel.common.PageResult;
import com.novel.vo.CommentVO;

import java.util.List;

public interface CommentService {
    void addComment(Long userId, Long novelId, String content, Long parentId);
    void deleteComment(Long userId, Long commentId);
    void updateComment(Long userId, Long commentId, String content);
    void likeComment(Long userId, Long commentId);
    void unlikeComment(Long userId, Long commentId);
    PageResult<CommentVO> getComments(Long novelId, Integer page, Integer size, String sort, Long userId);
    CommentVO getCommentById(Long commentId);
    List<CommentVO> getRepliesByParentId(Long parentId, Integer page, Integer size);
}
