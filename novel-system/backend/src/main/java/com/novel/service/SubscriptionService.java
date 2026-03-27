package com.novel.service;

import com.novel.common.PageResult;
import com.novel.vo.SubscriptionVO;
import java.util.Map;

public interface SubscriptionService {
    Map<String, Object> subscribe(Long userId, Long novelId);
    Map<String, Object> unsubscribe(Long userId, Long novelId);
    Map<String, Object> getStatus(Long userId, Long novelId);
    PageResult<SubscriptionVO> getUserSubscriptions(Long userId, Integer page, Integer size);
    void notifySubscribers(Long novelId, Long chapterId, String chapterTitle);
}
