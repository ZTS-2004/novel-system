package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Result;
import com.novel.entity.Notification;
import com.novel.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationPublicController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/active")
    public Result<List<Notification>> getActiveNotifications() {
        List<Notification> notifications = notificationService.getActiveNotifications();
        return Result.success(notifications);
    }

    @GetMapping("/published")
    public Result<Page<Notification>> getPublishedNotifications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Notification> result = notificationService.getPublishedNotifications(page, size);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Notification> getNotificationDetail(@PathVariable Long id) {
        Notification notification = notificationService.getNotificationById(id);
        if (notification == null) {
            return Result.notFound("通知不存在");
        }
        if (notification.getStatus() != 1) {
            return Result.notFound("通知不存在或未发布");
        }
        return Result.success(notification);
    }
}