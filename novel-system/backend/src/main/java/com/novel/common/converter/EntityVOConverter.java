package com.novel.common.converter;

import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.Review;
import com.novel.entity.User;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.ReviewMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.vo.ChapterVO;
import com.novel.vo.NovelVO;
import com.novel.vo.UserVO;
import com.novel.common.enums.StatusEnum;
import org.springframework.stereotype.Component;

/**
 * 统一的实体到VO的转换器
 * 消除各Service实现类中重复的VO转换逻辑
 */
@Component
public class EntityVOConverter {

    private final ChapterMapper chapterMapper;
    private final ReviewMapper reviewMapper;

    public EntityVOConverter(ChapterMapper chapterMapper, ReviewMapper reviewMapper) {
        this.chapterMapper = chapterMapper;
        this.reviewMapper = reviewMapper;
    }

    /**
     * 将Novel实体转换为NovelVO
     * 自动计算章节数、查询审核拒绝原因
     */
    public NovelVO toNovelVO(Novel novel) {
        if (novel == null) {
            return null;
        }
        String reviewReason = null;
        if (novel.getStatus() != null && novel.getStatus() == StatusEnum.NOVEL_REJECTED) {
            reviewReason = getLatestReviewReason(novel.getId(), "NOVEL");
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
                .readCount(novel.getReadCount() != null ? novel.getReadCount() : 0)
                .wordCount(novel.getWordCount() != null ? novel.getWordCount() : 0)
                .chapterCount(calculateApprovedChapterCount(novel.getId()))
                .collectCount(novel.getCollectCount() != null ? novel.getCollectCount() : 0)
                .createTime(novel.getCreateTime())
                .updateTime(novel.getUpdateTime())
                .reviewReason(reviewReason)
                .build();
    }

    /**
     * 将Chapter实体转换为ChapterVO
     * 自动查询审核拒绝原因
     */
    public ChapterVO toChapterVO(Chapter chapter) {
        if (chapter == null) {
            return null;
        }
        String reviewReason = null;
        if (chapter.getStatus() != null && chapter.getStatus() == StatusEnum.CHAPTER_REJECTED) {
            reviewReason = getLatestReviewReason(chapter.getId(), "CHAPTER");
        }

        return ChapterVO.builder()
                .id(chapter.getId())
                .novelId(chapter.getNovelId())
                .title(chapter.getTitle())
                .chapterOrder(chapter.getChapterOrder())
                .status(chapter.getStatus())
                .price(chapter.getPrice())
                .isFree(chapter.getIsFree() != null && chapter.getIsFree() == 1)
                .isVip(chapter.getIsVip() != null && chapter.getIsVip() == 1)
                .createTime(chapter.getCreateTime())
                .updateTime(chapter.getUpdateTime())
                .reviewReason(reviewReason)
                .build();
    }

    /**
     * 将User实体转换为UserVO
     */
    public UserVO toUserVO(User user) {
        if (user == null) {
            return null;
        }
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getPenName())
                .penName(user.getPenName())
                .avatar(user.getAvatar())
                .email(user.getEmail())
                .gender(user.getGender())
                .role(user.getRole() != null ? user.getRole().toString() : null)
                .status(user.getStatus())
                .balance(user.getBalance())
                .rechargeBalance(user.getRechargeBalance())
                .giftBalance(user.getGiftBalance())
                .createTime(user.getCreateTime())
                .lastLoginTime(user.getLastLoginTime())
                .build();
    }

    /**
     * 计算小说已审核通过的章节数
     */
    private Integer calculateApprovedChapterCount(Long novelId) {
        if (novelId == null) {
            return 0;
        }
        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chapter::getNovelId, novelId);
        wrapper.eq(Chapter::getStatus, StatusEnum.CHAPTER_APPROVED);
        return Math.toIntExact(chapterMapper.selectCount(wrapper));
    }

    /**
     * 获取最新的审核拒绝原因
     */
    private String getLatestReviewReason(Long targetId, String targetType) {
        if (targetId == null || targetType == null) {
            return null;
        }
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getTargetType, targetType);
        wrapper.eq(Review::getTargetId, targetId);
        wrapper.orderByDesc(Review::getCreateTime);
        wrapper.last("LIMIT 1");
        Review review = reviewMapper.selectOne(wrapper);
        return review != null ? review.getReason() : null;
    }
}
