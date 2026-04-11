package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Constants;
import com.novel.common.PageResult;
import com.novel.common.enums.RoleEnum;
import com.novel.common.enums.StatusEnum;
import com.novel.dto.CreateChapterDTO;
import com.novel.dto.CreateNovelDTO;
import com.novel.dto.UpdateChapterDTO;
import com.novel.dto.UpdateNovelDTO;
import com.novel.entity.*;
import com.novel.exception.BizException;
import com.novel.mapper.*;
import com.novel.service.AuthorService;
import com.novel.service.NotificationService;
import com.novel.vo.AuthorApplyVO;
import com.novel.vo.ChapterVO;
import com.novel.vo.NovelVO;
import com.novel.vo.StatsVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
    
    @Autowired(required = false)
    private NotificationService notificationService;

    @Autowired
    private com.novel.service.NovelService novelService;

    @Override
    @Transactional
    public void applyAuthor(Long userId, String penName, String reason) {
        logger.info("用户[{}]申请成为作者，笔名：{}，申请理由：{}", userId, penName, reason);
        
        if (penName == null || penName.trim().isEmpty()) {
            throw new BizException(400, "笔名不能为空");
        }
        if (penName.length() < 2 || penName.length() > 20) {
            throw new BizException(400, "笔名长度必须在2-20个字符之间");
        }
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }

        if (user.getRole() != null && (RoleEnum.AUTHOR.getValue() == user.getRole() || RoleEnum.ADMIN.getValue() == user.getRole())) {
            logger.warn("用户[{}]已是作者或管理员，无需申请", userId);
            throw new BizException(4003, "您已经是作者或管理员，无需申请");
        }

        LambdaQueryWrapper<AuthorApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorApply::getUserId, userId);
        AuthorApply existApply = authorApplyMapper.selectOne(wrapper);

        if (existApply != null) {
            if (StatusEnum.APPLY_PENDING == existApply.getStatus().intValue()) {
                throw new BizException(4004, "已有待审核的申请");
            }
            if (StatusEnum.APPLY_APPROVED == existApply.getStatus().intValue()) {
                throw new BizException(4003, "您已经是作者");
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
            throw new BizException(404, "用户不存在");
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
            throw new BizException(400, "笔名不能为空");
        }
        if (penName.length() < 2 || penName.length() > 20) {
            throw new BizException(400, "笔名长度必须在2-20个字符之间");
        }
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        
        if (user.getRole() != null && RoleEnum.AUTHOR.getValue() != user.getRole() && RoleEnum.ADMIN.getValue() != user.getRole()) {
            throw new BizException(4009, "只有作者才能修改笔名");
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
            throw new BizException(404, "用户不存在");
        }
        if (user.getRole() != null && RoleEnum.AUTHOR.getValue() != user.getRole() && RoleEnum.ADMIN.getValue() != user.getRole()) {
            throw new BizException(4009, "无权操作，请先申请成为作者");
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
            throw new BizException(4005, "小说不存在");
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(4009, "无权操作他人的小说");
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
            throw new BizException(4005, "小说不存在");
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(4009, "无权操作他人的小说");
        }

        LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
        chapterWrapper.eq(Chapter::getNovelId, novelId);
        chapterMapper.delete(chapterWrapper);

        novelMapper.deleteById(novelId);

        if (novelService instanceof com.novel.service.impl.NovelServiceImpl) {
            ((com.novel.service.impl.NovelServiceImpl) novelService).clearNovelCache(novelId, null);
        }
    }

    @Override
    public NovelVO getNovelDetail(Long userId, Long novelId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(4005, "小说不存在");
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(4009, "无权查看他人的小说");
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
            throw new BizException(4005, "小说不存在");
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(4009, "无权操作他人的小说");
        }

        if (dto.getContent() != null) {
            int wordCount = dto.getContent().replaceAll("<[^>]*>", "").length();
            if (wordCount < 1000) {
                throw new BizException(4007, "章节字数不足1000字，无法发布");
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
            throw new BizException(4006, "章节不存在");
        }

        Novel novel = novelMapper.selectById(chapter.getNovelId());
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if ((novel == null || !novel.getAuthorId().equals(userId)) && !isAdmin) {
            throw new BizException(4009, "无权操作他人的章节");
        }

        chapter.setTitle(dto.getTitle());
        chapter.setContent(dto.getContent());
        if (dto.getChapterOrder() != null) {
            chapter.setChapterOrder(dto.getChapterOrder());
        }
        chapter.setStatus(StatusEnum.CHAPTER_PENDING);
        chapter.setUpdateTime(LocalDateTime.now());
        chapterMapper.updateById(chapter);

        return toChapterVO(chapter);
    }

    @Override
    @Transactional
    public void deleteChapter(Long userId, Long chapterId) {
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BizException(4006, "章节不存在");
        }

        Novel novel = novelMapper.selectById(chapter.getNovelId());
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if ((novel == null || !novel.getAuthorId().equals(userId)) && !isAdmin) {
            throw new BizException(4009, "无权操作他人的章节");
        }

        chapterMapper.deleteById(chapterId);
    }

    @Override
    public ChapterVO getChapterDetail(Long userId, Long chapterId) {
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BizException(4006, "章节不存在");
        }

        Novel novel = novelMapper.selectById(chapter.getNovelId());
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if ((novel == null || !novel.getAuthorId().equals(userId)) && !isAdmin) {
            throw new BizException(4009, "无权查看他人的章节");
        }

        return toChapterVO(chapter);
    }

    @Override
    public List<ChapterVO> getMyChapters(Long userId, Long novelId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(4005, "小说不存在");
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(4009, "无权查看他人的章节");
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
            throw new BizException(4005, "小说不存在");
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(4009, "无权操作他人的小说");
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
            throw new BizException(4005, "小说不存在");
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(4009, "无权操作他人的小说");
        }
        if (novel.getStatus() == StatusEnum.NOVEL_PENDING) {
            throw new BizException(4009, "该作品基础信息未通过审核，无法进行上架操作");
        }
        if (novel.getStatus() == StatusEnum.NOVEL_REJECTED) {
            throw new BizException(4009, "该作品基础信息未通过审核，无法进行上架操作");
        }
        if (novel.getStatus() == StatusEnum.NOVEL_ONLINE) {
            throw new BizException(4009, "该作品已处于上架状态");
        }
        LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
        chapterWrapper.eq(Chapter::getNovelId, novelId);
        long totalCount = chapterMapper.selectCount(chapterWrapper);
        if (totalCount == 0) {
            throw new BizException(4009, "该小说暂无章节内容，无法上架，请先创建并提交章节审核");
        }
        LambdaQueryWrapper<Chapter> approvedWrapper = new LambdaQueryWrapper<>();
        approvedWrapper.eq(Chapter::getNovelId, novelId);
        approvedWrapper.eq(Chapter::getStatus, StatusEnum.CHAPTER_APPROVED);
        long approvedCount = chapterMapper.selectCount(approvedWrapper);
        if (approvedCount == 0) {
            throw new BizException(4009, "该小说暂无已审核通过的章节，无法上架，请等待章节审核完成或重新提交章节内容");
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
            throw new BizException(4005, "小说不存在");
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        if (!novel.getAuthorId().equals(userId) && !isAdmin) {
            throw new BizException(4009, "无权操作他人的小说");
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
                .build();
    }
}