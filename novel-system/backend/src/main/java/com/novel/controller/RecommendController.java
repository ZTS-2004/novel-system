package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.service.RecommendService;
import com.novel.vo.NovelVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class RecommendController {

    @Autowired
    private RecommendService recommendService;

    @GetMapping("/users/me/recommendations")
    public Result<PageResult<NovelVO>> getRecommendations(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(recommendService.getRecommendations(userId, page, size));
    }

    @GetMapping("/novels/{novelId}/similar")
    public Result<List<NovelVO>> getSimilarNovels(
            @PathVariable Long novelId,
            @RequestParam(defaultValue = "5") Integer limit) {
        return Result.success(recommendService.getSimilarNovels(novelId, limit));
    }

    @GetMapping("/recommendations/hot")
    public Result<List<NovelVO>> getHotRecommendations(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(recommendService.getHotRecommendations(limit));
    }

    @GetMapping("/recommend/home")
    public Result<List<NovelVO>> getHomeRecommendations(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(recommendService.getHotRecommendations(limit));
    }
}