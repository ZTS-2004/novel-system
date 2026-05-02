package com.novel.service;

import com.novel.common.PageResult;
import com.novel.entity.News;

import java.util.List;

public interface NewsService {
    PageResult<News> getNewsList(Integer page, Integer size, String category, Integer status, Integer isCarousel, String keyword, String sortField, String sortOrder);
    News getNewsById(Long id);
    News createNews(News news);
    News updateNews(Long id, News news);
    void deleteNews(Long id);
    void updateNewsStatus(Long id, Integer status);
    void updateNewsCarousel(Long id, Integer isCarousel);
    PageResult<News> getCarouselNews(Integer page, Integer size);
    void incrementViewCount(Long id);
    void batchDelete(List<Long> ids);
    void batchUpdateStatus(List<Long> ids, Integer status);
    void batchUpdateCarousel(List<Long> ids, Integer isCarousel);
    java.util.Map<String, Object> getNewsStats();
}