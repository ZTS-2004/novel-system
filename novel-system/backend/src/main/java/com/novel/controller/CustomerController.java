package com.novel.controller;

import com.novel.dto.ChatRequest;
import com.novel.dto.ChatMessage;
import com.novel.service.CustomerService;
import com.novel.common.Result;
import com.novel.vo.ChatResponse;
import com.novel.vo.ConversationVO;
import com.novel.vo.MessageVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping("/chat")
    public Result<ChatResponse> chat(@RequestBody ChatRequest request, HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);
        ChatResponse response = customerService.chat(request, userId);
        return Result.success(response);
    }

    @PostMapping("/session/start")
    public Result<String> startSession(HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);
        String sessionId = customerService.startSession(userId);
        return Result.success(sessionId);
    }

    @GetMapping("/conversations")
    public Result<List<ConversationVO>> getConversations(HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);
        List<ConversationVO> conversations = customerService.getUserConversations(userId);
        return Result.success(conversations);
    }

    @GetMapping("/messages")
    public Result<List<MessageVO>> getMessages(@RequestParam String sessionId,
                                               HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);
        List<MessageVO> messages = customerService.getConversationMessages(sessionId, userId);
        return Result.success(messages);
    }

    @PostMapping("/close")
    public Result<Boolean> closeSession(@RequestParam String sessionId,
                                       HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);
        boolean success = customerService.closeSession(sessionId, userId);
        return Result.success(success);
    }

    @PostMapping("/transfer")
    public Result<Boolean> transferToAgent(@RequestParam String sessionId,
                                          @RequestParam(required = false) String reason,
                                          HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);
        boolean success = customerService.transferToAgent(sessionId, userId, reason);
        return Result.success(success);
    }

    @PostMapping("/rate")
    public Result<Boolean> rateConversation(@RequestParam String sessionId,
                                           @RequestParam Integer rating,
                                           HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);
        boolean success = customerService.rateConversation(sessionId, userId, rating);
        return Result.success(success);
    }

    @GetMapping("/quick-replies")
    public Result<List<String>> getQuickReplies(@RequestParam(required = false) String keyword) {
        List<String> quickReplies = customerService.getQuickReplies(keyword);
        return Result.success(quickReplies);
    }

    private Long getUserIdFromRequest(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            throw new com.novel.exception.BizException(401, "用户未登录");
        }
        return userId;
    }
}