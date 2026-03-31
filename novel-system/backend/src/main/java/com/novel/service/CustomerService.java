package com.novel.service;

import com.novel.dto.ChatRequest;
import com.novel.dto.ChatMessage;
import com.novel.vo.ChatResponse;
import com.novel.vo.ConversationVO;
import com.novel.vo.MessageVO;

import java.util.List;

public interface CustomerService {

    ChatResponse chat(ChatRequest request, Long userId);

    String startSession(Long userId);

    List<ConversationVO> getUserConversations(Long userId);

    List<MessageVO> getConversationMessages(String sessionId, Long userId);

    boolean closeSession(String sessionId, Long userId);

    boolean transferToAgent(String sessionId, Long userId, String reason);

    boolean rateConversation(String sessionId, Long userId, Integer rating);

    List<ChatMessage> getContextHistory(String sessionId, Long userId, int limit);

    String detectIntent(String message);

    String matchKnowledge(String question);

    List<String> getQuickReplies(String keyword);
}