package com.novel.service;

import com.novel.common.PageResult;
import com.novel.entity.News;

public interface NewsService {
    PageResult<News> getNewsList(Integer page, Integer size, String category, Integer status);
    News getNewsById(Long id);
    void createNews(News news);
    void updateNews(News news);
    void deleteNews(Long id);
    void updateStatus(Long id, Integer status);
    PageResult<News> getCarouselNews(Integer page, Integer size);
    void incrementViewCount(Long id);
}