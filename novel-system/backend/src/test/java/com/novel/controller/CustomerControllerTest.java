package com.novel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.dto.ChatRequest;
import com.novel.exception.BizException;
import com.novel.exception.GlobalExceptionHandler;
import com.novel.service.CustomerService;
import com.novel.vo.ChatResponse;
import com.novel.vo.ConversationVO;
import com.novel.vo.MessageVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CustomerControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private CustomerController customerController;

    private static final Long TEST_USER_ID = 1L;
    private static final String TEST_SESSION_ID = "session-001";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(customerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("AI客服聊天 - 成功")
    void testChatSuccess() throws Exception {
        ChatRequest request = new ChatRequest();
        request.setMessage("如何充值");
        request.setSessionId(TEST_SESSION_ID);

        ChatResponse response = new ChatResponse();
        response.setMessage("充值请进入个人中心...");
        response.setSessionId(TEST_SESSION_ID);

        when(customerService.chat(any(ChatRequest.class), eq(TEST_USER_ID))).thenReturn(response);

        mockMvc.perform(post("/customer/chat")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.message").exists());
    }

    @Test
    @DisplayName("AI客服聊天 - 未登录用户也能聊天")
    void testChatNoLogin() throws Exception {
        ChatRequest request = new ChatRequest();
        request.setMessage("如何注册");
        request.setSessionId(TEST_SESSION_ID);

        ChatResponse response = new ChatResponse();
        response.setMessage("注册请点击...");
        response.setSessionId(TEST_SESSION_ID);

        when(customerService.chat(any(ChatRequest.class), eq(0L))).thenReturn(response);

        mockMvc.perform(post("/customer/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("开始会话 - 成功")
    void testStartSessionSuccess() throws Exception {
        when(customerService.startSession(TEST_USER_ID)).thenReturn(TEST_SESSION_ID);

        mockMvc.perform(post("/customer/session/start")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(TEST_SESSION_ID));
    }

    @Test
    @DisplayName("获取会话列表 - 成功")
    void testGetConversationsSuccess() throws Exception {
        ConversationVO conversationVO = new ConversationVO();
        conversationVO.setSessionId(TEST_SESSION_ID);
        conversationVO.setStartTime(LocalDateTime.now());

        when(customerService.getUserConversations(TEST_USER_ID)).thenReturn(Arrays.asList(conversationVO));

        mockMvc.perform(get("/customer/conversations")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(1));
    }

    @Test
    @DisplayName("获取会话列表 - 空列表")
    void testGetConversationsEmpty() throws Exception {
        when(customerService.getUserConversations(TEST_USER_ID)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/customer/conversations")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("获取会话消息 - 成功")
    void testGetMessagesSuccess() throws Exception {
        MessageVO messageVO = new MessageVO();
        messageVO.setId(1L);
        messageVO.setSenderType("user");
        messageVO.setContent("如何充值");
        messageVO.setCreatedTime(LocalDateTime.now());

        when(customerService.getConversationMessages(TEST_SESSION_ID, TEST_USER_ID))
                .thenReturn(Arrays.asList(messageVO));

        mockMvc.perform(get("/customer/messages")
                        .requestAttr("userId", TEST_USER_ID)
                        .param("sessionId", TEST_SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].content").value("如何充值"));
    }

    @Test
    @DisplayName("关闭会话 - 成功")
    void testCloseSessionSuccess() throws Exception {
        when(customerService.closeSession(TEST_SESSION_ID, TEST_USER_ID)).thenReturn(true);

        mockMvc.perform(post("/customer/close")
                        .requestAttr("userId", TEST_USER_ID)
                        .param("sessionId", TEST_SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("关闭会话 - 会话不存在")
    void testCloseSessionNotFound() throws Exception {
        when(customerService.closeSession("nonexistent", TEST_USER_ID)).thenReturn(false);

        mockMvc.perform(post("/customer/close")
                        .requestAttr("userId", TEST_USER_ID)
                        .param("sessionId", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(false));
    }

    @Test
    @DisplayName("转人工客服 - 成功")
    void testTransferToAgentSuccess() throws Exception {
        when(customerService.transferToAgent(TEST_SESSION_ID, TEST_USER_ID, "需要帮助")).thenReturn(true);

        mockMvc.perform(post("/customer/transfer")
                        .requestAttr("userId", TEST_USER_ID)
                        .param("sessionId", TEST_SESSION_ID)
                        .param("reason", "需要帮助"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("评价会话 - 成功")
    void testRateConversationSuccess() throws Exception {
        when(customerService.rateConversation(TEST_SESSION_ID, TEST_USER_ID, 5)).thenReturn(true);

        mockMvc.perform(post("/customer/rate")
                        .requestAttr("userId", TEST_USER_ID)
                        .param("sessionId", TEST_SESSION_ID)
                        .param("rating", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("获取快捷回复 - 成功")
    void testGetQuickRepliesSuccess() throws Exception {
        when(customerService.getQuickReplies(null)).thenReturn(Arrays.asList("如何充值", "如何注册"));

        mockMvc.perform(get("/customer/quick-replies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    @DisplayName("获取快捷回复 - 按关键词过滤")
    void testGetQuickRepliesWithKeyword() throws Exception {
        when(customerService.getQuickReplies("充值")).thenReturn(Arrays.asList("如何充值"));

        mockMvc.perform(get("/customer/quick-replies")
                        .param("keyword", "充值"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));
    }
}
