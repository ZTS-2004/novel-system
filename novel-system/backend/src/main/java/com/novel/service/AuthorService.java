package com.novel.service;

import com.novel.common.PageResult;
import com.novel.dto.AuthorApplyEnhancedDTO;
import com.novel.dto.AuthorPricingConfigDTO;
import com.novel.dto.WritingEvaluationDTO;
import com.novel.vo.AuthorApplyVO;
import com.novel.vo.AuthorPerformanceVO;
import com.novel.vo.NovelVO;
import com.novel.vo.StatsVO;
import com.novel.vo.ChapterVO;
import com.novel.dto.CreateNovelDTO;
import com.novel.dto.UpdateNovelDTO;
import com.novel.dto.CreateChapterDTO;
import com.novel.dto.UpdateChapterDTO;
import java.util.List;

public interface AuthorService {
    void applyAuthor(Long userId, String penName, String reason);
    
    AuthorApplyVO getApplyStatus(Long userId);
    
    void updatePenName(Long userId, String penName);
    
    NovelVO createNovel(Long userId, CreateNovelDTO dto);
    
    NovelVO updateNovel(Long userId, Long novelId, UpdateNovelDTO dto);
    
    void deleteNovel(Long userId, Long novelId);
    
    NovelVO getNovelDetail(Long userId, Long novelId);
    
    PageResult<NovelVO> getMyNovels(Long userId, Integer page, Integer size, Integer status);
    
    ChapterVO createChapter(Long userId, CreateChapterDTO dto);
    
    ChapterVO updateChapter(Long userId, Long chapterId, UpdateChapterDTO dto);
    
    void deleteChapter(Long userId, Long chapterId);
    
    ChapterVO getChapterDetail(Long userId, Long chapterId);
    
    List<ChapterVO> getMyChapters(Long userId, Long novelId);
    
    void updateChapterOrder(Long userId, Long novelId, List<Long> chapterIds);
    
    StatsVO getStats(Long userId);
    
    void shelveNovel(Long userId, Long novelId);
    
    void unshelveNovel(Long userId, Long novelId);

    void applyAuthorEnhanced(Long userId, AuthorApplyEnhancedDTO dto);
    boolean verifyIdentity(Long applyId, boolean verified, String comment, Long adminId);
    boolean evaluateWriting(Long applyId, WritingEvaluationDTO dto, Long adminId);
    AuthorPerformanceVO getAuthorPerformance(Long authorId);
    List<AuthorPerformanceVO> getAuthorRanking(String orderBy, int limit);

    AuthorPricingConfigDTO getPricingConfig(Long userId);

    void updatePricingConfig(Long userId, AuthorPricingConfigDTO dto);
}