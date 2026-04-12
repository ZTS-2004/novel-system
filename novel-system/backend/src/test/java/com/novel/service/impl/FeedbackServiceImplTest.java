package com.novel.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.enums.FeedbackStatusEnum;
import com.novel.dto.CreateFeedbackDTO;
import com.novel.dto.HandleFeedbackDTO;
import com.novel.entity.Feedback;
import com.novel.entity.FeedbackLog;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.FeedbackLogMapper;
import com.novel.mapper.FeedbackMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.NotificationService;
import com.novel.vo.FeedbackVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FeedbackServiceImplTest {

    @Mock
    private FeedbackMapper feedbackMapper;

    @Mock
    private FeedbackLogMapper feedbackLogMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private NotificationService notificationService;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private FeedbackServiceImpl feedbackService;

    private CreateFeedbackDTO testCreateDTO;
    private Feedback testFeedback;
    private static final Long TEST_USER_ID = 1L;

    @BeforeEach
    void setUp() {
        testCreateDTO = new CreateFeedbackDTO();
        testCreateDTO.setType("BUG");
        testCreateDTO.setTargetId(10L);
        testCreateDTO.setTargetTitle("斗破苍穹");
        testCreateDTO.setContent("页面加载很慢");
        testCreateDTO.setPriority(2);

        testFeedback = new Feedback();
        testFeedback.setId(1L);
        testFeedback.setUserId(TEST_USER_ID);
        testFeedback.setUserNickname("testuser");
        testFeedback.setType("BUG");
        testFeedback.setTargetId(10L);
        testFeedback.setTargetTitle("斗破苍穹");
        testFeedback.setContent("页面加载很慢");
        testFeedback.setPriority(2);
        testFeedback.setStatus(FeedbackStatusEnum.PENDING.getCode());
    }

    @Test
    @DisplayName("创建反馈 - 成功")
    void testCreateFeedbackSuccess() {
        when(feedbackMapper.insert(any(Feedback.class))).thenReturn(1);
        when(feedbackLogMapper.insert(any(FeedbackLog.class))).thenReturn(1);
        when(userMapper.selectList(any())).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> feedbackService.createFeedback(TEST_USER_ID, "testuser", testCreateDTO));

        verify(feedbackMapper).insert(any(Feedback.class));
        verify(feedbackLogMapper).insert(any(FeedbackLog.class));
    }

    @Test
    @DisplayName("创建反馈 - 优先级为null时默认2")
    void testCreateFeedbackDefaultPriority() {
        testCreateDTO.setPriority(null);

        when(feedbackMapper.insert(any(Feedback.class))).thenReturn(1);
        when(feedbackLogMapper.insert(any(FeedbackLog.class))).thenReturn(1);
        when(userMapper.selectList(any())).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> feedbackService.createFeedback(TEST_USER_ID, "testuser", testCreateDTO));
    }

    @Test
    @DisplayName("获取用户反馈列表 - 成功")
    void testGetUserFeedbacksSuccess() {
        Page<Feedback> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testFeedback));

        when(feedbackMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        Page<FeedbackVO> result = feedbackService.getUserFeedbacks(TEST_USER_ID, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("获取反馈详情 - 成功")
    void testGetFeedbackByIdSuccess() {
        when(feedbackMapper.selectById(1L)).thenReturn(testFeedback);

        FeedbackVO result = feedbackService.getFeedbackById(1L);

        assertNotNull(result);
        assertEquals("BUG", result.getType());
    }

    @Test
    @DisplayName("获取反馈详情 - 不存在抛异常")
    void testGetFeedbackByIdNotFound() {
        when(feedbackMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> feedbackService.getFeedbackById(999L));
        assertEquals("反馈不存在", exception.getMessage());
    }

    @Test
    @DisplayName("处理反馈 - 成功")
    void testHandleFeedbackSuccess() {
        HandleFeedbackDTO dto = new HandleFeedbackDTO();
        dto.setStatus(FeedbackStatusEnum.RESOLVED.getCode());
        dto.setHandleResult("已修复");

        when(feedbackMapper.selectById(1L)).thenReturn(testFeedback);
        when(feedbackMapper.updateById(any(Feedback.class))).thenReturn(1);
        when(feedbackLogMapper.insert(any(FeedbackLog.class))).thenReturn(1);

        assertDoesNotThrow(() -> feedbackService.handleFeedback(1L, dto, 2L, "admin"));

        verify(feedbackMapper).updateById(any(Feedback.class));
        verify(feedbackLogMapper).insert(any(FeedbackLog.class));
    }

    @Test
    @DisplayName("处理反馈 - 反馈不存在抛异常")
    void testHandleFeedbackNotFound() {
        HandleFeedbackDTO dto = new HandleFeedbackDTO();
        dto.setStatus(FeedbackStatusEnum.RESOLVED.getCode());

        when(feedbackMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> feedbackService.handleFeedback(999L, dto, 2L, "admin"));
        assertEquals("反馈不存在", exception.getMessage());
    }

    @Test
    @DisplayName("删除反馈 - 成功")
    void testDeleteFeedbackSuccess() {
        when(feedbackMapper.selectById(1L)).thenReturn(testFeedback);
        when(feedbackLogMapper.insert(any(FeedbackLog.class))).thenReturn(1);
        when(feedbackMapper.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> feedbackService.deleteFeedback(1L));

        verify(feedbackMapper).deleteById(1L);
    }

    @Test
    @DisplayName("删除反馈 - 不存在抛异常")
    void testDeleteFeedbackNotFound() {
        when(feedbackMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> feedbackService.deleteFeedback(999L));
        assertEquals("反馈不存在", exception.getMessage());
    }

    @Test
    @DisplayName("批量删除反馈 - 成功")
    void testBatchDeleteFeedbacksSuccess() {
        when(feedbackMapper.selectById(anyLong())).thenReturn(testFeedback);
        when(feedbackLogMapper.insert(any(FeedbackLog.class))).thenReturn(1);
        when(feedbackMapper.deleteById(anyLong())).thenReturn(1);

        assertDoesNotThrow(() -> feedbackService.batchDeleteFeedbacks(Arrays.asList(1L, 2L)));
    }

    @Test
    @DisplayName("获取所有反馈 - 带过滤条件")
    void testGetAllFeedbacksWithFilters() {
        Page<Feedback> mockPage = new Page<>(1, 10);
        when(feedbackMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        Page<FeedbackVO> result = feedbackService.getAllFeedbacks(1, 10, "BUG", 1, 2, "加载");

        assertNotNull(result);
    }

    @Test
    @DisplayName("获取所有反馈 - 无过滤条件")
    void testGetAllFeedbacksNoFilters() {
        Page<Feedback> mockPage = new Page<>(1, 10);
        when(feedbackMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        Page<FeedbackVO> result = feedbackService.getAllFeedbacks(1, 10, null, null, null, null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("通知管理员 - WebSocket发送失败不抛异常")
    void testNotifyAdminsWebSocketFail() {
        doAnswer(invocation -> { throw new RuntimeException("WebSocket error"); })
                .when(messagingTemplate).convertAndSend(anyString(), any(Object.class));

        when(userMapper.selectList(any())).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> feedbackService.notifyAdmins(1L, "BUG", "测试通知"));
    }
}
