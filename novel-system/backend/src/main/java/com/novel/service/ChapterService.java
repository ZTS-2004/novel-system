package com.novel.service;

import com.novel.common.PageResult;
import com.novel.vo.ChapterContentVO;
import com.novel.vo.ChapterVO;
import java.util.List;

public interface ChapterService {
    List<ChapterVO> getChapterList(Long novelId, Long userId);
    PageResult<ChapterVO> getChapterListPaged(Long novelId, Long userId, int page, int size);
    ChapterContentVO getChapterContent(Long id, Long userId);
}