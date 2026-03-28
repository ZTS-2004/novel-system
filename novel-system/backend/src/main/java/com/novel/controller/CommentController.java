package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.service.CommentService;
import com.novel.vo.CommentVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/novels/{novelId}/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @GetMapping
    public Result<PageResult<CommentVO>> getComments(
            @PathVariable Long novelId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "time") String sort,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(commentService.getCommentsByNovelId(novelId, page, size, sort, userId));
    }

    @PostMapping
    public Result<CommentVO> addComment(
            @PathVariable Long novelId,
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        String username = (String) request.getAttribute("username");
        return Result.success(commentService.addComment(userId, username, novelId, body.get("content")));
    }

    @PostMapping("/{commentId}/replies")
    public Result<CommentVO> replyComment(
            @PathVariable Long novelId,
            @PathVariable Long commentId,
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        String username = (String) request.getAttribute("username");
        return Result.success(commentService.replyComment(userId, username, novelId, commentId, body.get("content")));
    }

    @GetMapping("/{commentId}/replies")
    public Result<PageResult<CommentVO.CommentReplyVO>> getReplies(
            @PathVariable Long novelId,
            @PathVariable Long commentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(commentService.getReplies(commentId, page, size, userId));
    }

    @DeleteMapping("/{commentId}")
    public Result<Void> deleteComment(
            @PathVariable Long novelId,
            @PathVariable Long commentId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        commentService.deleteComment(userId, commentId, role);
        return Result.noContent();
    }

    @PostMapping("/{commentId}/like")
    public Result<Map<String, Object>> toggleLike(
            @PathVariable Long novelId,
            @PathVariable Long commentId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        return Result.success(commentService.toggleLike(commentId, userId));
    }
}
