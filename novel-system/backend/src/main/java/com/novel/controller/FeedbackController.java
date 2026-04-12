package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.dto.ConfirmFeedbackDTO;
import com.novel.dto.CreateFeedbackDTO;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.UserMapper;
import com.novel.service.FeedbackService;
import com.novel.vo.FeedbackLogVO;
import com.novel.vo.FeedbackVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private UserMapper userMapper;

    @PostMapping
    public Result<Void> createFeedback(
            @Valid @RequestBody CreateFeedbackDTO dto,
            @RequestAttribute("userId") Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        feedbackService.createFeedback(userId, user.getUsername(), dto);
        return Result.success();
    }

    @GetMapping("/my")
    public Result<PageResult<FeedbackVO>> getMyFeedbacks(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<FeedbackVO> result = feedbackService.getUserFeedbacks(userId, page, size);
        return Result.success(PageResult.<FeedbackVO>builder()
                .records(result.getRecords())
                .total(result.getTotal())
                .page(page)
                .size(size)
                .build());
    }

    @GetMapping("/{id}")
    public Result<FeedbackVO> getFeedbackDetail(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId) {
        FeedbackVO feedback = feedbackService.getFeedbackById(id);
        if (feedback != null && !feedback.getUserId().equals(userId)) {
            throw new BizException("无权限查看此反馈");
        }
        return Result.success(feedback);
    }

    @PostMapping("/{id}/confirm")
    public Result<Boolean> confirmFeedback(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ConfirmFeedbackDTO dto) {
        return Result.success(feedbackService.confirmFeedback(id, userId, dto));
    }

    @GetMapping("/{id}/logs")
    public Result<List<FeedbackLogVO>> getFeedbackLogs(@PathVariable Long id) {
        return Result.success(feedbackService.getFeedbackLogs(id));
    }
}
