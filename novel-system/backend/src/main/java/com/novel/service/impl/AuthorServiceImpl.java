package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Constants;
import com.novel.common.PageResult;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.RoleEnum;
import com.novel.common.enums.StatusEnum;
import com.novel.dto.AuthorApplyEnhancedDTO;
import com.novel.dto.AuthorPricingConfigDTO;
import com.novel.dto.CreateChapterDTO;
import com.novel.dto.CreateNovelDTO;
import com.novel.dto.UpdateChapterDTO;
import com.novel.dto.UpdateNovelDTO;
import com.novel.dto.WritingEvaluationDTO;
import com.novel.entity.*;
import com.novel.exception.BizException;
import com.novel.mapper.*;
import com.novel.service.AuthorService;
import com.novel.service.NotificationService;
import com.novel.vo.AuthorApplyVO;
import com.novel.vo.AuthorPerformanceVO;
import com.novel.vo.ChapterVO;
import com.novel.vo.NovelVO;
import com.novel.vo.StatsVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthorServiceImpl implements AuthorService {
    private static final Logger logger = LoggerFactory.getLogger(AuthorServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired
    private AuthorApplyMapper authorApplyMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired(required = false)
    private NotificationService notificationService;

    @Autowired
    private com.novel.service.NovelService novelService;

    @Autowired(required = false)
    private FavoriteMapper favoriteMapper;

    @Autowired(required = false)
    private com.novel.service.PricingService pricingService;

    @Autowired
    private AuthorPricingConfigMapper authorPricingConfigMapper;

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    @Transactional
    public void applyAuthor(Long userId, String penName, String reason) {
        logger.info("用户[{}]申请成为作者，笔名：{}，申请理由：{}", userId, penName, reason);
        
        if (penName == null || penName.trim().isEmpty()) {
            throw new BizException(ErrorCode.PEN_NAME_REQUIRED);
        }
        if (penName.length() < 2 || penName.length() > 20) {
            throw new BizException(ErrorCode.PEN_NAME_LENGTH_INVALID);
        }
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        if (user.getRole() != null && (RoleEnum.AUTHOR.getValue() == user.getRole() || RoleEnum.ADMIN.getValue() == user.getRole())) {
            logger.warn("用户[{}]已是作者或管理员，无需申请", userId);
            throw new BizException(ErrorCode.ALREADY_AUTHOR);
        }

        LambdaQueryWrapper<AuthorApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorApply::getUserId, userId);
        AuthorApply existApply = authorApplyMapper.selectOne(wrapper);

        if (existApply != null) {
            if (StatusEnum.APPLY_PENDING == existApply.getStatus().intValue()) {
                throw new BizException(ErrorCode.AUTHOR_APPLY_EXISTS);
            }
            if (StatusEnum.APPLY_APPROVED == existApply.getStatus().intValue()) {
                throw new BizException(ErrorCode.ALREADY_AUTHOR);
            }
            existApply.setStatus(StatusEnum.APPLY_PENDING);
            existApply.setPenName(penName);
            existApply.setReason(reason);
            existApply.setRejectReason(null);
            existApply.setAdminId(null);
            existApply.setHandleTime(null);
            authorApplyMapper.updateById(existApply);

            user.setPenName(penName.trim());
            userMapper.updateById(user);
            
            if (notificationService != null) {
                LambdaQueryWrapper<User> adminWrapper = new LambdaQueryWrapper<>();
                adminWrapper.eq(User::getRole, RoleEnum.ADMIN.getValue());
                List<User> admins = userMapper.selectList(adminWrapper);
                for (User admin : admins) {
                    try {
                        notificationService.sendNotification(
                            admin.getId(),
                            "AUTHOR_APPLY",
                            "新的作者申请",
                            "用户【" + user.getUsername() + "】重新申请成为作者，笔名：" + penName + "，请及时处理。",
                            existApply.getId(),
                            "AUTHOR_APPLY"
                        );
                    } catch (Exception e) {
                        logger.error("发送作者申请通知失败: applyId={}, adminId={}, error={}",
                            existApply.getId(), admin.getId(), e.getMessage());
                    }
                }
            }
        } else {
            AuthorApply apply = new AuthorApply();
            apply.setUserId(userId);
            apply.setPenName(penName);
            apply.setStatus(StatusEnum.APPLY_PENDING);
            apply.setReason(reason);
            authorApplyMapper.insert(apply);

            user.setPenName(penName.trim());
            userMapper.updateById(user);
            
            if (notificationService != null) {
                LambdaQueryWrapper<User> adminWrapper = new LambdaQueryWrapper<>();
                adminWrapper.eq(User::getRole, RoleEnum.ADMIN.getValue());
                List<User> admins = userMapper.selectList(adminWrapper);
                for (User admin : admins) {
                    try {
                        notificationService.sendNotification(
                            admin.getId(),
                            "AUTHOR_APPLY",
                            "新的作者申请",
                            "用户【" + user.getUsername() + "】申请成为作者，笔名：" + penName + "，请及时处理。",
                            apply.getId(),
                            "AUTHOR_APPLY"
                        );
                    } catch (Exception e) {
                        logger.error("发送作者申请通知失败: applyId={}, adminId={}, error={}",
                            apply.getId(), admin.getId(), e.getMessage());
                    }
                }
            }
        }
    }

    @Override
    public AuthorApplyVO getApplyStatus(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        if (user.getRole() != null && (RoleEnum.AUTHOR.getValue() == user.getRole() || RoleEnum.ADMIN.getValue() == user.getRole())) {
            return AuthorApplyVO.builder()
                    .status(1)
                    .statusText("已通过（管理员权限）")
                    .penName(user.getPenName())
                    .build();
        }

        LambdaQueryWrapper<AuthorApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorApply::getUserId, userId);
        wrapper.orderByDesc(AuthorApply::getCreateTime);
        wrapper.last("LIMIT 1");
        AuthorApply apply = authorApplyMapper.selectOne(wrapper);

        if (apply == null) {
            return AuthorApplyVO.builder()
                    .status(-1)
                    .statusText("未申请")
                    .build();
        }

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

        return AuthorApplyVO.builder()
                .id(apply.getId())
                .penName(apply.getPenName())
                .status(apply.getStatus())
                .statusText(statusText)
                .reason(apply.getReason())
                .rejectReason(apply.getRejectReason())
                .createTime(apply.getCreateTime())
                .build();
    }

    @Override
    public void updatePenName(Long userId, String penName) {
        logger.info("用户[{}]申请修改笔名为：{}", userId, penName);
        
        if (penName == null || penName.trim().isEmpty()) {
            throw new BizException(ErrorCode.PEN_NAME_REQUIRED);
        }
        if (penName.length() < 2 || penName.length() > 20) {
            throw new BizException(ErrorCode.PEN_NAME_LENGTH_INVALID);
        }
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        
        if (user.getRole() != null && RoleEnum.AUTHOR.getValue() != user.getRole() && RoleEnum.ADMIN.getValue() != user.getRole()) {
            throw new BizException(ErrorCode.AUTHOR_NOT_APPROVED);
        }
        
        user.setPenName(penName.trim());
        userMapper.updateById(user);
        
        LambdaQueryWrapper<Novel> novelWrapper = new LambdaQueryWrapper<>();
        novelWrapper.eq(Novel::getAuthorId, userId);
        List<Novel> novels = novelMapper.selectList(novelWrapper);
        for (Novel novel : novels) {
            novel.setAuthorName(penName.trim());
            novelMapper.updateById(novel);
        }
        
        logger.info("用户[{}]笔名修改成功，已同步更新[{}]本小说的作者名", userId, novels.size());
    }

    @Override
    @Transactional
    public NovelVO createNovel(Long userId, CreateNovelDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        if (user.getRole() != null && RoleEnum.AUTHOR.getValue() != user.getRole() && RoleEnum.ADMIN.getValue() != user.getRole()) {
            throw new BizException(ErrorCode.AUTHOR_NOT_APPROVED);
        }

        Novel novel = new Novel();
        novel.setTitle(dto.getTitle());
        novel.setCover(dto.getCover());
        novel.setCategory(dto.getCategory());
        novel.setIntro(dto.getIntro());
        novel.setPrice(dto.getPrice() != null ? dto.getPrice() : BigDecimal.ZERO);
        novel.setAuthorId(userId);
        String displayName = (user.getPenName() != null && !user.getPenName().isEmpty()) 
            ? user.getPenName() 
            : user.getUsername();
        novel.setAuthorName(displayName);
        novel.setStatus(StatusEnum.NOVEL_PENDING);
        novel.setReadCount(0);
        novel.setCreateTime(LocalDateTime.now());
        novel.setUpdateTime(LocalDateTime.now());
        novelMapper.insert(novel);

        if (notificationService != null) {
            LambdaQueryWrapper<User> adminWrapper = new LambdaQueryWrapper<>();
            adminWrapper.eq(User::getRole, RoleEnum.ADMIN.getValue());
            List<User> admins = userMapper.selectList(adminWrapper);
            for (User admin : admins) {
                try {
                    notificationService.sendNotification(
                        admin.getId(),
                        "REVIEW",
                        "新小说待审核",
                        "作者【" + user.getUsername() + "】提交了新小说《" + novel.getTitle() + "》，请审核。",
                        novel.getId(),
                        "NOVEL"
                    );
                } catch (Exception e) {
                    logger.error("发送小说审核通知失败: novelId={}, adminId={}, error={}",
                        novel.getId(), admin.getId(), e.getMessage());
                }
            }
        }

        return toNovelVO(novel);
    }

    @Override
    @Transactional
    public NovelVO updateNovel(Long userId, Long novelId, UpdateNovelDTO dto) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }

        novel.setTitle(dto.getTitle());
        novel.setCover(dto.getCover());
        novel.setCategory(dto.getCategory());
        novel.setIntro(dto.getIntro());
        novel.setPrice(dto.getPrice() != null ? dto.getPrice() : BigDecimal.ZERO);
        novel.setUpdateTime(LocalDateTime.now());
        novelMapper.updateById(novel);

        if (novelService instanceof com.novel.service.impl.NovelServiceImpl) {
            ((com.novel.service.impl.NovelServiceImpl) novelService).clearNovelCache(novelId, novel.getCategory());
        }

        return toNovelVO(novel);
    }

    @Override
    @Transactional
    public void deleteNovel(Long userId, Long novelId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }

        LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
        chapterWrapper.eq(Chapter::getNovelId, novelId);
        chapterMapper.delete(chapterWrapper);

        try {
            LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
            commentWrapper.eq(Comment::getNovelId, novelId);
            commentMapper.delete(commentWrapper);
        } catch (Exception ignored) {
        }
        try {
            if (favoriteMapper != null) {
                LambdaQueryWrapper<Favorite> favoriteWrapper = new LambdaQueryWrapper<>();
                favoriteWrapper.eq(Favorite::getNovelId, novelId);
                favoriteMapper.delete(favoriteWrapper);
            }
        } catch (Exception ignored) {
        }
        try {
            LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
            purchaseWrapper.eq(Purchase::getNovelId, novelId);
            purchaseMapper.delete(purchaseWrapper);
        } catch (Exception ignored) {
        }

        novelMapper.deleteById(novelId);

        if (novelService instanceof com.novel.service.impl.NovelServiceImpl) {
            ((com.novel.service.impl.NovelServiceImpl) novelService).clearNovelCache(novelId, novel.getCategory());
            ((com.novel.service.impl.NovelServiceImpl) novelService).clearNovelDetailCache(novelId);
        }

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
    }

    @Override
    public NovelVO getNovelDetail(Long userId, Long novelId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }
        return toNovelVO(novel);
    }

    @Override
    public PageResult<NovelVO> getMyNovels(Long userId, Integer page, Integer size, Integer status) {
        page = page == null ? 1 : page;
        size = size == null ? Constants.PAGE_SIZE : size;

        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        if (!isAdmin) {
            wrapper.eq(Novel::getAuthorId, userId);
        }
        if (status != null) {
            wrapper.eq(Novel::getStatus, status);
        }
        wrapper.orderByDesc(Novel::getUpdateTime);

        Page<Novel> pageResult = novelMapper.selectPage(new Page<>(page, size), wrapper);

        List<NovelVO> records = pageResult.getRecords().stream()
                .map(this::toNovelVO)
                .collect(Collectors.toList());

        return PageResult.of(records, pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @Override
    @Transactional
    public ChapterVO createChapter(Long userId, CreateChapterDTO dto) {
        Novel novel = novelMapper.selectById(dto.getNovelId());
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }

        if (dto.getContent() != null) {
            int wordCount = dto.getContent().replaceAll("<[^>]*>", "").length();
            if (wordCount < 1000) {
                throw new BizException(ErrorCode.CHAPTER_WORD_COUNT_INSUFFICIENT);
            }
        }

        LambdaQueryWrapper<Chapter> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(Chapter::getNovelId, dto.getNovelId());
        long count = chapterMapper.selectCount(orderWrapper);

        int wordCount = dto.getContent() != null ? dto.getContent().replaceAll("<[^>]*>", "").length() : 0;

        Chapter chapter = new Chapter();
        chapter.setNovelId(dto.getNovelId());
        chapter.setTitle(dto.getTitle());
        chapter.setContent(dto.getContent());
        chapter.setWordCount(wordCount);
        chapter.setChapterOrder(dto.getChapterOrder() != null ? dto.getChapterOrder() : (int) count + 1);
        chapter.setStatus(StatusEnum.CHAPTER_PENDING);
        chapter.setCreateTime(LocalDateTime.now());
        chapter.setUpdateTime(LocalDateTime.now());

        chapter.setIsFree(dto.getIsFree() != null ? dto.getIsFree() : 0);
        chapter.setIsVip(dto.getIsVip() != null ? dto.getIsVip() : 0);

        if (dto.getIsFree() != null && dto.getIsFree() == 1) {
            chapter.setPrice(BigDecimal.ZERO);
        } else if (dto.getPrice() != null && dto.getPrice().compareTo(BigDecimal.ZERO) > 0) {
            chapter.setPrice(dto.getPrice());
        } else {
            chapter.setPrice(calculateChapterPrice(novel, wordCount));
        }

        chapterMapper.insert(chapter);

        User author = userMapper.selectById(userId);
        if (notificationService != null && author != null) {
            LambdaQueryWrapper<User> adminWrapper = new LambdaQueryWrapper<>();
            adminWrapper.eq(User::getRole, RoleEnum.ADMIN.getValue());
            List<User> admins = userMapper.selectList(adminWrapper);
            for (User admin : admins) {
                try {
                    notificationService.sendNotification(
                        admin.getId(),
                        "REVIEW",
                        "新章节待审核",
                        "作者【" + author.getUsername() + "】在小说《" + novel.getTitle() + "》中发布了新章节《" + chapter.getTitle() + "》，请审核。",
                        chapter.getId(),
                        "CHAPTER"
                    );
                } catch (Exception e) {
                    logger.error("发送章节审核通知失败: chapterId={}, adminId={}, error={}",
                        chapter.getId(), admin.getId(), e.getMessage());
                }
            }
        }

        return toChapterVO(chapter);
    }

    @Override
    @Transactional
    public ChapterVO updateChapter(Long userId, Long chapterId, UpdateChapterDTO dto) {
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BizException(ErrorCode.CHAPTER_NOT_FOUND);
        }

        Novel novel = novelMapper.selectById(chapter.getNovelId());
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if ((novel == null || !novel.getAuthorId().equals(userId)) && !isAdmin) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }

        chapter.setTitle(dto.getTitle());
        chapter.setContent(dto.getContent());
        if (dto.getChapterOrder() != null) {
            chapter.setChapterOrder(dto.getChapterOrder());
        }
        chapter.setStatus(StatusEnum.CHAPTER_PENDING);
        chapter.setUpdateTime(LocalDateTime.now());

        if (dto.getIsFree() != null) {
            chapter.setIsFree(dto.getIsFree());
        }
        if (dto.getIsVip() != null) {
            chapter.setIsVip(dto.getIsVip());
        }

        int wordCount = dto.getContent() != null ? dto.getContent().replaceAll("<[^>]*>", "").length() : 0;
        if (dto.getIsFree() != null && dto.getIsFree() == 1) {
            chapter.setPrice(BigDecimal.ZERO);
        } else if (dto.getPrice() != null && dto.getPrice().compareTo(BigDecimal.ZERO) > 0) {
            chapter.setPrice(dto.getPrice());
        } else if (novel != null) {
            chapter.setPrice(calculateChapterPrice(novel, wordCount));
        }

        chapterMapper.updateById(chapter);

        return toChapterVO(chapter);
    }

    @Override
    @Transactional
    public void deleteChapter(Long userId, Long chapterId) {
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BizException(ErrorCode.CHAPTER_NOT_FOUND);
        }

        Novel novel = novelMapper.selectById(chapter.getNovelId());
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if ((novel == null || !novel.getAuthorId().equals(userId)) && !isAdmin) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }

        chapterMapper.deleteById(chapterId);
    }

    @Override
    public ChapterVO getChapterDetail(Long userId, Long chapterId) {
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BizException(ErrorCode.CHAPTER_NOT_FOUND);
        }

        Novel novel = novelMapper.selectById(chapter.getNovelId());
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if ((novel == null || !novel.getAuthorId().equals(userId)) && !isAdmin) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }

        return toChapterVO(chapter);
    }

    @Override
    public List<ChapterVO> getMyChapters(Long userId, Long novelId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }

        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chapter::getNovelId, novelId);
        wrapper.orderByAsc(Chapter::getChapterOrder);

        return chapterMapper.selectList(wrapper).stream()
                .map(this::toChapterVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateChapterOrder(Long userId, Long novelId, List<Long> chapterIds) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }

        for (int i = 0; i < chapterIds.size(); i++) {
            Chapter chapter = chapterMapper.selectById(chapterIds.get(i));
            if (chapter != null && chapter.getNovelId().equals(novelId)) {
                chapter.setChapterOrder(i + 1);
                chapter.setUpdateTime(LocalDateTime.now());
                chapterMapper.updateById(chapter);
            }
        }
    }

    @Override
    public StatsVO getStats(Long userId) {
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();

        LambdaQueryWrapper<Novel> novelWrapper = new LambdaQueryWrapper<>();
        if (!isAdmin) {
            novelWrapper.eq(Novel::getAuthorId, userId);
        }
        List<Novel> novels = novelMapper.selectList(novelWrapper);

        int totalReadCount = novels.stream().mapToInt(Novel::getReadCount).sum();

        List<Long> novelIds = novels.stream().map(Novel::getId).collect(Collectors.toList());
        BigDecimal totalRevenue = BigDecimal.ZERO;
        int totalPurchaseCount = 0;
        int totalChapters = 0;

        if (!novelIds.isEmpty()) {
            LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
            purchaseWrapper.in(Purchase::getNovelId, novelIds);
            List<Purchase> purchases = purchaseMapper.selectList(purchaseWrapper);

            totalRevenue = purchases.stream()
                    .map(Purchase::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            totalPurchaseCount = purchases.size();

            LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
            chapterWrapper.in(Chapter::getNovelId, novelIds);
            totalChapters = chapterMapper.selectCount(chapterWrapper).intValue();
        }

        return StatsVO.builder()
                .totalReadCount(totalReadCount)
                .totalPurchaseCount(totalPurchaseCount)
                .totalRevenue(totalRevenue)
                .totalChapters(totalChapters)
                .build();
    }

    @Override
    @Transactional
    public void shelveNovel(Long userId, Long novelId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }
        if (novel.getStatus() == StatusEnum.NOVEL_PENDING) {
            throw new BizException(ErrorCode.NOVEL_REVIEW_REJECTED);
        }
        if (novel.getStatus() == StatusEnum.NOVEL_REJECTED) {
            throw new BizException(ErrorCode.NOVEL_REVIEW_REJECTED);
        }
        if (novel.getStatus() == StatusEnum.NOVEL_ONLINE) {
            throw new BizException(ErrorCode.NOVEL_ALREADY_ONLINE);
        }
        LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
        chapterWrapper.eq(Chapter::getNovelId, novelId);
        long totalCount = chapterMapper.selectCount(chapterWrapper);
        if (totalCount == 0) {
            throw new BizException(ErrorCode.NOVEL_NO_CHAPTERS);
        }
        LambdaQueryWrapper<Chapter> approvedWrapper = new LambdaQueryWrapper<>();
        approvedWrapper.eq(Chapter::getNovelId, novelId);
        approvedWrapper.eq(Chapter::getStatus, StatusEnum.CHAPTER_APPROVED);
        long approvedCount = chapterMapper.selectCount(approvedWrapper);
        if (approvedCount == 0) {
            throw new BizException(ErrorCode.NOVEL_NO_APPROVED_CHAPTERS);
        }
        novel.setStatus(StatusEnum.NOVEL_PENDING);
        novel.setUpdateTime(LocalDateTime.now());
        novelMapper.updateById(novel);
        if (notificationService != null && user != null) {
            LambdaQueryWrapper<User> adminWrapper = new LambdaQueryWrapper<>();
            adminWrapper.eq(User::getRole, RoleEnum.ADMIN.getValue());
            List<User> admins = userMapper.selectList(adminWrapper);
            for (User admin : admins) {
                try {
                    notificationService.sendNotification(
                        admin.getId(),
                        "REVIEW",
                        "小说上架申请",
                        "作者【" + user.getUsername() + "】申请上架小说《" + novel.getTitle() + "》，请及时复核并处理。",
                        novel.getId(),
                        "NOVEL"
                    );
                } catch (Exception e) {
                    logger.error("发送上架申请通知失败: novelId={}, adminId={}, error={}",
                        novel.getId(), admin.getId(), e.getMessage());
                }
            }
        }
        logger.info("作者[{}]提交小说[{}]《{}》的上架申请，等待管理员终审", userId, novelId, novel.getTitle());

        if (novelService instanceof com.novel.service.impl.NovelServiceImpl) {
            ((com.novel.service.impl.NovelServiceImpl) novelService).clearNovelCache(novelId, novel.getCategory());
        }
    }

    @Override
    @Transactional
    public void unshelveNovel(Long userId, Long novelId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR);
        }
        novel.setStatus(StatusEnum.NOVEL_DOWN);
        novel.setUpdateTime(LocalDateTime.now());
        novelMapper.updateById(novel);

        if (novelService instanceof com.novel.service.impl.NovelServiceImpl) {
            ((com.novel.service.impl.NovelServiceImpl) novelService).clearNovelCache(novelId, novel.getCategory());
        }
    }

    private NovelVO toNovelVO(Novel novel) {
        if (novel == null) {
            return null;
        }
        String reviewReason = null;

        if (novel.getStatus() == StatusEnum.NOVEL_REJECTED) {
            LambdaQueryWrapper<Review> reviewWrapper = new LambdaQueryWrapper<>();
            reviewWrapper.eq(Review::getTargetType, "NOVEL");
            reviewWrapper.eq(Review::getTargetId, novel.getId());
            reviewWrapper.orderByDesc(Review::getCreateTime);
            reviewWrapper.last("LIMIT 1");
            Review review = reviewMapper.selectOne(reviewWrapper);
            if (review != null) {
                reviewReason = review.getReason();
            }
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
                .wordCount(novel.getWordCount() != null ? novel.getWordCount() : 0)
                .chapterCount(calculateChapterCount(novel.getId()))
                .collectCount(0)
                .createTime(novel.getCreateTime())
                .updateTime(novel.getUpdateTime())
                .reviewReason(reviewReason)
                .build();
    }

    private Integer calculateChapterCount(Long novelId) {
        if (novelId == null) {
            return 0;
        }
        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chapter::getNovelId, novelId);
        wrapper.eq(Chapter::getStatus, 1);
        return Math.toIntExact(chapterMapper.selectCount(wrapper));
    }

    private ChapterVO toChapterVO(Chapter chapter) {
        String reviewReason = null;

        if (chapter.getStatus() == StatusEnum.CHAPTER_REJECTED) {
            LambdaQueryWrapper<Review> reviewWrapper = new LambdaQueryWrapper<>();
            reviewWrapper.eq(Review::getTargetType, "CHAPTER");
            reviewWrapper.eq(Review::getTargetId, chapter.getId());
            reviewWrapper.orderByDesc(Review::getCreateTime);
            reviewWrapper.last("LIMIT 1");
            Review review = reviewMapper.selectOne(reviewWrapper);
            if (review != null) {
                reviewReason = review.getReason();
            }
        }

        return ChapterVO.builder()
                .id(chapter.getId())
                .novelId(chapter.getNovelId())
                .title(chapter.getTitle())
                .content(chapter.getContent())
                .chapterOrder(chapter.getChapterOrder())
                .status(chapter.getStatus())
                .createTime(chapter.getCreateTime())
                .updateTime(chapter.getUpdateTime())
                .reviewReason(reviewReason)
                .isFree(chapter.getIsFree() != null && chapter.getIsFree() == 1)
                .isVip(chapter.getIsVip() != null && chapter.getIsVip() == 1)
                .price(chapter.getPrice())
                .build();
    }

    @Override
    @Transactional
    public void applyAuthorEnhanced(Long userId, AuthorApplyEnhancedDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BizException(ErrorCode.USER_NOT_FOUND);
        if ("AUTHOR".equals(user.getRole()) || "ADMIN".equals(user.getRole())) {
            throw new BizException(400, "您已经是作者");
        }

        LambdaQueryWrapper<AuthorApply> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(AuthorApply::getUserId, userId).ne(AuthorApply::getStatus, 3);
        Long existCount = authorApplyMapper.selectCount(existWrapper);
        if (existCount > 0) throw new BizException(400, "您已有待审核或已通过的申请");

        if (dto.getIdCard() != null && dto.getIdCard().length() != 18) {
            throw new BizException(400, "身份证号格式不正确");
        }

        AuthorApply apply = new AuthorApply();
        apply.setUserId(userId);
        apply.setPenName(dto.getPenName());
        apply.setReason(dto.getReason());
        apply.setStatus(0);
        apply.setRealName(dto.getRealName());
        apply.setIdCard(dto.getIdCard());
        apply.setIdCardFront(dto.getIdCardFront());
        apply.setIdCardBack(dto.getIdCardBack());
        apply.setQualificationDocs(dto.getQualificationDocs());
        apply.setWritingSample(dto.getWritingSample());
        apply.setCategory(dto.getCategory());
        apply.setIdentityVerified(0);
        apply.setCreateTime(LocalDateTime.now());
        apply.setUpdateTime(LocalDateTime.now());
        authorApplyMapper.insert(apply);

        if (notificationService != null) {
            LambdaQueryWrapper<User> adminWrapper = new LambdaQueryWrapper<>();
            adminWrapper.eq(User::getRole, RoleEnum.ADMIN.getValue());
            List<User> admins = userMapper.selectList(adminWrapper);
            for (User admin : admins) {
                try {
                    notificationService.sendNotification(
                            admin.getId(), "AUTHOR_APPLY", "新作者入驻申请",
                            "用户 " + user.getUsername() + " 提交了作者入驻申请，笔名: " + dto.getPenName(),
                            apply.getId(), "AUTHOR_APPLY"
                    );
                } catch (Exception e) {
                    logger.error("发送作者申请通知失败", e);
                }
            }
        }

        logger.info("作者增强申请提交 - userId={}, penName={}", userId, dto.getPenName());
    }

    @Override
    @Transactional
    public boolean verifyIdentity(Long applyId, boolean verified, String comment, Long adminId) {
        AuthorApply apply = authorApplyMapper.selectById(applyId);
        if (apply == null) throw new BizException(400, "申请不存在");

        apply.setIdentityVerified(verified ? 1 : 2);
        apply.setUpdateTime(LocalDateTime.now());
        authorApplyMapper.updateById(apply);

        if (notificationService != null) {
            String msg = verified
                    ? "您的身份验证已通过"
                    : "您的身份验证未通过" + (comment != null ? "，原因: " + comment : "");
            try {
                notificationService.sendNotification(
                        apply.getUserId(), "AUTHOR_APPLY", "身份验证结果通知", msg,
                        applyId, "AUTHOR_APPLY"
                );
            } catch (Exception e) {
                logger.error("发送身份验证通知失败", e);
            }
        }

        logger.info("身份验证 - applyId={}, verified={}, adminId={}", applyId, verified, adminId);
        return true;
    }

    @Override
    @Transactional
    public boolean evaluateWriting(Long applyId, WritingEvaluationDTO dto, Long adminId) {
        AuthorApply apply = authorApplyMapper.selectById(applyId);
        if (apply == null) throw new BizException(400, "申请不存在");

        apply.setWritingScore(dto.getWritingScore());
        apply.setWritingComment(dto.getWritingComment());
        apply.setUpdateTime(LocalDateTime.now());
        authorApplyMapper.updateById(apply);

        if (notificationService != null) {
            String msg = "您的创作能力评估已完成，评分: " + dto.getWritingScore() + "分"
                    + (dto.getWritingComment() != null ? "，评语: " + dto.getWritingComment() : "");
            try {
                notificationService.sendNotification(
                        apply.getUserId(), "AUTHOR_APPLY", "创作能力评估结果", msg,
                        applyId, "AUTHOR_APPLY"
                );
            } catch (Exception e) {
                logger.error("发送创作评估通知失败", e);
            }
        }

        logger.info("创作能力评估 - applyId={}, score={}, adminId={}", applyId, dto.getWritingScore(), adminId);
        return true;
    }

    @Override
    public AuthorPerformanceVO getAuthorPerformance(Long authorId) {
        User author = userMapper.selectById(authorId);
        if (author == null || !"AUTHOR".equals(author.getRole())) {
            throw new BizException(400, "作者不存在");
        }

        LambdaQueryWrapper<Novel> novelWrapper = new LambdaQueryWrapper<>();
        novelWrapper.eq(Novel::getAuthorId, authorId);
        List<Novel> novels = novelMapper.selectList(novelWrapper);

        int totalNovels = novels.size();
        int publishedNovels = (int) novels.stream().filter(n -> n.getStatus() == StatusEnum.NOVEL_ONLINE).count();

        long totalWords = 0;
        long totalReadCount = 0;
        int totalFavorites = 0;
        BigDecimal totalIncome = BigDecimal.ZERO;
        int totalComments = 0;

        for (Novel novel : novels) {
            totalReadCount += novel.getReadCount() != null ? novel.getReadCount() : 0;
            totalFavorites += novel.getCollectCount() != null ? novel.getCollectCount() : 0;

            LambdaQueryWrapper<Chapter> chWrapper = new LambdaQueryWrapper<>();
            chWrapper.eq(Chapter::getNovelId, novel.getId());
            List<Chapter> chapters = chapterMapper.selectList(chWrapper);
            totalWords += chapters.stream()
                    .mapToLong(c -> c.getContent() != null ? (long) c.getContent().length() : 0L)
                    .sum();

            LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
            purchaseWrapper.eq(Purchase::getNovelId, novel.getId());
            List<Purchase> purchases = purchaseMapper.selectList(purchaseWrapper);
            for (Purchase p : purchases) {
                totalIncome = totalIncome.add(p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO);
            }

            LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
            commentWrapper.eq(Comment::getNovelId, novel.getId());
            totalComments += Math.toIntExact(commentMapper.selectCount(commentWrapper));
        }

        String performanceLevel;
        if (totalReadCount >= 1000000 && publishedNovels >= 5) {
            performanceLevel = "S";
        } else if (totalReadCount >= 500000 && publishedNovels >= 3) {
            performanceLevel = "A";
        } else if (totalReadCount >= 100000 && publishedNovels >= 2) {
            performanceLevel = "B";
        } else if (totalReadCount >= 10000 && publishedNovels >= 1) {
            performanceLevel = "C";
        } else {
            performanceLevel = "D";
        }

        return AuthorPerformanceVO.builder()
                .authorId(authorId)
                .penName(author.getPenName())
                .totalNovels(totalNovels)
                .publishedNovels(publishedNovels)
                .totalChapters(novels.stream().mapToInt(n -> {
                    LambdaQueryWrapper<Chapter> cw = new LambdaQueryWrapper<>();
                    cw.eq(Chapter::getNovelId, n.getId());
                    return Math.toIntExact(chapterMapper.selectCount(cw));
                }).sum())
                .totalWords(totalWords)
                .totalReadCount(totalReadCount)
                .totalIncome(totalIncome)
                .totalFavorites(totalFavorites)
                .totalComments(totalComments)
                .performanceLevel(performanceLevel)
                .build();
    }

    @Override
    public List<AuthorPerformanceVO> getAuthorRanking(String orderBy, int limit) {
        LambdaQueryWrapper<User> authorWrapper = new LambdaQueryWrapper<>();
        authorWrapper.eq(User::getRole, "AUTHOR");
        List<User> authors = userMapper.selectList(authorWrapper);

        List<AuthorPerformanceVO> performances = new ArrayList<>();
        for (User author : authors) {
            try {
                performances.add(getAuthorPerformance(author.getId()));
            } catch (Exception e) {
                logger.warn("获取作者绩效失败 - authorId={}", author.getId(), e);
            }
        }

        Comparator<AuthorPerformanceVO> comparator;
        if ("income".equals(orderBy)) {
            comparator = Comparator.comparing(AuthorPerformanceVO::getTotalIncome).reversed();
        } else if ("words".equals(orderBy)) {
            comparator = Comparator.comparing(AuthorPerformanceVO::getTotalWords).reversed();
        } else if ("favorites".equals(orderBy)) {
            comparator = Comparator.comparing(AuthorPerformanceVO::getTotalFavorites).reversed();
        } else {
            comparator = Comparator.comparing(AuthorPerformanceVO::getTotalReadCount).reversed();
        }

        return performances.stream().sorted(comparator).limit(limit).collect(Collectors.toList());
    }

    @Override
    public AuthorPricingConfigDTO getPricingConfig(Long userId) {
        LambdaQueryWrapper<AuthorPricingConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorPricingConfig::getAuthorId, userId);
        AuthorPricingConfig config = authorPricingConfigMapper.selectOne(wrapper);

        if (config == null) {
            config = new AuthorPricingConfig();
            config.setAuthorId(userId);
            config.setPricePerThousandWords(new BigDecimal("5"));
            config.setMinChapterPrice(10);
            config.setMaxChapterPrice(50);
            config.setMaxBookPrice(500);
            config.setFreeChaptersCount(3);
            config.setVipChaptersEnabled(0);
            config.setCustomPricingEnabled(1);
            config.setStatus(1);
            authorPricingConfigMapper.insert(config);
        }

        return toAuthorPricingConfigDTO(config);
    }

    @Override
    @Transactional
    public void updatePricingConfig(Long userId, AuthorPricingConfigDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        LambdaQueryWrapper<AuthorPricingConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorPricingConfig::getAuthorId, userId);
        AuthorPricingConfig config = authorPricingConfigMapper.selectOne(wrapper);

        if (config == null) {
            config = new AuthorPricingConfig();
            config.setAuthorId(userId);
            config.setCreateTime(LocalDateTime.now());
            authorPricingConfigMapper.insert(config);
        }

        if (dto.getPricePerThousandWords() != null) {
            config.setPricePerThousandWords(dto.getPricePerThousandWords());
        }
        if (dto.getMinChapterPrice() != null) {
            config.setMinChapterPrice(dto.getMinChapterPrice());
        }
        if (dto.getMaxChapterPrice() != null) {
            config.setMaxChapterPrice(dto.getMaxChapterPrice());
        }
        if (dto.getMaxBookPrice() != null) {
            config.setMaxBookPrice(dto.getMaxBookPrice());
        }
        if (dto.getFreeChaptersCount() != null) {
            config.setFreeChaptersCount(dto.getFreeChaptersCount());
        }
        if (dto.getVipChaptersEnabled() != null) {
            config.setVipChaptersEnabled(dto.getVipChaptersEnabled());
        }
        if (dto.getCustomPricingEnabled() != null) {
            config.setCustomPricingEnabled(dto.getCustomPricingEnabled());
        }
        if (dto.getStatus() != null) {
            config.setStatus(dto.getStatus());
        }

        config.setUpdateTime(LocalDateTime.now());
        authorPricingConfigMapper.updateById(config);

        logger.info("作者[{}]更新定价配置成功", userId);
    }

    private AuthorPricingConfigDTO toAuthorPricingConfigDTO(AuthorPricingConfig config) {
        AuthorPricingConfigDTO dto = new AuthorPricingConfigDTO();
        dto.setAuthorId(config.getAuthorId());
        dto.setPricePerThousandWords(config.getPricePerThousandWords());
        dto.setMinChapterPrice(config.getMinChapterPrice());
        dto.setMaxChapterPrice(config.getMaxChapterPrice());
        dto.setMaxBookPrice(config.getMaxBookPrice());
        dto.setFreeChaptersCount(config.getFreeChaptersCount());
        dto.setVipChaptersEnabled(config.getVipChaptersEnabled());
        dto.setCustomPricingEnabled(config.getCustomPricingEnabled());
        dto.setStatus(config.getStatus());
        return dto;
    }

    private BigDecimal calculateChapterPrice(Novel novel, int wordCount) {
        if (pricingService != null) {
            Chapter tempChapter = new Chapter();
            tempChapter.setWordCount(wordCount);
            tempChapter.setNovelId(novel.getId());
            return pricingService.calculateChapterPrice(novel, tempChapter);
        }

        BigDecimal novelPrice = novel.getPrice() != null ? novel.getPrice() : BigDecimal.ZERO;
        if (novelPrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal pricePerThousand = novelPrice.multiply(new BigDecimal("0.1"));
        BigDecimal chapterPrice = pricePerThousand.multiply(new BigDecimal(wordCount))
                .divide(new BigDecimal("1000"), 0, java.math.RoundingMode.HALF_UP);

        if (chapterPrice.compareTo(new BigDecimal("10")) < 0) {
            chapterPrice = new BigDecimal("10");
        }
        if (chapterPrice.compareTo(new BigDecimal("50")) > 0) {
            chapterPrice = new BigDecimal("50");
        }

        return chapterPrice;
    }
}