package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.Notification;
import com.novel.exception.BizException;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.NotificationMapper;
import com.novel.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationServiceImpl implements NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Override
    public void sendNotification(Long userId, String type, String title, String content, Long relatedId, String relatedType) {
        if (type == null || type.trim().isEmpty()) {
            throw new BizException(400, "通知类型不能为空");
        }

        List<String> validTypes = Arrays.asList(
            "REVIEW", "AUTHOR_APPLY", "INCOME", "WITHDRAWAL", "SYSTEM",
            "NOVEL", "CHAPTER", "COMMENT", "COMMENT_REPLY", "COMMENT_LIKE",
            "CHAPTER_UPDATE", "RATING", "FEEDBACK"
        );
        if (!validTypes.contains(type)) {
            throw new BizException(400, "非法的通知类型: " + type);
        }

        logger.info("发送通知: userId={}, type={}, title={}, relatedId={}, relatedType={}",
            userId, type, title, relatedId, relatedType);

        int maxRetries = 3;
        int retryCount = 0;
        String lastError = null;

        while (retryCount < maxRetries) {
            try {
                Notification notification = new Notification();
                notification.setUserId(userId);
                notification.setType(type);
                notification.setTitle(title);
                notification.setContent(content);
                notification.setRelatedId(relatedId);
                notification.setRelatedType(relatedType);
                notification.setIsRead(0);
                notification.setRetryCount(retryCount);
                notification.setCreateTime(LocalDateTime.now());
                notificationMapper.insert(notification);
                return;
            } catch (Exception e) {
                lastError = e.getMessage();
                logger.warn("发送通知失败 (尝试 {}/{}): userId={}, type={}, error={}",
                    retryCount + 1, maxRetries, userId, type, e.getMessage());
                retryCount++;
                if (retryCount < maxRetries) {
                    try {
                        Thread.sleep(1000 * retryCount);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        Notification failedNotification = new Notification();
        failedNotification.setUserId(userId);
        failedNotification.setType(type);
        failedNotification.setTitle(title);
        failedNotification.setContent(content);
        failedNotification.setRelatedId(relatedId);
        failedNotification.setRelatedType(relatedType);
        failedNotification.setIsRead(0);
        failedNotification.setRetryCount(retryCount);
        failedNotification.setLastError(lastError);
        failedNotification.setCreateTime(LocalDateTime.now());
        notificationMapper.insert(failedNotification);
    }

    @Override
    public Page<Notification> getUserNotifications(Long userId, int page, int size) {
        Page<Notification> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreateTime);
        return notificationMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public int getUnreadCount(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0);
        long count = notificationMapper.selectCount(wrapper);
        return count > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) count;
    }

    @Override
    public void markAsRead(Long id, Long userId) {
        LambdaUpdateWrapper<Notification> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Notification::getId, id)
                .eq(Notification::getUserId, userId)
                .set(Notification::getIsRead, 1)
                .set(Notification::getReadTime, LocalDateTime.now());
        notificationMapper.update(null, wrapper);
    }

    @Override
    public void markAllAsRead(Long userId) {
        LambdaUpdateWrapper<Notification> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0)
                .set(Notification::getIsRead, 1)
                .set(Notification::getReadTime, LocalDateTime.now());
        notificationMapper.update(null, wrapper);
    }

    @Override
    public void deleteNotification(Long id, Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getId, id)
                .eq(Notification::getUserId, userId);
        notificationMapper.delete(wrapper);
    }

    @Override
    public Map<String, Object> getNotificationDetail(Long id, Long userId) {
        Notification notification = notificationMapper.selectById(id);
        if (notification == null || !notification.getUserId().equals(userId)) {
            return null;
        }

        Map<String, Object> detail = new HashMap<>();
        detail.put("notification", notification);

        if ("NOVEL".equals(notification.getRelatedType())) {
            Novel novel = novelMapper.selectById(notification.getRelatedId());
            if (novel != null) {
                detail.put("relatedObject", novel);
            }
        } else if ("CHAPTER".equals(notification.getRelatedType())) {
            Chapter chapter = chapterMapper.selectById(notification.getRelatedId());
            if (chapter != null) {
                detail.put("relatedObject", chapter);
            }
        }

        return detail;
    }

    @Override
    public Page<Notification> getAllNotifications(int page, int size, String keyword, String type, Integer isRead) {
        Page<Notification> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Notification::getTitle, keyword)
                    .or().like(Notification::getContent, keyword));
        }
        if (type != null && !type.trim().isEmpty()) {
            wrapper.eq(Notification::getType, type);
        }
        if (isRead != null) {
            wrapper.eq(Notification::getIsRead, isRead);
        }

        wrapper.orderByDesc(Notification::getCreateTime);
        return notificationMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public void deleteNotifications(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        notificationMapper.deleteBatchIds(ids);
    }

    @Override
    public void markAsReadForAdmin(Long id) {
        Notification notification = notificationMapper.selectById(id);
        if (notification != null && notification.getIsRead() == 0) {
            LambdaUpdateWrapper<Notification> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(Notification::getId, id)
                    .set(Notification::getIsRead, 1)
                    .set(Notification::getReadTime, LocalDateTime.now());
            notificationMapper.update(null, wrapper);
        }
    }
}
