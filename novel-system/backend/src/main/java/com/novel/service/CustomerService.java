package com.novel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.dto.AgentTakeoverDTO;
import com.novel.dto.ChatRequest;
import com.novel.dto.ChatMessage;
import com.novel.dto.SatisfactionDTO;
import com.novel.vo.AgentVO;
import com.novel.vo.ChatResponse;
import com.novel.vo.ConversationVO;
import com.novel.vo.MessageVO;
import com.novel.vo.ServiceQualityVO;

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

    Page<AgentVO> getAgentList(int page, int size, Integer status);
    AgentVO getAgentDetail(Long agentId);
    boolean updateAgentStatus(Long agentId, Integer status);
    boolean agentTakeover(Long agentId, AgentTakeoverDTO dto);
    boolean agentSendMessage(Long agentId, String sessionId, String content);
    Page<ConversationVO> getAgentConversations(Long agentId, int page, int size, Integer status);
    boolean submitSatisfaction(String sessionId, Long userId, SatisfactionDTO dto);
    ServiceQualityVO getServiceQuality(String startDate, String endDate);
}