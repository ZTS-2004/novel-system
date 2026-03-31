package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.dto.ChatMessage;
import com.novel.dto.ChatRequest;
import com.novel.entity.*;
import com.novel.mapper.*;
import com.novel.service.CustomerService;
import com.novel.utils.AesEncryptUtil;
import com.novel.utils.RedisCacheUtil;
import com.novel.vo.ChatResponse;
import com.novel.vo.ConversationVO;
import com.novel.vo.MessageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private AiConversationMapper conversationMapper;

    @Autowired
    private AiMessageMapper messageMapper;

    @Autowired
    private AiKnowledgeMapper knowledgeMapper;

    @Autowired
    private AiKnowledgeCategoryMapper categoryMapper;

    @Autowired
    private AiQuickReplyMapper quickReplyMapper;

    @Autowired
    private AiAgentMapper agentMapper;

    @Autowired
    private AiTransferLogMapper transferLogMapper;

    @Autowired
    private RedisCacheUtil redisCacheUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String CONTEXT_KEY_PREFIX = "ai:context:";
    private static final String SESSION_KEY_PREFIX = "ai:session:";
    private static final int CONTEXT_EXPIRE_MINUTES = 30;
    private static final int MAX_HISTORY_SIZE = 20;

    @Override
    @Transactional
    public ChatResponse chat(ChatRequest request, Long userId) {
        String sessionId = request.getSessionId();
        String userMessage = request.getMessage();

        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = startSession(userId);
        }

        AiConversation conversation = getOrCreateConversation(sessionId, userId);

        if (conversation.getStatus() == 2) {
            return buildResponse(sessionId, "当前会话已转接至人工客服，请稍候...", "TRANSFER", null, false);
        }

        saveMessage(conversation.getId(), "USER", userMessage, "TEXT", null);

        String intent = detectIntent(userMessage);
        conversation.setIntentType(intent);
        conversationMapper.updateById(conversation);

        if (shouldTransfer(userMessage, intent)) {
            return handleTransfer(sessionId, userId, conversation, userMessage);
        }

        String response = matchGreeting(userMessage);
        if (response != null) {
        } else {
            response = matchKnowledge(userMessage);
        }

        List<String> quickReplies = getQuickReplies(userMessage);
        boolean canTransfer = true;

        saveMessage(conversation.getId(), "AI", response, "TEXT", null);

        updateContext(sessionId, userMessage, response);

        return buildResponse(sessionId, response, "TEXT", quickReplies, canTransfer);
    }

    @Override
    @Transactional
    public String startSession(Long userId) {
        String sessionId = UUID.randomUUID().toString().replace("-", "");

        AiConversation conversation = new AiConversation();
        conversation.setUserId(userId);
        conversation.setSessionId(sessionId);
        conversation.setStatus(0);
        conversation.setIntentType("OTHER");
        conversation.setSource("USER");
        conversation.setStartTime(LocalDateTime.now());
        conversation.setCreatedTime(LocalDateTime.now());
        conversation.setUpdatedTime(LocalDateTime.now());
        conversationMapper.insert(conversation);

        String welcome = "您好！我是墨韵书阁智能客服，很高兴为您服务~\n\n" +
                "我可以帮您解答以下问题：\n" +
                "📚 账号问题（注册、密码、冻结）\n" +
                "💰 充值支付（书币充值、退款）\n" +
                "📖 小说阅读（搜索、购买、书架）\n" +
                "✍️ 作者相关（申请成为作者、发布作品）\n" +
                "🎁 活动规则（月票、会员优惠）\n\n" +
                "请输入您的问题，我会尽快为您解答。如需人工客服，请输入\"转人工\"。";

        saveMessage(conversation.getId(), "AI", welcome, "TEXT", null);

        return sessionId;
    }

    @Override
    public List<ConversationVO> getUserConversations(Long userId) {
        LambdaQueryWrapper<AiConversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiConversation::getUserId, userId)
                .orderByDesc(AiConversation::getCreatedTime)
                .last("LIMIT 50");

        List<AiConversation> conversations = conversationMapper.selectList(wrapper);

        return conversations.stream().map(conv -> {
            ConversationVO vo = new ConversationVO();
            vo.setId(conv.getId());
            vo.setSessionId(conv.getSessionId());
            vo.setStatus(conv.getStatus());
            vo.setIntentType(conv.getIntentType());
            vo.setSource(conv.getSource());
            vo.setStartTime(conv.getStartTime());
            vo.setEndTime(conv.getEndTime());
            vo.setRating(conv.getRating());

            LambdaQueryWrapper<AiMessage> msgWrapper = new LambdaQueryWrapper<>();
            msgWrapper.eq(AiMessage::getConversationId, conv.getId());
            vo.setMessageCount(messageMapper.selectCount(msgWrapper).intValue());

            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<MessageVO> getConversationMessages(String sessionId, Long userId) {
        AiConversation conversation = getConversationBySessionId(sessionId, userId);
        if (conversation == null) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<AiMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiMessage::getConversationId, conversation.getId())
                .orderByAsc(AiMessage::getCreatedTime);

        List<AiMessage> messages = messageMapper.selectList(wrapper);

        return messages.stream().map(msg -> {
            MessageVO vo = new MessageVO();
            vo.setId(msg.getId());
            vo.setConversationId(msg.getConversationId());
            vo.setSenderType(msg.getSenderType());
            vo.setContent(msg.getEncrypted() == 1 ? AesEncryptUtil.decrypt(msg.getContent()) : msg.getContent());
            vo.setMessageType(msg.getMessageType());
            vo.setMetadata(msg.getMetadata());
            vo.setCreatedTime(msg.getCreatedTime());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean closeSession(String sessionId, Long userId) {
        AiConversation conversation = getConversationBySessionId(sessionId, userId);
        if (conversation == null) {
            return false;
        }

        conversation.setStatus(1);
        conversation.setEndTime(LocalDateTime.now());
        conversationMapper.updateById(conversation);

        redisCacheUtil.delete(CONTEXT_KEY_PREFIX + sessionId);
        redisCacheUtil.delete(SESSION_KEY_PREFIX + sessionId);

        return true;
    }

    @Override
    @Transactional
    public boolean transferToAgent(String sessionId, Long userId, String reason) {
        AiConversation conversation = getConversationBySessionId(sessionId, userId);
        if (conversation == null || conversation.getStatus() == 2) {
            return false;
        }

        AiAgent availableAgent = findAvailableAgent();
        if (availableAgent == null) {
            saveMessage(conversation.getId(), "SYSTEM",
                    "当前无人工客服在线，请稍后再试或输入您的问题，AI客服将持续为您服务。",
                    "TEXT", null);
            return false;
        }

        conversation.setStatus(2);
        conversation.setSource("AGENT");
        conversationMapper.updateById(conversation);

        AiTransferLog transferLog = new AiTransferLog();
        transferLog.setConversationId(conversation.getId());
        transferLog.setFromSource("AI");
        transferLog.setToSource("AGENT");
        transferLog.setTransferReason(reason != null ? reason : "用户主动请求转人工");
        transferLog.setAgentId(availableAgent.getId());
        transferLog.setTransferTime(LocalDateTime.now());
        transferLogMapper.insert(transferLog);

        availableAgent.setCurrentConversations(availableAgent.getCurrentConversations() + 1);
        agentMapper.updateById(availableAgent);

        String transferMsg = "正在为您转接人工客服，请稍候...\n" +
                "客服 " + availableAgent.getAgentName() + " 将为您服务。";
        saveMessage(conversation.getId(), "SYSTEM", transferMsg, "TRANSFER", null);

        return true;
    }

    @Override
    @Transactional
    public boolean rateConversation(String sessionId, Long userId, Integer rating) {
        AiConversation conversation = getConversationBySessionId(sessionId, userId);
        if (conversation == null || rating < 1 || rating > 5) {
            return false;
        }

        conversation.setRating(rating);
        conversationMapper.updateById(conversation);

        if (conversation.getStatus() == 2 && conversation.getAgentId() != null) {
            AiAgent agent = agentMapper.selectById(conversation.getAgentId());
            if (agent != null) {
                int totalRatings = agent.getTotalServed();
                double currentAvg = agent.getAvgRating().doubleValue();
                double newAvg = (currentAvg * totalRatings + rating) / (totalRatings + 1);
                agent.setAvgRating(java.math.BigDecimal.valueOf(newAvg));
                agent.setTotalServed(totalRatings + 1);
                agentMapper.updateById(agent);
            }
        }

        return true;
    }

    @Override
    public List<ChatMessage> getContextHistory(String sessionId, Long userId, int limit) {
        String cacheKey = CONTEXT_KEY_PREFIX + sessionId;
        List<ChatMessage> cached = redisCacheUtil.get(cacheKey, new TypeReference<List<ChatMessage>>() {});

        if (cached != null && !cached.isEmpty()) {
            int size = Math.min(limit, cached.size());
            return cached.subList(Math.max(0, cached.size() - size), cached.size());
        }

        List<MessageVO> messages = getConversationMessages(sessionId, userId);
        List<ChatMessage> history = messages.stream()
                .map(m -> {
                    ChatMessage cm = new ChatMessage();
                    cm.setRole(m.getSenderType().equals("USER") ? "user" : "assistant");
                    cm.setContent(m.getContent());
                    cm.setTimestamp((long) m.getCreatedTime().toString().hashCode());
                    return cm;
                })
                .collect(Collectors.toList());

        return history;
    }

    @Override
    public String detectIntent(String message) {
        if (message == null || message.trim().isEmpty()) {
            return "OTHER";
        }

        String lowerMsg = message.toLowerCase();

        if (containsAny(lowerMsg, "投诉", "举报", "被骗", "欺诈", "违规", "太差", "失望", "坑")) {
            return "COMPLAINT";
        }

        if (containsAny(lowerMsg, "建议", "希望", "能不能", "应该", "改进", "优化", "增加", "希望增加")) {
            return "SUGGESTION";
        }

        if (containsAny(lowerMsg, "转人工", "人工客服", "真人", "人工", "我要投诉", "找客服", "人工服务")) {
            return "TRANSFER";
        }

        if (containsAny(lowerMsg, "如何", "怎么", "是什么", "请问", "查询", "多少钱", "哪里", "帮助")) {
            return "CONSULT";
        }

        return "OTHER";
    }

    private String matchGreeting(String message) {
        if (message == null || message.trim().isEmpty()) {
            return null;
        }
        String lowerMsg = message.toLowerCase().trim();

        if (containsAny(lowerMsg, "你好", "您好", "hi", "hello", "嗨", "在吗", "在嘛", "你好啊", "您好啊")) {
            return "您好！很高兴为您服务~\n\n" +
                   "我可以帮您解答以下问题：\n" +
                   "📚 账号问题（注册、密码、冻结）\n" +
                   "💰 充值支付（书币充值、退款）\n" +
                   "📖 小说阅读（搜索、购买、书架）\n" +
                   "✍️ 作者相关（申请成为作者、发布作品）\n" +
                   "🎁 活动规则（月票、会员优惠）\n\n" +
                   "请直接输入您想了解的问题，我会尽力为您解答！";
        }

        if (containsAny(lowerMsg, "谢谢", "感谢", "多谢", "谢啦", "谢谢啦")) {
            return "不客气！很高兴能帮到您~\n\n如果您还有其他问题，随时可以问我哦！";
        }

        if (containsAny(lowerMsg, "再见", "拜拜", "bye", "下次见", "走了")) {
            return "再见！祝您阅读愉快~ 🌸\n\n如有其他问题，随时欢迎回来咨询！";
        }

        return null;
    }

    @Override
    public String matchKnowledge(String question) {
        if (question == null || question.trim().isEmpty()) {
            return "抱歉，我没有理解您的问题。请您重新描述一下，或者输入\"转人工\"联系人工客服。";
        }

        String lowerQuestion = question.toLowerCase().replaceAll("[,，。！？！?]", " ");

        LambdaQueryWrapper<AiKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiKnowledge::getStatus, 1)
                .orderByDesc(AiKnowledge::getPriority)
                .last("LIMIT 50");

        List<AiKnowledge> knowledgeList = knowledgeMapper.selectList(wrapper);

        AiKnowledge bestMatch = null;
        int bestScore = 0;

        for (AiKnowledge knowledge : knowledgeList) {
            int score = calculateMatchScore(lowerQuestion, knowledge);
            if (score > bestScore) {
                bestScore = score;
                bestMatch = knowledge;
            }
        }

        if (bestMatch != null && bestScore >= 30) {
            bestMatch.setHitCount(bestMatch.getHitCount() + 1);
            knowledgeMapper.updateById(bestMatch);

            if (bestScore < 60 && bestMatch.getSimilarQuestions() != null) {
                try {
                    List<String> similar = objectMapper.readValue(bestMatch.getSimilarQuestions(),
                            new TypeReference<List<String>>() {});
                    if (!similar.isEmpty() && Math.random() < 0.3) {
                        return bestMatch.getAnswer() + "\n\n您是否想咨询： " + similar.get(0) + "？";
                    }
                } catch (Exception ignored) {
                }
            }

            return bestMatch.getAnswer();
        }

        return generateFallbackResponse(question);
    }

    @Override
    public List<String> getQuickReplies(String keyword) {
        List<AiQuickReply> allReplies = quickReplyMapper.selectList(
                new LambdaQueryWrapper<AiQuickReply>()
                        .eq(AiQuickReply::getStatus, 1)
                        .orderByAsc(AiQuickReply::getSortOrder)
        );

        List<String> result = allReplies.stream()
                .map(AiQuickReply::getKeyword)
                .filter(k -> k != null)
                .limit(5)
                .collect(Collectors.toList());
        return result;
    }

    private AiConversation getOrCreateConversation(String sessionId, Long userId) {
        LambdaQueryWrapper<AiConversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiConversation::getSessionId, sessionId)
                .eq(AiConversation::getUserId, userId);
        AiConversation conversation = conversationMapper.selectOne(wrapper);

        if (conversation == null) {
            conversation = new AiConversation();
            conversation.setUserId(userId);
            conversation.setSessionId(sessionId);
            conversation.setStatus(0);
            conversation.setIntentType("OTHER");
            conversation.setSource("USER");
            conversation.setStartTime(LocalDateTime.now());
            conversation.setCreatedTime(LocalDateTime.now());
            conversation.setUpdatedTime(LocalDateTime.now());
            conversationMapper.insert(conversation);
        }

        return conversation;
    }

    private AiConversation getConversationBySessionId(String sessionId, Long userId) {
        LambdaQueryWrapper<AiConversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiConversation::getSessionId, sessionId)
                .eq(AiConversation::getUserId, userId);
        return conversationMapper.selectOne(wrapper);
    }

    private void saveMessage(Long conversationId, String senderType, String content,
                            String messageType, String metadata) {
        String encryptedContent = AesEncryptUtil.encrypt(content);

        AiMessage message = new AiMessage();
        message.setConversationId(conversationId);
        message.setSenderType(senderType);
        message.setContent(encryptedContent);
        message.setEncrypted(1);
        message.setMessageType(messageType != null ? messageType : "TEXT");
        message.setMetadata(metadata);
        message.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    private void updateContext(String sessionId, String userMessage, String aiResponse) {
        String cacheKey = CONTEXT_KEY_PREFIX + sessionId;

        List<ChatMessage> context = redisCacheUtil.get(cacheKey, new TypeReference<List<ChatMessage>>() {});
        if (context == null) {
            context = new ArrayList<>();
        }

        ChatMessage userMsg = new ChatMessage();
        userMsg.setRole("user");
        userMsg.setContent(userMessage);
        userMsg.setTimestamp(System.currentTimeMillis());
        context.add(userMsg);

        ChatMessage aiMsg = new ChatMessage();
        aiMsg.setRole("assistant");
        aiMsg.setContent(aiResponse);
        aiMsg.setTimestamp(System.currentTimeMillis());
        context.add(aiMsg);

        while (context.size() > MAX_HISTORY_SIZE * 2) {
            context.remove(0);
        }

        redisCacheUtil.set(cacheKey, context, CONTEXT_EXPIRE_MINUTES, TimeUnit.MINUTES);
    }

    private boolean shouldTransfer(String message, String intent) {
        if ("TRANSFER".equals(intent)) {
            return true;
        }

        if (message != null) {
            String lowerMsg = message.toLowerCase();
            if (containsAny(lowerMsg, "转人工", "人工客服", "真人", "我要投诉", "非常不满意",
                    "严重问题", "紧急", "必须人工")) {
                return true;
            }
        }

        return false;
    }

    private ChatResponse handleTransfer(String sessionId, Long userId,
                                       AiConversation conversation, String userMessage) {
        String reason = "用户请求转人工: " + userMessage;
        boolean transferred = transferToAgent(sessionId, userId, reason);

        if (transferred) {
            return buildResponse(sessionId,
                    "好的，正在为您转接人工客服，请稍候...",
                    "TRANSFER", null, false);
        } else {
            return buildResponse(sessionId,
                    "抱歉，当前无人工客服在线。您的的问题已记录，我们会尽快处理。\n" +
                            "您可以继续描述您的问题，AI客服将尽力为您解答。",
                    "TEXT", getQuickReplies(null), true);
        }
    }

    private AiAgent findAvailableAgent() {
        LambdaQueryWrapper<AiAgent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiAgent::getStatus, 1)
                .orderByAsc(AiAgent::getCurrentConversations)
                .orderByDesc(AiAgent::getAvgRating)
                .last("LIMIT 1");

        List<AiAgent> agents = agentMapper.selectList(wrapper);
        for (AiAgent agent : agents) {
            if (agent.getCurrentConversations() < agent.getMaxConversations()) {
                return agent;
            }
        }
        return null;
    }

    private int calculateMatchScore(String question, AiKnowledge knowledge) {
        int score = 0;

        String lowerQuestion = question.toLowerCase();
        String lowerKeyword = (knowledge.getQuestionKeywords() != null ?
                knowledge.getQuestionKeywords().toLowerCase() : "");
        String lowerQ = knowledge.getQuestion().toLowerCase();

        String[] keywords = lowerKeyword.split("[,，\\s]+");
        for (String kw : keywords) {
            if (!kw.trim().isEmpty() && lowerQuestion.contains(kw.trim())) {
                score += 25;
            }
        }

        if (lowerQuestion.contains(lowerQ) || lowerQ.contains(lowerQuestion)) {
            score += 40;
        }

        String[] qWords = lowerQuestion.split("\\s+");
        int matchedWords = 0;
        for (String word : qWords) {
            if (word.length() > 2 && (lowerQ.contains(word) || lowerKeyword.contains(word))) {
                matchedWords++;
            }
        }
        score += Math.min(matchedWords * 10, 30);

        try {
            if (knowledge.getSimilarQuestions() != null) {
                List<String> similar = objectMapper.readValue(knowledge.getSimilarQuestions(),
                        new TypeReference<List<String>>() {});
                for (String sim : similar) {
                    if (sim.toLowerCase().contains(lowerQuestion) ||
                            lowerQuestion.contains(sim.toLowerCase())) {
                        score += 15;
                        break;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        return score;
    }

    private String generateFallbackResponse(String question) {
        List<String> suggestions = Arrays.asList(
                "抱歉，我没能完全理解您的问题。",
                "关于这个问题，我可以为您提供以下帮助：",
                "让我尝试回答您的问题："
        );

        StringBuilder response = new StringBuilder();
        response.append(suggestions.get(new Random().nextInt(suggestions.size())));
        response.append("\n\n");
        response.append("您可以尝试：\n");
        response.append("• 重新描述您的问题\n");
        response.append("• 使用更简洁的关键词\n");
        response.append("• 输入\"转人工\"联系人工客服\n\n");
        response.append("或者您可以咨询以下热门问题：\n");
        response.append("• 如何注册账号\n");
        response.append("• 如何充值书币\n");
        response.append("• 如何成为作者\n");
        response.append("• 月票怎么获得");

        return response.toString();
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private ChatResponse buildResponse(String sessionId, String message, String messageType,
                                       List<String> quickReplies, boolean canTransfer) {
        ChatResponse response = new ChatResponse();
        response.setSessionId(sessionId);
        response.setMessage(message);
        response.setMessageType(messageType != null ? messageType : "TEXT");
        response.setIntentType(detectIntent(message));
        response.setCanTransfer(canTransfer);
        response.setTimestamp(LocalDateTime.now());

        if (quickReplies != null && !quickReplies.isEmpty()) {
            List<ChatResponse.QuickReply> replies = quickReplies.stream()
                    .map(kw -> {
                        ChatResponse.QuickReply qr = new ChatResponse.QuickReply();
                        qr.setKeyword(kw);
                        return qr;
                    })
                    .collect(Collectors.toList());
            response.setQuickReplies(replies);
        }

        return response;
    }
}