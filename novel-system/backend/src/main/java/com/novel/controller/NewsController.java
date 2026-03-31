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

    @GetMapping("/carousel")
    public Result<PageResult<News>> getCarouselNews(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(newsService.getCarouselNews(page, size));
    }

    @GetMapping("/{id}")
    public Result<News> getNewsById(@PathVariable Long id) {
        newsService.incrementViewCount(id);
        return Result.success(newsService.getNewsById(id));
    }
}