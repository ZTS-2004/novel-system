package com.novel.service;

import com.novel.common.PageResult;
import com.novel.vo.NovelVO;
import com.novel.vo.ReadingHistoryVO;
import com.novel.vo.RecentUpdateVO;

import java.util.List;
import java.util.Map;

public interface ReaderService {
    
    PageResult<NovelVO> searchNovels(String keyword, Integer page, Integer size);
    
    List<NovelVO> getHotNovels(Integer limit);
    
    List<NovelVO> getNewNovels(Integer limit);
    
    List<String> getCategories();
    
    void addFavorite(Long userId, Long novelId);
    
    void removeFavorite(Long userId, Long novelId);
    
    boolean isFavorite(Long userId, Long novelId);
    
    PageResult<NovelVO> getFavorites(Long userId, Integer page, Integer size);
    
    void saveReadingHistory(Long userId, Long novelId, Long chapterId, Integer chapterOrder, Integer progress);
    
    PageResult<ReadingHistoryVO> getReadingHistory(Long userId, Integer page, Integer size);
    
    ReadingHistoryVO getReadingProgress(Long userId, Long novelId);
    
    List<RecentUpdateVO> getRecentUpdates(Integer limit);
    
    boolean checkFavoriteStatus(Long userId, Long novelId);
    
    List<NovelVO> getRecommendedNovels(Long userId, Integer limit);
    
    Map<String, Object> getReadingStats(Long userId);
}
