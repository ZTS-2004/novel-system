package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.dto.HandleFeedbackDTO;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.UserMapper;
import com.novel.service.FeedbackService;
import com.novel.vo.FeedbackVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/feedbacks")
public class FeedbackAdminController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private UserMapper userMapper;

    @GetMapping
    public Result<PageResult<FeedbackVO>> getFeedbackList(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer priority,
            @RequestParam(required = false) String keyword) {
        checkAdmin(role);
        Page<FeedbackVO> result = feedbackService.getAllFeedbacks(page, size, type, status, priority, keyword);
        return Result.success(PageResult.<FeedbackVO>builder()
                .records(result.getRecords())
                .total(result.getTotal())
                .page(page)
                .size(size)
                .build());
    }

    @GetMapping("/{id}")
    public Result<FeedbackVO> getFeedbackDetail(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        return Result.success(feedbackService.getFeedbackById(id));
    }

    @PostMapping("/{id}/handle")
    public Result<Void> handleFeedback(
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody HandleFeedbackDTO dto) {
        checkAdmin(role);
        User admin = userMapper.selectById(userId);
        if (admin == null) {
            throw new BizException("管理员不存在");
        }
        feedbackService.handleFeedback(id, dto, userId, admin.getUsername());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteFeedback(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        feedbackService.deleteFeedback(id);
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> batchDeleteFeedbacks(
            @RequestAttribute("role") String role,
            @RequestBody List<Long> ids) {
        checkAdmin(role);
        feedbackService.batchDeleteFeedbacks(ids);
        return Result.success();
    }

    private void checkAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new BizException("无权限访问");
        }
    }
}
