package com.novel.service;

import com.novel.common.PageResult;
import com.novel.vo.NovelDetailVO;
import com.novel.vo.NovelVO;
import com.novel.vo.ShelveCheckResultVO;

public interface NovelService {
    PageResult<NovelVO> getNovelList(Integer page, Integer size, String category, Long userId);
    NovelVO getNovelById(Long id);
    NovelDetailVO getNovelDetail(Long id, Long userId);
    ShelveCheckResultVO checkShelve(Long novelId);
}