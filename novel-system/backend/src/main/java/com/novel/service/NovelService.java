package com.novel.service;

import com.novel.common.PageResult;
import com.novel.vo.NovelDetailVO;
import com.novel.vo.NovelVO;

public interface NovelService {
    PageResult<NovelVO> getNovelList(Integer page, Integer size, String category, Long userId);
    NovelVO getNovelById(Long id);
    NovelDetailVO getNovelDetail(Long id, Long userId);
}