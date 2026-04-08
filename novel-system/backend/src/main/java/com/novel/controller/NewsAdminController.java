package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.entity.News;
import com.novel.exception.BizException;
import com.novel.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/news")
public class NewsAdminController {

    @Autowired
    private NewsService newsService;

    private void checkAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new BizException(403, "无权限访问管理后台");
        }
    }

    @GetMapping
    public Result<PageResult<News>> getNewsList(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer isCarousel,
            @RequestParam(required = false) String keyword) {
        checkAdmin(role);
        return Result.success(newsService.getNewsList(page, size, category, status, isCarousel, keyword));
    }

    @GetMapping("/{id}")
    public Result<News> getNewsById(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        return Result.success(newsService.getNewsById(id));
    }

    @PostMapping
    public Result<Void> createNews(
            @RequestAttribute("role") String role,
            @RequestBody News news) {
        checkAdmin(role);
        newsService.createNews(news);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateNews(
            @RequestAttribute("role") String role,
            @PathVariable Long id,
            @RequestBody News news) {
        checkAdmin(role);
        news.setId(id);
        newsService.updateNews(news);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteNews(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        newsService.deleteNews(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @RequestAttribute("role") String role,
            @PathVariable Long id,
            @RequestParam Integer status) {
        checkAdmin(role);
        newsService.updateStatus(id, status);
        return Result.success();
    }

    @PutMapping("/{id}/carousel")
    public Result<Void> updateCarousel(
            @RequestAttribute("role") String role,
            @PathVariable Long id,
            @RequestParam Integer isCarousel) {
        checkAdmin(role);
        newsService.updateCarousel(id, isCarousel);
        return Result.success();
    }

    @PostMapping("/batch-delete")
    public Result<Void> batchDelete(
            @RequestAttribute("role") String role,
            @RequestBody List<Long> ids) {
        checkAdmin(role);
        newsService.batchDelete(ids);
        return Result.success();
    }

    @PostMapping("/batch-status")
    public Result<Void> batchUpdateStatus(
            @RequestAttribute("role") String role,
            @RequestBody List<Long> ids,
            @RequestParam Integer status) {
        checkAdmin(role);
        newsService.batchUpdateStatus(ids, status);
        return Result.success();
    }

    @PostMapping("/batch-carousel")
    public Result<Void> batchUpdateCarousel(
            @RequestAttribute("role") String role,
            @RequestBody List<Long> ids,
            @RequestParam Integer isCarousel) {
        checkAdmin(role);
        newsService.batchUpdateCarousel(ids, isCarousel);
        return Result.success();
    }
}
