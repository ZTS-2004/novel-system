package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.entity.News;
import com.novel.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/news")
public class AdminNewsController {

    @Autowired
    private NewsService newsService;

    @GetMapping
    public Result<PageResult<News>> getNewsList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer isCarousel,
            @RequestParam(required = false) String keyword) {
        return Result.success(newsService.getNewsList(page, size, category, status, isCarousel, keyword));
    }

    @PostMapping
    public Result<News> createNews(@RequestBody News news) {
        return Result.created(newsService.createNews(news));
    }

    @PutMapping("/{id}")
    public Result<News> updateNews(@PathVariable Long id, @RequestBody News news) {
        return Result.success(newsService.updateNews(id, news));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateNewsStatus(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null) {
            return Result.badRequest("状态参数不能为空");
        }
        newsService.updateNewsStatus(id, status);
        return Result.success(null);
    }

    @PutMapping("/{id}/carousel")
    public Result<Void> updateNewsCarousel(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> body) {
        Integer isCarousel = body.get("isCarousel");
        if (isCarousel == null) {
            return Result.badRequest("轮播参数不能为空");
        }
        newsService.updateNewsCarousel(id, isCarousel);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return Result.noContent();
    }

    @GetMapping("/stats")
    public Result<java.util.Map<String, Object>> getNewsStats() {
        return Result.success(newsService.getNewsStats());
    }
}
