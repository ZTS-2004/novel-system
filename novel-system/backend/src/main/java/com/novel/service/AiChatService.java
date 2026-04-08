package com.novel.service;

import com.novel.vo.ChatAskVO;

public interface AiChatService {
    ChatAskVO ask(String message, String sessionId);
}
