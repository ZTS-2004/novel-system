package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.entity.News;
import com.novel.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/news")
public class NewsController {

    @Autowired
    private NewsService newsService;

    @GetMapping
    public Result<PageResult<News>> getNewsList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer isCarousel,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "id") String sortField,
            @RequestParam(required = false, defaultValue = "desc") String sortOrder) {
        return Result.success(newsService.getNewsList(page, size, category, status, isCarousel, keyword, sortField, sortOrder));
    }

    @GetMapping("/carousel")
    public Result<PageResult<News>> getCarouselNews(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "5") Integer size) {
        return Result.success(newsService.getCarouselNews(page, size));
    }

    @GetMapping("/{id}")
    public Result<News> getNewsDetail(@PathVariable Long id) {
        // 增加浏览量
        newsService.incrementViewCount(id);
        return Result.success(newsService.getNewsById(id));
    }

}