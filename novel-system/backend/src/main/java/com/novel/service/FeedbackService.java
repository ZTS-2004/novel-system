package com.novel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.dto.AssignFeedbackDTO;
import com.novel.dto.ConfirmFeedbackDTO;
import com.novel.dto.CreateFeedbackDTO;
import com.novel.dto.HandleFeedbackDTO;
import com.novel.vo.FeedbackLogVO;
import com.novel.vo.FeedbackVO;
import java.util.List;

public interface FeedbackService {
    void createFeedback(Long userId, String userNickname, CreateFeedbackDTO dto);
    Page<FeedbackVO> getUserFeedbacks(Long userId, int page, int size);
    FeedbackVO getFeedbackById(Long id);
    Page<FeedbackVO> getAllFeedbacks(int page, int size, String type, Integer status, Integer priority, String keyword, String sortField, String sortOrder);
    void handleFeedback(Long feedbackId, HandleFeedbackDTO dto, Long handlerId, String handlerName);
    void deleteFeedback(Long id);
    void batchDeleteFeedbacks(List<Long> ids);
    void notifyAdmins(Long feedbackId, String type, String content);
    void notifyUser(Long userId, Long feedbackId, Integer status, String message);

    String autoClassify(String content, String type);
    void classifyFeedback(Long feedbackId, String category, Long operatorId, String operatorName);
    void assignFeedback(Long feedbackId, AssignFeedbackDTO dto, Long operatorId, String operatorName);
    void resolveFeedback(Long feedbackId, String handleResult, Long handlerId, String handlerName);
    boolean confirmFeedback(Long feedbackId, Long userId, ConfirmFeedbackDTO dto);
    void closeFeedback(Long feedbackId, Long operatorId, String operatorName);
    List<FeedbackLogVO> getFeedbackLogs(Long feedbackId);
    Page<FeedbackVO> getDepartmentFeedbacks(String department, int page, int size, Integer status);
}
