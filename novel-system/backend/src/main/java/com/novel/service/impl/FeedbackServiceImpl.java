package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.enums.FeedbackPriorityEnum;
import com.novel.common.enums.FeedbackStatusEnum;
import com.novel.common.enums.FeedbackTypeEnum;
import com.novel.common.enums.NotificationTypeEnum;
import com.novel.dto.CreateFeedbackDTO;
import com.novel.dto.HandleFeedbackDTO;
import com.novel.entity.Feedback;
import com.novel.entity.FeedbackLog;
import com.novel.entity.Notification;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.FeedbackLogMapper;
import com.novel.mapper.FeedbackMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.FeedbackService;
import com.novel.service.NotificationService;
import com.novel.vo.FeedbackVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackMapper feedbackMapper;

    @Autowired
    private FeedbackLogMapper feedbackLogMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional
    public void createFeedback(Long userId, String userNickname, CreateFeedbackDTO dto) {
        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setUserNickname(userNickname);
        feedback.setType(dto.getType());
        feedback.setTargetId(dto.getTargetId());
        feedback.setTargetTitle(dto.getTargetTitle());
        feedback.setPriority(dto.getPriority() != null ? dto.getPriority() : 2);
        feedback.setContent(dto.getContent());
        feedback.setImages(dto.getImages());
        feedback.setStatus(FeedbackStatusEnum.PENDING.getCode());
        feedback.setCreatedTime(LocalDateTime.now());
        feedback.setUpdatedTime(LocalDateTime.now());

        feedbackMapper.insert(feedback);

        FeedbackLog log = new FeedbackLog();
        log.setFeedbackId(feedback.getId());
        log.setOperatorId(userId);
        log.setOperatorName(userNickname);
        log.setOperatorRole("USER");
        log.setAction("CREATE");
        log.setBeforeStatus(null);
        log.setAfterStatus(FeedbackStatusEnum.PENDING.getCode());
        log.setContent("用户提交反馈");
        log.setCreatedTime(LocalDateTime.now());
        feedbackLogMapper.insert(log);

        notifyAdmins(feedback.getId(), dto.getType(), "您有新的用户反馈待处理");
    }

    @Override
    public Page<FeedbackVO> getUserFeedbacks(Long userId, int page, int size) {
        Page<Feedback> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getUserId, userId).orderByDesc(Feedback::getCreatedTime);
        Page<Feedback> feedbackPage = feedbackMapper.selectPage(pageParam, wrapper);
        return convertToVOPage(feedbackPage);
    }

    @Override
    public FeedbackVO getFeedbackById(Long id) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            throw new BizException("反馈不存在");
        }
        return convertToVO(feedback);
    }

    @Override
    public Page<FeedbackVO> getAllFeedbacks(int page, int size, String type, Integer status, Integer priority, String keyword) {
        Page<Feedback> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Feedback::getType, type);
        }
        if (status != null) {
            wrapper.eq(Feedback::getStatus, status);
        }
        if (priority != null) {
            wrapper.eq(Feedback::getPriority, priority);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Feedback::getContent, keyword)
                    .or().like(Feedback::getUserNickname, keyword)
                    .or().like(Feedback::getTargetTitle, keyword));
        }
        wrapper.orderByDesc(Feedback::getPriority).orderByDesc(Feedback::getCreatedTime);
        Page<Feedback> feedbackPage = feedbackMapper.selectPage(pageParam, wrapper);
        return convertToVOPage(feedbackPage);
    }

    @Override
    @Transactional
    public void handleFeedback(Long feedbackId, HandleFeedbackDTO dto, Long handlerId, String handlerName) {
        Feedback feedback = feedbackMapper.selectById(feedbackId);
        if (feedback == null) {
            throw new BizException("反馈不存在");
        }

        FeedbackStatusEnum newStatus = FeedbackStatusEnum.fromCode(dto.getStatus());
        if (newStatus == null) {
            throw new BizException("无效的处理状态");
        }

        FeedbackStatusEnum oldStatus = FeedbackStatusEnum.fromCode(feedback.getStatus());
        feedback.setStatus(dto.getStatus());
        feedback.setHandlerId(handlerId);
        feedback.setHandlerName(handlerName);
        feedback.setHandleResult(dto.getHandleResult());
        feedback.setHandleTime(LocalDateTime.now());
        feedback.setUpdatedTime(LocalDateTime.now());
        feedbackMapper.updateById(feedback);

        FeedbackLog log = new FeedbackLog();
        log.setFeedbackId(feedbackId);
        log.setOperatorId(handlerId);
        log.setOperatorName(handlerName);
        log.setOperatorRole("ADMIN");
        log.setAction("HANDLE");
        log.setBeforeStatus(oldStatus != null ? oldStatus.getCode() : null);
        log.setAfterStatus(dto.getStatus());
        log.setContent("处理反馈: " + dto.getHandleResult());
        log.setCreatedTime(LocalDateTime.now());
        feedbackLogMapper.insert(log);

        notifyUser(feedback.getUserId(), feedbackId, dto.getStatus(), dto.getHandleResult());
    }

    @Override
    @Transactional
    public void deleteFeedback(Long id) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            throw new BizException("反馈不存在");
        }

        FeedbackLog log = new FeedbackLog();
        log.setFeedbackId(id);
        log.setOperatorId(null);
        log.setOperatorName("SYSTEM");
        log.setOperatorRole("SYSTEM");
        log.setAction("DELETE");
        log.setBeforeStatus(feedback.getStatus());
        log.setAfterStatus(null);
        log.setContent("删除反馈");
        log.setCreatedTime(LocalDateTime.now());
        feedbackLogMapper.insert(log);

        feedbackMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void batchDeleteFeedbacks(List<Long> ids) {
        for (Long id : ids) {
            deleteFeedback(id);
        }
    }

    @Override
    public void notifyAdmins(Long feedbackId, String type, String content) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRole, "ADMIN");
        List<User> admins = userMapper.selectList(wrapper);

        for (User admin : admins) {
            notificationService.sendNotification(
                    admin.getId(),
                    NotificationTypeEnum.FEEDBACK.getCode(),
                    "新反馈通知",
                    content + " [类型:" + FeedbackTypeEnum.fromCode(type).getDescription() + "]",
                    feedbackId,
                    "FEEDBACK"
            );
        }

        try {
            messagingTemplate.convertAndSend("/topic/admin/feedback", feedbackId);
        } catch (Exception e) {
        }
    }

    @Override
    public void notifyUser(Long userId, Long feedbackId, Integer status, String message) {
        FeedbackStatusEnum statusEnum = FeedbackStatusEnum.fromCode(status);
        String statusDesc = statusEnum != null ? statusEnum.getDescription() : "未知";

        notificationService.sendNotification(
                userId,
                NotificationTypeEnum.FEEDBACK.getCode(),
                "反馈处理通知",
                "您的反馈已处理，处理状态: " + statusDesc + "，处理结果: " + (message != null ? message : "无"),
                feedbackId,
                "FEEDBACK"
        );

        try {
            messagingTemplate.convertAndSend("/topic/user/" + userId + "/feedback", feedbackId);
        } catch (Exception e) {
        }
    }

    private Page<FeedbackVO> convertToVOPage(Page<Feedback> page) {
        Page<FeedbackVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertToVO).collect(Collectors.toList()));
        return voPage;
    }

    private FeedbackVO convertToVO(Feedback feedback) {
        FeedbackVO vo = new FeedbackVO();
        BeanUtils.copyProperties(feedback, vo);

        FeedbackTypeEnum typeEnum = FeedbackTypeEnum.fromCode(feedback.getType());
        vo.setTypeDescription(typeEnum != null ? typeEnum.getDescription() : feedback.getType());

        FeedbackStatusEnum statusEnum = FeedbackStatusEnum.fromCode(feedback.getStatus());
        vo.setStatusDescription(statusEnum != null ? statusEnum.getDescription() : "未知");

        FeedbackPriorityEnum priorityEnum = FeedbackPriorityEnum.fromCode(feedback.getPriority());
        vo.setPriorityDescription(priorityEnum != null ? priorityEnum.getDescription() : "未知");

        return vo;
    }
}
