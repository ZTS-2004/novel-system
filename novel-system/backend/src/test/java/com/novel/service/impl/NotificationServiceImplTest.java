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
import com.novel.util.MybatisPlusTestHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NotificationServiceImplTest {

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private ChapterMapper chapterMapper;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private Notification testNotification;
    private static final Long TEST_USER_ID = 1L;

    @BeforeAll
    static void initMybatisPlusCache() {
        MybatisPlusTestHelper.initCache();
    }

    @BeforeEach
    void setUp() {
        testNotification = new Notification();
        testNotification.setId(1L);
        testNotification.setUserId(TEST_USER_ID);
        testNotification.setType("SYSTEM");
        testNotification.setTitle("系统通知");
        testNotification.setContent("测试内容");
        testNotification.setIsRead(0);
        testNotification.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("发送通知 - 成功")
    void testSendNotificationSuccess() {
        when(notificationMapper.insert(any(Notification.class))).thenReturn(1);

        assertDoesNotThrow(() -> notificationService.sendNotification(
                TEST_USER_ID, "SYSTEM", "系统通知", "测试内容", null, null));

        verify(notificationMapper).insert(any(Notification.class));
    }

    @Test
    @DisplayName("发送通知 - 类型为空抛异常")
    void testSendNotificationTypeEmpty() {
        BizException exception = assertThrows(BizException.class, () ->
                notificationService.sendNotification(TEST_USER_ID, "", "标题", "内容", null, null));
        assertEquals(400, exception.getCode());
    }

    @Test
    @DisplayName("发送通知 - 类型为null抛异常")
    void testSendNotificationTypeNull() {
        BizException exception = assertThrows(BizException.class, () ->
                notificationService.sendNotification(TEST_USER_ID, null, "标题", "内容", null, null));
        assertEquals(400, exception.getCode());
    }

    @Test
    @DisplayName("发送通知 - 非法类型抛异常")
    void testSendNotificationInvalidType() {
        BizException exception = assertThrows(BizException.class, () ->
                notificationService.sendNotification(TEST_USER_ID, "INVALID_TYPE", "标题", "内容", null, null));
        assertEquals(400, exception.getCode());
        assertTrue(exception.getMessage().contains("非法"));
    }

    @Test
    @DisplayName("发送通知 - 各种合法类型")
    void testSendNotificationValidTypes() {
        when(notificationMapper.insert(any(Notification.class))).thenReturn(1);

        String[] validTypes = {"REVIEW", "AUTHOR_APPLY", "INCOME", "WITHDRAWAL", "SYSTEM",
                "NOVEL", "CHAPTER", "COMMENT", "COMMENT_REPLY", "COMMENT_LIKE",
                "CHAPTER_UPDATE", "FEEDBACK"};

        for (String type : validTypes) {
            assertDoesNotThrow(() -> notificationService.sendNotification(
                    TEST_USER_ID, type, "标题", "内容", null, null));
        }

        verify(notificationMapper, times(validTypes.length)).insert(any(Notification.class));
    }

    @Test
    @DisplayName("获取用户通知列表 - 成功")
    void testGetUserNotificationsSuccess() {
        Page<Notification> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testNotification));

        when(notificationMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);

        Page<Notification> result = notificationService.getUserNotifications(TEST_USER_ID, 1, 10, null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("获取用户通知列表 - 按类型过滤")
    void testGetUserNotificationsWithFilter() {
        Page<Notification> mockPage = new Page<>(1, 10);
        when(notificationMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);

        Page<Notification> result = notificationService.getUserNotifications(TEST_USER_ID, 1, 10, "SYSTEM");

        assertNotNull(result);
    }

    @Test
    @DisplayName("获取未读数量 - 成功")
    void testGetUnreadCountSuccess() {
        when(notificationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(5L);

        int count = notificationService.getUnreadCount(TEST_USER_ID);

        assertEquals(5, count);
    }

    @Test
    @DisplayName("标记已读 - 成功")
    void testMarkAsReadSuccess() {
        when(notificationMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        assertDoesNotThrow(() -> notificationService.markAsRead(1L, TEST_USER_ID));
        verify(notificationMapper).update(any(), any(LambdaUpdateWrapper.class));
    }

    @Test
    @DisplayName("全部标记已读 - 成功")
    void testMarkAllAsReadSuccess() {
        when(notificationMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(3);

        assertDoesNotThrow(() -> notificationService.markAllAsRead(TEST_USER_ID));
        verify(notificationMapper).update(any(), any(LambdaUpdateWrapper.class));
    }

    @Test
    @DisplayName("删除通知 - 成功")
    void testDeleteNotificationSuccess() {
        when(notificationMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);

        assertDoesNotThrow(() -> notificationService.deleteNotification(1L, TEST_USER_ID));
        verify(notificationMapper).delete(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取通知详情 - NOVEL关联")
    void testGetNotificationDetailNovel() {
        testNotification.setRelatedId(10L);
        testNotification.setRelatedType("NOVEL");

        Novel novel = new Novel();
        novel.setId(10L);
        novel.setTitle("斗破苍穹");

        when(notificationMapper.selectById(1L)).thenReturn(testNotification);
        when(novelMapper.selectById(10L)).thenReturn(novel);

        Map<String, Object> detail = notificationService.getNotificationDetail(1L, TEST_USER_ID);

        assertNotNull(detail);
        assertEquals(testNotification, detail.get("notification"));
        assertEquals(novel, detail.get("relatedObject"));
    }

    @Test
    @DisplayName("获取通知详情 - CHAPTER关联")
    void testGetNotificationDetailChapter() {
        testNotification.setRelatedId(100L);
        testNotification.setRelatedType("CHAPTER");

        Chapter chapter = new Chapter();
        chapter.setId(100L);
        chapter.setTitle("第一章");

        when(notificationMapper.selectById(1L)).thenReturn(testNotification);
        when(chapterMapper.selectById(100L)).thenReturn(chapter);

        Map<String, Object> detail = notificationService.getNotificationDetail(1L, TEST_USER_ID);

        assertNotNull(detail);
        assertEquals(chapter, detail.get("relatedObject"));
    }

    @Test
    @DisplayName("获取通知详情 - 通知不存在返回null")
    void testGetNotificationDetailNotFound() {
        when(notificationMapper.selectById(999L)).thenReturn(null);

        Map<String, Object> detail = notificationService.getNotificationDetail(999L, TEST_USER_ID);

        assertNull(detail);
    }

    @Test
    @DisplayName("获取通知详情 - 用户不匹配返回null")
    void testGetNotificationDetailWrongUser() {
        when(notificationMapper.selectById(1L)).thenReturn(testNotification);

        Map<String, Object> detail = notificationService.getNotificationDetail(1L, 999L);

        assertNull(detail);
    }

    @Test
    @DisplayName("创建通知 - 标题为空抛异常")
    void testCreateNotificationTitleEmpty() {
        Notification notification = new Notification();
        notification.setTitle("");
        notification.setContent("内容");

        BizException exception = assertThrows(BizException.class, () -> notificationService.createNotification(notification));
        assertEquals(400, exception.getCode());
    }

    @Test
    @DisplayName("创建通知 - 内容为空抛异常")
    void testCreateNotificationContentEmpty() {
        Notification notification = new Notification();
        notification.setTitle("标题");
        notification.setContent("");

        BizException exception = assertThrows(BizException.class, () -> notificationService.createNotification(notification));
        assertEquals(400, exception.getCode());
    }

    @Test
    @DisplayName("创建通知 - 成功")
    void testCreateNotificationSuccess() {
        Notification notification = new Notification();
        notification.setTitle("标题");
        notification.setContent("内容");

        when(notificationMapper.insert(any(Notification.class))).thenReturn(1);

        Notification result = notificationService.createNotification(notification);

        assertNotNull(result);
        assertEquals(0, result.getStatus());
        assertEquals(0, result.getIsRead());
    }

    @Test
    @DisplayName("更新通知 - 成功")
    void testUpdateNotificationSuccess() {
        Notification existing = new Notification();
        existing.setId(1L);
        existing.setTitle("旧标题");
        existing.setContent("旧内容");

        Notification update = new Notification();
        update.setTitle("新标题");
        update.setContent("新内容");

        when(notificationMapper.selectById(1L)).thenReturn(existing);
        when(notificationMapper.updateById(any(Notification.class))).thenReturn(1);

        Notification result = notificationService.updateNotification(1L, update);

        assertNotNull(result);
        assertEquals("新标题", result.getTitle());
        assertEquals("新内容", result.getContent());
    }

    @Test
    @DisplayName("更新通知 - 不存在抛异常")
    void testUpdateNotificationNotFound() {
        when(notificationMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> notificationService.updateNotification(999L, new Notification()));
        assertEquals(404, exception.getCode());
    }

    @Test
    @DisplayName("发布通知 - 成功")
    void testPublishNotificationSuccess() {
        Notification notification = new Notification();
        notification.setId(1L);
        notification.setStatus(0);

        when(notificationMapper.selectById(1L)).thenReturn(notification);
        when(notificationMapper.updateById(any(Notification.class))).thenReturn(1);

        assertDoesNotThrow(() -> notificationService.publishNotification(1L));
    }

    @Test
    @DisplayName("发布通知 - 不存在抛异常")
    void testPublishNotificationNotFound() {
        when(notificationMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> notificationService.publishNotification(999L));
        assertEquals(404, exception.getCode());
    }

    @Test
    @DisplayName("批量删除通知 - 空列表不操作")
    void testDeleteNotificationsEmptyList() {
        notificationService.deleteNotifications(Collections.emptyList());

        verify(notificationMapper, never()).deleteBatchIds(anyList());
    }

    @Test
    @DisplayName("批量删除通知 - null不操作")
    void testDeleteNotificationsNull() {
        notificationService.deleteNotifications(null);

        verify(notificationMapper, never()).deleteBatchIds(anyList());
    }

    @Test
    @DisplayName("获取所有通知 - 带关键词过滤")
    void testGetAllNotificationsWithKeyword() {
        Page<Notification> mockPage = new Page<>(1, 10);
        when(notificationMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);

        Page<Notification> result = notificationService.getAllNotifications(1, 10, "测试", null, null);

        assertNotNull(result);
    }
}
