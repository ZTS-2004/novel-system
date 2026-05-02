package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.StatusEnum;
import com.novel.entity.*;
import com.novel.exception.BizException;
import com.novel.mapper.*;
import com.novel.service.ReaderService;
import com.novel.utils.RedisCacheUtil;
import com.novel.utils.XssUtil;
import com.novel.vo.NovelVO;
import com.novel.vo.ReadingHistoryVO;
import com.novel.vo.RecentUpdateVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ReaderServiceImpl implements ReaderService {

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ReadingHistoryMapper readingHistoryMapper;

    @Autowired
    private RedisCacheUtil redisCacheUtil;

    private static final int CACHE_MINUTES = 10;

    @Override
    public PageResult<NovelVO> searchNovels(String keyword, Integer page, Integer size) {
        page = page == null ? 1 : page;
        size = size == null ? 20 : size;

        if (keyword == null || keyword.trim().isEmpty()) {
            return new PageResult<>(Collections.emptyList(), 0L, page, size);
        }

        if (keyword.trim().length() < 2) {
            throw new BizException(ErrorCode.SEARCH_KEYWORD_TOO_SHORT);
        }

        Page<Novel> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            String escapedKeyword = escapeLikeSpecialChars(keyword);
            wrapper.and(w -> w
                    .like(Novel::getTitle, escapedKeyword)
                    .or()
                    .like(Novel::getAuthorName, escapedKeyword)
                    .or()
                    .like(Novel::getIntro, escapedKeyword)
                    .or()
                    .like(Novel::getCategory, escapedKeyword)
            );
        }

        wrapper.eq(Novel::getStatus, StatusEnum.NOVEL_ONLINE);
        wrapper.orderByDesc(Novel::getReadCount, Novel::getCreateTime);

        Page<Novel> novelPage = novelMapper.selectPage(pageParam, wrapper);

        List<NovelVO> records = novelPage.getRecords().stream()
                .map(novel -> {
                    NovelVO vo = toNovelVO(novel);
                    if (vo != null && keyword != null && !keyword.isEmpty()) {
                        vo.setRelevance(calculateRelevance(novel, keyword));
                    }
                    return vo;
                })
                .sorted((a, b) -> {
                    if (keyword != null && !keyword.isEmpty() && a != null && b != null) {
                        return Integer.compare(b.getRelevance(), a.getRelevance());
                    }
                    return 0;
                })
                .collect(Collectors.toList());

        return new PageResult<>(records, novelPage.getTotal(), page, size);
    }

    private int calculateRelevance(Novel novel, String keyword) {
        int score = 0;
        String lowerKeyword = keyword.toLowerCase();

        if (novel.getTitle() != null) {
            String title = novel.getTitle().toLowerCase();
            if (title.equals(lowerKeyword)) {
                score += 100;
            } else if (title.startsWith(lowerKeyword)) {
                score += 50;
            } else if (title.contains(lowerKeyword)) {
                score += 25;
            }
        }

        if (novel.getAuthorName() != null && novel.getAuthorName().toLowerCase().contains(lowerKeyword)) {
            score += 20;
        }

        if (novel.getCategory() != null && novel.getCategory().toLowerCase().contains(lowerKeyword)) {
            score += 15;
        }

        if (novel.getIntro() != null && novel.getIntro().toLowerCase().contains(lowerKeyword)) {
            score += 10;
        }

        return score;
    }

    @Override
    public List<NovelVO> getHotNovels(Integer limit) {
        limit = limit == null ? 10 : limit;

        String cacheKey = "novel:hot:" + limit;
        List<NovelVO> cached = redisCacheUtil.getCacheList(cacheKey, NovelVO.class);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, StatusEnum.NOVEL_ONLINE);
        wrapper.orderByDesc(Novel::getReadCount);
        wrapper.last("LIMIT " + limit);

        List<NovelVO> result = toNovelVOList(novelMapper.selectList(wrapper));

        redisCacheUtil.setCacheList(cacheKey, result, CACHE_MINUTES);
        return result;
    }

    @Override
    public List<NovelVO> getNewNovels(Integer limit) {
        limit = limit == null ? 10 : limit;

        String cacheKey = "novel:new:" + limit;
        List<NovelVO> cached = redisCacheUtil.getCacheList(cacheKey, NovelVO.class);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, StatusEnum.NOVEL_ONLINE);
        wrapper.orderByDesc(Novel::getCreateTime);
        wrapper.last("LIMIT " + limit);

        List<NovelVO> result = toNovelVOList(novelMapper.selectList(wrapper));

        redisCacheUtil.setCacheList(cacheKey, result, CACHE_MINUTES);
        return result;
    }

    @Override
    public List<String> getCategories() {
        String cacheKey = "novel:categories";
        List<String> cached = redisCacheUtil.get(cacheKey, new com.fasterxml.jackson.core.type.TypeReference<List<String>>() {});
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Novel::getCategory);
        wrapper.eq(Novel::getStatus, StatusEnum.NOVEL_ONLINE);
        wrapper.groupBy(Novel::getCategory);

        List<String> result = novelMapper.selectList(wrapper).stream()
                .map(Novel::getCategory)
                .collect(Collectors.toList());

        if (result != null && !result.isEmpty()) {
            redisCacheUtil.set(cacheKey, result, 60, java.util.concurrent.TimeUnit.MINUTES);
        }
        return result;
    }

    @Override
    @Transactional
    public void addFavorite(Long userId, Long novelId) {
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }

        if (novel.getStatus() != StatusEnum.NOVEL_ONLINE) {
            throw new BizException(ErrorCode.NOVEL_OFFLINE);
        }

        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getNovelId, novelId);
        if (favoriteMapper.selectCount(wrapper) > 0) {
            throw new BizException(ErrorCode.FAVORITE_EXISTS);
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setNovelId(novelId);
        favorite.setCreateTime(LocalDateTime.now());
        favoriteMapper.insert(favorite);
    }

    @Override
    @Transactional
    public void removeFavorite(Long userId, Long novelId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getNovelId, novelId);
        favoriteMapper.delete(wrapper);
    }

    @Override
    public boolean isFavorite(Long userId, Long novelId) {
        if (userId == null) {
            return false;
        }
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getNovelId, novelId);
        return favoriteMapper.selectCount(wrapper) > 0;
    }

    @Override
    public PageResult<NovelVO> getFavorites(Long userId, Integer page, Integer size) {
        page = page == null ? 1 : page;
        size = size == null ? 20 : size;

        Page<Favorite> favPage = new Page<>(page, size);
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.orderByDesc(Favorite::getCreateTime);

        Page<Favorite> favResult = favoriteMapper.selectPage(favPage, wrapper);

        if (favResult.getRecords().isEmpty()) {
            return new PageResult<>(Collections.emptyList(), 0L, page, size);
        }

        Set<Long> novelIds = favResult.getRecords().stream()
                .map(Favorite::getNovelId)
                .collect(Collectors.toSet());
        Map<Long, Novel> novelMap = new HashMap<>();
        if (!novelIds.isEmpty()) {
            novelMapper.selectBatchIds(novelIds).forEach(n -> novelMap.put(n.getId(), n));
        }

        List<NovelVO> records = favResult.getRecords().stream()
                .map(fav -> {
                    Novel novel = novelMap.get(fav.getNovelId());
                    if (novel == null || novel.getStatus() != StatusEnum.NOVEL_ONLINE) {
                        return null;
                    }
                    return toNovelVO(novel);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return new PageResult<>(records, favResult.getTotal(), page, size);
    }

    @Override
    @Transactional
    public void saveReadingHistory(Long userId, Long novelId, Long chapterId, Integer chapterOrder, Integer progress) {
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BizException(ErrorCode.CHAPTER_NOT_FOUND);
        }
        
        LambdaQueryWrapper<ReadingHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReadingHistory::getUserId, userId);
        wrapper.eq(ReadingHistory::getNovelId, novelId);
        ReadingHistory history = readingHistoryMapper.selectOne(wrapper);
        
        if (history == null) {
            history = new ReadingHistory();
            history.setUserId(userId);
            history.setNovelId(novelId);
            history.setChapterId(chapterId);
            history.setChapterOrder(chapterOrder);
            history.setProgress(progress);
            history.setCreateTime(LocalDateTime.now());
            history.setUpdateTime(LocalDateTime.now());
            readingHistoryMapper.insert(history);
        } else {
            history.setChapterId(chapterId);
            history.setChapterOrder(chapterOrder);
            history.setProgress(progress);
            history.setUpdateTime(LocalDateTime.now());
            readingHistoryMapper.updateById(history);
        }
    }

    @Override
    public PageResult<ReadingHistoryVO> getReadingHistory(Long userId, Integer page, Integer size) {
        page = page == null ? 1 : page;
        size = size == null ? 20 : size;
        
        if (userId == null) {
            return new PageResult<>(new ArrayList<>(), 0, page, size);
        }
        
        Page<ReadingHistory> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ReadingHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReadingHistory::getUserId, userId);
        wrapper.orderByDesc(ReadingHistory::getUpdateTime);
        
        Page<ReadingHistory> historyPage = readingHistoryMapper.selectPage(pageParam, wrapper);

        if (historyPage.getRecords().isEmpty()) {
            return new PageResult<>(new ArrayList<>(), 0L, page, size);
        }

        Set<Long> novelIds = historyPage.getRecords().stream()
                .map(ReadingHistory::getNovelId).collect(Collectors.toSet());
        Set<Long> chapterIds = historyPage.getRecords().stream()
                .map(ReadingHistory::getChapterId)
                .filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, Novel> novelMap = new HashMap<>();
        if (!novelIds.isEmpty()) {
            novelMapper.selectBatchIds(novelIds).forEach(n -> novelMap.put(n.getId(), n));
        }
        Map<Long, Chapter> chapterMap = new HashMap<>();
        if (!chapterIds.isEmpty()) {
            chapterMapper.selectBatchIds(chapterIds).forEach(c -> chapterMap.put(c.getId(), c));
        }

        List<ReadingHistoryVO> records = historyPage.getRecords().stream()
                .map(history -> {
                    Novel novel = novelMap.get(history.getNovelId());
                    Chapter chapter = chapterMap.get(history.getChapterId());
                    if (novel == null || novel.getStatus() != StatusEnum.NOVEL_ONLINE) {
                        return null;
                    }
                    return ReadingHistoryVO.builder()
                            .id(history.getId())
                            .novelId(history.getNovelId())
                            .novelTitle(novel.getTitle())
                            .novelCover(novel.getCover())
                            .authorName(novel.getAuthorName() != null ? novel.getAuthorName() : "")
                            .chapterId(history.getChapterId())
                            .chapterTitle(chapter != null ? chapter.getTitle() : "")
                            .chapterOrder(history.getChapterOrder())
                            .progress(history.getProgress())
                            .updateTime(history.getUpdateTime())
                            .build();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return new PageResult<>(records, historyPage.getTotal(), page, size);
    }

    @Override
    public ReadingHistoryVO getReadingProgress(Long userId, Long novelId) {
        if (userId == null || novelId == null) {
            return null;
        }
        
        LambdaQueryWrapper<ReadingHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReadingHistory::getUserId, userId);
        wrapper.eq(ReadingHistory::getNovelId, novelId);
        ReadingHistory history = readingHistoryMapper.selectOne(wrapper);
        
        if (history == null) {
            return null;
        }
        
        Chapter chapter = chapterMapper.selectById(history.getChapterId());
        Novel novel = novelMapper.selectById(novelId);
        
        return ReadingHistoryVO.builder()
                .id(history.getId())
                .novelId(novelId)
                .novelTitle(novel != null ? novel.getTitle() : "")
                .chapterId(history.getChapterId())
                .chapterTitle(chapter != null ? chapter.getTitle() : "")
                .chapterOrder(history.getChapterOrder())
                .progress(history.getProgress())
                .build();
    }

    @Override
    public List<RecentUpdateVO> getRecentUpdates(Integer limit) {
        limit = limit == null ? 10 : limit;

        String cacheKey = "novel:recentUpdates:" + limit;
        List<RecentUpdateVO> cached = redisCacheUtil.getCacheList(cacheKey, RecentUpdateVO.class);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, StatusEnum.NOVEL_ONLINE);
        wrapper.orderByDesc(Novel::getUpdateTime);
        wrapper.last("LIMIT " + limit);

        List<Novel> novels = novelMapper.selectList(wrapper);

        // 批量查询所有小说的最新章节，避免N+1查询问题
        Set<Long> novelIds = novels.stream()
                .map(Novel::getId)
                .collect(Collectors.toSet());
        
        LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
        chapterWrapper.in(Chapter::getNovelId, novelIds);
        chapterWrapper.eq(Chapter::getStatus, StatusEnum.CHAPTER_APPROVED);
        
        List<Chapter> allLatestChapters = chapterMapper.selectList(chapterWrapper);
        
        // 按小说ID分组，每组取章节号最大的
        Map<Long, Chapter> latestChapterMap = allLatestChapters.stream()
                .collect(Collectors.groupingBy(
                        Chapter::getNovelId,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(Comparator.comparingInt(Chapter::getChapterOrder)),
                                opt -> opt.orElse(null)
                        )
                ));
        // 过滤掉值为null的条目
        latestChapterMap.entrySet().removeIf(entry -> entry.getValue() == null);

        List<RecentUpdateVO> result = novels.stream()
                .map(novel -> {
                    RecentUpdateVO vo = new RecentUpdateVO();
                    vo.setNovelId(novel.getId());
                    vo.setNovelTitle(novel.getTitle());
                    vo.setCategory(novel.getCategory());
                    vo.setAuthorName(novel.getAuthorName());
                    vo.setUpdateTime(novel.getUpdateTime());

                    // 从预查询的Map中获取最新章节
                    Chapter latestChapter = latestChapterMap.get(novel.getId());
                    
                    if (latestChapter != null) {
                        vo.setLatestChapterId(latestChapter.getId());
                        vo.setLatestChapterTitle(latestChapter.getTitle());
                    }

                    return vo;
                })
                .collect(Collectors.toList());

        redisCacheUtil.setCacheList(cacheKey, result, CACHE_MINUTES);
        return result;
    }

    @Override
    public boolean checkFavoriteStatus(Long userId, Long novelId) {
        return isFavorite(userId, novelId);
    }

    @Override
    public List<NovelVO> getRecommendedNovels(Long userId, Integer limit) {
        limit = limit == null ? 10 : limit;
        
        List<Long> purchasedNovelIds = new ArrayList<>();
        if (userId != null) {
            LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
            purchaseWrapper.eq(Purchase::getUserId, userId);
            purchasedNovelIds = purchaseMapper.selectList(purchaseWrapper).stream()
                    .map(Purchase::getNovelId)
                    .collect(Collectors.toList());
        }

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(!purchasedNovelIds.isEmpty(), Novel::getId, purchasedNovelIds);
        wrapper.eq(Novel::getStatus, StatusEnum.NOVEL_ONLINE);
        wrapper.orderByDesc(Novel::getReadCount);
        wrapper.last("LIMIT " + limit);
        
        return toNovelVOList(novelMapper.selectList(wrapper));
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
                .wordCount(novel.getWordCount() != null ? novel.getWordCount() : 0)
                .chapterCount(novel.getChapterCount() != null ? novel.getChapterCount() : 0)
                .collectCount(novel.getCollectCount() != null ? novel.getCollectCount() : 0)
                .createTime(novel.getCreateTime())
                .updateTime(novel.getUpdateTime())
                .build();
    }

    private List<NovelVO> toNovelVOList(List<Novel> novels) {
        if (novels == null || novels.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> novelIds = novels.stream().map(Novel::getId).collect(Collectors.toSet());
        Map<Long, Long> chapterCountMap = batchCountChapters(novelIds);

        return novels.stream().map(novel -> {
            NovelVO vo = toNovelVO(novel);
            if (vo != null) {
                vo.setChapterCount(chapterCountMap.getOrDefault(novel.getId(), 0L).intValue());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    private Map<Long, Long> batchCountChapters(Set<Long> novelIds) {
        if (novelIds == null || novelIds.isEmpty()) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Chapter::getNovelId, novelIds)
               .eq(Chapter::getStatus, 1)
               .select(Chapter::getNovelId);
        List<Chapter> chapters = chapterMapper.selectList(wrapper);
        return chapters.stream().collect(Collectors.groupingBy(Chapter::getNovelId, Collectors.counting()));
    }

    @Override
    public Map<String, Object> getReadingStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        if (userId == null) {
            stats.put("readingDays", 0);
            stats.put("totalReadCount", 0);
            stats.put("purchasedCount", 0);
            stats.put("favoriteCount", 0);
            return stats;
        }
        
        // 阅读天数：通过去重阅读日期计算
        LambdaQueryWrapper<ReadingHistory> historyWrapper = new LambdaQueryWrapper<>();
        historyWrapper.eq(ReadingHistory::getUserId, userId);
        historyWrapper.select(ReadingHistory::getCreateTime);
        List<ReadingHistory> histories = readingHistoryMapper.selectList(historyWrapper);
        
        long readingDays = histories.stream()
                .map(h -> h.getCreateTime().toLocalDate())
                .distinct()
                .count();
        
        // 累计阅读次数
        long totalReadCount = histories.size();
        
        // 已购小说数量
        LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
        purchaseWrapper.eq(Purchase::getUserId, userId);
        long purchasedCount = purchaseMapper.selectCount(purchaseWrapper);
        
        // 收藏数量
        LambdaQueryWrapper<Favorite> favoriteWrapper = new LambdaQueryWrapper<>();
        favoriteWrapper.eq(Favorite::getUserId, userId);
        long favoriteCount = favoriteMapper.selectCount(favoriteWrapper);
        
        stats.put("readingDays", readingDays);
        stats.put("totalReadCount", totalReadCount);
        stats.put("purchasedCount", purchasedCount);
        stats.put("favoriteCount", favoriteCount);
        
        return stats;
    }

    private String escapeLikeSpecialChars(String keyword) {
        if (keyword == null) {
            return null;
        }
        return keyword.replaceAll("\\\\", "\\\\\\\\")
                      .replaceAll("%", "\\\\%")
                      .replaceAll("_", "\\\\_");
    }
}
