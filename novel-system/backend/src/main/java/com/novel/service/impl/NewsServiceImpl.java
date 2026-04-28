package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Constants;
import com.novel.common.PageResult;
import com.novel.common.enums.StatusEnum;
import com.novel.entity.News;
import com.novel.mapper.NewsMapper;
import com.novel.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NewsServiceImpl implements NewsService {

    @Autowired
    private NewsMapper newsMapper;

    @Override
    public PageResult<News> getNewsList(Integer page, Integer size, String category, Integer status, Integer isCarousel, String keyword) {
        page = page == null ? 1 : page;
        size = size == null ? Constants.PAGE_SIZE : size;

        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(category)) {
            wrapper.eq(News::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(News::getStatus, status);
        }
        if (isCarousel != null) {
            wrapper.eq(News::getIsCarousel, isCarousel);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(News::getTitle, keyword);
        }
        wrapper.orderByDesc(News::getPublishTime);

        Page<News> pageResult = newsMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @Override
    public News getNewsById(Long id) {
        return newsMapper.selectById(id);
    }

    @Override
    public void createNews(News news) {
        if (news.getPublishTime() == null) {
            news.setPublishTime(LocalDateTime.now());
        }
        if (news.getStatus() == null) {
            news.setStatus(StatusEnum.NEWS_PUBLISHED);
        }
        if (news.getViewCount() == null) {
            news.setViewCount(0);
        }
        if (news.getCarouselOrder() == null) {
            news.setCarouselOrder(99);
        }
        if (news.getIsCarousel() == null) {
            news.setIsCarousel(StatusEnum.NO);
        }
        newsMapper.insert(news);
    }

    @Override
    public void updateNews(News news) {
        newsMapper.updateById(news);
    }

    @Override
    public void deleteNews(Long id) {
        newsMapper.deleteById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        News news = new News();
        news.setId(id);
        news.setStatus(status);
        newsMapper.updateById(news);
    }

    @Override
    public void updateCarousel(Long id, Integer isCarousel) {
        News news = new News();
        news.setId(id);
        news.setIsCarousel(isCarousel);
        newsMapper.updateById(news);
    }

    @Override
    public PageResult<News> getCarouselNews(Integer page, Integer size) {
        page = page == null ? 1 : page;
        size = size == null ? 10 : size;

        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(News::getStatus, StatusEnum.NEWS_PUBLISHED);
        wrapper.eq(News::getIsCarousel, StatusEnum.YES);
        wrapper.orderByAsc(News::getCarouselOrder);

        Page<News> pageResult = newsMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @Override
    public void incrementViewCount(Long id) {
        News news = newsMapper.selectById(id);
        if (news != null) {
            news.setViewCount(news.getViewCount() + 1);
            newsMapper.updateById(news);
        }
    }

    @Override
    public void batchDelete(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            newsMapper.deleteBatchIds(ids);
        }
    }

    @Override
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids != null && !ids.isEmpty()) {
            for (Long id : ids) {
                News news = new News();
                news.setId(id);
                news.setStatus(status);
                newsMapper.updateById(news);
            }
        }
    }

    @Override
    public void batchUpdateCarousel(List<Long> ids, Integer isCarousel) {
        if (ids != null && !ids.isEmpty()) {
            for (Long id : ids) {
                News news = new News();
                news.setId(id);
                news.setIsCarousel(isCarousel);
                newsMapper.updateById(news);
            }
        }
    }
}