package com.novel.service;

import com.novel.vo.ChapterContentVO;
import com.novel.vo.ChapterVO;
import java.util.List;

public interface ChapterService {
    List<ChapterVO> getChapterList(Long novelId);
    ChapterContentVO getChapterContent(Long id, Long userId);
}