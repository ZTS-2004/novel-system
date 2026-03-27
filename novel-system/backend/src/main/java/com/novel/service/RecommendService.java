package com.novel.service;

import com.novel.common.PageResult;
import com.novel.vo.NovelVO;
import java.util.List;

public interface RecommendService {
    PageResult<NovelVO> getRecommendations(Long userId, Integer page, Integer size);
    List<NovelVO> getSimilarNovels(Long novelId, Integer limit);
    List<NovelVO> getHotRecommendations(Integer limit);
}