package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Result;
import com.novel.entity.Notification;
import com.novel.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users/me/notifications")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public Result<Map<String, Object>> getNotifications(
            @RequestAttribute(value = "userId", required = false) Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type) {
        logger.info("获取用户通知列表: userId={}, page={}, size={}, type={}", userId, page, size, type);
        
        if (userId == null) {
            logger.info("用户未登录，返回空通知列表");
            Map<String, Object> result = new HashMap<>();
            result.put("records", Collections.emptyList());
            result.put("total", 0);
            result.put("unreadCount", 0);
            return Result.success(result);
        }
        
        Page<Notification> pageResult = notificationService.getUserNotifications(userId, page, size, type);
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("unreadCount", notificationService.getUnreadCount(userId));
        
        logger.info("通知列表查询成功: 总数={}, 未读={}", pageResult.getTotal(), result.get("unreadCount"));
        return Result.success(result);
    }

    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount(@RequestAttribute(value = "userId", required = false) Long userId) {
        if (userId == null) {
            return Result.success(0);
        }
        return Result.success(notificationService.getUnreadCount(userId));
    }

    @PatchMapping("/{id}/read")
    public Result<Void> markAsRead(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId) {
        notificationService.markAsRead(id, userId);
        return Result.noContent();
    }

    @PatchMapping("/read-all")
    public Result<Void> markAllAsRead(@RequestAttribute("userId") Long userId) {
        notificationService.markAllAsRead(userId);
        return Result.noContent();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteNotification(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId) {
        notificationService.deleteNotification(id, userId);
        return Result.noContent();
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getNotificationDetail(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId) {
        Map<String, Object> detail = notificationService.getNotificationDetail(id, userId);
        if (detail == null) {
            return Result.notFound("通知不存在");
        }
        return Result.success(detail);
    }
}
