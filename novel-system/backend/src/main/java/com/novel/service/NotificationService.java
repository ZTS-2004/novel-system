package com.novel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.entity.Notification;
import java.util.List;
import java.util.Map;

public interface NotificationService {
    void sendNotification(Long userId, String type, String title, String content, Long relatedId, String relatedType);
    Page<Notification> getUserNotifications(Long userId, int page, int size, String type);
    int getUnreadCount(Long userId);
    void markAsRead(Long id, Long userId);
    void markAllAsRead(Long userId);
    void deleteNotification(Long id, Long userId);
    Map<String, Object> getNotificationDetail(Long id, Long userId);
    Page<Notification> getAllNotifications(int page, int size, String keyword, String type, Integer isRead);
    void deleteNotifications(List<Long> ids);
    void markAsReadForAdmin(Long id);

    Notification createNotification(Notification notification);
    Notification updateNotification(Long id, Notification notification);
    void publishNotification(Long id);
    void deleteNotificationForAdmin(Long id);
    Notification getNotificationById(Long id);
    Page<Notification> getPublishedNotifications(int page, int size);
    List<Notification> getActiveNotifications();
}
