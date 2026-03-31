package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.entity.News;
import com.novel.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/news")
public class NewsAdminController {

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

    @GetMapping("/{id}")
    public Result<News> getNewsById(@PathVariable Long id) {
        return Result.success(newsService.getNewsById(id));
    }

    @PostMapping
    public Result<Void> createNews(@RequestBody News news) {
        newsService.createNews(news);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateNews(@PathVariable Long id, @RequestBody News news) {
        news.setId(id);
        newsService.updateNews(news);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        newsService.updateStatus(id, status);
        return Result.success();
    }

    @PutMapping("/{id}/carousel")
    public Result<Void> updateCarousel(@PathVariable Long id, @RequestParam Integer isCarousel) {
        newsService.updateCarousel(id, isCarousel);
        return Result.success();
    }

    @PostMapping("/batch-delete")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        newsService.batchDelete(ids);
        return Result.success();
    }

    @PostMapping("/batch-status")
    public Result<Void> batchUpdateStatus(@RequestBody List<Long> ids, @RequestParam Integer status) {
        newsService.batchUpdateStatus(ids, status);
        return Result.success();
    }

    @PostMapping("/batch-carousel")
    public Result<Void> batchUpdateCarousel(@RequestBody List<Long> ids, @RequestParam Integer isCarousel) {
        newsService.batchUpdateCarousel(ids, isCarousel);
        return Result.success();
    }
}