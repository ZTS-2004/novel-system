package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.common.enums.ErrorCode;
import com.novel.exception.BizException;
import com.novel.service.CommentService;
import com.novel.vo.CommentVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/novels/{novelId}/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping
    public Result<Void> addComment(
            @PathVariable Long novelId,
            @RequestBody AddCommentRequest request,
            HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        commentService.addComment(userId, novelId, request.getContent(), request.getParentId());
        return Result.created(null);
    }

    @DeleteMapping("/{commentId}")
    public Result<Void> deleteComment(
            @PathVariable Long novelId,
            @PathVariable Long commentId,
            HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        commentService.deleteComment(userId, commentId);
        return Result.noContent();
    }

    @PutMapping("/{commentId}")
    public Result<Void> updateComment(
            @PathVariable Long novelId,
            @PathVariable Long commentId,
            @RequestBody UpdateCommentRequest request,
            HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        commentService.updateComment(userId, commentId, request.getContent());
        return Result.success(null);
    }

    @PostMapping("/{commentId}/like")
    public Result<Void> likeComment(
            @PathVariable Long novelId,
            @PathVariable Long commentId,
            HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        commentService.likeComment(userId, commentId);
        return Result.success(null);
    }

    @DeleteMapping("/{commentId}/like")
    public Result<Void> unlikeComment(
            @PathVariable Long novelId,
            @PathVariable Long commentId,
            HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        commentService.unlikeComment(userId, commentId);
        return Result.success(null);
    }

    @GetMapping
    public Result<PageResult<CommentVO>> getComments(
            @PathVariable Long novelId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "desc") String sort,
            HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        return Result.success(commentService.getComments(novelId, page, size, sort, userId));
    }

    @GetMapping("/{commentId}")
    public Result<CommentVO> getCommentById(
            @PathVariable Long novelId,
            @PathVariable Long commentId) {
        return Result.success(commentService.getCommentById(commentId));
    }

    @GetMapping("/{commentId}/replies")
    public Result<java.util.List<CommentVO>> getCommentReplies(
            @PathVariable Long novelId,
            @PathVariable Long commentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return Result.success(commentService.getRepliesByParentId(commentId, page, size));
    }

    public static class AddCommentRequest {
        @jakarta.validation.constraints.NotBlank(message = "评论内容不能为空")
        @jakarta.validation.constraints.Size(max = 1000, message = "评论内容不能超过1000字")
        private String content;
        private Long parentId;

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Long getParentId() { return parentId; }
        public void setParentId(Long parentId) { this.parentId = parentId; }
    }

    public static class UpdateCommentRequest {
        @jakarta.validation.constraints.NotBlank(message = "评论内容不能为空")
        @jakarta.validation.constraints.Size(max = 1000, message = "评论内容不能超过1000字")
        private String content;

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }
}
