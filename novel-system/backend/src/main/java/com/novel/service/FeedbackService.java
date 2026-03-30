package com.novel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.dto.CreateFeedbackDTO;
import com.novel.dto.HandleFeedbackDTO;
import com.novel.vo.FeedbackVO;
import java.util.List;

public interface FeedbackService {
    void createFeedback(Long userId, String userNickname, CreateFeedbackDTO dto);
    Page<FeedbackVO> getUserFeedbacks(Long userId, int page, int size);
    FeedbackVO getFeedbackById(Long id);
    Page<FeedbackVO> getAllFeedbacks(int page, int size, String type, Integer status, Integer priority, String keyword);
    void handleFeedback(Long feedbackId, HandleFeedbackDTO dto, Long handlerId, String handlerName);
    void deleteFeedback(Long id);
    void batchDeleteFeedbacks(List<Long> ids);
    void notifyAdmins(Long feedbackId, String type, String content);
    void notifyUser(Long userId, Long feedbackId, Integer status, String message);
}
