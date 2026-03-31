package com.novel.service;

import com.novel.common.PageResult;
import com.novel.entity.News;

import java.util.List;

public interface NewsService {
    PageResult<News> getNewsList(Integer page, Integer size, String category, Integer status, Integer isCarousel, String keyword);
    News getNewsById(Long id);
    void createNews(News news);
    void updateNews(News news);
    void deleteNews(Long id);
    void updateStatus(Long id, Integer status);
    void updateCarousel(Long id, Integer isCarousel);
    PageResult<News> getCarouselNews(Integer page, Integer size);
    void incrementViewCount(Long id);
    void batchDelete(List<Long> ids);
    void batchUpdateStatus(List<Long> ids, Integer status);
    void batchUpdateCarousel(List<Long> ids, Integer isCarousel);
}