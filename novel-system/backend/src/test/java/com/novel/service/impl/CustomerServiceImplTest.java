package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.dto.ChatRequest;
import com.novel.entity.*;
import com.novel.mapper.*;
import com.novel.util.MybatisPlusTestHelper;
import com.novel.utils.AesEncryptUtil;
import com.novel.utils.RedisCacheUtil;
import com.novel.vo.ChatResponse;
import com.novel.vo.ConversationVO;
import com.novel.vo.MessageVO;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CustomerServiceImplTest {

    @Mock
    private AiConversationMapper conversationMapper;

    @Mock
    private AiMessageMapper messageMapper;

    @Mock
    private AiKnowledgeMapper knowledgeMapper;

    @Mock
    private AiKnowledgeCategoryMapper categoryMapper;

    @Mock
    private AiQuickReplyMapper quickReplyMapper;

    @Mock
    private AiAgentMapper agentMapper;

    @Mock
    private AiTransferLogMapper transferLogMapper;

    @Mock
    private RedisCacheUtil redisCacheUtil;

    @Mock
    private AesEncryptUtil aesEncryptUtil;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private AiConversation testConversation;
    private AiMessage testMessage;
    private AiQuickReply testQuickReply;
    private static final Long TEST_USER_ID = 1L;
    private static final String TEST_SESSION_ID = "session-001";

    @BeforeAll
    static void initMybatisPlusCache() {
        MybatisPlusTestHelper.initCache();
    }

    @BeforeEach
    void setUp() {
        testConversation = new AiConversation();
        testConversation.setId(1L);
        testConversation.setSessionId(TEST_SESSION_ID);
        testConversation.setUserId(TEST_USER_ID);
        testConversation.setStatus(1);
        testConversation.setCreatedTime(LocalDateTime.now());

        testMessage = new AiMessage();
        testMessage.setId(1L);
        testMessage.setConversationId(1L);
        testMessage.setSenderType("user");
        testMessage.setContent("如何充值");
        testMessage.setEncrypted(0);
        testMessage.setMessageType("TEXT");
        testMessage.setCreatedTime(LocalDateTime.now());

        testQuickReply = new AiQuickReply();
        testQuickReply.setId(1L);
        testQuickReply.setKeyword("充值");
        testQuickReply.setContent("充值请进入个人中心...");
        testQuickReply.setSortOrder(1);

        when(aesEncryptUtil.encrypt(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(aesEncryptUtil.decrypt(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    @DisplayName("AI客服聊天 - 注册问题匹配FAQ")
    void testChatRegisterFAQ() {
        ChatRequest request = new ChatRequest();
        request.setMessage("如何注册账号");
        request.setSessionId(TEST_SESSION_ID);

        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testConversation);
        when(messageMapper.insert(any(AiMessage.class))).thenReturn(1);
        when(redisCacheUtil.get(anyString(), any())).thenReturn(null);

        ChatResponse response = customerService.chat(request, TEST_USER_ID);

        assertNotNull(response);
        assertNotNull(response.getMessage());
        assertTrue(response.getMessage().contains("注册"));
    }

    @Test
    @DisplayName("AI客服聊天 - 充值问题匹配FAQ")
    void testChatRechargeFAQ() {
        ChatRequest request = new ChatRequest();
        request.setMessage("怎么充值书币");
        request.setSessionId(TEST_SESSION_ID);

        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testConversation);
        when(messageMapper.insert(any(AiMessage.class))).thenReturn(1);
        when(redisCacheUtil.get(anyString(), any())).thenReturn(null);

        ChatResponse response = customerService.chat(request, TEST_USER_ID);

        assertNotNull(response);
        assertNotNull(response.getMessage());
        assertTrue(response.getMessage().contains("充值"));
    }

    @Test
    @DisplayName("AI客服聊天 - 密码问题匹配FAQ")
    void testChatPasswordFAQ() {
        ChatRequest request = new ChatRequest();
        request.setMessage("忘记密码怎么办");
        request.setSessionId(TEST_SESSION_ID);

        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testConversation);
        when(messageMapper.insert(any(AiMessage.class))).thenReturn(1);
        when(redisCacheUtil.get(anyString(), any())).thenReturn(null);

        ChatResponse response = customerService.chat(request, TEST_USER_ID);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("密码"));
    }

    @Test
    @DisplayName("AI客服聊天 - 退款问题匹配FAQ")
    void testChatRefundFAQ() {
        ChatRequest request = new ChatRequest();
        request.setMessage("可以退款吗");
        request.setSessionId(TEST_SESSION_ID);

        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testConversation);
        when(messageMapper.insert(any(AiMessage.class))).thenReturn(1);
        when(redisCacheUtil.get(anyString(), any())).thenReturn(null);

        ChatResponse response = customerService.chat(request, TEST_USER_ID);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("退款"));
    }

    @Test
    @DisplayName("AI客服聊天 - 转人工请求")
    void testChatTransferToHuman() {
        ChatRequest request = new ChatRequest();
        request.setMessage("转人工");
        request.setSessionId(TEST_SESSION_ID);

        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testConversation);
        when(messageMapper.insert(any(AiMessage.class))).thenReturn(1);
        when(transferLogMapper.insert(any(AiTransferLog.class))).thenReturn(1);
        when(redisCacheUtil.get(anyString(), any())).thenReturn(null);

        ChatResponse response = customerService.chat(request, TEST_USER_ID);

        assertNotNull(response);
    }

    @Test
    @DisplayName("AI客服聊天 - 无匹配FAQ返回默认回复")
    void testChatNoMatchFAQ() {
        ChatRequest request = new ChatRequest();
        request.setMessage("今天天气怎么样");
        request.setSessionId(TEST_SESSION_ID);

        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testConversation);
        when(messageMapper.insert(any(AiMessage.class))).thenReturn(1);
        when(redisCacheUtil.get(anyString(), any())).thenReturn(null);

        ChatResponse response = customerService.chat(request, TEST_USER_ID);

        assertNotNull(response);
        assertNotNull(response.getMessage());
    }

    @Test
    @DisplayName("AI客服聊天 - 消息为空")
    void testChatEmptyMessage() {
        ChatRequest request = new ChatRequest();
        request.setMessage("");
        request.setSessionId(TEST_SESSION_ID);

        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testConversation);
        when(messageMapper.insert(any(AiMessage.class))).thenReturn(1);
        when(redisCacheUtil.get(anyString(), any())).thenReturn(null);

        ChatResponse response = customerService.chat(request, TEST_USER_ID);

        assertNotNull(response);
    }

    @Test
    @DisplayName("开始会话 - 成功")
    void testStartSessionSuccess() {
        when(conversationMapper.insert(any(AiConversation.class))).thenReturn(1);

        String sessionId = customerService.startSession(TEST_USER_ID);

        assertNotNull(sessionId);
        verify(conversationMapper).insert(any(AiConversation.class));
    }

    @Test
    @DisplayName("开始会话 - 未登录用户")
    void testStartSessionNoUser() {
        when(conversationMapper.insert(any(AiConversation.class))).thenReturn(1);

        String sessionId = customerService.startSession(0L);

        assertNotNull(sessionId);
    }

    @Test
    @DisplayName("获取用户会话列表 - 成功")
    void testGetUserConversationsSuccess() {
        when(conversationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testConversation));

        List<ConversationVO> result = customerService.getUserConversations(TEST_USER_ID);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取用户会话列表 - 空列表")
    void testGetUserConversationsEmpty() {
        when(conversationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        List<ConversationVO> result = customerService.getUserConversations(TEST_USER_ID);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("获取会话消息 - 成功")
    void testGetConversationMessagesSuccess() {
        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testConversation);
        when(messageMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testMessage));

        List<MessageVO> result = customerService.getConversationMessages(TEST_SESSION_ID, TEST_USER_ID);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("关闭会话 - 成功")
    void testCloseSessionSuccess() {
        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testConversation);
        when(conversationMapper.updateById(any(AiConversation.class))).thenReturn(1);

        boolean result = customerService.closeSession(TEST_SESSION_ID, TEST_USER_ID);

        assertTrue(result);
    }

    @Test
    @DisplayName("关闭会话 - 会话不存在")
    void testCloseSessionNotFound() {
        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        boolean result = customerService.closeSession("nonexistent", TEST_USER_ID);

        assertFalse(result);
    }

    @Test
    @DisplayName("获取快捷回复 - 成功")
    void testGetQuickRepliesSuccess() {
        when(quickReplyMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testQuickReply));

        List<String> result = customerService.getQuickReplies(null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("获取快捷回复 - 按关键词过滤")
    void testGetQuickRepliesWithKeyword() {
        when(quickReplyMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testQuickReply));

        List<String> result = customerService.getQuickReplies("充值");

        assertNotNull(result);
    }

    @Test
    @DisplayName("评价会话 - 成功")
    void testRateConversationSuccess() {
        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testConversation);
        when(conversationMapper.updateById(any(AiConversation.class))).thenReturn(1);

        boolean result = customerService.rateConversation(TEST_SESSION_ID, TEST_USER_ID, 5);

        assertTrue(result);
    }

    @Test
    @DisplayName("评价会话 - 会话不存在")
    void testRateConversationNotFound() {
        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        boolean result = customerService.rateConversation("nonexistent", TEST_USER_ID, 5);

        assertFalse(result);
    }

    @Test
    @DisplayName("转人工客服 - 成功")
    void testTransferToAgentSuccess() {
        AiAgent agent = new AiAgent();
        agent.setId(1L);
        agent.setAgentName("客服小王");
        agent.setStatus(1);
        agent.setCurrentConversations(0);
        agent.setMaxConversations(5);

        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testConversation);
        when(agentMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(agent));
        when(transferLogMapper.insert(any(AiTransferLog.class))).thenReturn(1);
        when(conversationMapper.updateById(any(AiConversation.class))).thenReturn(1);
        when(agentMapper.updateById(any(AiAgent.class))).thenReturn(1);
        when(messageMapper.insert(any(AiMessage.class))).thenReturn(1);

        boolean result = customerService.transferToAgent(TEST_SESSION_ID, TEST_USER_ID, "需要人工帮助");

        assertTrue(result);
    }

    @Test
    @DisplayName("转人工客服 - 会话不存在")
    void testTransferToAgentNotFound() {
        when(conversationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        boolean result = customerService.transferToAgent("nonexistent", TEST_USER_ID, "需要人工帮助");

        assertFalse(result);
    }
}
