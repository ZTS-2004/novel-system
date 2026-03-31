package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.service.NovelService;
import com.novel.vo.NovelDetailVO;
import com.novel.vo.NovelVO;
import com.novel.vo.ShelveCheckResultVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/novels")
public class NovelController {

    @Autowired
    private NovelService novelService;

    @GetMapping
    public Result<PageResult<NovelVO>> getNovelList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String category,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(novelService.getNovelList(page, size, category, userId));
    }

    @GetMapping("/{id}")
    public Result<NovelDetailVO> getNovelDetail(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(novelService.getNovelDetail(id, userId));
    }

    @GetMapping("/{id}/check-shelve")
    public Result<ShelveCheckResultVO> checkShelve(@PathVariable Long id) {
        return Result.success(novelService.checkShelve(id));
    }
}
