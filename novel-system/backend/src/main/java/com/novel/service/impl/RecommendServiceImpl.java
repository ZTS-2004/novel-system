package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.entity.*;
import com.novel.mapper.*;
import com.novel.service.RecommendService;
import com.novel.utils.RedisCacheUtil;
import com.novel.vo.NovelVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendServiceImpl implements RecommendService {

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ReadingHistoryMapper readingHistoryMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired
    private SubscriptionMapper subscriptionMapper;

    @Autowired
    private RedisCacheUtil redisCacheUtil;

    private static final String RECOMMEND_CACHE_KEY = "recommend:user:";
    private static final int CACHE_MINUTES = 10;

    @Override
    public PageResult<NovelVO> getRecommendations(Long userId, Integer page, Integer size) {
        page = page == null ? 1 : page;
        size = size == null ? 20 : size;
        size = Math.min(size, 20);

        String cacheKey = RECOMMEND_CACHE_KEY + userId + ":" + page;
        List<NovelVO> cached = redisCacheUtil.getCacheList(cacheKey, NovelVO.class);
        if (cached != null && !cached.isEmpty()) {
            return PageResult.of(cached, cached.size(), page, size);
        }

        List<NovelVO> recommendations;

        if (userId == null) {
            recommendations = getHotRecommendations(20);
        } else {
            recommendations = generatePersonalizedRecommendations(userId);
        }

        if (recommendations.isEmpty()) {
            recommendations = getHotRecommendations(20);
        }

        redisCacheUtil.setCacheList(cacheKey, recommendations, CACHE_MINUTES);

        int start = (page - 1) * size;
        int end = Math.min(start + size, recommendations.size());
        List<NovelVO> pageData = start < recommendations.size()
            ? recommendations.subList(start, end)
            : Collections.emptyList();

        return PageResult.of(pageData, recommendations.size(), page, size);
    }

    private List<NovelVO> generatePersonalizedRecommendations(Long userId) {
        Map<String, Integer> categoryWeight = new HashMap<>();
        Map<Long, Integer> authorWeight = new HashMap<>();

        List<ReadingHistory> histories = readingHistoryMapper.selectList(
            new LambdaQueryWrapper<ReadingHistory>().eq(ReadingHistory::getUserId, userId)
        );
        for (ReadingHistory history : histories) {
            Novel novel = novelMapper.selectById(history.getNovelId());
            if (novel != null && novel.getCategory() != null) {
                categoryWeight.merge(novel.getCategory(), 6, Integer::sum);
                authorWeight.merge(novel.getAuthorId(), 6, Integer::sum);
            }
        }

        List<Favorite> favorites = favoriteMapper.selectList(
            new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId)
        );
        for (Favorite fav : favorites) {
            Novel novel = novelMapper.selectById(fav.getNovelId());
            if (novel != null) {
                if (novel.getCategory() != null) {
                    categoryWeight.merge(novel.getCategory(), 4, Integer::sum);
                }
                authorWeight.merge(novel.getAuthorId(), 4, Integer::sum);
            }
        }

        Set<Long> excludeIds = new HashSet<>();
        excludeIds.addAll(getPurchasedNovelIds(userId));
        excludeIds.addAll(getReadNovelIds(userId));
        excludeIds.addAll(getSubscribedNovelIds(userId));

        if (categoryWeight.isEmpty() && authorWeight.isEmpty()) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, 1)
               .notIn(!excludeIds.isEmpty(), Novel::getId, excludeIds)
               .orderByDesc(Novel::getReadCount);

        List<Novel> candidates = novelMapper.selectList(wrapper);

        List<Novel> categoryMatches = candidates.stream()
            .filter(n -> n.getCategory() != null && categoryWeight.containsKey(n.getCategory()))
            .sorted((a, b) -> {
                int scoreA = calculateScore(a, categoryWeight, authorWeight);
                int scoreB = calculateScore(b, categoryWeight, authorWeight);
                return scoreB - scoreA;
            })
            .limit(10)
            .collect(Collectors.toList());

        List<Novel> authorMatches = candidates.stream()
            .filter(n -> authorWeight.containsKey(n.getAuthorId()))
            .sorted((a, b) -> {
                int scoreA = calculateScore(a, categoryWeight, authorWeight);
                int scoreB = calculateScore(b, categoryWeight, authorWeight);
                return scoreB - scoreA;
            })
            .limit(10)
            .collect(Collectors.toList());

        Set<Novel> resultSet = new LinkedHashSet<>(categoryMatches);
        resultSet.addAll(authorMatches);

        return resultSet.stream()
            .limit(20)
            .map(this::toNovelVO)
            .collect(Collectors.toList());
    }

    private int calculateScore(Novel novel, Map<String, Integer> categoryWeight, Map<Long, Integer> authorWeight) {
        int score = 0;
        if (novel.getCategory() != null && categoryWeight.containsKey(novel.getCategory())) {
            score += categoryWeight.get(novel.getCategory());
        }
        if (authorWeight.containsKey(novel.getAuthorId())) {
            score += authorWeight.get(novel.getAuthorId());
        }
        score += (int) (novel.getReadCount() * 0.01);
        if (novel.getRating() != null) {
            score += novel.getRating().intValue() * 2;
        }
        return score;
    }

    private Set<Long> getPurchasedNovelIds(Long userId) {
        return purchaseMapper.selectList(
            new LambdaQueryWrapper<Purchase>().eq(Purchase::getUserId, userId)
        ).stream().map(Purchase::getNovelId).collect(Collectors.toSet());
    }

    private Set<Long> getReadNovelIds(Long userId) {
        return readingHistoryMapper.selectList(
            new LambdaQueryWrapper<ReadingHistory>().eq(ReadingHistory::getUserId, userId)
        ).stream().map(ReadingHistory::getNovelId).collect(Collectors.toSet());
    }

    private Set<Long> getSubscribedNovelIds(Long userId) {
        return subscriptionMapper.selectList(
            new LambdaQueryWrapper<Subscription>().eq(Subscription::getUserId, userId)
        ).stream().map(Subscription::getNovelId).collect(Collectors.toSet());
    }

    @Override
    public List<NovelVO> getSimilarNovels(Long novelId, Integer limit) {
        limit = limit == null ? 5 : Math.min(limit, 10);

        Novel currentNovel = novelMapper.selectById(novelId);
        if (currentNovel == null) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, 1)
               .eq(Novel::getId, novelId)
               .or()
               .eq(Novel::getStatus, 1)
               .eq(Novel::getCategory, currentNovel.getCategory())
               .ne(Novel::getId, novelId)
               .orderByDesc(Novel::getRating)
               .orderByDesc(Novel::getReadCount)
               .last("LIMIT " + (limit + 1));

        List<Novel> novels = novelMapper.selectList(wrapper);
        return novels.stream()
            .filter(n -> !n.getId().equals(novelId))
            .limit(limit)
            .map(this::toNovelVO)
            .collect(Collectors.toList());
    }

    @Override
    public List<NovelVO> getHotRecommendations(Integer limit) {
        limit = limit == null ? 10 : Math.min(limit, 20);

        String cacheKey = "recommend:hot:" + limit;
        List<NovelVO> cached = redisCacheUtil.getCacheList(cacheKey, NovelVO.class);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, 1)
               .orderByDesc(Novel::getReadCount)
               .orderByDesc(Novel::getRating)
               .last("LIMIT " + limit);

        List<Novel> novels = novelMapper.selectList(wrapper);
        List<NovelVO> result = novels.stream()
            .map(this::toNovelVO)
            .collect(Collectors.toList());

        redisCacheUtil.setCacheList(cacheKey, result, CACHE_MINUTES);
        return result;
    }

    private NovelVO toNovelVO(Novel novel) {
        return NovelVO.builder()
            .id(novel.getId())
            .title(novel.getTitle())
            .authorName(novel.getAuthorName())
            .authorId(novel.getAuthorId())
            .intro(novel.getIntro())
            .cover(novel.getCover())
            .category(novel.getCategory())
            .price(novel.getPrice())
            .status(novel.getStatus())
            .readCount(novel.getReadCount())
            .build();
    }
}