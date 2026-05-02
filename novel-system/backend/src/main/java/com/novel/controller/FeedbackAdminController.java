package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.dto.AssignFeedbackDTO;
import com.novel.dto.HandleFeedbackDTO;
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
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "id") String sortField,
            @RequestParam(required = false, defaultValue = "desc") String sortOrder) {
        checkAdmin(role);
        Page<FeedbackVO> result = feedbackService.getAllFeedbacks(page, size, type, status, priority, keyword, sortField, sortOrder);
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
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

    @PostMapping("/{id}/classify")
    public Result<Void> classifyFeedback(
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @RequestBody java.util.Map<String, String> body) {
        checkAdmin(role);
        User admin = userMapper.selectById(userId);
        String category = body.get("category");
        if (category == null || category.isEmpty()) return Result.badRequest("分类不能为空");
        feedbackService.classifyFeedback(id, category, userId, admin != null ? admin.getUsername() : "ADMIN");
        return Result.success();
    }

    @PostMapping("/{id}/assign")
    public Result<Void> assignFeedback(
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody AssignFeedbackDTO dto) {
        checkAdmin(role);
        User admin = userMapper.selectById(userId);
        feedbackService.assignFeedback(id, dto, userId, admin != null ? admin.getUsername() : "ADMIN");
        return Result.success();
    }

    @PostMapping("/{id}/resolve")
    public Result<Void> resolveFeedback(
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @RequestBody java.util.Map<String, String> body) {
        checkAdmin(role);
        User admin = userMapper.selectById(userId);
        String handleResult = body.get("handleResult");
        if (handleResult == null || handleResult.isEmpty()) return Result.badRequest("处理结果不能为空");
        feedbackService.resolveFeedback(id, handleResult, userId, admin != null ? admin.getUsername() : "ADMIN");
        return Result.success();
    }

    @PostMapping("/{id}/close")
    public Result<Void> closeFeedback(
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        checkAdmin(role);
        User admin = userMapper.selectById(userId);
        feedbackService.closeFeedback(id, userId, admin != null ? admin.getUsername() : "ADMIN");
        return Result.success();
    }

    @GetMapping("/{id}/logs")
    public Result<List<FeedbackLogVO>> getFeedbackLogs(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        return Result.success(feedbackService.getFeedbackLogs(id));
    }

    @GetMapping("/department/{department}")
    public Result<PageResult<FeedbackVO>> getDepartmentFeedbacks(
            @RequestAttribute("role") String role,
            @PathVariable String department,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Integer status) {
        checkAdmin(role);
        Page<FeedbackVO> result = feedbackService.getDepartmentFeedbacks(department, page, size, status);
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    @PostMapping("/auto-classify")
    public Result<String> autoClassify(
            @RequestAttribute("role") String role,
            @RequestBody java.util.Map<String, String> body) {
        checkAdmin(role);
        String content = body.get("content");
        String type = body.get("type");
        return Result.success(feedbackService.autoClassify(content, type));
    }

    private void checkAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new BizException("无权限访问");
        }
    }
}
