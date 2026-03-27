package com.novel.service.impl;

import com.novel.service.AiService;
import org.springframework.stereotype.Service;

@Service
public class AiServiceImpl implements AiService {
    
    @Override
    public String expandText(String originalText, int maxLength, String style) {
        // 模拟AI扩写逻辑
        // 实际生产环境应接入真实的AI服务（如OpenAI、通义千问等）
        
        if (originalText == null || originalText.trim().isEmpty()) {
            return "";
        }
        
        // 简单的扩写逻辑（实际应使用AI模型）
        String expandedContent = generateExpandedContent(originalText, maxLength);
        
        return expandedContent;
    }
    
    @Override
    public boolean isAvailable() {
        // 检查AI服务是否可用
        // 实际应检查AI服务的健康状态
        return true;
    }
    
    private String generateExpandedContent(String originalText, int maxLength) {
        // 模拟AI扩写 - 实际应调用AI API
        // 这里使用简单的规则生成扩写内容
        
        StringBuilder sb = new StringBuilder();
        sb.append(originalText);
        
        // 模拟扩写内容
        int targetLength = Math.min(maxLength, 2000);
        int currentLength = originalText.length();
        
        while (currentLength < targetLength) {
            // 模拟扩写内容
            sb.append(" \n\n在故事的后续发展中，主角面临着新的挑战和机遇。");
            sb.append("随着情节的推进，故事逐渐进入高潮部分。");
            sb.append("人物形象在这一阶段变得更加丰满，情感描写也更加细腻。");
            
            currentLength = sb.length();
            
            // 防止无限循环
            if (currentLength >= targetLength - 100) {
                break;
            }
        }
        
        return sb.toString();
    }
}
