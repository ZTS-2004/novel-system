package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.Notification;
import com.novel.entity.Subscription;
import com.novel.exception.BizException;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NotificationMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.SubscriptionMapper;
import com.novel.service.SubscriptionService;
import com.novel.vo.SubscriptionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    @Autowired
    private SubscriptionMapper subscriptionMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    @Transactional
    public Map<String, Object> subscribe(Long userId, Long novelId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null || novel.getStatus() != 1) {
            throw new BizException(4005, "小说不存在");
        }

        LambdaQueryWrapper<Subscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Subscription::getUserId, userId)
                .eq(Subscription::getNovelId, novelId);
        if (subscriptionMapper.selectCount(wrapper) > 0) {
            throw new BizException(5006, "已订阅该小说");
        }

        Subscription sub = new Subscription();
        sub.setUserId(userId);
        sub.setNovelId(novelId);
        sub.setCreateTime(LocalDateTime.now());
        subscriptionMapper.insert(sub);

        Map<String, Object> result = new HashMap<>();
        result.put("subscribed", true);
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> unsubscribe(Long userId, Long novelId) {
        LambdaQueryWrapper<Subscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Subscription::getUserId, userId)
                .eq(Subscription::getNovelId, novelId);
        subscriptionMapper.delete(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("subscribed", false);
        return result;
    }

    @Override
    public Map<String, Object> getStatus(Long userId, Long novelId) {
        LambdaQueryWrapper<Subscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Subscription::getUserId, userId)
                .eq(Subscription::getNovelId, novelId);
        boolean subscribed = subscriptionMapper.selectCount(wrapper) > 0;

        LambdaQueryWrapper<Subscription> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(Subscription::getNovelId, novelId);
        long count = subscriptionMapper.selectCount(countWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("subscribed", subscribed);
        result.put("subscribeCount", count);
        return result;
    }

    @Override
    public PageResult<SubscriptionVO> getUserSubscriptions(Long userId, Integer page, Integer size) {
        page = page == null ? 1 : page;
        size = size == null ? 20 : size;

        LambdaQueryWrapper<Subscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Subscription::getUserId, userId)
                .orderByDesc(Subscription::getCreateTime);

        Page<Subscription> subPage = subscriptionMapper.selectPage(new Page<>(page, size), wrapper);

        List<SubscriptionVO> vos = subPage.getRecords().stream().map(sub -> {
            Novel novel = novelMapper.selectById(sub.getNovelId());
            if (novel == null) return null;

            // 获取最新章节
            LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
            chapterWrapper.eq(Chapter::getNovelId, novel.getId())
                    .eq(Chapter::getStatus, 1)
                    .orderByDesc(Chapter::getChapterOrder)
                    .last("LIMIT 1");
            Chapter latestChapter = chapterMapper.selectOne(chapterWrapper);

            return SubscriptionVO.builder()
                    .id(sub.getId())
                    .novelId(novel.getId())
                    .novelTitle(novel.getTitle())
                    .novelCover(novel.getCover())
                    .authorName(novel.getAuthorName())
                    .latestChapter(latestChapter != null ? latestChapter.getTitle() : null)
                    .subscribeTime(sub.getCreateTime())
                    .build();
        }).filter(v -> v != null).collect(Collectors.toList());

        return PageResult.of(vos, subPage.getTotal(), page, size);
    }

    @Override
    public void notifySubscribers(Long novelId, Long chapterId, String chapterTitle) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) return;

        LambdaQueryWrapper<Subscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Subscription::getNovelId, novelId);
        List<Subscription> subs = subscriptionMapper.selectList(wrapper);

        for (Subscription sub : subs) {
            Notification notification = new Notification();
            notification.setUserId(sub.getUserId());
            notification.setType("CHAPTER_UPDATE");
            notification.setTitle(novel.getTitle() + " 更新了");
            notification.setContent("《" + novel.getTitle() + "》发布新章节：" + chapterTitle);
            notification.setRelatedId(chapterId);
            notification.setRelatedType("CHAPTER");
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
            notificationMapper.insert(notification);
        }
    }
}
