package com.novel.service;

import java.util.Map;

public interface AiService {
    
    /**
     * 智能扩写文本
     * @param originalText 原始文本
     * @param maxLength 扩写最大长度
     * @param style 风格描述
     * @return 扩写后的文本
     */
    String expandText(String originalText, int maxLength, String style);
    
    /**
     * 检查AI服务是否可用
     * @return true表示可用
     */
    boolean isAvailable();
}
