package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.enums.FeedbackPriorityEnum;
import com.novel.common.enums.FeedbackStatusEnum;
import com.novel.common.enums.FeedbackTypeEnum;
import com.novel.common.enums.NotificationTypeEnum;
import com.novel.dto.AssignFeedbackDTO;
import com.novel.dto.ConfirmFeedbackDTO;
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
import com.novel.utils.IdReorganizer;
import com.novel.vo.FeedbackLogVO;
import com.novel.vo.FeedbackVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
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
        log.setAction("CREATE");
        log.setBeforeStatus(null);
        log.setAfterStatus(FeedbackStatusEnum.PENDING.getCode());
        log.setContent("用户提交反馈");
        log.setCreateTime(LocalDateTime.now());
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
    public Page<FeedbackVO> getAllFeedbacks(int page, int size, String type, Integer status, Integer priority, String keyword, String sortField, String sortOrder) {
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
        
        if ("id".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(Feedback::getId);
            } else {
                wrapper.orderByDesc(Feedback::getId);
            }
        } else if ("createTime".equals(sortField) || "createdTime".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(Feedback::getCreatedTime);
            } else {
                wrapper.orderByDesc(Feedback::getCreatedTime);
            }
        } else if ("priority".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(Feedback::getPriority);
            } else {
                wrapper.orderByDesc(Feedback::getPriority);
            }
        } else {
            wrapper.orderByDesc(Feedback::getPriority).orderByDesc(Feedback::getCreatedTime);
        }
        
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
        log.setAction("HANDLE");
        log.setBeforeStatus(oldStatus != null ? oldStatus.getCode() : null);
        log.setAfterStatus(dto.getStatus());
        log.setContent("处理反馈: " + dto.getHandleResult());
        log.setCreateTime(LocalDateTime.now());
        feedbackLogMapper.insert(log);

        notifyUser(feedback.getUserId(), feedbackId, dto.getStatus(), dto.getHandleResult());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFeedback(Long id) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            throw new BizException("反馈不存在");
        }

        FeedbackLog log = new FeedbackLog();
        log.setFeedbackId(id);
        log.setOperatorId(null);
        log.setOperatorName("SYSTEM");
        log.setAction("DELETE");
        log.setBeforeStatus(feedback.getStatus());
        log.setAfterStatus(null);
        log.setContent("删除反馈");
        log.setCreateTime(LocalDateTime.now());
        feedbackLogMapper.insert(log);

        // 1. 删除反馈记录
        feedbackMapper.deleteById(id);
        
        // 2. 执行ID重排，保持ID连续
        IdReorganizer.reorganizeIds(
            feedbackMapper,
            Feedback.class,
            "feedback",
            id
        );
        
        this.log.info("[删除反馈] 删除完成并执行ID重排 - feedbackId={}", id);
    }

    @Override
    @Transactional
    public void batchDeleteFeedbacks(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            Feedback feedback = feedbackMapper.selectById(id);
            if (feedback != null) {
                FeedbackLog log = new FeedbackLog();
                log.setFeedbackId(id);
                log.setOperatorId(null);
                log.setOperatorName("SYSTEM");
                log.setAction("DELETE");
                log.setBeforeStatus(feedback.getStatus());
                log.setAfterStatus(null);
                log.setContent("批量删除反馈");
                log.setCreateTime(LocalDateTime.now());
                feedbackLogMapper.insert(log);
            }
        }
        feedbackMapper.deleteBatchIds(ids);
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
            log.warn("WebSocket通知管理员失败: feedbackId={}, error={}", feedbackId, e.getMessage());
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
            log.warn("WebSocket通知用户失败: userId={}, feedbackId={}, error={}", userId, feedbackId, e.getMessage());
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

    private static final Map<String, List<String>> CATEGORY_KEYWORDS = Map.of(
            "ACCOUNT", Arrays.asList("账号", "登录", "密码", "注册", "冻结", "封号", "注销", "安全"),
            "PAYMENT", Arrays.asList("充值", "支付", "退款", "书币", "余额", "扣费", "到账", "付款"),
            "CONTENT", Arrays.asList("小说", "章节", "阅读", "更新", "内容", "错字", "缺章", "排序"),
            "AUTHOR", Arrays.asList("作者", "发布", "审核", "创作", "稿费", "签约", "入驻"),
            "TECHNICAL", Arrays.asList("bug", "错误", "崩溃", "卡顿", "加载", "闪退", "白屏", "网络"),
            "SUGGESTION", Arrays.asList("建议", "希望", "优化", "改进", "增加", "功能", "体验")
    );

    private static final Map<String, String> CATEGORY_DEPARTMENT = Map.of(
            "ACCOUNT", "用户运营部",
            "PAYMENT", "财务部",
            "CONTENT", "内容运营部",
            "AUTHOR", "作者运营部",
            "TECHNICAL", "技术部",
            "SUGGESTION", "产品部"
    );

    @Override
    public String autoClassify(String content, String type) {
        if (content == null || content.trim().isEmpty()) return "OTHER";

        String lowerContent = content.toLowerCase();

        if (type != null) {
            FeedbackTypeEnum typeEnum = FeedbackTypeEnum.fromCode(type);
            if (typeEnum != null) {
                switch (typeEnum) {
                    case ORDER: return "ORDER";
                    case NOVEL: return "NOVEL";
                    case CHAPTER: return "CHAPTER";
                    case COMMENT: return "COMMENT";
                    default: break;
                }
            }
        }

        String bestCategory = "OTHER";
        int maxMatches = 0;

        for (Map.Entry<String, List<String>> entry : CATEGORY_KEYWORDS.entrySet()) {
            int matches = 0;
            for (String keyword : entry.getValue()) {
                if (lowerContent.contains(keyword.toLowerCase())) {
                    matches++;
                }
            }
            if (matches > maxMatches) {
                maxMatches = matches;
                bestCategory = entry.getKey();
            }
        }

        return bestCategory;
    }

    @Override
    @Transactional
    public void classifyFeedback(Long feedbackId, String category, Long operatorId, String operatorName) {
        Feedback feedback = feedbackMapper.selectById(feedbackId);
        if (feedback == null) throw new BizException("反馈不存在");
        if (feedback.getStatus() != FeedbackStatusEnum.PENDING.getCode()) {
            throw new BizException("只有待处理的反馈才能进行分类");
        }

        String oldStatus = String.valueOf(feedback.getStatus());
        feedback.setCategory(category);
        feedback.setStatus(FeedbackStatusEnum.CLASSIFIED.getCode());
        feedback.setUpdatedTime(LocalDateTime.now());
        feedbackMapper.updateById(feedback);

        FeedbackLog log = new FeedbackLog();
        log.setFeedbackId(feedbackId);
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setAction("CLASSIFY");
        log.setBeforeStatus(Integer.parseInt(oldStatus));
        log.setAfterStatus(FeedbackStatusEnum.CLASSIFIED.getCode());
        log.setContent("自动分类为: " + category + "，建议分派至: " + CATEGORY_DEPARTMENT.getOrDefault(category, "综合部"));
        log.setCreateTime(LocalDateTime.now());
        feedbackLogMapper.insert(log);
    }

    @Override
    @Transactional
    public void assignFeedback(Long feedbackId, AssignFeedbackDTO dto, Long operatorId, String operatorName) {
        Feedback feedback = feedbackMapper.selectById(feedbackId);
        if (feedback == null) throw new BizException("反馈不存在");
        if (feedback.getStatus() != FeedbackStatusEnum.CLASSIFIED.getCode()
                && feedback.getStatus() != FeedbackStatusEnum.PENDING.getCode()) {
            throw new BizException("当前状态不允许分派");
        }

        String oldStatus = String.valueOf(feedback.getStatus());
        feedback.setHandlerId(dto.getHandlerId());
        feedback.setHandlerName(dto.getHandlerName());
        feedback.setDepartment(dto.getDepartment() != null ? dto.getDepartment() : CATEGORY_DEPARTMENT.getOrDefault(feedback.getCategory(), "综合部"));
        feedback.setStatus(FeedbackStatusEnum.ASSIGNED.getCode());
        feedback.setUpdatedTime(LocalDateTime.now());
        feedbackMapper.updateById(feedback);

        FeedbackLog log = new FeedbackLog();
        log.setFeedbackId(feedbackId);
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setAction("ASSIGN");
        log.setBeforeStatus(Integer.parseInt(oldStatus));
        log.setAfterStatus(FeedbackStatusEnum.ASSIGNED.getCode());
        log.setContent("分派至: " + feedback.getDepartment() + " - " + dto.getHandlerName()
                + (dto.getAssignNote() != null ? "，备注: " + dto.getAssignNote() : ""));
        log.setCreateTime(LocalDateTime.now());
        feedbackLogMapper.insert(log);

        notifyUser(feedback.getUserId(), feedbackId, FeedbackStatusEnum.ASSIGNED.getCode(),
                "您的反馈已分派至" + feedback.getDepartment() + "处理");
    }

    @Override
    @Transactional
    public void resolveFeedback(Long feedbackId, String handleResult, Long handlerId, String handlerName) {
        Feedback feedback = feedbackMapper.selectById(feedbackId);
        if (feedback == null) throw new BizException("反馈不存在");
        if (feedback.getStatus() != FeedbackStatusEnum.ASSIGNED.getCode()
                && feedback.getStatus() != FeedbackStatusEnum.PROCESSING.getCode()) {
            throw new BizException("当前状态不允许标记解决");
        }

        String oldStatus = String.valueOf(feedback.getStatus());
        feedback.setStatus(FeedbackStatusEnum.USER_CONFIRMING.getCode());
        feedback.setHandleResult(handleResult);
        feedback.setHandleTime(LocalDateTime.now());
        feedback.setUpdatedTime(LocalDateTime.now());
        feedbackMapper.updateById(feedback);

        FeedbackLog log = new FeedbackLog();
        log.setFeedbackId(feedbackId);
        log.setOperatorId(handlerId);
        log.setOperatorName(handlerName);
        log.setAction("RESOLVE");
        log.setBeforeStatus(Integer.parseInt(oldStatus));
        log.setAfterStatus(FeedbackStatusEnum.USER_CONFIRMING.getCode());
        log.setContent("标记已解决: " + handleResult);
        log.setCreateTime(LocalDateTime.now());
        feedbackLogMapper.insert(log);

        notifyUser(feedback.getUserId(), feedbackId, FeedbackStatusEnum.USER_CONFIRMING.getCode(),
                "您的反馈已处理完成，请确认是否满意: " + handleResult);
    }

    @Override
    @Transactional
    public boolean confirmFeedback(Long feedbackId, Long userId, ConfirmFeedbackDTO dto) {
        Feedback feedback = feedbackMapper.selectById(feedbackId);
        if (feedback == null) throw new BizException("反馈不存在");
        if (!feedback.getUserId().equals(userId)) throw new BizException("无权操作此反馈");
        if (feedback.getStatus() != FeedbackStatusEnum.USER_CONFIRMING.getCode()) {
            throw new BizException("当前状态不允许确认");
        }

        String oldStatus = String.valueOf(feedback.getStatus());
        feedback.setUserSatisfied(dto.getSatisfied());
        feedback.setUserComment(dto.getUserComment());
        feedback.setUserConfirmTime(LocalDateTime.now());

        if (dto.getSatisfied()) {
            feedback.setStatus(FeedbackStatusEnum.CONFIRMED.getCode());
        } else {
            feedback.setStatus(FeedbackStatusEnum.PROCESSING.getCode());
        }
        feedback.setUpdatedTime(LocalDateTime.now());
        feedbackMapper.updateById(feedback);

        FeedbackLog log = new FeedbackLog();
        log.setFeedbackId(feedbackId);
        log.setOperatorId(userId);
        log.setOperatorName("用户");
        log.setAction("CONFIRM");
        log.setBeforeStatus(Integer.parseInt(oldStatus));
        log.setAfterStatus(feedback.getStatus());
        log.setContent(dto.getSatisfied()
                ? "用户确认满意"
                : "用户不满意，需继续处理" + (dto.getUserComment() != null ? "，意见: " + dto.getUserComment() : ""));
        log.setCreateTime(LocalDateTime.now());
        feedbackLogMapper.insert(log);

        if (!dto.getSatisfied()) {
            notifyAdmins(feedbackId, feedback.getType(), "用户对反馈处理不满意，需重新处理");
        }

        return true;
    }

    @Override
    @Transactional
    public void closeFeedback(Long feedbackId, Long operatorId, String operatorName) {
        Feedback feedback = feedbackMapper.selectById(feedbackId);
        if (feedback == null) throw new BizException("反馈不存在");
        if (feedback.getStatus() != FeedbackStatusEnum.CONFIRMED.getCode()
                && feedback.getStatus() != FeedbackStatusEnum.RESOLVED.getCode()) {
            throw new BizException("只有已确认或已解决的反馈才能关闭");
        }

        String oldStatus = String.valueOf(feedback.getStatus());
        feedback.setStatus(FeedbackStatusEnum.CLOSED.getCode());
        feedback.setUpdatedTime(LocalDateTime.now());
        feedbackMapper.updateById(feedback);

        FeedbackLog log = new FeedbackLog();
        log.setFeedbackId(feedbackId);
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setAction("CLOSE");
        log.setBeforeStatus(Integer.parseInt(oldStatus));
        log.setAfterStatus(FeedbackStatusEnum.CLOSED.getCode());
        log.setContent("关闭反馈");
        log.setCreateTime(LocalDateTime.now());
        feedbackLogMapper.insert(log);
    }

    @Override
    public List<FeedbackLogVO> getFeedbackLogs(Long feedbackId) {
        LambdaQueryWrapper<FeedbackLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FeedbackLog::getFeedbackId, feedbackId).orderByAsc(FeedbackLog::getCreateTime);
        List<FeedbackLog> logs = feedbackLogMapper.selectList(wrapper);
        return logs.stream().map(this::toFeedbackLogVO).collect(Collectors.toList());
    }

    @Override
    public Page<FeedbackVO> getDepartmentFeedbacks(String department, int page, int size, Integer status) {
        Page<Feedback> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getDepartment, department);
        if (status != null) {
            wrapper.eq(Feedback::getStatus, status);
        }
        wrapper.orderByDesc(Feedback::getPriority).orderByDesc(Feedback::getCreatedTime);
        Page<Feedback> feedbackPage = feedbackMapper.selectPage(pageParam, wrapper);
        return convertToVOPage(feedbackPage);
    }

    private FeedbackLogVO toFeedbackLogVO(FeedbackLog log) {
        return FeedbackLogVO.builder()
                .id(log.getId())
                .feedbackId(log.getFeedbackId())
                .operatorId(log.getOperatorId())
                .operatorName(log.getOperatorName())
                .action(log.getAction())
                .content(log.getContent())
                .beforeStatus(log.getBeforeStatus())
                .afterStatus(log.getAfterStatus())
                .createTime(log.getCreateTime())
                .build();
    }
}
