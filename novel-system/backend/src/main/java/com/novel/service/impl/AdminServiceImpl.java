package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Constants;
import com.novel.common.PageResult;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.RechargeStatusEnum;
import com.novel.common.enums.RoleEnum;
import com.novel.common.enums.StatusEnum;
import com.novel.common.log.AdminOperationLogger;
import com.novel.dto.LoginDTO;
import com.novel.dto.ReviewDTO;
import com.novel.entity.*;
import com.novel.exception.BizException;
import com.novel.mapper.*;
import com.novel.security.JwtUtil;
import com.novel.service.AdminService;
import com.novel.service.IncomeService;
import com.novel.service.NovelService;
import com.novel.service.NotificationService;
import com.novel.vo.*;
import com.novel.utils.PasswordEncoder;
import com.novel.utils.IdReorganizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private AuthorApplyMapper authorApplyMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private RechargeMapper rechargeMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private FeedbackMapper feedbackMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private CommentLikeMapper commentLikeMapper;

    @Autowired
    private ReadingHistoryMapper readingHistoryMapper;

    @Autowired
    private WithdrawalMapper withdrawalMapper;

    @Autowired
    private VipMemberMapper vipMemberMapper;

    @Autowired
    private AiConversationMapper aiConversationMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired
    private NewsMapper newsMapper;

    @Autowired
    private AiConfigMapper aiConfigMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AdminOperationLogger operationLogger;

    @Override
    public LoginVO adminLogin(LoginDTO dto) {
        logger.info("[管理员登录] 管理员登录请求 - username={}", dto.getUsername());
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            logger.warn("[管理员登录] 用户名或密码错误 - username={}", dto.getUsername());
            throw new BizException(ErrorCode.INVALID_CREDENTIALS);
        }

        if (user.getRole() == null || user.getRole() != RoleEnum.ADMIN.getValue()) {
            logger.warn("[管理员登录] 非管理员角色尝试登录 - username={}, role={}", dto.getUsername(), user.getRole());
            throw new BizException(ErrorCode.ADMIN_CREDENTIALS_INVALID);
        }

        String roleString = convertRoleToString(user.getRole());
        String token = jwtUtil.generateToken(user.getId(), roleString);
        logger.info("[管理员登录] 管理员登录成功 - userId={}, username={}", user.getId(), user.getUsername());
        
        return LoginVO.builder()
                .token(token)
                .user(toUserVO(user))
                .build();
    }

    @Override
    public PageResult<NovelVO> getPendingNovels(Integer page, Integer size, String keyword, Integer status, String category, String sortField, String sortOrder) {
        page = page == null ? 1 : page;
        size = size == null ? Constants.PAGE_SIZE : size;

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(Novel::getStatus, status);
        } else {
            wrapper.eq(Novel::getStatus, StatusEnum.NOVEL_PENDING);
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Novel::getTitle, keyword).or().like(Novel::getAuthorName, keyword));
        }
        
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Novel::getCategory, category);
        }
        
        // 排序处理：默认按ID降序，支持前端传入排序字段和方向
        if ("id".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(Novel::getId);
            } else {
                wrapper.orderByDesc(Novel::getId);
            }
        } else {
            wrapper.orderByDesc(Novel::getId);
        }

        Page<Novel> pageResult = novelMapper.selectPage(new Page<>(page, size), wrapper);

        List<NovelVO> records = pageResult.getRecords().stream()
                .map(this::toNovelVO)
                .collect(Collectors.toList());

        return PageResult.of(records, pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"novelDetail", "hotRank"}, allEntries = true)
    public void reviewNovel(Long id, ReviewDTO dto, Long reviewerId) {
        logger.info("[小说审核] 审核小说请求 - novelId={}, result={}, reason={}, reviewerId={}", id, dto.getResult(), dto.getReason(), reviewerId);

        Novel novel = novelMapper.selectById(id);
        if (novel == null) {
            logger.error("[小说审核] 小说不存在 - novelId={}", id);
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }

        boolean isPass = Constants.REVIEW_PASS == (dto.getResult() != null ? dto.getResult() : 0);

        Integer newStatus = isPass
                ? StatusEnum.NOVEL_APPROVED
                : StatusEnum.NOVEL_REJECTED;
        logger.debug("[小说审核] 状态变更 - novelId={}, oldStatus={}, newStatus={}", id, novel.getStatus(), newStatus);

        LambdaUpdateWrapper<Novel> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Novel::getId, id)
                .set(Novel::getStatus, newStatus)
                .set(Novel::getReviewReason, dto.getReason())
                .set(Novel::getUpdateTime, LocalDateTime.now());
        novelMapper.update(null, updateWrapper);
        logger.info("[小说审核] 小说状态更新成功 - novelId={}, newStatus={}", id, newStatus);

        Review review = new Review();
        review.setTargetType(Constants.TARGET_TYPE_NOVEL);
        review.setTargetId(id);
        review.setReviewerId(reviewerId);
        review.setResult(dto.getResult());
        review.setReason(dto.getReason());
        reviewMapper.insert(review);
        logger.debug("[小说审核] 审核记录创建 - novelId={}, reviewResult={}, reviewerId={}", id, dto.getResult(), reviewerId);

        if (notificationService != null) {
            String title = isPass ? "小说审核通过" : "小说审核被拒绝";
            String content = isPass
                    ? "您的小说《" + novel.getTitle() + "》已审核通过！由于平台规则，作品初始状态为下架，您可以在作者后台执行上架操作。"
                    : "您的小说《" + novel.getTitle() + "》审核未通过。拒绝理由：" + dto.getReason();
            notificationService.sendNotification(
                    novel.getAuthorId(),
                    "REVIEW",
                    title,
                    content,
                    novel.getId(),
                    "NOVEL"
            );
            logger.debug("[小说审核] 发送审核通知 - novelId={}, authorId={}, title={}", id, novel.getAuthorId(), title);
        }
        logger.info("[小说审核] 审核流程完成 - novelId={}, result={}", id, dto.getResult() == Constants.REVIEW_PASS ? "通过" : "拒绝");
    }

    @Override
    public PageResult<ChapterVO> getPendingChapters(Integer page, Integer size, String keyword, Integer status, String startDate, String endDate, String sortField, String sortOrder) {
        page = page == null ? 1 : page;
        size = size == null ? Constants.PAGE_SIZE : size;

        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(Chapter::getStatus, status);
        } else {
            wrapper.eq(Chapter::getStatus, StatusEnum.CHAPTER_PENDING);
        }

        if (keyword != null && !keyword.isEmpty()) {
            try {
                Long chapterId = Long.parseLong(keyword);
                wrapper.eq(Chapter::getId, chapterId);
            } catch (NumberFormatException e) {
                List<Long> matchedNovelIds = new ArrayList<>();
                LambdaQueryWrapper<Novel> novelWrapper = new LambdaQueryWrapper<>();
                novelWrapper.like(Novel::getTitle, keyword);
                List<Novel> novels = novelMapper.selectList(novelWrapper);
                if (!novels.isEmpty()) {
                    matchedNovelIds = novels.stream().map(Novel::getId).collect(Collectors.toList());
                }

                final List<Long> finalMatchedNovelIds = matchedNovelIds;
                if (!finalMatchedNovelIds.isEmpty()) {
                    wrapper.and(w -> w.in(Chapter::getNovelId, finalMatchedNovelIds).or().like(Chapter::getTitle, keyword));
                } else {
                    wrapper.and(w -> w.like(Chapter::getTitle, keyword));
                }
            }
        }

        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(Chapter::getCreateTime, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(Chapter::getCreateTime, endDate + " 23:59:59");
        }

        // 排序处理：默认按ID降序，支持前端传入排序字段和方向
        if ("id".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(Chapter::getId);
            } else {
                wrapper.orderByDesc(Chapter::getId);
            }
        } else {
            wrapper.orderByDesc(Chapter::getId);
        }

        Page<Chapter> pageResult = chapterMapper.selectPage(new Page<>(page, size), wrapper);

        Map<Long, Novel> novelMap = batchLoadNovels(pageResult.getRecords());
        Map<Long, User> authorMap = batchLoadAuthorsFromNovels(pageResult.getRecords());

        List<ChapterVO> records = pageResult.getRecords().stream()
                .map(ch -> toChapterVO(ch, novelMap.get(ch.getNovelId()), authorMap))
                .collect(Collectors.toList());

        return PageResult.of(records, pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @Override
    @Transactional
    public void reviewChapter(Long id, ReviewDTO dto, Long reviewerId) {
        Chapter chapter = chapterMapper.selectById(id);
        if (chapter == null) {
            throw new BizException(ErrorCode.CHAPTER_NOT_FOUND);
        }

        boolean isPass = Constants.REVIEW_PASS == (dto.getResult() != null ? dto.getResult() : 0);

        Integer newStatus = isPass 
                ? StatusEnum.CHAPTER_APPROVED 
                : StatusEnum.CHAPTER_REJECTED;
        
        LambdaUpdateWrapper<Chapter> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Chapter::getId, id)
                .set(Chapter::getStatus, newStatus)
                .set(Chapter::getReviewReason, dto.getReason())
                .set(Chapter::getUpdateTime, LocalDateTime.now());
        chapterMapper.update(null, updateWrapper);

        Review review = new Review();
        review.setTargetType(Constants.TARGET_TYPE_CHAPTER);
        review.setTargetId(id);
        review.setReviewerId(reviewerId);
        review.setResult(dto.getResult());
        review.setReason(dto.getReason());
        reviewMapper.insert(review);

        if (isPass) {
            Novel chapterNovel = novelMapper.selectById(chapter.getNovelId());
            if (chapterNovel != null) {
                if (chapterNovel.getStatus() != null && chapterNovel.getStatus() == StatusEnum.NOVEL_PENDING) {
                    LambdaUpdateWrapper<Novel> novelUpdateWrapper = new LambdaUpdateWrapper<>();
                    novelUpdateWrapper.eq(Novel::getId, chapter.getNovelId())
                            .set(Novel::getStatus, StatusEnum.NOVEL_APPROVED)
                            .set(Novel::getUpdateTime, LocalDateTime.now());
                    novelMapper.update(null, novelUpdateWrapper);
                    if (notificationService != null) {
                        notificationService.sendNotification(
                                chapterNovel.getAuthorId(),
                                "SYSTEM",
                                "作品审核通过通知",
                                "恭喜！您的作品《" + chapterNovel.getTitle() + "》已通过审核，现已正式上线",
                                chapterNovel.getId(),
                                "NOVEL"
                        );
                    }
                }
            }
        } else {
            Novel chapterNovel = novelMapper.selectById(chapter.getNovelId());
            if (chapterNovel != null && chapterNovel.getStatus() != null && chapterNovel.getStatus() == StatusEnum.NOVEL_APPROVED) {
                LambdaQueryWrapper<Chapter> approvedWrapper = new LambdaQueryWrapper<>();
                approvedWrapper.eq(Chapter::getNovelId, chapter.getNovelId());
                approvedWrapper.eq(Chapter::getStatus, StatusEnum.CHAPTER_APPROVED);
                approvedWrapper.ne(Chapter::getId, id);
                long otherApprovedCount = chapterMapper.selectCount(approvedWrapper);
                if (otherApprovedCount == 0) {
                    LambdaUpdateWrapper<Novel> novelUpdateWrapper = new LambdaUpdateWrapper<>();
                    novelUpdateWrapper.eq(Novel::getId, chapter.getNovelId())
                            .set(Novel::getStatus, StatusEnum.NOVEL_DOWN)
                            .set(Novel::getUpdateTime, LocalDateTime.now());
                    novelMapper.update(null, novelUpdateWrapper);
                    if (notificationService != null) {
                        notificationService.sendNotification(
                                chapterNovel.getAuthorId(),
                                "SYSTEM",
                                "作品自动下架通知",
                                "您的作品《" + chapterNovel.getTitle() + "》因无有效已审核通过的章节，已被系统自动下架，补充章节并通过审核后可重新申请上架",
                                chapterNovel.getId(),
                                "NOVEL"
                        );
                    }
                }
            }
        }

        if (notificationService != null) {
            Novel chapterNovel = novelMapper.selectById(chapter.getNovelId());
            if (chapterNovel != null) {
                String title = isPass ? "章节审核通过" : "章节审核被拒绝";
                String content;
                if (isPass) {
                    content = "您的章节《" + chapter.getTitle() + "》已审核通过！";
                } else {
                    content = "您的章节《" + chapter.getTitle() + "》审核未通过。拒绝理由：" + (dto.getReason() != null && !dto.getReason().isEmpty() ? dto.getReason() : "无");
                }
                notificationService.sendNotification(
                        chapterNovel.getAuthorId(),
                        "REVIEW",
                        title,
                        content,
                        chapter.getId(),
                        "CHAPTER"
                );
            }
        }
    }

    @Override
    public PageResult<UserVO> getUserList(Integer page, Integer size, String keyword, String roleFilter, Integer status, String sort) {
        page = page == null ? 1 : page;
        size = size == null ? Constants.PAGE_SIZE : size;

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword).or().like(User::getPenName, keyword));
        }
        
        if (roleFilter != null && !roleFilter.isEmpty()) {
            Integer roleValue = convertRoleToValue(roleFilter);
            wrapper.eq(User::getRole, roleValue);
        }
        
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        
        if (sort != null && !sort.isEmpty()) {
            String[] sortParts = sort.split("_");
            String sortField = sortParts[0];
            String sortOrder = sortParts.length > 1 ? sortParts[1] : "desc";
            
            boolean isAsc = "asc".equalsIgnoreCase(sortOrder);
            
            if ("id".equals(sortField)) {
                wrapper.orderBy(true, isAsc, User::getId);
            } else if ("createdAt".equals(sortField) || "createTime".equals(sortField)) {
                wrapper.orderBy(true, isAsc, User::getCreateTime);
            } else if ("lastLoginTime".equals(sortField) || "lastLogin".equals(sortField)) {
                wrapper.orderBy(true, isAsc, User::getLastLoginTime);
            } else {
                wrapper.orderByDesc(User::getId);
            }
        } else {
            wrapper.orderByDesc(User::getId);
        }

        Page<User> pageResult = userMapper.selectPage(new Page<>(page, size), wrapper);

        Map<Long, Long> novelCountMap = batchLoadNovelCounts(pageResult.getRecords());
        Map<Long, Long> commentCountMap = batchLoadCommentCounts(pageResult.getRecords());

        List<UserVO> records = pageResult.getRecords().stream()
                .map(u -> toUserVO(u, novelCountMap, commentCountMap))
                .collect(Collectors.toList());

        return PageResult.of(records, pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }
    
    private Integer convertRoleToValue(String role) {
        if (role == null) return null;
        RoleEnum roleEnum = RoleEnum.fromCode(role.toUpperCase());
        return roleEnum != null ? roleEnum.getValue() : RoleEnum.USER.getValue();
    }

    @Override
    @Transactional
    public void updateUserStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        Integer oldStatus = user.getStatus();
        user.setStatus(status);
        userMapper.updateById(user);
        
        if (notificationService != null && !oldStatus.equals(status)) {
            String title = status == StatusEnum.NORMAL ? "账号已启用" : "账号已禁用";
            String content = status == StatusEnum.NORMAL 
                ? "您的账号已恢复正常使用，感谢您的理解与支持。"
                : "您的账号已被禁用，如有疑问请联系管理员。";
            notificationService.sendNotification(
                user.getId(),
                "SYSTEM",
                title,
                content,
                user.getId(),
                "USER"
            );
        }
    }

    @Override
    @Transactional
    public void updateUserRole(Long id, String role) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        Integer oldRole = user.getRole();
        Integer roleValue = convertRoleToValue(role);
        user.setRole(roleValue);
        userMapper.updateById(user);
        
        if (notificationService != null && !oldRole.equals(roleValue)) {
            String oldRoleName = getRoleName(oldRole);
            String newRoleName = getRoleName(roleValue);
            notificationService.sendNotification(
                user.getId(),
                "SYSTEM",
                "角色变更通知",
                "您的账号角色已从「" + oldRoleName + "」变更为「" + newRoleName + "」，如有疑问请联系管理员。",
                user.getId(),
                "USER"
            );
        }
    }
    
    private String getRoleName(Integer role) {
        if (role == null) return "未知";
        RoleEnum roleEnum = RoleEnum.fromValue(role);
        return roleEnum != null ? roleEnum.getDescription() : "未知";
    }

    @Override
    public PageResult<NovelVO> getAllNovels(Integer page, Integer size, String keyword, Integer status, String category, String sortField, String sortOrder) {
        page = page == null ? 1 : page;
        size = size == null ? Constants.PAGE_SIZE : size;

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            try {
                Long authorId = Long.parseLong(keyword);
                wrapper.eq(Novel::getAuthorId, authorId);
            } catch (NumberFormatException e) {
                wrapper.and(w -> w.like(Novel::getTitle, keyword).or().like(Novel::getAuthorName, keyword));
            }
        }
        if (status != null) {
            wrapper.eq(Novel::getStatus, status);
        }
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Novel::getCategory, category);
        }
        
        if ("id".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(Novel::getId);
            } else {
                wrapper.orderByDesc(Novel::getId);
            }
        } else if ("createTime".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(Novel::getCreateTime);
            } else {
                wrapper.orderByDesc(Novel::getCreateTime);
            }
        } else if ("readCount".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(Novel::getReadCount);
            } else {
                wrapper.orderByDesc(Novel::getReadCount);
            }
        } else {
            wrapper.orderByDesc(Novel::getId);
        }

        Page<Novel> pageResult = novelMapper.selectPage(new Page<>(page, size), wrapper);

        List<NovelVO> records = pageResult.getRecords().stream()
                .map(this::toNovelVO)
                .collect(Collectors.toList());

        return PageResult.of(records, pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @Override
    public PageResult<ChapterVO> getNovelChapters(Long novelId, Integer page, Integer size) {
        page = page == null ? 1 : page;
        size = size == null ? Constants.PAGE_SIZE : size;

        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chapter::getNovelId, novelId);
        wrapper.orderByAsc(Chapter::getChapterOrder);

        Page<Chapter> pageResult = chapterMapper.selectPage(new Page<>(page, size), wrapper);

        Novel novel = novelMapper.selectById(novelId);

        List<ChapterVO> records = pageResult.getRecords().stream()
                .map(chapter -> {
                    ChapterVO vo = new ChapterVO();
                    vo.setId(chapter.getId());
                    vo.setNovelId(chapter.getNovelId());
                    vo.setTitle(chapter.getTitle());
                    vo.setChapterOrder(chapter.getChapterOrder());
                    vo.setWordCount(chapter.getWordCount());
                    vo.setStatus(chapter.getStatus());
                    vo.setCreateTime(chapter.getCreateTime());
                    vo.setUpdateTime(chapter.getUpdateTime());
                    return vo;
                })
                .collect(Collectors.toList());

        return PageResult.of(records, pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @Override
    @Transactional
    public void offlineNovel(Long id) {
        Novel novel = novelMapper.selectById(id);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        novel.setStatus(StatusEnum.NOVEL_DOWN);
        novel.setUpdateTime(LocalDateTime.now());
        novelMapper.updateById(novel);
    }

    @Override
    @Transactional
    public void onlineNovel(Long id) {
        Novel novel = novelMapper.selectById(id);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        if (novel.getStatus() != null && novel.getStatus() == StatusEnum.NOVEL_PENDING) {
            throw new BizException(ErrorCode.NOVEL_NOT_APPROVED);
        }
        if (novel.getStatus() != null && novel.getStatus() == StatusEnum.NOVEL_REJECTED) {
            throw new BizException(ErrorCode.NOVEL_REVIEW_REJECTED);
        }
        if (novel.getStatus() != null && novel.getStatus() == StatusEnum.NOVEL_ONLINE) {
            throw new BizException(ErrorCode.NOVEL_ALREADY_ONLINE);
        }
        LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
        chapterWrapper.eq(Chapter::getNovelId, id);
        long totalCount = chapterMapper.selectCount(chapterWrapper);
        if (totalCount == 0) {
            throw new BizException(ErrorCode.NOVEL_NO_CHAPTERS);
        }
        LambdaQueryWrapper<Chapter> approvedWrapper = new LambdaQueryWrapper<>();
        approvedWrapper.eq(Chapter::getNovelId, id);
        approvedWrapper.eq(Chapter::getStatus, StatusEnum.CHAPTER_APPROVED);
        long approvedCount = chapterMapper.selectCount(approvedWrapper);
        if (approvedCount == 0) {
            throw new BizException(ErrorCode.NOVEL_NO_APPROVED_CHAPTERS);
        }
        novel.setStatus(StatusEnum.NOVEL_ONLINE);
        novel.setUpdateTime(LocalDateTime.now());
        novelMapper.updateById(novel);
        if (notificationService != null) {
            try {
                notificationService.sendNotification(
                    novel.getAuthorId(),
                    "SYSTEM",
                    "作品上架成功",
                    "您的作品《" + novel.getTitle() + "》已成功上架，现在可以在前台访问了。",
                    novel.getId(),
                    "NOVEL"
                );
            } catch (Exception e) {
                logger.error("发送作品上架成功通知失败: novelId={}, authorId={}, error={}",
                    novel.getId(), novel.getAuthorId(), e.getMessage());
            }
        }
    }

    @Override
    public void updateNovelCover(Long id, String cover) {
        Novel novel = novelMapper.selectById(id);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        novel.setCover(cover);
        novel.setUpdateTime(LocalDateTime.now());
        novelMapper.updateById(novel);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNovel(Long id) {
        Novel novel = novelMapper.selectById(id);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        if (novel.getStatus() != null && novel.getStatus() != StatusEnum.NOVEL_REJECTED && novel.getStatus() != StatusEnum.NOVEL_DOWN) {
            throw new BizException(ErrorCode.NOVEL_DELETE_NOT_ALLOWED);
        }
        
        // 1. 删除关联数据（章节、评论、收藏、购买记录）
        LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
        chapterWrapper.eq(Chapter::getNovelId, id);
        chapterMapper.delete(chapterWrapper);
        
        LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
        commentWrapper.eq(Comment::getNovelId, id);
        commentMapper.delete(commentWrapper);
        
        LambdaQueryWrapper<Favorite> favoriteWrapper = new LambdaQueryWrapper<>();
        favoriteWrapper.eq(Favorite::getNovelId, id);
        favoriteMapper.delete(favoriteWrapper);
        
        LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
        purchaseWrapper.eq(Purchase::getNovelId, id);
        purchaseMapper.delete(purchaseWrapper);

        // 2. 删除小说记录
        novelMapper.deleteById(id);

        // 3. 执行ID重排，保持ID连续
        IdReorganizer.reorganizeIdsWithCallback(
            novelMapper,
            Novel.class,
            id,
            // 更新所有关联表的外键引用
            idMapping -> {
                // 更新章节表的novelId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Chapter> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Chapter::getNovelId, oldId)
                                .set(Chapter::getNovelId, newId);
                    chapterMapper.update(null, updateWrapper);
                });
                // 更新评论表的novelId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Comment> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Comment::getNovelId, oldId)
                                .set(Comment::getNovelId, newId);
                    commentMapper.update(null, updateWrapper);
                });
                // 更新收藏表的novelId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Favorite> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Favorite::getNovelId, oldId)
                                .set(Favorite::getNovelId, newId);
                    favoriteMapper.update(null, updateWrapper);
                });
                // 更新购买表的novelId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Purchase> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Purchase::getNovelId, oldId)
                                .set(Purchase::getNovelId, newId);
                    purchaseMapper.update(null, updateWrapper);
                });
            },
            "Novel"
        );

        // 4. 清理缓存
        if (novelService instanceof NovelServiceImpl) {
            ((NovelServiceImpl) novelService).clearNovelCache(id, novel.getCategory());
            ((NovelServiceImpl) novelService).clearNovelDetailCache(id);
        }

        // 5. 删除封面文件
        if (novel.getCover() != null && !novel.getCover().isEmpty()) {
            String coverUrl = novel.getCover();
            if (coverUrl.startsWith("/upload/")) {
                String coverPath = uploadPath + coverUrl.substring(7);
                File coverFile = new File(coverPath);
                if (coverFile.exists()) {
                    boolean deleted = coverFile.delete();
                    if (deleted) {
                        logger.info("已删除小说封面文件: {}", coverPath);
                    } else {
                        logger.warn("删除小说封面文件失败: {}", coverPath);
                    }
                }
            }
        }
        
        logger.info("[删除小说] 删除完成并执行ID重排 - novelId={}, title={}", id, novel.getTitle());
    }

    @Override
    @Transactional
    public void batchDeleteNovels(List<Long> ids) {
        for (Long id : ids) {
            deleteNovel(id);
        }
    }

    @Override
    @Deprecated
    @Transactional
    public void approveAuthorApply(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        Integer oldRole = user.getRole();
        LambdaUpdateWrapper<User> userUpdateWrapper = new LambdaUpdateWrapper<>();
        userUpdateWrapper.eq(User::getId, userId);
        userUpdateWrapper.set(User::getRole, RoleEnum.AUTHOR.getValue());
        userMapper.update(null, userUpdateWrapper);
        logger.info("【权限变更】用户ID:{}, 用户名:{}, 旧角色:{}, 新角色:AUTHOR", userId, user.getUsername(), oldRole, RoleEnum.AUTHOR.getDescription());

        LambdaQueryWrapper<AuthorApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorApply::getUserId, userId)
               .eq(AuthorApply::getStatus, StatusEnum.APPLY_PENDING);
        List<AuthorApply> applies = authorApplyMapper.selectList(wrapper);
        for (AuthorApply apply : applies) {
            apply.setStatus(StatusEnum.APPLY_APPROVED);
            apply.setAdminId(null);
            apply.setHandleTime(LocalDateTime.now());
            authorApplyMapper.updateById(apply);
            logger.info("【作者申请审批】申请ID:{}, 用户ID:{}, 审批结果:APPROVED", apply.getId(), userId);
        }
    }

    @Override
    public DashboardStatsVO getDashboardStats() {
        Long totalUsers = userMapper.selectCount(null);
        
        LambdaQueryWrapper<User> authorWrapper = new LambdaQueryWrapper<>();
        authorWrapper.eq(User::getRole, RoleEnum.AUTHOR.getValue());
        Long authorCount = userMapper.selectCount(authorWrapper);

        LambdaQueryWrapper<User> adminWrapper = new LambdaQueryWrapper<>();
        adminWrapper.eq(User::getRole, RoleEnum.ADMIN.getValue());
        Long adminCount = userMapper.selectCount(adminWrapper);

        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getRole, RoleEnum.USER.getValue());
        Long userCount = userMapper.selectCount(userWrapper);

        LambdaQueryWrapper<User> todayUserWrapper = new LambdaQueryWrapper<>();
        todayUserWrapper.ge(User::getCreateTime, LocalDateTime.of(LocalDate.now(), LocalTime.MIN));
        Long todayNewUsers = userMapper.selectCount(todayUserWrapper);

        LambdaQueryWrapper<User> monthUserWrapper = new LambdaQueryWrapper<>();
        monthUserWrapper.ge(User::getCreateTime, LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN));
        Long monthNewUsers = userMapper.selectCount(monthUserWrapper);

        LambdaQueryWrapper<User> activeUserWrapper = new LambdaQueryWrapper<>();
        activeUserWrapper.ge(User::getLastLoginTime, LocalDateTime.now().minusDays(7));
        Long activeUsers = userMapper.selectCount(activeUserWrapper);

        Long totalNovels = novelMapper.selectCount(null);

        // 修复：数据库中小说状态为0（待审核）和3（已下架），没有状态为4（已上线）的小说
        // 将已审核通过的小说（状态为1）和已下架的小说（状态为3）都视为在线小说
        LambdaQueryWrapper<Novel> onlineWrapper = new LambdaQueryWrapper<>();
        onlineWrapper.in(Novel::getStatus, StatusEnum.NOVEL_APPROVED, StatusEnum.NOVEL_DOWN);
        Long onlineNovels = novelMapper.selectCount(onlineWrapper);

        LambdaQueryWrapper<Novel> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Novel::getStatus, StatusEnum.NOVEL_PENDING);
        Long pendingNovels = novelMapper.selectCount(pendingWrapper);

        LambdaQueryWrapper<Chapter> pendingChapterWrapper = new LambdaQueryWrapper<>();
        pendingChapterWrapper.eq(Chapter::getStatus, StatusEnum.CHAPTER_PENDING);
        Long pendingChaptersCount = chapterMapper.selectCount(pendingChapterWrapper);

        LambdaQueryWrapper<Review> todayReviewWrapper = new LambdaQueryWrapper<>();
        todayReviewWrapper.ge(Review::getCreateTime, LocalDateTime.of(LocalDate.now(), LocalTime.MIN));
        Long todayReviewed = reviewMapper.selectCount(todayReviewWrapper);

        LambdaQueryWrapper<Review> weekReviewWrapper = new LambdaQueryWrapper<>();
        weekReviewWrapper.ge(Review::getCreateTime, LocalDateTime.now().minusDays(7));
        Long weekReviewed = reviewMapper.selectCount(weekReviewWrapper);

        LambdaQueryWrapper<Review> approvedWrapper = new LambdaQueryWrapper<>();
        approvedWrapper.eq(Review::getResult, Constants.REVIEW_PASS);
        Long totalApproved = reviewMapper.selectCount(approvedWrapper);

        LambdaQueryWrapper<Review> rejectedWrapper = new LambdaQueryWrapper<>();
        rejectedWrapper.eq(Review::getResult, Constants.REVIEW_REJECT);
        Long totalRejected = reviewMapper.selectCount(rejectedWrapper);

        LambdaQueryWrapper<AuthorApply> pendingApplyWrapper = new LambdaQueryWrapper<>();
        pendingApplyWrapper.eq(AuthorApply::getStatus, StatusEnum.APPLY_PENDING);
        Long pendingAuthorAppliesCount = authorApplyMapper.selectCount(pendingApplyWrapper);

        LambdaQueryWrapper<Comment> pendingCommentWrapper = new LambdaQueryWrapper<>();
        pendingCommentWrapper.eq(Comment::getReported, 1);
        Long pendingCommentsCount = commentMapper.selectCount(pendingCommentWrapper);

        LambdaQueryWrapper<Feedback> pendingFeedbackWrapper = new LambdaQueryWrapper<>();
        pendingFeedbackWrapper.eq(Feedback::getStatus, StatusEnum.FEEDBACK_PENDING);
        Long pendingFeedbacksCount = feedbackMapper.selectCount(pendingFeedbackWrapper);

        BigDecimal totalRecharge = rechargeMapper.selectSumOfAmount();
        if (totalRecharge == null) {
            totalRecharge = BigDecimal.ZERO;
        }

        BigDecimal totalPurchase = purchaseMapper.selectSumOfAmount();
        if (totalPurchase == null) {
            totalPurchase = BigDecimal.ZERO;
        }
        BigDecimal platformIncome = totalPurchase.multiply(new BigDecimal("0.3"));
        BigDecimal authorIncome = totalPurchase.multiply(new BigDecimal("0.7"));

        BigDecimal todayRecharge = rechargeMapper.selectTodayRechargeSum(
                LocalDateTime.of(LocalDate.now(), LocalTime.MIN).toString());
        if (todayRecharge == null) {
            todayRecharge = BigDecimal.ZERO;
        }

        LambdaQueryWrapper<Purchase> recentPurchaseWrapper = new LambdaQueryWrapper<>();
        recentPurchaseWrapper.orderByDesc(Purchase::getCreateTime);
        recentPurchaseWrapper.last("LIMIT 10");
        List<Purchase> recentPurchases = purchaseMapper.selectList(recentPurchaseWrapper);
        Map<Long, User> purchaseUserMap = batchLoadUsersFromPurchases(recentPurchases);
        Map<Long, Novel> purchaseNovelMap = batchLoadNovelsFromPurchases(recentPurchases);
        List<PurchaseVO> recentOrders = recentPurchases.stream()
                .map(p -> toPurchaseVO(p, purchaseUserMap, purchaseNovelMap))
                .collect(Collectors.toList());

        // 获取最近用户
        LambdaQueryWrapper<User> recentUserWrapper = new LambdaQueryWrapper<>();
        recentUserWrapper.orderByDesc(User::getCreateTime);
        recentUserWrapper.last("LIMIT 10");
        List<User> recentUserList = userMapper.selectList(recentUserWrapper);
        Map<Long, Long> recentNovelCountMap = batchLoadNovelCounts(recentUserList);
        Map<Long, Long> recentCommentCountMap = batchLoadCommentCounts(recentUserList);
        List<UserVO> recentUsers = recentUserList.stream()
                .map(u -> toUserVO(u, recentNovelCountMap, recentCommentCountMap))
                .collect(Collectors.toList());

        LambdaQueryWrapper<Novel> todayNovelWrapper = new LambdaQueryWrapper<>();
        todayNovelWrapper.ge(Novel::getCreateTime, LocalDateTime.of(LocalDate.now(), LocalTime.MIN));
        Long todayNewNovels = novelMapper.selectCount(todayNovelWrapper);

        BigDecimal todayIncome = todayRecharge;

        BigDecimal totalIncome = totalRecharge;

        Double userGrowthRate = monthNewUsers > 0 ? (monthNewUsers.doubleValue() / Math.max(totalUsers, 1)) * 100 : 0.0;

        Double incomeGrowthRate = totalRecharge.compareTo(BigDecimal.ZERO) > 0
                ? (todayRecharge.divide(totalRecharge, 4, RoundingMode.HALF_UP).doubleValue()) * 100
                : 0.0;

        return DashboardStatsVO.builder()
                .totalUsers(totalUsers)
                .authorCount(authorCount)
                .adminCount(adminCount)
                .userCount(userCount)
                .todayNewUsers(todayNewUsers)
                .monthNewUsers(monthNewUsers)
                .activeUsers(activeUsers)
                .totalNovels(totalNovels)
                .onlineNovels(onlineNovels)
                .pendingNovels(pendingNovels)
                .pendingChaptersCount(pendingChaptersCount)
                .pendingAuthorAppliesCount(pendingAuthorAppliesCount)
                .pendingCommentsCount(pendingCommentsCount)
                .pendingFeedbacksCount(pendingFeedbacksCount)
                .totalRecharge(totalRecharge)
                .totalPurchase(totalPurchase)
                .platformIncome(platformIncome)
                .authorIncome(authorIncome)
                .todayRecharge(todayRecharge)
                .todayNewNovels(todayNewNovels)
                .todayIncome(todayIncome)
                .totalIncome(totalIncome)
                .userGrowthRate(userGrowthRate)
                .incomeGrowthRate(incomeGrowthRate)
                .recentOrders(recentOrders)
                .recentUsers(recentUsers)
                .todayReviewed(todayReviewed)
                .weekReviewed(weekReviewed)
                .totalApproved(totalApproved)
                .totalRejected(totalRejected)
                .build();
    }

    @Override
    public Integer getPendingNovelsCount() {
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, StatusEnum.NOVEL_PENDING);
        return Math.toIntExact(novelMapper.selectCount(wrapper));
    }

    @Override
    public Integer getPendingChaptersCount() {
        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chapter::getStatus, StatusEnum.CHAPTER_PENDING);
        return Math.toIntExact(chapterMapper.selectCount(wrapper));
    }

    @Override
    public Integer getPendingCommentsCount() {
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getType, "COMMENT");
        wrapper.eq(Feedback::getStatus, StatusEnum.FEEDBACK_PENDING);
        List<Feedback> feedbacks = feedbackMapper.selectList(wrapper);
        if (feedbacks.isEmpty()) {
            return 0;
        }
        Set<Long> targetIds = feedbacks.stream()
                .map(Feedback::getTargetId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        if (targetIds.isEmpty()) {
            return 0;
        }
        LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
        commentWrapper.in(Comment::getId, targetIds);
        return Math.toIntExact(commentMapper.selectCount(commentWrapper));
    }

    @Override
    public Integer getPendingAuthorAppliesCount() {
        LambdaQueryWrapper<AuthorApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorApply::getStatus, StatusEnum.APPLY_PENDING);
        return Math.toIntExact(authorApplyMapper.selectCount(wrapper));
    }

    @Override
    public Integer getPendingOrdersCount() {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getStatus, StatusEnum.PURCHASE_UNPAID);
        return Math.toIntExact(purchaseMapper.selectCount(wrapper));
    }

    @Override
    public Integer getPendingFeedbacksCount() {
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getStatus, StatusEnum.FEEDBACK_PENDING);
        return Math.toIntExact(feedbackMapper.selectCount(wrapper));
    }

    @Override
    public PageResult<AuthorApplyVO> getAuthorApplies(Integer page, Integer size, Integer status, String keyword, String sortField, String sortOrder) {
        page = page == null ? 1 : page;
        size = size == null ? Constants.PAGE_SIZE : size;

        LambdaQueryWrapper<AuthorApply> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(AuthorApply::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.apply("EXISTS (SELECT 1 FROM user u WHERE u.id = user_id AND u.username LIKE CONCAT('%', {0}, '%'))", keyword);
        }
        // 排序处理：默认按ID降序，支持前端传入排序字段和方向
        if ("id".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(AuthorApply::getId);
            } else {
                wrapper.orderByDesc(AuthorApply::getId);
            }
        } else {
            wrapper.orderByDesc(AuthorApply::getId);
        }

        Page<AuthorApply> pageResult = authorApplyMapper.selectPage(new Page<>(page, size), wrapper);

        Map<Long, User> applyUserMap = batchLoadUsersFromApplies(pageResult.getRecords());
        List<AuthorApplyVO> records = pageResult.getRecords().stream()
                .map(a -> toAuthorApplyVO(a, applyUserMap))
                .collect(Collectors.toList());

        return PageResult.of(records, pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @Override
    @Transactional
    public String reviewAuthorApply(Long applyId, boolean approved, String rejectReason, Long adminId) {
        logger.info("开始审核作者申请 - applyId:{}, approved:{}, adminId:{}", applyId, approved, adminId);
        
        AuthorApply apply = authorApplyMapper.selectById(applyId);
        if (apply == null) {
            logger.error("申请记录不存在 - applyId:{}", applyId);
            throw new BizException(ErrorCode.NOT_FOUND);
        }

        logger.info("查询到申请记录 - applyId:{}, userId:{}, currentStatus:{}", applyId, apply.getUserId(), apply.getStatus());

        if (apply.getStatus() != StatusEnum.APPLY_PENDING) {
            logger.warn("申请已审核，不可重复操作 - applyId:{}, status:{}", applyId, apply.getStatus());
            throw new BizException(ErrorCode.REVIEW_ALREADY_PROCESSED);
        }

        User user = userMapper.selectById(apply.getUserId());
        String newToken = null;

        if (approved) {
            apply.setStatus(StatusEnum.APPLY_APPROVED);
            if (user != null) {
                Integer oldRole = user.getRole();
                if (!RoleEnum.AUTHOR.getValue().equals(oldRole)) {
                    LambdaUpdateWrapper<User> userUpdateWrapper = new LambdaUpdateWrapper<>();
                    userUpdateWrapper.eq(User::getId, user.getId());
                    userUpdateWrapper.set(User::getRole, RoleEnum.AUTHOR.getValue());
                    if (apply.getPenName() != null && !apply.getPenName().isEmpty()) {
                        userUpdateWrapper.set(User::getPenName, apply.getPenName());
                    }
                    int userUpdateResult = userMapper.update(null, userUpdateWrapper);
                    user.setRole(RoleEnum.AUTHOR.getValue());
                    logger.info("【权限变更】用户ID:{}, 用户名:{}, 旧角色:{}, 新角色:AUTHOR, 审批管理员ID:{}", user.getId(), user.getUsername(), oldRole, adminId);
                    logger.info("更新用户角色 - userId:{}, newRole:{}, updateResult:{}", user.getId(), user.getRole(), userUpdateResult);
                    newToken = jwtUtil.generateToken(user.getId(), Constants.ROLE_AUTHOR);
                } else {
                    logger.info("【权限变更跳过】用户ID:{} 已为AUTHOR角色，无需重复更新", user.getId());
                }
            } else {
                logger.warn("未找到申请对应的用户 - applyId:{}, userId:{}", applyId, apply.getUserId());
            }
        } else {
            if (rejectReason == null || rejectReason.trim().isEmpty()) {
                throw new BizException(ErrorCode.REJECT_REASON_REQUIRED);
            }
            if (rejectReason.length() > 500) {
                throw new BizException(ErrorCode.REJECT_REASON_TOO_LONG);
            }
            apply.setStatus(StatusEnum.APPLY_REJECTED);
            apply.setRejectReason(rejectReason);
            logger.info("【作者申请拒绝】申请ID:{}, 用户ID:{}, 拒绝理由:{}, 审批管理员ID:{}", applyId, apply.getUserId(), rejectReason, adminId);
        }

        apply.setAdminId(adminId);
        apply.setHandleTime(LocalDateTime.now());
        int applyUpdateResult = authorApplyMapper.updateById(apply);
        logger.info("更新申请记录 - applyId:{}, newStatus:{}, updateResult:{}", applyId, apply.getStatus(), applyUpdateResult);

        if (notificationService != null) {
            String title = approved ? "作者申请已通过" : "作者申请被拒绝";
            String content = approved
                ? "恭喜您！您的作者申请已通过审核，现在可以发布作品了。"
                : "很抱歉，您的作者申请未通过审核。拒绝理由：" + rejectReason;
            notificationService.sendNotification(
                apply.getUserId(),
                "SYSTEM",
                title,
                content,
                applyId,
                "AUTHOR_APPLY"
            );
        }

        logger.info("审核作者申请完成 - applyId:{}, approved:{}", applyId, approved);
        return newToken;
    }

    @Autowired(required = false)
    private NotificationService notificationService;

    @Autowired(required = false)
    private NovelService novelService;

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public RechargeListVO getRechargeList(Integer page, Integer size, String username, Integer status, String sortBy, String sortOrder) {
        page = page == null ? 1 : page;
        size = size == null ? Constants.PAGE_SIZE : size;

        LambdaQueryWrapper<Recharge> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.like(User::getUsername, username);
            List<User> users = userMapper.selectList(userWrapper);
            if (!users.isEmpty()) {
                List<Long> userIds = users.stream().map(User::getId).collect(Collectors.toList());
                wrapper.in(Recharge::getUserId, userIds);
            } else {
                return RechargeListVO.builder()
                        .pageResult(PageResult.of(List.of(), 0L, page, size))
                        .totalAmount(BigDecimal.ZERO)
                        .completedCount(0L)
                        .pendingCount(0L)
                        .build();
            }
        }
        if (status != null) {
            wrapper.eq(Recharge::getStatus, status);
        }

        boolean ascending = "asc".equalsIgnoreCase(sortOrder);
        if ("amount".equalsIgnoreCase(sortBy)) {
            if (ascending) {
                wrapper.orderByAsc(Recharge::getAmount);
            } else {
                wrapper.orderByDesc(Recharge::getAmount);
            }
        } else if ("createTime".equalsIgnoreCase(sortBy)) {
            if (ascending) {
                wrapper.orderByAsc(Recharge::getCreateTime);
            } else {
                wrapper.orderByDesc(Recharge::getCreateTime);
            }
        } else {
            wrapper.orderByDesc(Recharge::getId);
        }

        Page<Recharge> pageResult = rechargeMapper.selectPage(new Page<>(page, size), wrapper);

        Map<Long, User> rechargeUserMap = batchLoadUsersFromRecharges(pageResult.getRecords());
        List<RechargeVO> records = pageResult.getRecords().stream()
                .map(r -> toRechargeVO(r, rechargeUserMap))
                .collect(Collectors.toList());

        PageResult<RechargeVO> pageResultVO = PageResult.of(records, pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());

        LambdaQueryWrapper<Recharge> statsWrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.like(User::getUsername, username);
            List<User> users = userMapper.selectList(userWrapper);
            if (!users.isEmpty()) {
                List<Long> userIds = users.stream().map(User::getId).collect(Collectors.toList());
                statsWrapper.in(Recharge::getUserId, userIds);
            }
        }
        if (status != null) {
            statsWrapper.eq(Recharge::getStatus, status);
        }
        List<Recharge> allRecharges = rechargeMapper.selectList(statsWrapper);
        BigDecimal totalAmount = allRecharges.stream()
                .map(Recharge::getAmount)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long completedCount = allRecharges.stream().filter(r -> r.getStatus() != null && r.getStatus() == RechargeStatusEnum.COMPLETED.getCode()).count();
        long pendingCount = allRecharges.stream().filter(r -> r.getStatus() != null && r.getStatus() == RechargeStatusEnum.PENDING.getCode()).count();

        return RechargeListVO.builder()
                .pageResult(pageResultVO)
                .totalAmount(totalAmount)
                .completedCount(completedCount)
                .pendingCount(pendingCount)
                .build();
    }

    @Override
    public PageResult<PurchaseVO> getPurchaseList(Integer page, Integer size, String username, String novelTitle) {
        page = page == null ? 1 : page;
        size = size == null ? Constants.PAGE_SIZE : size;

        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        
        if (username != null && !username.isEmpty()) {
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.like(User::getUsername, username);
            List<User> users = userMapper.selectList(userWrapper);
            if (!users.isEmpty()) {
                List<Long> userIds = users.stream().map(User::getId).collect(Collectors.toList());
                wrapper.in(Purchase::getUserId, userIds);
            } else {
                return PageResult.of(List.of(), 0L, page, size);
            }
        }

        if (novelTitle != null && !novelTitle.isEmpty()) {
            LambdaQueryWrapper<Novel> novelWrapper = new LambdaQueryWrapper<>();
            novelWrapper.like(Novel::getTitle, novelTitle);
            List<Novel> novels = novelMapper.selectList(novelWrapper);
            if (!novels.isEmpty()) {
                List<Long> novelIds = novels.stream().map(Novel::getId).collect(Collectors.toList());
                wrapper.in(Purchase::getNovelId, novelIds);
            } else {
                return PageResult.of(List.of(), 0L, page, size);
            }
        }

        wrapper.orderByDesc(Purchase::getId);

        Page<Purchase> pageResult = purchaseMapper.selectPage(new Page<>(page, size), wrapper);

        Map<Long, User> pUserMap = batchLoadUsersFromPurchases(pageResult.getRecords());
        Map<Long, Novel> pNovelMap = batchLoadNovelsFromPurchases(pageResult.getRecords());
        List<PurchaseVO> records = pageResult.getRecords().stream()
                .map(p -> toPurchaseVO(p, pUserMap, pNovelMap))
                .collect(Collectors.toList());

        return PageResult.of(records, pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    private String convertRoleToString(Integer role) {
        if (role == null) return null;
        if (role == Constants.ROLE_CODE_USER) return Constants.ROLE_USER;
        if (role == Constants.ROLE_CODE_AUTHOR) return Constants.ROLE_AUTHOR;
        if (role == Constants.ROLE_CODE_ADMIN) return Constants.ROLE_ADMIN;
        return Constants.ROLE_USER;
    }

    private UserVO toUserVO(User user, Map<Long, Long> novelCountMap, Map<Long, Long> commentCountMap) {
        BigDecimal rechargeBalance = user.getRechargeBalance() != null ? user.getRechargeBalance() : BigDecimal.ZERO;
        BigDecimal giftBalance = user.getGiftBalance() != null ? user.getGiftBalance() : BigDecimal.ZERO;

        Long novelCount = novelCountMap != null ? novelCountMap.getOrDefault(user.getId(), 0L) : 0L;
        Long commentCount = commentCountMap != null ? commentCountMap.getOrDefault(user.getId(), 0L) : 0L;
        
        // 昵称优先使用笔名，笔名为空时使用用户名
        String nickname = (user.getPenName() != null && !user.getPenName().isEmpty()) 
                ? user.getPenName() 
                : user.getUsername();
        
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(nickname)
                .role(convertRoleToString(user.getRole()))
                .balance(rechargeBalance.add(giftBalance))
                .rechargeBalance(rechargeBalance)
                .giftBalance(giftBalance)
                .status(user.getStatus())
                .gender(user.getGender())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .penName(user.getPenName())
                .createTime(user.getCreateTime())
                .createdAt(user.getCreateTime())
                .lastLoginTime(user.getLastLoginTime())
                .novelCount(novelCount != null ? novelCount.intValue() : 0)
                .commentCount(commentCount != null ? commentCount.intValue() : 0)
                .build();
    }

    private NovelVO toNovelVO(Novel novel) {
        if (novel == null) {
            return null;
        }
        return NovelVO.builder()
                .id(novel.getId())
                .title(novel.getTitle())
                .cover(novel.getCover())
                .category(novel.getCategory())
                .intro(novel.getIntro())
                .authorId(novel.getAuthorId())
                .authorName(novel.getAuthorName() != null ? novel.getAuthorName() : "")
                .price(novel.getPrice())
                .status(novel.getStatus())
                .readCount(novel.getReadCount())
                .reviewReason(novel.getReviewReason())
                .createTime(novel.getCreateTime())
                .updateTime(novel.getUpdateTime())
                .build();
    }

    private ChapterVO toChapterVO(Chapter chapter, Novel novel, Map<Long, User> authorMap) {
        String authorName = "";
        if (novel != null && novel.getAuthorId() != null && authorMap != null) {
            User author = authorMap.get(novel.getAuthorId());
            if (author != null) {
                authorName = author.getPenName() != null && !author.getPenName().isEmpty()
                        ? author.getPenName()
                        : author.getUsername();
            }
        }
        return ChapterVO.builder()
                .id(chapter.getId())
                .novelId(chapter.getNovelId())
                .novelTitle(novel != null ? novel.getTitle() : "")
                .authorName(authorName)
                .title(chapter.getTitle())
                .content(chapter.getContent())
                .chapterOrder(chapter.getChapterOrder())
                .volumeName(chapter.getVolumeName())
                .wordCount(chapter.getWordCount())
                .status(chapter.getStatus())
                .reviewReason(chapter.getReviewReason())
                .createTime(chapter.getCreateTime())
                .updateTime(chapter.getUpdateTime())
                .build();
    }

    private AuthorApplyVO toAuthorApplyVO(AuthorApply apply, Map<Long, User> userMap) {
        User user = userMap != null ? userMap.get(apply.getUserId()) : null;
        String statusText;
        switch (apply.getStatus()) {
            case 0:
                statusText = "待审核";
                break;
            case 1:
                statusText = "已通过";
                break;
            case 2:
                statusText = "已拒绝";
                break;
            default:
                statusText = "未知状态";
        }

        String adminName = null;
        if (apply.getAdminId() != null && userMap != null) {
            User admin = userMap.get(apply.getAdminId());
            if (admin != null) {
                adminName = admin.getUsername();
            }
        }
        
        return AuthorApplyVO.builder()
                .id(apply.getId())
                .userId(apply.getUserId())
                .username(user != null ? user.getUsername() : "未知用户")
                .penName(apply.getPenName())
                .avatar(user != null ? user.getAvatar() : null)
                .email(user != null ? user.getEmail() : null)
                .status(apply.getStatus())
                .statusText(statusText)
                .reason(apply.getReason())
                .rejectReason(apply.getRejectReason())
                .adminName(adminName)
                .createTime(apply.getCreateTime())
                .handleTime(apply.getHandleTime())
                .build();
    }

    private RechargeVO toRechargeVO(Recharge recharge, Map<Long, User> userMap) {
        User user = userMap != null ? userMap.get(recharge.getUserId()) : null;
        Integer status = recharge.getStatus();
        String statusText = RechargeStatusEnum.getDescription(status != null ? status : 0);
        return RechargeVO.builder()
                .id(recharge.getId())
                .userId(recharge.getUserId())
                .username(user != null ? user.getUsername() : "")
                .amount(recharge.getAmount())
                .bonus(recharge.getBonus())
                .status(status != null ? status : RechargeStatusEnum.PENDING.getCode())
                .statusText(statusText)
                .orderNo(recharge.getOrderNo())
                .createTime(recharge.getCreateTime())
                .build();
    }

    private PurchaseVO toPurchaseVO(Purchase purchase, Map<Long, User> userMap, Map<Long, Novel> novelMap) {
        User user = userMap != null ? userMap.get(purchase.getUserId()) : null;
        Novel novel = novelMap != null ? novelMap.get(purchase.getNovelId()) : null;

        String statusText = "未知";
        if (purchase.getStatus() != null) {
            switch (purchase.getStatus()) {
                case StatusEnum.PURCHASE_PAID:
                    statusText = "已支付";
                    break;
                case StatusEnum.PURCHASE_UNPAID:
                    statusText = "待支付";
                    break;
                case StatusEnum.PURCHASE_CANCELLED:
                    statusText = "已取消";
                    break;
                case StatusEnum.PURCHASE_REFUNDED:
                    statusText = "已退款";
                    break;
                default:
                    statusText = "未知";
            }
        } else {
            statusText = "已支付";
        }

        String operateName = null;
        if (purchase.getOperateId() != null && userMap != null) {
            User operateUser = userMap.get(purchase.getOperateId());
            if (operateUser != null) {
                operateName = operateUser.getUsername();
            }
        }

        return PurchaseVO.builder()
                .id(purchase.getId())
                .userId(purchase.getUserId())
                .username(user != null ? user.getUsername() : "")
                .novelId(purchase.getNovelId())
                .novelTitle(novel != null ? novel.getTitle() : "")
                .chapterId(null)
                .chapterTitle(null)
                .amount(purchase.getAmount())
                .status(purchase.getStatus())
                .statusText(statusText)
                .cancelReason(purchase.getCancelReason())
                .operateName(operateName)
                .createTime(purchase.getCreateTime())
                .updateTime(purchase.getUpdateTime())
                .build();
    }

    @Autowired
    private IncomeService incomeService;

    @Override
    public Page<Withdrawal> getPendingWithdrawals(Integer page, Integer size) {
        return incomeService.getPendingWithdrawals(page, size);
    }

    @Override
    public void approveWithdrawal(Long id, boolean approved, String reason) {
        incomeService.approveWithdrawal(id, null, approved, reason);
    }

    @Override
    @Transactional
    public void refundPurchase(Long purchaseId, String reason, Long adminId) {
        Purchase purchase = purchaseMapper.selectById(purchaseId);
        if (purchase == null) {
            throw new BizException(ErrorCode.ORDER_NOT_FOUND);
        }

        if (purchase.getStatus() != null && purchase.getStatus() == StatusEnum.PURCHASE_REFUNDED) {
            throw new BizException(ErrorCode.ORDER_ALREADY_REFUNDED);
        }

        if (purchase.getStatus() != null && purchase.getStatus() == StatusEnum.PURCHASE_CANCELLED) {
            throw new BizException(ErrorCode.ORDER_ALREADY_CANCELLED);
        }

        User user = userMapper.selectById(purchase.getUserId());
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        User adminUser = userMapper.selectById(adminId);
        String adminName = adminUser != null ? adminUser.getUsername() : "管理员";

        BigDecimal refundAmount = purchase.getAmount();
        BigDecimal currentRecharge = user.getRechargeBalance() != null ? user.getRechargeBalance() : BigDecimal.ZERO;
        BigDecimal currentGift = user.getGiftBalance() != null ? user.getGiftBalance() : BigDecimal.ZERO;

        BigDecimal newRechargeBalance;
        BigDecimal newGiftBalance;
        if (currentRecharge.compareTo(refundAmount) >= 0) {
            newRechargeBalance = currentRecharge.subtract(refundAmount);
            newGiftBalance = currentGift;
        } else {
            newRechargeBalance = BigDecimal.ZERO;
            newGiftBalance = currentGift.subtract(refundAmount.subtract(currentRecharge));
        }
        BigDecimal newTotalBalance = newRechargeBalance.add(newGiftBalance);

        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, user.getId())
                .eq(User::getRechargeBalance, currentRecharge)
                .eq(User::getGiftBalance, currentGift)
                .set(User::getRechargeBalance, newRechargeBalance)
                .set(User::getGiftBalance, newGiftBalance)
                .set(User::getBalance, newTotalBalance);
        userMapper.update(null, updateWrapper);

        purchase.setStatus(StatusEnum.PURCHASE_REFUNDED);
        purchase.setCancelReason(reason);
        purchase.setOperateId(adminId);
        purchase.setUpdateTime(LocalDateTime.now());
        purchaseMapper.updateById(purchase);

        operationLogger.logSuccess(adminId, adminName, "ADMIN",
                "REFUND_PURCHASE", "PURCHASE", purchaseId,
                String.format("订单ID:%d, 用户:%s, 小说:%s, 退款金额:%s元, 原因:%s",
                        purchaseId, user.getUsername(), purchase.getNovelId(), refundAmount, reason));

        if (notificationService != null) {
            notificationService.sendNotification(
                    purchase.getUserId(),
                    "SYSTEM",
                    "订单已退款",
                    "您的订单（小说ID：" + purchase.getNovelId() + "）已退款，退款金额：" + purchase.getAmount() + "元。退款原因：" + reason,
                    purchaseId,
                    "PURCHASE"
            );
        }
    }

    @Override
    @Transactional
    public void refundRecharge(Long rechargeId, String reason, Long adminId) {
        Recharge recharge = rechargeMapper.selectById(rechargeId);
        if (recharge == null) {
            throw new BizException(ErrorCode.RECHARGE_ORDER_NOT_FOUND);
        }

        if (recharge.getStatus() != null && recharge.getStatus() == RechargeStatusEnum.CANCELLED.getCode()) {
            throw new BizException(ErrorCode.ORDER_ALREADY_REFUNDED);
        }

        if (recharge.getStatus() != null && recharge.getStatus() == RechargeStatusEnum.PENDING.getCode()) {
            throw new BizException(ErrorCode.RECHARGE_ORDER_PENDING);
        }

        User user = userMapper.selectById(recharge.getUserId());
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        User adminUser = userMapper.selectById(adminId);
        String adminName = adminUser != null ? adminUser.getUsername() : "管理员";

        BigDecimal refundRechargeAmount = recharge.getRechargeAmount() != null ? recharge.getRechargeAmount() : BigDecimal.ZERO;
        BigDecimal refundGiftAmount = recharge.getGiftAmount() != null ? recharge.getGiftAmount() : BigDecimal.ZERO;

        BigDecimal currentRecharge = user.getRechargeBalance() != null ? user.getRechargeBalance() : BigDecimal.ZERO;
        BigDecimal currentGift = user.getGiftBalance() != null ? user.getGiftBalance() : BigDecimal.ZERO;

        BigDecimal newRechargeBalance = currentRecharge;
        BigDecimal newGiftBalance = currentGift;

        if (currentRecharge.compareTo(refundRechargeAmount) >= 0) {
            newRechargeBalance = currentRecharge.subtract(refundRechargeAmount);
        } else {
            BigDecimal shortage = refundRechargeAmount.subtract(currentRecharge);
            newRechargeBalance = BigDecimal.ZERO;
            if (currentGift.compareTo(shortage) >= 0) {
                newGiftBalance = currentGift.subtract(shortage);
            } else {
                newGiftBalance = BigDecimal.ZERO;
            }
        }

        if (newGiftBalance.compareTo(refundGiftAmount) >= 0) {
            newGiftBalance = newGiftBalance.subtract(refundGiftAmount);
        } else {
            newGiftBalance = BigDecimal.ZERO;
        }

        BigDecimal newTotalBalance = newRechargeBalance.add(newGiftBalance);

        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, user.getId())
                .eq(User::getRechargeBalance, currentRecharge)
                .eq(User::getGiftBalance, currentGift)
                .set(User::getRechargeBalance, newRechargeBalance)
                .set(User::getGiftBalance, newGiftBalance)
                .set(User::getBalance, newTotalBalance);
        userMapper.update(null, updateWrapper);

        recharge.setStatus(RechargeStatusEnum.CANCELLED.getCode());
        recharge.setUpdateTime(LocalDateTime.now());
        rechargeMapper.updateById(recharge);

        operationLogger.logSuccess(adminId, adminName, "ADMIN",
                "REFUND_RECHARGE", "RECHARGE", rechargeId,
                String.format("订单ID:%d, 用户:%s, 订单号:%s, 退款金额:%s元, 原因:%s",
                        rechargeId, user.getUsername(), recharge.getOrderNo(), recharge.getAmount(), reason));

        if (notificationService != null) {
            notificationService.sendNotification(
                    recharge.getUserId(),
                    "SYSTEM",
                    "充值已退款",
                    "您的充值订单（订单号：" + recharge.getOrderNo() + "）已退款，退款金额：" + recharge.getAmount() + "元。退款原因：" + reason,
                    rechargeId,
                    "RECHARGE"
            );
        }
    }

    @Override
    public void cancelRecharge(Long rechargeId, Long adminId) {
        Recharge recharge = rechargeMapper.selectById(rechargeId);
        if (recharge == null) {
            throw new BizException(ErrorCode.RECHARGE_ORDER_NOT_FOUND);
        }
        if (recharge.getStatus() != null && recharge.getStatus() == RechargeStatusEnum.COMPLETED.getCode()) {
            throw new BizException(ErrorCode.RECHARGE_ORDER_COMPLETED);
        }
        if (recharge.getStatus() != null && recharge.getStatus() == RechargeStatusEnum.CANCELLED.getCode()) {
            throw new BizException(ErrorCode.RECHARGE_ORDER_ALREADY_CANCELLED);
        }

        User user = userMapper.selectById(recharge.getUserId());
        User adminUser = userMapper.selectById(adminId);
        String adminName = adminUser != null ? adminUser.getUsername() : "管理员";

        recharge.setStatus(RechargeStatusEnum.CANCELLED.getCode());
        rechargeMapper.updateById(recharge);

        operationLogger.logSuccess(adminId, adminName, "ADMIN",
                "CANCEL_RECHARGE", "RECHARGE", rechargeId,
                String.format("订单ID:%d, 用户:%s, 订单号:%s, 金额:%s元",
                        rechargeId, user != null ? user.getUsername() : "未知", recharge.getOrderNo(), recharge.getAmount()));
    }

    @Override
    public PageResult<PurchaseVO> searchPurchases(Integer page, Integer size, String orderNo, String username, String novelTitle, String keyword,
                                                   String minAmount, String maxAmount, String startDate, String endDate, Integer status) {
        page = page == null ? 1 : page;
        size = size == null ? Constants.PAGE_SIZE : size;

        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();

        if (orderNo != null && !orderNo.isEmpty()) {
            try {
                wrapper.eq(Purchase::getId, Long.parseLong(orderNo));
            } catch (NumberFormatException ignored) {
            }
        }

        String searchKeyword = keyword;
        if ((searchKeyword == null || searchKeyword.isEmpty()) && username != null && !username.isEmpty()) {
            searchKeyword = username;
        }
        if ((searchKeyword == null || searchKeyword.isEmpty()) && novelTitle != null && !novelTitle.isEmpty()) {
            searchKeyword = novelTitle;
        }

        if (searchKeyword != null && !searchKeyword.isEmpty()) {
            boolean isNumericKeyword = searchKeyword.matches("\\d+");

            if (isNumericKeyword) {
                wrapper.eq(Purchase::getId, Long.parseLong(searchKeyword));
            } else {
                List<Long> matchedUserIds = new ArrayList<>();
                List<Long> matchedNovelIds = new ArrayList<>();

                LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
                userWrapper.like(User::getUsername, searchKeyword);
                List<User> users = userMapper.selectList(userWrapper);
                if (!users.isEmpty()) {
                    matchedUserIds = users.stream().map(User::getId).collect(Collectors.toList());
                }

                LambdaQueryWrapper<Novel> novelWrapper = new LambdaQueryWrapper<>();
                novelWrapper.like(Novel::getTitle, searchKeyword);
                List<Novel> novels = novelMapper.selectList(novelWrapper);
                if (!novels.isEmpty()) {
                    matchedNovelIds = novels.stream().map(Novel::getId).collect(Collectors.toList());
                }

                final List<Long> finalUserIds = matchedUserIds;
                final List<Long> finalNovelIds = matchedNovelIds;
                if (!finalUserIds.isEmpty() || !finalNovelIds.isEmpty()) {
                    wrapper.and(w -> {
                        if (!finalUserIds.isEmpty()) {
                            w.in(Purchase::getUserId, finalUserIds);
                        }
                        if (!finalNovelIds.isEmpty()) {
                            if (!finalUserIds.isEmpty()) {
                                w.or();
                            }
                            w.in(Purchase::getNovelId, finalNovelIds);
                        }
                    });
                }
            }
        }

        if (minAmount != null && !minAmount.isEmpty()) {
            try {
                wrapper.ge(Purchase::getAmount, new BigDecimal(minAmount));
            } catch (NumberFormatException ignored) {
            }
        }

        if (maxAmount != null && !maxAmount.isEmpty()) {
            try {
                wrapper.le(Purchase::getAmount, new BigDecimal(maxAmount));
            } catch (NumberFormatException ignored) {
            }
        }

        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(Purchase::getCreateTime, startDate + " 00:00:00");
        }

        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(Purchase::getCreateTime, endDate + " 23:59:59");
        }

        if (status != null) {
            wrapper.eq(Purchase::getStatus, status);
        }

        wrapper.orderByDesc(Purchase::getId);

        Page<Purchase> pageResult = purchaseMapper.selectPage(new Page<>(page, size), wrapper);

        Map<Long, User> aUserMap = batchLoadUsersFromPurchases(pageResult.getRecords());
        Map<Long, Novel> aNovelMap = batchLoadNovelsFromPurchases(pageResult.getRecords());
        List<PurchaseVO> records = pageResult.getRecords().stream()
                .map(p -> toPurchaseVO(p, aUserMap, aNovelMap))
                .collect(Collectors.toList());

        return PageResult.of(records, pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteChapter(Long id) {
        Chapter chapter = chapterMapper.selectById(id);
        if (chapter == null) {
            throw new BizException(ErrorCode.CHAPTER_NOT_FOUND);
        }
        if (chapter.getStatus() != 2) {
            throw new BizException(ErrorCode.CHAPTER_DELETE_NOT_ALLOWED);
        }
        
        // 1. 删除章节记录
        chapterMapper.deleteById(id);
        
        // 2. 执行ID重排，保持ID连续
        IdReorganizer.reorganizeIdsWithCallback(
            chapterMapper,
            Chapter.class,
            id,
            // 更新所有关联表的外键引用
            idMapping -> {
                // 更新购买表的chapterId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Purchase> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Purchase::getChapterId, oldId)
                                .set(Purchase::getChapterId, newId);
                    purchaseMapper.update(null, updateWrapper);
                });
                // 更新阅读历史表的chapterId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<ReadingHistory> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(ReadingHistory::getChapterId, oldId)
                                .set(ReadingHistory::getChapterId, newId);
                    readingHistoryMapper.update(null, updateWrapper);
                });
            },
            "Chapter"
        );
        
        logger.info("[删除章节] 删除完成并执行ID重排 - chapterId={}, title={}, novelId={}", id, chapter.getTitle(), chapter.getNovelId());
    }

    @Override
    public void offlineChapter(Long id, String reason, Long operatorId) {
        Chapter chapter = chapterMapper.selectById(id);
        if (chapter == null) {
            throw new BizException(ErrorCode.CHAPTER_NOT_FOUND);
        }
        if (chapter.getStatus() == 3) {
            throw new BizException(ErrorCode.CHAPTER_ALREADY_OFFLINE);
        }
        chapter.setStatus(3);
        chapter.setOfflineReason(reason);
        chapter.setOfflineOperatorId(operatorId);
        chapter.setOfflineTime(java.time.LocalDateTime.now());
        chapter.setUpdateTime(java.time.LocalDateTime.now());
        chapterMapper.updateById(chapter);
    }

    @Override
    public void batchDeleteChapters(List<Long> ids) {
        for (Long id : ids) {
            deleteChapter(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        if (user.getStatus() != 0) {
            throw new BizException(ErrorCode.USER_DELETE_NOT_ALLOWED);
        }
        
        logger.info("[删除用户] 开始删除用户及其关联数据 - userId={}, username={}", id, user.getUsername());
        
        // 1. 删除用户的通知记录
        LambdaQueryWrapper<Notification> notificationWrapper = new LambdaQueryWrapper<>();
        notificationWrapper.eq(Notification::getUserId, id);
        notificationMapper.delete(notificationWrapper);
        
        // 2. 删除用户的收藏记录
        LambdaQueryWrapper<Favorite> favoriteWrapper = new LambdaQueryWrapper<>();
        favoriteWrapper.eq(Favorite::getUserId, id);
        favoriteMapper.delete(favoriteWrapper);
        
        // 3. 删除用户的评论记录
        LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
        commentWrapper.eq(Comment::getUserId, id);
        commentMapper.delete(commentWrapper);
        
        // 4. 删除用户的评论点赞记录
        LambdaQueryWrapper<CommentLike> commentLikeWrapper = new LambdaQueryWrapper<>();
        commentLikeWrapper.eq(CommentLike::getUserId, id);
        commentLikeMapper.delete(commentLikeWrapper);
        
        // 5. 删除用户的阅读历史
        LambdaQueryWrapper<ReadingHistory> historyWrapper = new LambdaQueryWrapper<>();
        historyWrapper.eq(ReadingHistory::getUserId, id);
        readingHistoryMapper.delete(historyWrapper);
        
        // 6. 删除用户的充值记录
        LambdaQueryWrapper<Recharge> rechargeWrapper = new LambdaQueryWrapper<>();
        rechargeWrapper.eq(Recharge::getUserId, id);
        rechargeMapper.delete(rechargeWrapper);
        
        // 7. 删除用户的购买记录
        LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
        purchaseWrapper.eq(Purchase::getUserId, id);
        purchaseMapper.delete(purchaseWrapper);
        
        // 8. 删除用户的反馈记录
        LambdaQueryWrapper<Feedback> feedbackWrapper = new LambdaQueryWrapper<>();
        feedbackWrapper.eq(Feedback::getUserId, id);
        feedbackMapper.delete(feedbackWrapper);
        
        // 9. 删除用户的提现记录
        LambdaQueryWrapper<Withdrawal> withdrawalWrapper = new LambdaQueryWrapper<>();
        withdrawalWrapper.eq(Withdrawal::getUserId, id);
        withdrawalMapper.delete(withdrawalWrapper);
        
        // 10. 删除用户的VIP会员记录
        LambdaQueryWrapper<VipMember> vipWrapper = new LambdaQueryWrapper<>();
        vipWrapper.eq(VipMember::getUserId, id);
        vipMemberMapper.delete(vipWrapper);
        
        // 11. 删除用户的作者申请记录
        LambdaQueryWrapper<AuthorApply> applyWrapper = new LambdaQueryWrapper<>();
        applyWrapper.eq(AuthorApply::getUserId, id);
        authorApplyMapper.delete(applyWrapper);
        
        // 12. 删除用户作为作者的小说（先删除小说关联的章节）
        LambdaQueryWrapper<Novel> novelWrapper = new LambdaQueryWrapper<>();
        novelWrapper.eq(Novel::getAuthorId, id);
        List<Novel> novels = novelMapper.selectList(novelWrapper);
        for (Novel novel : novels) {
            // 删除小说的章节
            LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
            chapterWrapper.eq(Chapter::getNovelId, novel.getId());
            chapterMapper.delete(chapterWrapper);
            
            // 删除小说的评论
            LambdaQueryWrapper<Comment> novelCommentWrapper = new LambdaQueryWrapper<>();
            novelCommentWrapper.eq(Comment::getNovelId, novel.getId());
            commentMapper.delete(novelCommentWrapper);
            
            // 删除小说的收藏
            LambdaQueryWrapper<Favorite> novelFavoriteWrapper = new LambdaQueryWrapper<>();
            novelFavoriteWrapper.eq(Favorite::getNovelId, novel.getId());
            favoriteMapper.delete(novelFavoriteWrapper);
            
            // 删除小说的购买记录
            LambdaQueryWrapper<Purchase> novelPurchaseWrapper = new LambdaQueryWrapper<>();
            novelPurchaseWrapper.eq(Purchase::getNovelId, novel.getId());
            purchaseMapper.delete(novelPurchaseWrapper);
            
            // 删除小说的审核记录
            LambdaQueryWrapper<Review> novelReviewWrapper = new LambdaQueryWrapper<>();
            novelReviewWrapper.eq(Review::getTargetId, novel.getId())
                    .eq(Review::getTargetType, Constants.TARGET_TYPE_NOVEL);
            reviewMapper.delete(novelReviewWrapper);
        }
        // 删除小说
        novelMapper.delete(novelWrapper);
        
        // 13. 删除用户的AI对话记录
        LambdaQueryWrapper<AiConversation> aiWrapper = new LambdaQueryWrapper<>();
        aiWrapper.eq(AiConversation::getUserId, id);
        aiConversationMapper.delete(aiWrapper);
        
        // 14. 最后删除用户本身
        userMapper.deleteById(id);
        
        // 15. 执行ID重排，保持ID连续
        IdReorganizer.reorganizeIdsWithCallback(
            userMapper,
            User.class,
            id,
            // 更新所有关联表的外键引用
            idMapping -> {
                // 更新通知表的userId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Notification> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Notification::getUserId, oldId)
                                .set(Notification::getUserId, newId);
                    notificationMapper.update(null, updateWrapper);
                });
                // 更新收藏表的userId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Favorite> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Favorite::getUserId, oldId)
                                .set(Favorite::getUserId, newId);
                    favoriteMapper.update(null, updateWrapper);
                });
                // 更新评论表的userId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Comment> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Comment::getUserId, oldId)
                                .set(Comment::getUserId, newId);
                    commentMapper.update(null, updateWrapper);
                });
                // 更新评论点赞表的userId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<CommentLike> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(CommentLike::getUserId, oldId)
                                .set(CommentLike::getUserId, newId);
                    commentLikeMapper.update(null, updateWrapper);
                });
                // 更新阅读历史表的userId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<ReadingHistory> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(ReadingHistory::getUserId, oldId)
                                .set(ReadingHistory::getUserId, newId);
                    readingHistoryMapper.update(null, updateWrapper);
                });
                // 更新充值表的userId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Recharge> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Recharge::getUserId, oldId)
                                .set(Recharge::getUserId, newId);
                    rechargeMapper.update(null, updateWrapper);
                });
                // 更新购买表的userId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Purchase> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Purchase::getUserId, oldId)
                                .set(Purchase::getUserId, newId);
                    purchaseMapper.update(null, updateWrapper);
                });
                // 更新反馈表的userId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Feedback> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Feedback::getUserId, oldId)
                                .set(Feedback::getUserId, newId);
                    feedbackMapper.update(null, updateWrapper);
                });
                // 更新提现表的userId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Withdrawal> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Withdrawal::getUserId, oldId)
                                .set(Withdrawal::getUserId, newId);
                    withdrawalMapper.update(null, updateWrapper);
                });
                // 更新VIP会员表的userId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<VipMember> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(VipMember::getUserId, oldId)
                                .set(VipMember::getUserId, newId);
                    vipMemberMapper.update(null, updateWrapper);
                });
                // 更新作者申请表的userId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<AuthorApply> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(AuthorApply::getUserId, oldId)
                                .set(AuthorApply::getUserId, newId);
                    authorApplyMapper.update(null, updateWrapper);
                });
                // 更新AI对话表的userId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<AiConversation> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(AiConversation::getUserId, oldId)
                                .set(AiConversation::getUserId, newId);
                    aiConversationMapper.update(null, updateWrapper);
                });
                // 更新小说表的authorId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<Novel> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(Novel::getAuthorId, oldId)
                                .set(Novel::getAuthorId, newId);
                    novelMapper.update(null, updateWrapper);
                });
            },
            "User"
        );
        
        logger.info("[删除用户] 用户及其关联数据删除完成，ID重排完成 - userId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteUsers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        
        logger.info("[批量删除用户] 开始批量删除 - count={}", ids.size());
        
        // 批量查询用户信息，验证状态
        List<User> users = userMapper.selectBatchIds(ids);
        Set<Long> validIds = new HashSet<>();
        for (User user : users) {
            if (user.getStatus() == 0) {
                validIds.add(user.getId());
            } else {
                logger.warn("[批量删除用户] 用户状态不为禁用，跳过删除 - userId={}, status={}", user.getId(), user.getStatus());
            }
        }
        
        if (validIds.isEmpty()) {
            throw new BizException(ErrorCode.USER_DELETE_NOT_ALLOWED);
        }
        
        // 批量删除关联数据
        // 1. 删除通知记录
        notificationMapper.delete(new LambdaQueryWrapper<Notification>().in(Notification::getUserId, validIds));
        
        // 2. 删除收藏记录
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>().in(Favorite::getUserId, validIds));
        
        // 3. 删除评论记录
        commentMapper.delete(new LambdaQueryWrapper<Comment>().in(Comment::getUserId, validIds));
        
        // 4. 删除评论点赞记录
        commentLikeMapper.delete(new LambdaQueryWrapper<CommentLike>().in(CommentLike::getUserId, validIds));
        
        // 5. 删除阅读历史
        readingHistoryMapper.delete(new LambdaQueryWrapper<ReadingHistory>().in(ReadingHistory::getUserId, validIds));
        
        // 6. 删除充值记录
        rechargeMapper.delete(new LambdaQueryWrapper<Recharge>().in(Recharge::getUserId, validIds));
        
        // 7. 删除购买记录
        purchaseMapper.delete(new LambdaQueryWrapper<Purchase>().in(Purchase::getUserId, validIds));
        
        // 8. 删除反馈记录
        feedbackMapper.delete(new LambdaQueryWrapper<Feedback>().in(Feedback::getUserId, validIds));
        
        // 9. 删除提现记录
        withdrawalMapper.delete(new LambdaQueryWrapper<Withdrawal>().in(Withdrawal::getUserId, validIds));
        
        // 10. 删除VIP会员记录
        vipMemberMapper.delete(new LambdaQueryWrapper<VipMember>().in(VipMember::getUserId, validIds));
        
        // 11. 删除作者申请记录
        authorApplyMapper.delete(new LambdaQueryWrapper<AuthorApply>().in(AuthorApply::getUserId, validIds));
        
        // 12. 删除AI对话记录
        aiConversationMapper.delete(new LambdaQueryWrapper<AiConversation>().in(AiConversation::getUserId, validIds));
        
        // 13. 批量删除小说及其关联数据
        List<Novel> novels = novelMapper.selectList(new LambdaQueryWrapper<Novel>().in(Novel::getAuthorId, validIds));
        if (!novels.isEmpty()) {
            Set<Long> novelIds = novels.stream().map(Novel::getId).collect(Collectors.toSet());
            
            // 删除章节
            chapterMapper.delete(new LambdaQueryWrapper<Chapter>().in(Chapter::getNovelId, novelIds));
            
            // 删除小说评论
            commentMapper.delete(new LambdaQueryWrapper<Comment>().in(Comment::getNovelId, novelIds));
            
            // 删除小说收藏
            favoriteMapper.delete(new LambdaQueryWrapper<Favorite>().in(Favorite::getNovelId, novelIds));
            
            // 删除小说购买记录
            purchaseMapper.delete(new LambdaQueryWrapper<Purchase>().in(Purchase::getNovelId, novelIds));
            
            // 删除小说审核记录
            reviewMapper.delete(new LambdaQueryWrapper<Review>()
                    .in(Review::getTargetId, novelIds)
                    .eq(Review::getTargetType, Constants.TARGET_TYPE_NOVEL));
            
            // 删除小说
            novelMapper.delete(new LambdaQueryWrapper<Novel>().in(Novel::getId, novelIds));
        }
        
        // 14. 批量删除用户
        userMapper.deleteBatchIds(validIds);
        
        logger.info("[批量删除用户] 批量删除完成 - successCount={}", validIds.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAuthorApply(Long id) {
        AuthorApply authorApply = authorApplyMapper.selectById(id);
        if (authorApply == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        
        // 1. 删除作者申请记录
        authorApplyMapper.deleteById(id);
        
        // 2. 执行ID重排，保持ID连续
        IdReorganizer.reorganizeIds(
            authorApplyMapper,
            AuthorApply.class,
            id
        );
        
        logger.info("[删除作者申请] 删除完成并执行ID重排 - applyId={}, userId={}", id, authorApply.getUserId());
    }

    @Override
    public void batchDeleteAuthorApplies(List<Long> ids) {
        for (Long id : ids) {
            deleteAuthorApply(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long id) {
        Purchase purchase = purchaseMapper.selectById(id);
        if (purchase == null) {
            throw new BizException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (purchase.getStatus() != 3) {
            throw new BizException(ErrorCode.ORDER_DELETE_NOT_ALLOWED);
        }

        User user = userMapper.selectById(purchase.getUserId());
        String detail = String.format("订单ID:%d, 用户:%s, 小说:%s, 金额:%s元",
                id, user != null ? user.getUsername() : "未知", purchase.getNovelId(), purchase.getAmount());
        logger.info("[管理员操作] 删除订单 - {}", detail);

        // 1. 删除订单记录
        purchaseMapper.deleteById(id);
        
        // 2. 执行ID重排，保持ID连续
        IdReorganizer.reorganizeIds(
            purchaseMapper,
            Purchase.class,
            id
        );
        
        logger.info("[删除订单] 删除完成并执行ID重排 - orderId={}", id);
    }

    @Override
    public void batchDeleteOrders(List<Long> ids) {
        for (Long id : ids) {
            deleteOrder(id);
        }
    }

    @Override
    public List<NovelRankVO> getHotNovels(Integer days) {
        days = days == null ? 7 : days;
        List<Novel> novels = novelMapper.selectList(
            new LambdaQueryWrapper<Novel>()
                .eq(Novel::getStatus, StatusEnum.NOVEL_ONLINE)
                .orderByDesc(Novel::getReadCount)
                .last("LIMIT 10")
        );
        return novels.stream().map(novel -> {
            String authorName = novel.getAuthorName() != null ? novel.getAuthorName() : "";
            return NovelRankVO.builder()
                    .novelId(novel.getId())
                    .id(novel.getId())
                    .novelTitle(novel.getTitle())
                    .author(authorName)
                    .coverImage(novel.getCover())
                    .viewCount(novel.getReadCount() != null ? Long.valueOf(novel.getReadCount()) : 0L)
                    .likeCount(0L)
                    .favoriteCount(0L)
                    .chapterCount(novel.getWordCount() != null ? Long.valueOf(novel.getWordCount()) : 0L)
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public List<NovelPurchaseRankVO> getPurchaseRanking(Integer days) {
        days = days == null ? 7 : days;
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        List<Purchase> purchases = purchaseMapper.selectList(
            new LambdaQueryWrapper<Purchase>()
                .eq(Purchase::getStatus, StatusEnum.PURCHASE_PAID)
                .ge(Purchase::getCreateTime, startDate)
        );
        Map<Long, List<Purchase>> groupByNovel = purchases.stream()
                .collect(Collectors.groupingBy(Purchase::getNovelId));
        return groupByNovel.entrySet().stream()
                .map(entry -> {
                    Long novelId = entry.getKey();
                    List<Purchase> novelPurchases = entry.getValue();
                    Novel novel = novelMapper.selectById(novelId);
                    String authorName = "";
                    if (novel != null && novel.getAuthorId() != null) {
                        User author = userMapper.selectById(novel.getAuthorId());
                        if (author != null) {
                            authorName = author.getPenName() != null ? author.getPenName() : author.getUsername();
                        }
                    }
                    BigDecimal totalAmount = novelPurchases.stream()
                            .map(Purchase::getAmount)
                            .filter(amount -> amount != null)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return NovelPurchaseRankVO.builder()
                            .novelId(novelId)
                            .novelTitle(novel != null ? novel.getTitle() : "")
                            .author(authorName)
                            .purchaseCount((long) novelPurchases.size())
                            .totalAmount(totalAmount)
                            .build();
                })
                .sorted((a, b) -> Long.compare(b.getPurchaseCount(), a.getPurchaseCount()))
                .limit(10)
                .collect(Collectors.toList());
    }

    @Override
    public PageResult<AdminCommentVO> getCommentList(Integer page, Integer size, String keyword, String sort, String order, Integer status) {
        page = page == null || page < 1 ? 1 : page;
        size = size == null || size < 1 ? 10 : size;
        order = order == null || order.isEmpty() ? "desc" : order;

        LambdaQueryWrapper<Feedback> feedbackWrapper = new LambdaQueryWrapper<>();
        feedbackWrapper.eq(Feedback::getType, "COMMENT");
        feedbackWrapper.eq(Feedback::getStatus, StatusEnum.FEEDBACK_PENDING);
        List<Feedback> reportedFeedbacks = feedbackMapper.selectList(feedbackWrapper);

        Set<Long> reportedCommentIds = reportedFeedbacks.stream()
                .map(Feedback::getTargetId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        final Set<Long> filterReportedIds = reportedCommentIds;

        Page<Comment> commentPage = new Page<>(page, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();

        if (status != null && status == 1) {
            wrapper.notIn(Comment::getId, filterReportedIds);
        } else if (status != null && status == 2) {
            wrapper.in(Comment::getId, filterReportedIds);
        } else {
            wrapper.and(w -> w.in(Comment::getId, filterReportedIds).or().notIn(Comment::getId, filterReportedIds));
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            String trimmedKeyword = keyword.trim();
            String likeKeyword = "%" + trimmedKeyword + "%";

            boolean isNumeric = trimmedKeyword.matches("\\d+");
            final Long numericCommentId = isNumeric ? Long.parseLong(trimmedKeyword) : null;

            if (isNumeric && numericCommentId != null) {
                wrapper.and(w -> w.eq(Comment::getId, numericCommentId));
            } else {
                List<Long> novelIds = new ArrayList<>();
                LambdaQueryWrapper<Novel> novelWrapper = new LambdaQueryWrapper<>();
                novelWrapper.like(Novel::getTitle, likeKeyword);
                List<Novel> novels = novelMapper.selectList(novelWrapper);
                for (Novel novel : novels) {
                    novelIds.add(novel.getId());
                }

                List<Long> userIds = new ArrayList<>();
                LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
                userWrapper.like(User::getUsername, likeKeyword).or().like(User::getPenName, likeKeyword);
                List<User> users = userMapper.selectList(userWrapper);
                for (User user : users) {
                    userIds.add(user.getId());
                }

                wrapper.and(w -> {
                    w.like(Comment::getContent, likeKeyword);
                    if (!novelIds.isEmpty()) {
                        w.or().in(Comment::getNovelId, novelIds);
                    }
                    if (!userIds.isEmpty()) {
                        w.or().in(Comment::getUserId, userIds);
                    }
                });
            }
        }

        // 动态排序：根据sort参数决定排序字段，根据order参数决定排序方向
        boolean isAsc = "asc".equalsIgnoreCase(order);
        if ("likeCount".equalsIgnoreCase(sort)) {
            wrapper.orderBy(true, isAsc, Comment::getLikeCount);
        } else if ("id".equalsIgnoreCase(sort)) {
            // 按ID排序
            wrapper.orderBy(true, isAsc, Comment::getId);
        } else {
            // 默认按创建时间排序
            wrapper.orderBy(true, isAsc, Comment::getCreateTime);
        }

        Page<Comment> resultPage = commentMapper.selectPage(commentPage, wrapper);
        List<AdminCommentVO> voList = new ArrayList<>();

        Set<Long> commentNovelIds = resultPage.getRecords().stream()
                .map(Comment::getNovelId).filter(id -> id != null).collect(java.util.stream.Collectors.toSet());
        Set<Long> commentUserIds = resultPage.getRecords().stream()
                .map(Comment::getUserId).filter(id -> id != null).collect(java.util.stream.Collectors.toSet());
        Set<Long> parentIds = resultPage.getRecords().stream()
                .map(Comment::getParentId).filter(id -> id != null && id > 0).collect(java.util.stream.Collectors.toSet());

        Map<Long, Novel> cNovelMap = commentNovelIds.isEmpty() ? new java.util.HashMap<>() :
                novelMapper.selectBatchIds(commentNovelIds).stream().collect(java.util.stream.Collectors.toMap(Novel::getId, n -> n, (a, b) -> a));
        Map<Long, User> cUserMap = commentUserIds.isEmpty() ? new java.util.HashMap<>() :
                userMapper.selectBatchIds(commentUserIds).stream().collect(java.util.stream.Collectors.toMap(User::getId, u -> u, (a, b) -> a));
        Map<Long, Comment> parentCommentMap = parentIds.isEmpty() ? new java.util.HashMap<>() :
                commentMapper.selectBatchIds(parentIds).stream().collect(java.util.stream.Collectors.toMap(Comment::getId, c -> c, (a, b) -> a));

        for (Comment comment : resultPage.getRecords()) {
            Novel novel = cNovelMap.get(comment.getNovelId());
            User user = cUserMap.get(comment.getUserId());

            String novelTitle = novel != null ? novel.getTitle() : "";
            String username = user != null ? (user.getPenName() != null ? user.getPenName() : user.getUsername()) : "";
            String avatar = user != null ? user.getAvatar() : "";

            AdminCommentVO vo = AdminCommentVO.builder()
                    .id(comment.getId())
                    .novelId(comment.getNovelId())
                    .novelTitle(novelTitle)
                    .userId(comment.getUserId())
                    .username(username)
                    .avatar(avatar)
                    .parentId(comment.getParentId())
                    .content(comment.getContent())
                    .likeCount(comment.getLikeCount())
                    .status(comment.getStatus())
                    .createTime(comment.getCreateTime())
                    .updateTime(comment.getUpdateTime())
                    .isReply(comment.getParentId() != null && comment.getParentId() > 0)
                    .build();

            if (comment.getParentId() != null && comment.getParentId() > 0) {
                Comment parentComment = parentCommentMap.get(comment.getParentId());
                if (parentComment != null) {
                    vo.setParentContent(parentComment.getContent());
                }
            }

            voList.add(vo);
        }

        PageResult<AdminCommentVO> pageResult = new PageResult<>();
        pageResult.setList(voList);
        pageResult.setTotal(resultPage.getTotal());
        pageResult.setPage(page);
        pageResult.setSize(size);
        return pageResult;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id) {
        if (id == null) {
            throw new BizException(ErrorCode.COMMENT_ID_REQUIRED);
        }

        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BizException(ErrorCode.COMMENT_NOT_FOUND);
        }

        // 1. 递归删除所有子回复，并记录最大被删除ID
        Long maxDeletedId = deleteCommentAndReplies(id);
        
        // 2. 执行ID重排，保持ID连续（使用最大被删除ID作为基准）
        IdReorganizer.reorganizeIdsWithCallback(
            commentMapper,
            Comment.class,
            maxDeletedId,
            // 更新所有关联表的外键引用
            idMapping -> {
                // 更新评论点赞表的commentId
                idMapping.forEach((oldId, newId) -> {
                    LambdaUpdateWrapper<CommentLike> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(CommentLike::getCommentId, oldId)
                                .set(CommentLike::getCommentId, newId);
                    commentLikeMapper.update(null, updateWrapper);
                });
            },
            "Comment"
        );
        
        logger.info("[删除评论] 删除完成并执行ID重排 - commentId={}, maxDeletedId={}", id, maxDeletedId);
    }

    /**
     * 递归删除评论及其所有子回复
     * @return 返回被删除的最大ID
     */
    private Long deleteCommentAndReplies(Long parentId) {
        Long maxDeletedId = parentId;
        
        LambdaQueryWrapper<Comment> replyWrapper = new LambdaQueryWrapper<>();
        replyWrapper.eq(Comment::getParentId, parentId);
        List<Comment> replies = commentMapper.selectList(replyWrapper);
        
        for (Comment reply : replies) {
            // 递归删除子回复
            Long childMaxId = deleteCommentAndReplies(reply.getId());
            maxDeletedId = Math.max(maxDeletedId, childMaxId);
        }
        
        // 删除当前评论
        commentMapper.deleteById(parentId);
        
        return maxDeletedId;
    }

    @Override
    @Transactional
    public void batchDeleteComments(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException(ErrorCode.COMMENT_ID_LIST_REQUIRED);
        }

        for (Long id : ids) {
            Comment comment = commentMapper.selectById(id);
            if (comment != null) {
                // 递归删除所有子回复
                deleteCommentAndReplies(id);
            }
        }
    }

    @Override
    @Transactional
    public void reviewComment(Long id, ReviewDTO dto, Long reviewerId) {
        if (id == null) {
            throw new BizException(ErrorCode.COMMENT_ID_REQUIRED);
        }

        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BizException(ErrorCode.COMMENT_NOT_FOUND);
        }

        if (comment.getStatus() != 0) {
            throw new BizException(ErrorCode.REVIEW_ALREADY_PROCESSED);
        }

        Integer reviewResult = dto.getResult();
        if (reviewResult == null || (reviewResult != 1 && reviewResult != 2)) {
            throw new BizException(ErrorCode.BAD_REQUEST);
        }

        comment.setStatus(reviewResult);
        comment.setUpdateTime(LocalDateTime.now());
        commentMapper.updateById(comment);

        log.info("[评论审核] 评论审核完成 - commentId={}, result={}, reviewerId={}", id, reviewResult, reviewerId);
    }

    private Map<Long, Novel> batchLoadNovels(List<Chapter> chapters) {
        if (chapters == null || chapters.isEmpty()) return new java.util.HashMap<>();
        Set<Long> novelIds = chapters.stream()
                .map(Chapter::getNovelId)
                .filter(id -> id != null)
                .collect(java.util.stream.Collectors.toSet());
        if (novelIds.isEmpty()) return new java.util.HashMap<>();
        List<Novel> novels = novelMapper.selectBatchIds(novelIds);
        return novels.stream().collect(java.util.stream.Collectors.toMap(Novel::getId, n -> n, (a, b) -> a));
    }

    private Map<Long, User> batchLoadAuthorsFromNovels(List<Chapter> chapters) {
        if (chapters == null || chapters.isEmpty()) return new java.util.HashMap<>();
        Set<Long> novelIds = chapters.stream()
                .map(Chapter::getNovelId)
                .filter(id -> id != null)
                .collect(java.util.stream.Collectors.toSet());
        if (novelIds.isEmpty()) return new java.util.HashMap<>();
        List<Novel> novels = novelMapper.selectBatchIds(novelIds);
        Set<Long> authorIds = novels.stream()
                .map(Novel::getAuthorId)
                .filter(id -> id != null)
                .collect(java.util.stream.Collectors.toSet());
        if (authorIds.isEmpty()) return new java.util.HashMap<>();
        List<User> authors = userMapper.selectBatchIds(authorIds);
        return authors.stream().collect(java.util.stream.Collectors.toMap(User::getId, u -> u, (a, b) -> a));
    }

    private Map<Long, User> batchLoadUsersFromPurchases(List<Purchase> purchases) {
        if (purchases == null || purchases.isEmpty()) return new java.util.HashMap<>();
        Set<Long> userIds = new java.util.HashSet<>();
        for (Purchase p : purchases) {
            if (p.getUserId() != null) userIds.add(p.getUserId());
            if (p.getOperateId() != null) userIds.add(p.getOperateId());
        }
        if (userIds.isEmpty()) return new java.util.HashMap<>();
        List<User> users = userMapper.selectBatchIds(userIds);
        return users.stream().collect(java.util.stream.Collectors.toMap(User::getId, u -> u, (a, b) -> a));
    }

    private Map<Long, User> batchLoadUsersFromRecharges(List<Recharge> recharges) {
        if (recharges == null || recharges.isEmpty()) return new java.util.HashMap<>();
        Set<Long> userIds = recharges.stream()
                .map(Recharge::getUserId)
                .filter(id -> id != null)
                .collect(java.util.stream.Collectors.toSet());
        if (userIds.isEmpty()) return new java.util.HashMap<>();
        List<User> users = userMapper.selectBatchIds(userIds);
        return users.stream().collect(java.util.stream.Collectors.toMap(User::getId, u -> u, (a, b) -> a));
    }

    private Map<Long, User> batchLoadUsersFromApplies(List<AuthorApply> applies) {
        if (applies == null || applies.isEmpty()) return new java.util.HashMap<>();
        Set<Long> userIds = new java.util.HashSet<>();
        for (AuthorApply a : applies) {
            if (a.getUserId() != null) userIds.add(a.getUserId());
            if (a.getAdminId() != null) userIds.add(a.getAdminId());
        }
        if (userIds.isEmpty()) return new java.util.HashMap<>();
        List<User> users = userMapper.selectBatchIds(userIds);
        return users.stream().collect(java.util.stream.Collectors.toMap(User::getId, u -> u, (a, b) -> a));
    }

    private Map<Long, Novel> batchLoadNovelsFromPurchases(List<Purchase> purchases) {
        if (purchases == null || purchases.isEmpty()) return new java.util.HashMap<>();
        Set<Long> novelIds = purchases.stream()
                .map(Purchase::getNovelId)
                .filter(id -> id != null)
                .collect(java.util.stream.Collectors.toSet());
        if (novelIds.isEmpty()) return new java.util.HashMap<>();
        List<Novel> novels = novelMapper.selectBatchIds(novelIds);
        return novels.stream().collect(java.util.stream.Collectors.toMap(Novel::getId, n -> n, (a, b) -> a));
    }

    private Map<Long, Long> batchLoadNovelCounts(List<User> users) {
        if (users == null || users.isEmpty()) return new java.util.HashMap<>();
        List<Long> userIds = users.stream().map(User::getId).collect(java.util.stream.Collectors.toList());
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Novel::getAuthorId, userIds);
        List<Novel> allNovels = novelMapper.selectList(wrapper);
        return allNovels.stream()
                .filter(n -> n.getAuthorId() != null)
                .collect(java.util.stream.Collectors.groupingBy(Novel::getAuthorId, java.util.stream.Collectors.counting()));
    }

    private Map<Long, Long> batchLoadCommentCounts(List<User> users) {
        if (users == null || users.isEmpty()) return new java.util.HashMap<>();
        List<Long> userIds = users.stream().map(User::getId).collect(java.util.stream.Collectors.toList());
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Comment::getUserId, userIds);
        List<Comment> allComments = commentMapper.selectList(wrapper);
        return allComments.stream()
                .filter(c -> c.getUserId() != null)
                .collect(java.util.stream.Collectors.groupingBy(Comment::getUserId, java.util.stream.Collectors.counting()));
    }

    private UserVO toUserVO(User user) {
        return toUserVO(user, null, null);
    }

    @Autowired
    private com.novel.service.ContentComplianceService contentComplianceService;

    @Override
    @Transactional
    public com.novel.vo.BatchReviewResultVO batchReview(com.novel.dto.BatchReviewDTO dto, Long adminId) {
        List<Long> successIds = new ArrayList<>();
        List<Long> failIds = new ArrayList<>();
        List<String> failReasons = new ArrayList<>();

        for (Long targetId : dto.getTargetIds()) {
            try {
                ReviewDTO reviewDTO = new ReviewDTO();
                reviewDTO.setResult(dto.getResult());
                reviewDTO.setReason(dto.getReason());

                if ("NOVEL".equals(dto.getTargetType())) {
                    reviewNovel(targetId, reviewDTO, adminId);
                } else if ("CHAPTER".equals(dto.getTargetType())) {
                    reviewChapter(targetId, reviewDTO, adminId);
                } else {
                    failIds.add(targetId);
                    failReasons.add("不支持的目标类型: " + dto.getTargetType());
                    continue;
                }
                successIds.add(targetId);
            } catch (Exception e) {
                failIds.add(targetId);
                failReasons.add(targetId + ": " + e.getMessage());
                logger.warn("批量审核失败 - targetId={}, error={}", targetId, e.getMessage());
            }
        }

        logger.info("批量审核完成 - 类型={}, 结果={}, 成功={}, 失败={}, 操作人={}",
                dto.getTargetType(), dto.getResult() == 1 ? "通过" : "拒绝",
                successIds.size(), failIds.size(), adminId);

        return com.novel.vo.BatchReviewResultVO.builder()
                .totalCount(dto.getTargetIds().size())
                .successCount(successIds.size())
                .failCount(failIds.size())
                .successIds(successIds)
                .failIds(failIds)
                .failReasons(failReasons)
                .build();
    }

    @Override
    public com.novel.vo.ContentCheckResultVO preCheckNovel(Long novelId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        return contentComplianceService.checkNovelContent(novel.getTitle(), novel.getIntro(), novel.getCategory());
    }

    @Override
    public com.novel.vo.ContentCheckResultVO preCheckChapter(Long chapterId) {
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BizException(ErrorCode.CHAPTER_NOT_FOUND);
        }
        return contentComplianceService.checkChapterContent(chapter.getTitle(), chapter.getContent());
    }

    @Override
    @Transactional
    public void resubmitNovel(Long novelId, Long userId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        if (!novel.getAuthorId().equals(userId)) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }
        if (novel.getStatus() != StatusEnum.NOVEL_REJECTED) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }

        com.novel.vo.ContentCheckResultVO checkResult = contentComplianceService.checkNovelContent(
                novel.getTitle(), novel.getIntro(), novel.getCategory());
        if (!checkResult.isPassed() && "HIGH".equals(checkResult.getRiskLevel())) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }

        novel.setStatus(StatusEnum.NOVEL_PENDING);
        novel.setReviewReason(null);
        novel.setUpdateTime(LocalDateTime.now());
        novelMapper.updateById(novel);

        if (notificationService != null) {
            LambdaQueryWrapper<User> adminWrapper = new LambdaQueryWrapper<>();
            adminWrapper.eq(User::getRole, RoleEnum.ADMIN.getValue());
            List<User> admins = userMapper.selectList(adminWrapper);
            for (User admin : admins) {
                try {
                    notificationService.sendNotification(
                            admin.getId(), "REVIEW", "小说重新提交审核",
                            "作者重新提交了小说《" + novel.getTitle() + "》的审核申请",
                            novel.getId(), "NOVEL"
                    );
                } catch (Exception e) {
                    logger.error("发送重新提交审核通知失败: novelId={}", novelId, e);
                }
            }
        }

        logger.info("小说重新提交审核 - novelId={}, userId={}", novelId, userId);
    }

    @Override
    @Transactional
    public void resubmitChapter(Long chapterId, Long userId) {
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BizException(ErrorCode.CHAPTER_NOT_FOUND);
        }
        Novel novel = novelMapper.selectById(chapter.getNovelId());
        if (novel == null || !novel.getAuthorId().equals(userId)) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }
        if (chapter.getStatus() != StatusEnum.CHAPTER_REJECTED) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }

        com.novel.vo.ContentCheckResultVO checkResult = contentComplianceService.checkChapterContent(
                chapter.getTitle(), chapter.getContent());
        if (!checkResult.isPassed() && "HIGH".equals(checkResult.getRiskLevel())) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }

        chapter.setStatus(StatusEnum.CHAPTER_PENDING);
        chapter.setReviewReason(null);
        chapter.setUpdateTime(LocalDateTime.now());
        chapterMapper.updateById(chapter);

        if (notificationService != null) {
            LambdaQueryWrapper<User> adminWrapper = new LambdaQueryWrapper<>();
            adminWrapper.eq(User::getRole, RoleEnum.ADMIN.getValue());
            List<User> admins = userMapper.selectList(adminWrapper);
            for (User admin : admins) {
                try {
                    notificationService.sendNotification(
                            admin.getId(), "REVIEW", "章节重新提交审核",
                            "作者重新提交了小说《" + novel.getTitle() + "》中章节《" + chapter.getTitle() + "》的审核申请",
                            chapter.getId(), "CHAPTER"
                    );
                } catch (Exception e) {
                    logger.error("发送重新提交审核通知失败: chapterId={}", chapterId, e);
                }
            }
        }

        logger.info("章节重新提交审核 - chapterId={}, userId={}", chapterId, userId);
    }

    @Override
    public java.util.Map<String, Object> getFinancialTrend(Integer months) {
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        java.util.List<String> monthLabels = new java.util.ArrayList<>();
        java.util.List<String> incomeData = new java.util.ArrayList<>();
        java.util.List<String> expenseData = new java.util.ArrayList<>();

        java.time.LocalDate now = java.time.LocalDate.now();
        for (int i = months - 1; i >= 0; i--) {
            java.time.LocalDate monthDate = now.minusMonths(i);
            String monthLabel = monthDate.getYear() + "-" + String.format("%02d", monthDate.getMonthValue());
            monthLabels.add(monthLabel);

            java.time.LocalDateTime monthStart = monthDate.withDayOfMonth(1).atStartOfDay();
            java.time.LocalDateTime monthEnd = monthDate.withDayOfMonth(monthDate.lengthOfMonth()).atTime(23, 59, 59);

            LambdaQueryWrapper<Recharge> rechargeWrapper = new LambdaQueryWrapper<>();
            rechargeWrapper.eq(Recharge::getStatus, 1);
            rechargeWrapper.between(Recharge::getCreateTime, monthStart, monthEnd);
            java.math.BigDecimal monthIncome = rechargeMapper.selectList(rechargeWrapper).stream()
                    .map(Recharge::getAmount)
                    .filter(java.util.Objects::nonNull)
                    .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

            LambdaQueryWrapper<Withdrawal> withdrawalWrapper = new LambdaQueryWrapper<>();
            withdrawalWrapper.eq(Withdrawal::getStatus, 1);
            withdrawalWrapper.between(Withdrawal::getCreateTime, monthStart, monthEnd);
            java.math.BigDecimal monthExpense = withdrawalMapper.selectList(withdrawalWrapper).stream()
                    .map(Withdrawal::getAmount)
                    .filter(java.util.Objects::nonNull)
                    .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

            incomeData.add(monthIncome.toString());
            expenseData.add(monthExpense.toString());
        }

        result.put("months", monthLabels);
        result.put("income", incomeData);
        result.put("expense", expenseData);
        return result;
    }

    @Override
    public java.util.Map<String, Object> getPaymentDistribution() {
        java.util.Map<String, Object> result = new java.util.HashMap<>();

        LambdaQueryWrapper<Recharge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Recharge::getStatus, 1);
        java.util.List<Recharge> recharges = rechargeMapper.selectList(wrapper);

        java.math.BigDecimal balance = java.math.BigDecimal.ZERO;
        java.math.BigDecimal alipay = java.math.BigDecimal.ZERO;
        java.math.BigDecimal wechat = java.math.BigDecimal.ZERO;

        for (Recharge r : recharges) {
            String channel = r.getPaymentChannel() != null ? r.getPaymentChannel() : "BALANCE";
            switch (channel.toUpperCase()) {
                case "ALIPAY":
                    alipay = alipay.add(r.getAmount() != null ? r.getAmount() : java.math.BigDecimal.ZERO);
                    break;
                case "WECHAT":
                case "WECHAT_PAY":
                    wechat = wechat.add(r.getAmount() != null ? r.getAmount() : java.math.BigDecimal.ZERO);
                    break;
                default:
                    balance = balance.add(r.getAmount() != null ? r.getAmount() : java.math.BigDecimal.ZERO);
                    break;
            }
        }

        result.put("balance", balance.toString());
        result.put("alipay", alipay.toString());
        result.put("wechat", wechat.toString());
        return result;
    }

    @Override
    public java.util.Map<String, Object> getFinancialComparison() {
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        java.util.List<String> monthLabels = new java.util.ArrayList<>();
        java.util.List<String> rechargeData = new java.util.ArrayList<>();
        java.util.List<String> withdrawalData = new java.util.ArrayList<>();
        java.util.List<String> refundData = new java.util.ArrayList<>();

        java.time.LocalDate now = java.time.LocalDate.now();
        int months = 6;
        for (int i = months - 1; i >= 0; i--) {
            java.time.LocalDate monthDate = now.minusMonths(i);
            String monthLabel = monthDate.getYear() + "-" + String.format("%02d", monthDate.getMonthValue());
            monthLabels.add(monthLabel);

            java.time.LocalDateTime monthStart = monthDate.withDayOfMonth(1).atStartOfDay();
            java.time.LocalDateTime monthEnd = monthDate.withDayOfMonth(monthDate.lengthOfMonth()).atTime(23, 59, 59);

            LambdaQueryWrapper<Recharge> rechargeWrapper = new LambdaQueryWrapper<>();
            rechargeWrapper.eq(Recharge::getStatus, 1);
            rechargeWrapper.between(Recharge::getCreateTime, monthStart, monthEnd);
            java.math.BigDecimal monthRecharge = rechargeMapper.selectList(rechargeWrapper).stream()
                    .map(Recharge::getAmount)
                    .filter(java.util.Objects::nonNull)
                    .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

            LambdaQueryWrapper<Withdrawal> withdrawalWrapper = new LambdaQueryWrapper<>();
            withdrawalWrapper.eq(Withdrawal::getStatus, 1);
            withdrawalWrapper.between(Withdrawal::getCreateTime, monthStart, monthEnd);
            java.math.BigDecimal monthWithdrawal = withdrawalMapper.selectList(withdrawalWrapper).stream()
                    .map(Withdrawal::getAmount)
                    .filter(java.util.Objects::nonNull)
                    .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

            LambdaQueryWrapper<Recharge> refundWrapper = new LambdaQueryWrapper<>();
            refundWrapper.eq(Recharge::getStatus, 3);
            refundWrapper.between(Recharge::getCreateTime, monthStart, monthEnd);
            java.math.BigDecimal monthRefund = rechargeMapper.selectList(refundWrapper).stream()
                    .map(Recharge::getAmount)
                    .filter(java.util.Objects::nonNull)
                    .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

            rechargeData.add(monthRecharge.toString());
            withdrawalData.add(monthWithdrawal.toString());
            refundData.add(monthRefund.toString());
        }

        result.put("months", monthLabels);
        result.put("recharge", rechargeData);
        result.put("withdrawal", withdrawalData);
        result.put("refund", refundData);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String reorganizeAllIds(String tableName) {
        StringBuilder result = new StringBuilder();
        result.append("开始全量ID重排...\n");

        try {
            switch (tableName.toLowerCase()) {
                case "novel":
                    result.append(reorganizeNovelIds());
                    break;
                case "chapter":
                    result.append(reorganizeChapterIds());
                    break;
                case "user":
                    result.append(reorganizeUserIds());
                    break;
                case "comment":
                    result.append(reorganizeCommentIds());
                    break;
                case "purchase":
                    result.append(reorganizePurchaseIds());
                    break;
                case "news":
                    result.append(reorganizeNewsIds());
                    break;
                case "feedback":
                    result.append(reorganizeFeedbackIds());
                    break;
                case "aiconfig":
                    result.append(reorganizeAiConfigIds());
                    break;
                case "authorapply":
                    result.append(reorganizeAuthorApplyIds());
                    break;
                default:
                    return "错误：不支持的表名 '" + tableName + "'。支持的表名：novel/chapter/user/comment/purchase/news/feedback/aiconfig/authorapply";
            }
        } catch (Exception e) {
            log.error("全量ID重排失败: tableName={}", tableName, e);
            return "重排失败: " + e.getMessage();
        }

        return result.toString();
    }

    private String reorganizeNovelIds() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 小说表ID重排 ===\n");

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Novel::getId);
        List<Novel> novels = novelMapper.selectList(wrapper);

        if (novels.isEmpty()) {
            sb.append("无数据，跳过\n");
            return sb.toString();
        }

        long expectedId = 1;
        int reorganizeCount = 0;
        
        // 第一阶段：收集需要调整的ID映射
        Map<Long, Long> idMapping = new java.util.LinkedHashMap<>();
        for (Novel novel : novels) {
            Long oldId = novel.getId();
            if (!oldId.equals(expectedId)) {
                idMapping.put(oldId, expectedId);
            }
            expectedId++;
        }
        
        if (idMapping.isEmpty()) {
            sb.append("ID已连续，无需重排\n");
            return sb.toString();
        }
        
        // 第二阶段：使用临时ID策略避免主键冲突
        // 先将所有需要更新的ID改为临时负数ID
        long tempIdCounter = -1;
        Map<Long, Long> oldIdToTempId = new java.util.LinkedHashMap<>();
        for (Long oldId : idMapping.keySet()) {
            long tempId = tempIdCounter--;
            int updated = novelMapper.updateNovelId(oldId, tempId);
            oldIdToTempId.put(oldId, tempId);
            log.info("[小说ID重排] 旧ID {} -> 临时ID {}, 影响行数: {}", oldId, tempId, updated);
        }
        
        // 第三阶段：将临时ID更新为目标ID，同时更新关联表
        for (Map.Entry<Long, Long> entry : idMapping.entrySet()) {
            Long oldId = entry.getKey();
            Long newId = entry.getValue();
            Long tempId = oldIdToTempId.get(oldId);
            
            // 更新小说主键
            int updated = novelMapper.updateNovelId(tempId, newId);
            log.info("[小说ID重排] 临时ID {} -> 新ID {}, 影响行数: {}", tempId, newId, updated);
            
            // 更新关联表的novelId外键
            LambdaUpdateWrapper<Chapter> chapterUpdate = new LambdaUpdateWrapper<>();
            chapterUpdate.eq(Chapter::getNovelId, oldId).set(Chapter::getNovelId, newId);
            chapterMapper.update(null, chapterUpdate);

            LambdaUpdateWrapper<Comment> commentUpdate = new LambdaUpdateWrapper<>();
            commentUpdate.eq(Comment::getNovelId, oldId).set(Comment::getNovelId, newId);
            commentMapper.update(null, commentUpdate);

            LambdaUpdateWrapper<Favorite> favoriteUpdate = new LambdaUpdateWrapper<>();
            favoriteUpdate.eq(Favorite::getNovelId, oldId).set(Favorite::getNovelId, newId);
            favoriteMapper.update(null, favoriteUpdate);

            LambdaUpdateWrapper<Purchase> purchaseUpdate = new LambdaUpdateWrapper<>();
            purchaseUpdate.eq(Purchase::getNovelId, oldId).set(Purchase::getNovelId, newId);
            purchaseMapper.update(null, purchaseUpdate);

            reorganizeCount++;
        }

        sb.append(String.format("小说表重排完成，共调整 %d 条记录\n", reorganizeCount));
        log.info("[全量ID重排] 小说表重排完成，调整 {} 条记录", reorganizeCount);
        return sb.toString();
    }

    private String reorganizeChapterIds() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 章节表ID重排 ===\n");

        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Chapter::getId);
        List<Chapter> chapters = chapterMapper.selectList(wrapper);

        if (chapters.isEmpty()) {
            sb.append("无数据，跳过\n");
            return sb.toString();
        }

        long expectedId = 1;
        int reorganizeCount = 0;
        
        // 第一阶段：收集需要调整的ID映射
        Map<Long, Long> idMapping = new java.util.LinkedHashMap<>();
        for (Chapter chapter : chapters) {
            Long oldId = chapter.getId();
            if (!oldId.equals(expectedId)) {
                idMapping.put(oldId, expectedId);
            }
            expectedId++;
        }
        
        if (idMapping.isEmpty()) {
            sb.append("ID已连续，无需重排\n");
            return sb.toString();
        }
        
        // 第二阶段：使用临时ID策略避免主键冲突
        long tempIdCounter = -1;
        Map<Long, Long> oldIdToTempId = new java.util.LinkedHashMap<>();
        for (Long oldId : idMapping.keySet()) {
            long tempId = tempIdCounter--;
            int updated = chapterMapper.updateChapterId(oldId, tempId);
            oldIdToTempId.put(oldId, tempId);
            log.info("[章节ID重排] 旧ID {} -> 临时ID {}, 影响行数: {}", oldId, tempId, updated);
        }
        
        // 第三阶段：将临时ID更新为目标ID，同时更新关联表
        for (Map.Entry<Long, Long> entry : idMapping.entrySet()) {
            Long oldId = entry.getKey();
            Long newId = entry.getValue();
            Long tempId = oldIdToTempId.get(oldId);
            
            int updated = chapterMapper.updateChapterId(tempId, newId);
            log.info("[章节ID重排] 临时ID {} -> 新ID {}, 影响行数: {}", tempId, newId, updated);
            
            LambdaUpdateWrapper<Purchase> purchaseUpdate = new LambdaUpdateWrapper<>();
            purchaseUpdate.eq(Purchase::getChapterId, oldId).set(Purchase::getChapterId, newId);
            purchaseMapper.update(null, purchaseUpdate);

            reorganizeCount++;
        }

        sb.append(String.format("章节表重排完成，共调整 %d 条记录\n", reorganizeCount));
        log.info("[全量ID重排] 章节表重排完成，调整 {} 条记录", reorganizeCount);
        return sb.toString();
    }

    private String reorganizeUserIds() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 用户表ID重排 ===\n");

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(User::getId);
        List<User> users = userMapper.selectList(wrapper);

        if (users.isEmpty()) {
            sb.append("无数据，跳过\n");
            return sb.toString();
        }

        long expectedId = 1;
        int reorganizeCount = 0;
        for (User user : users) {
            Long oldId = user.getId();
            if (!oldId.equals(expectedId)) {
                Long newId = expectedId;

                userMapper.updateUserId(oldId, newId);

                LambdaUpdateWrapper<Notification> notifUpdate = new LambdaUpdateWrapper<>();
                notifUpdate.eq(Notification::getUserId, oldId).set(Notification::getUserId, newId);
                notificationMapper.update(null, notifUpdate);

                LambdaUpdateWrapper<Favorite> favUpdate = new LambdaUpdateWrapper<>();
                favUpdate.eq(Favorite::getUserId, oldId).set(Favorite::getUserId, newId);
                favoriteMapper.update(null, favUpdate);

                LambdaUpdateWrapper<Comment> commentUpdate = new LambdaUpdateWrapper<>();
                commentUpdate.eq(Comment::getUserId, oldId).set(Comment::getUserId, newId);
                commentMapper.update(null, commentUpdate);

                LambdaUpdateWrapper<AuthorApply> applyUpdate = new LambdaUpdateWrapper<>();
                applyUpdate.eq(AuthorApply::getUserId, oldId).set(AuthorApply::getUserId, newId);
                authorApplyMapper.update(null, applyUpdate);

                LambdaUpdateWrapper<Purchase> purchaseUpdate = new LambdaUpdateWrapper<>();
                purchaseUpdate.eq(Purchase::getUserId, oldId).set(Purchase::getUserId, newId);
                purchaseMapper.update(null, purchaseUpdate);

                LambdaUpdateWrapper<Recharge> rechargeUpdate = new LambdaUpdateWrapper<>();
                rechargeUpdate.eq(Recharge::getUserId, oldId).set(Recharge::getUserId, newId);
                rechargeMapper.update(null, rechargeUpdate);

                LambdaUpdateWrapper<Withdrawal> withdrawalUpdate = new LambdaUpdateWrapper<>();
                withdrawalUpdate.eq(Withdrawal::getUserId, oldId).set(Withdrawal::getUserId, newId);
                withdrawalMapper.update(null, withdrawalUpdate);

                LambdaUpdateWrapper<Feedback> feedbackUpdate = new LambdaUpdateWrapper<>();
                feedbackUpdate.eq(Feedback::getUserId, oldId).set(Feedback::getUserId, newId);
                feedbackMapper.update(null, feedbackUpdate);

                LambdaUpdateWrapper<Novel> novelUpdate = new LambdaUpdateWrapper<>();
                novelUpdate.eq(Novel::getAuthorId, oldId).set(Novel::getAuthorId, newId);
                novelMapper.update(null, novelUpdate);

                LambdaUpdateWrapper<Review> reviewUpdate = new LambdaUpdateWrapper<>();
                reviewUpdate.eq(Review::getReviewerId, oldId).set(Review::getReviewerId, newId);
                reviewMapper.update(null, reviewUpdate);

                sb.append(String.format("  用户ID %d -> %d (用户名: %s)\n", oldId, newId, user.getUsername()));
                reorganizeCount++;
            }
            expectedId++;
        }

        sb.append(String.format("用户表重排完成，共调整 %d 条记录\n", reorganizeCount));
        log.info("[全量ID重排] 用户表重排完成，调整 {} 条记录", reorganizeCount);
        return sb.toString();
    }

    private String reorganizeCommentIds() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 评论表ID重排 ===\n");

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Comment::getId);
        List<Comment> comments = commentMapper.selectList(wrapper);

        if (comments.isEmpty()) {
            sb.append("无数据，跳过\n");
            return sb.toString();
        }

        long expectedId = 1;
        int reorganizeCount = 0;
        for (Comment comment : comments) {
            Long oldId = comment.getId();
            if (!oldId.equals(expectedId)) {
                Long newId = expectedId;

                commentMapper.updateCommentId(oldId, newId);

                LambdaUpdateWrapper<CommentLike> likeUpdate = new LambdaUpdateWrapper<>();
                likeUpdate.eq(CommentLike::getCommentId, oldId).set(CommentLike::getCommentId, newId);
                commentLikeMapper.update(null, likeUpdate);

                sb.append(String.format("  评论ID %d -> %d\n", oldId, newId));
                reorganizeCount++;
            }
            expectedId++;
        }

        sb.append(String.format("评论表重排完成，共调整 %d 条记录\n", reorganizeCount));
        log.info("[全量ID重排] 评论表重排完成，调整 {} 条记录", reorganizeCount);
        return sb.toString();
    }

    private String reorganizePurchaseIds() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 订单表ID重排 ===\n");

        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Purchase::getId);
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);

        if (purchases.isEmpty()) {
            sb.append("无数据，跳过\n");
            return sb.toString();
        }

        long expectedId = 1;
        int reorganizeCount = 0;
        for (Purchase purchase : purchases) {
            Long oldId = purchase.getId();
            if (!oldId.equals(expectedId)) {
                Long newId = expectedId;

                purchaseMapper.updatePurchaseId(oldId, newId);

                sb.append(String.format("  订单ID %d -> %d\n", oldId, newId));
                reorganizeCount++;
            }
            expectedId++;
        }

        sb.append(String.format("订单表重排完成，共调整 %d 条记录\n", reorganizeCount));
        log.info("[全量ID重排] 订单表重排完成，调整 {} 条记录", reorganizeCount);
        return sb.toString();
    }

    private String reorganizeNewsIds() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 新闻表ID重排 ===\n");

        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(News::getId);
        List<News> newsList = newsMapper.selectList(wrapper);

        if (newsList.isEmpty()) {
            sb.append("无数据，跳过\n");
            return sb.toString();
        }

        long expectedId = 1;
        int reorganizeCount = 0;
        for (News news : newsList) {
            Long oldId = news.getId();
            if (!oldId.equals(expectedId)) {
                Long newId = expectedId;

                newsMapper.updateNewsId(oldId, newId);

                sb.append(String.format("  新闻ID %d -> %d (标题: %s)\n", oldId, newId, news.getTitle()));
                reorganizeCount++;
            }
            expectedId++;
        }

        sb.append(String.format("新闻表重排完成，共调整 %d 条记录\n", reorganizeCount));
        log.info("[全量ID重排] 新闻表重排完成，调整 {} 条记录", reorganizeCount);
        return sb.toString();
    }

    private String reorganizeFeedbackIds() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 反馈表ID重排 ===\n");

        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Feedback::getId);
        List<Feedback> feedbacks = feedbackMapper.selectList(wrapper);

        if (feedbacks.isEmpty()) {
            sb.append("无数据，跳过\n");
            return sb.toString();
        }

        long expectedId = 1;
        int reorganizeCount = 0;
        for (Feedback feedback : feedbacks) {
            Long oldId = feedback.getId();
            if (!oldId.equals(expectedId)) {
                Long newId = expectedId;

                feedbackMapper.updateFeedbackId(oldId, newId);

                sb.append(String.format("  反馈ID %d -> %d\n", oldId, newId));
                reorganizeCount++;
            }
            expectedId++;
        }

        sb.append(String.format("反馈表重排完成，共调整 %d 条记录\n", reorganizeCount));
        log.info("[全量ID重排] 反馈表重排完成，调整 {} 条记录", reorganizeCount);
        return sb.toString();
    }

    private String reorganizeAiConfigIds() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== AI配置表ID重排 ===\n");

        LambdaQueryWrapper<AiConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(AiConfig::getId);
        List<AiConfig> configs = aiConfigMapper.selectList(wrapper);

        if (configs.isEmpty()) {
            sb.append("无数据，跳过\n");
            return sb.toString();
        }

        long expectedId = 1;
        int reorganizeCount = 0;
        for (AiConfig config : configs) {
            Long oldId = config.getId();
            if (!oldId.equals(expectedId)) {
                Long newId = expectedId;

                aiConfigMapper.updateAiConfigId(oldId, newId);

                sb.append(String.format("  AI配置ID %d -> %d (名称: %s)\n", oldId, newId, config.getName()));
                reorganizeCount++;
            }
            expectedId++;
        }

        sb.append(String.format("AI配置表重排完成，共调整 %d 条记录\n", reorganizeCount));
        log.info("[全量ID重排] AI配置表重排完成，调整 {} 条记录", reorganizeCount);
        return sb.toString();
    }

    private String reorganizeAuthorApplyIds() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 作者申请表ID重排 ===\n");

        LambdaQueryWrapper<AuthorApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(AuthorApply::getId);
        List<AuthorApply> applies = authorApplyMapper.selectList(wrapper);

        if (applies.isEmpty()) {
            sb.append("无数据，跳过\n");
            return sb.toString();
        }

        long expectedId = 1;
        int reorganizeCount = 0;
        for (AuthorApply apply : applies) {
            Long oldId = apply.getId();
            if (!oldId.equals(expectedId)) {
                Long newId = expectedId;

                authorApplyMapper.updateAuthorApplyId(oldId, newId);

                sb.append(String.format("  作者申请ID %d -> %d\n", oldId, newId));
                reorganizeCount++;
            }
            expectedId++;
        }

        sb.append(String.format("作者申请表重排完成，共调整 %d 条记录\n", reorganizeCount));
        log.info("[全量ID重排] 作者申请表重排完成，调整 {} 条记录", reorganizeCount);
        return sb.toString();
    }
}