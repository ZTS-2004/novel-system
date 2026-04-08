package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.service.ReaderService;
import com.novel.vo.NovelVO;
import com.novel.vo.ReadingHistoryVO;
import com.novel.vo.RecentUpdateVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("")
public class ReaderController {

    @Autowired
    private ReaderService readerService;

    @GetMapping("/search")
    public Result<PageResult<NovelVO>> searchNovels(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return Result.success(readerService.searchNovels(keyword, page, size));
    }

    @GetMapping("/novels/hot")
    public Result<List<NovelVO>> getHotNovels(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(readerService.getHotNovels(limit));
    }

    @GetMapping("/novels/new")
    public Result<List<NovelVO>> getNewNovels(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(readerService.getNewNovels(limit));
    }

    @GetMapping("/novels/recent")
    public Result<List<RecentUpdateVO>> getRecentUpdates(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(readerService.getRecentUpdates(limit));
    }

    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        return Result.success(readerService.getCategories());
    }

    @PostMapping("/users/me/favorites/{novelId}")
    public Result<Void> addFavorite(
            @PathVariable Long novelId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        readerService.addFavorite(userId, novelId);
        return Result.created(null);
    }

    @DeleteMapping("/users/me/favorites/{novelId}")
    public Result<Void> removeFavorite(
            @PathVariable Long novelId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        readerService.removeFavorite(userId, novelId);
        return Result.noContent();
    }

    @GetMapping("/users/me/favorites/{novelId}/status")
    public Result<Boolean> checkFavoriteStatus(
            @PathVariable Long novelId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(readerService.checkFavoriteStatus(userId, novelId));
    }

    @GetMapping("/users/me/favorites")
    public Result<PageResult<NovelVO>> getFavorites(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(readerService.getFavorites(userId, page, size));
    }

    @PostMapping("/users/me/history")
    public Result<Void> saveReadingHistory(
            @RequestBody Map<String, Object> body,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (body == null || !body.containsKey("novelId") || !body.containsKey("chapterId") || !body.containsKey("chapterOrder")) {
            return com.novel.common.Result.badRequest("缺少必要参数：novelId、chapterId、chapterOrder");
        }
        Long novelId = Long.valueOf(body.get("novelId").toString());
        Long chapterId = Long.valueOf(body.get("chapterId").toString());
        Integer chapterOrder = Integer.valueOf(body.get("chapterOrder").toString());
        Integer progress = body.containsKey("progress") ?
                Integer.valueOf(body.get("progress").toString()) : 0;
        readerService.saveReadingHistory(userId, novelId, chapterId, chapterOrder, progress);
        return Result.created(null);
    }

    @GetMapping("/users/me/history")
    public Result<PageResult<ReadingHistoryVO>> getReadingHistory(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(readerService.getReadingHistory(userId, page, size));
    }

    @GetMapping("/users/me/history/{novelId}")
    public Result<ReadingHistoryVO> getReadingProgress(
            @PathVariable Long novelId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(readerService.getReadingProgress(userId, novelId));
    }

    @GetMapping("/users/me/recommendations")
    public Result<List<NovelVO>> getRecommendedNovels(
            HttpServletRequest request,
            @RequestParam(defaultValue = "10") Integer limit) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(readerService.getRecommendedNovels(userId, limit));
    }

    @GetMapping("/users/me/stats")
    public Result<Map<String, Object>> getReadingStats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(readerService.getReadingStats(userId));
    }
}
