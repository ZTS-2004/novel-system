package com.novel.service;

import com.novel.vo.ContentCheckResultVO;

public interface ContentComplianceService {
    ContentCheckResultVO checkNovelContent(String title, String intro, String category);
    ContentCheckResultVO checkChapterContent(String title, String content);
    ContentCheckResultVO checkUserContent(String content);
}
