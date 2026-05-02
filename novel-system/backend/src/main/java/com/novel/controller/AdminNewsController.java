package com.novel.controller;

import com.novel.annotation.RequireAdmin;
import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.entity.News;
import com.novel.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理员-新闻公告管理控制器
 */
@RequireAdmin
@RestController
@RequestMapping("/admin/news")
@Validated
public class AdminNewsController {

    @Autowired
    private NewsService newsService;

    /**
     * 分页查询新闻列表
     */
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

    /**
     * 创建新闻
     */
    @PostMapping
    public Result<News> createNews(@RequestBody News news) {
        return Result.created(newsService.createNews(news));
    }

    /**
     * 更新新闻
     */
    @PutMapping("/{id}")
    public Result<News> updateNews(@PathVariable Long id, @RequestBody News news) {
        return Result.success(newsService.updateNews(id, news));
    }

    /**
     * 更新新闻状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateNewsStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null) {
            return Result.badRequest("状态参数不能为空");
        }
        newsService.updateNewsStatus(id, status);
        return Result.success(null);
    }

    /**
     * 更新新闻轮播设置
     */
    @PutMapping("/{id}/carousel")
    public Result<Void> updateNewsCarousel(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer isCarousel = body.get("isCarousel");
        if (isCarousel == null) {
            return Result.badRequest("轮播参数不能为空");
        }
        newsService.updateNewsCarousel(id, isCarousel);
        return Result.success(null);
    }

    /**
     * 删除新闻
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return Result.noContent();
    }

    /**
     * 获取新闻统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getNewsStats() {
        return Result.success(newsService.getNewsStats());
    }

    /**
     * 批量更新新闻状态
     */
    @PostMapping("/batch-status")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> batchUpdateStatus(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) body.get("ids");
        Integer status = (Integer) body.get("status");
        if (ids == null || ids.isEmpty()) {
            return Result.badRequest("请选择要操作的新闻");
        }
        if (status == null) {
            return Result.badRequest("状态参数不能为空");
        }
        newsService.batchUpdateStatus(ids, status);
        return Result.success(null);
    }

    /**
     * 批量更新新闻轮播设置
     */
    @PostMapping("/batch-carousel")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> batchUpdateCarousel(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) body.get("ids");
        Integer isCarousel = (Integer) body.get("isCarousel");
        if (ids == null || ids.isEmpty()) {
            return Result.badRequest("请选择要操作的新闻");
        }
        if (isCarousel == null) {
            return Result.badRequest("轮播参数不能为空");
        }
        newsService.batchUpdateCarousel(ids, isCarousel);
        return Result.success(null);
    }

    /**
     * 批量删除新闻
     */
    @PostMapping("/batch-delete")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> batchDelete(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) body.get("ids");
        if (ids == null || ids.isEmpty()) {
            return Result.badRequest("请选择要删除的新闻");
        }
        newsService.batchDelete(ids);
        return Result.noContent();
    }
}
