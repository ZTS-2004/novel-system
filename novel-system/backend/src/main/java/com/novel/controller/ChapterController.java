package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.service.ChapterService;
import com.novel.vo.ChapterContentVO;
import com.novel.vo.ChapterVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/novels/{novelId}/chapters")
public class ChapterController {

    @Autowired
    private ChapterService chapterService;

    @GetMapping
    public Result<PageResult<ChapterVO>> getChapterList(
            @PathVariable Long novelId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "50") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(chapterService.getChapterListPaged(novelId, userId, page, size));
    }

    @GetMapping("/{id}")
    public Result<ChapterContentVO> getChapterContent(
            @PathVariable Long novelId,
            @PathVariable Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(chapterService.getChapterContent(id, userId));
    }
}
