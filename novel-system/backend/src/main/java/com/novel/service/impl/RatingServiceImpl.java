package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.entity.Novel;
import com.novel.entity.Rating;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.RatingMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.NotificationService;
import com.novel.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class RatingServiceImpl implements RatingService {

    @Autowired
    private RatingMapper ratingMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional
    public void rate(Long userId, Long novelId, Integer score) {
        if (score < 1 || score > 5) {
            throw new BizException(400, "评分必须在1-5之间");
        }
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(4005, "小说不存在");
        }
        LambdaQueryWrapper<Rating> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Rating::getUserId, userId)
                .eq(Rating::getNovelId, novelId);
        Rating rating = ratingMapper.selectOne(wrapper);
        if (rating == null) {
            rating = new Rating();
            rating.setUserId(userId);
            rating.setNovelId(novelId);
            rating.setScore(score);
            rating.setCreateTime(LocalDateTime.now());
            rating.setUpdateTime(LocalDateTime.now());
            ratingMapper.insert(rating);
        } else {
            rating.setScore(score);
            rating.setUpdateTime(LocalDateTime.now());
            ratingMapper.updateById(rating);
        }
        updateNovelRating(novelId);

        if (novel.getAuthorId() != null && !novel.getAuthorId().equals(userId)) {
            User rater = userMapper.selectById(userId);
            String raterName = rater != null ? (rater.getPenName() != null ? rater.getPenName() : rater.getUsername()) : "某用户";

            notificationService.sendNotification(
                novel.getAuthorId(),
                "RATING",
                "收到新评分",
                "用户 " + raterName + " 给您的作品《" + novel.getTitle() + "》评了 " + score + " 分",
                novelId,
                "NOVEL"
            );
        }
    }

    @Override
    public Rating getUserRating(Long userId, Long novelId) {
        LambdaQueryWrapper<Rating> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Rating::getUserId, userId)
                .eq(Rating::getNovelId, novelId);
        return ratingMapper.selectOne(wrapper);
    }

    @Override
    public void updateNovelRating(Long novelId) {
        LambdaQueryWrapper<Rating> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Rating::getNovelId, novelId);
        Long count = ratingMapper.selectCount(wrapper);
        if (count > 0) {
            Double avgScore = ratingMapper.selectList(wrapper).stream()
                    .mapToInt(Rating::getScore)
                    .average()
                    .orElse(0.0);
            BigDecimal rating = BigDecimal.valueOf(avgScore).setScale(1, RoundingMode.HALF_UP);
            Novel novel = new Novel();
            novel.setId(novelId);
            novel.setRating(rating);
            novel.setRatingCount(count.intValue());
            novelMapper.updateById(novel);
        }
    }
}
