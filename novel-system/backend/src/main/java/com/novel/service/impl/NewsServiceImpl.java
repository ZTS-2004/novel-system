package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Constants;
import com.novel.common.PageResult;
import com.novel.common.enums.StatusEnum;
import com.novel.entity.News;
import com.novel.mapper.NewsMapper;
import com.novel.service.NewsService;
import com.novel.utils.IdReorganizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NewsServiceImpl implements NewsService {

    @Autowired
    private NewsMapper newsMapper;

    @Override
    public PageResult<News> getNewsList(Integer page, Integer size, String category, Integer status, Integer isCarousel, String keyword, String sortField, String sortOrder) {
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
        
        if ("id".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(News::getId);
            } else {
                wrapper.orderByDesc(News::getId);
            }
        } else if ("createTime".equals(sortField) || "publishTime".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(News::getPublishTime);
            } else {
                wrapper.orderByDesc(News::getPublishTime);
            }
        } else if ("viewCount".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(News::getViewCount);
            } else {
                wrapper.orderByDesc(News::getViewCount);
            }
        } else {
            wrapper.orderByDesc(News::getPublishTime);
        }

        Page<News> pageResult = newsMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @Override
    public News getNewsById(Long id) {
        return newsMapper.selectById(id);
    }

    @Override
    public News createNews(News news) {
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
        return news;
    }

    @Override
    public News updateNews(Long id, News news) {
        news.setId(id);
        newsMapper.updateById(news);
        return newsMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNews(Long id) {
        // 1. 删除新闻记录
        newsMapper.deleteById(id);
        
        // 2. 执行ID重排，保持ID连续
        IdReorganizer.reorganizeIds(
            newsMapper,
            News.class,
            id
        );
        
        log.info("[删除新闻] 删除完成并执行ID重排 - newsId={}", id);
    }

    @Override
    public void updateNewsStatus(Long id, Integer status) {
        News news = new News();
        news.setId(id);
        news.setStatus(status);
        newsMapper.updateById(news);
    }

    @Override
    public void updateNewsCarousel(Long id, Integer isCarousel) {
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
            List<News> newsList = ids.stream().map(id -> {
                News news = new News();
                news.setId(id);
                news.setStatus(status);
                return news;
            }).collect(Collectors.toList());
            newsMapper.updateBatchById(newsList);
        }
    }

    @Override
    public void batchUpdateCarousel(List<Long> ids, Integer isCarousel) {
        if (ids != null && !ids.isEmpty()) {
            List<News> newsList = ids.stream().map(id -> {
                News news = new News();
                news.setId(id);
                news.setIsCarousel(isCarousel);
                return news;
            }).collect(Collectors.toList());
            newsMapper.updateBatchById(newsList);
        }
    }

    @Override
    public java.util.Map<String, Object> getNewsStats() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();

        LambdaQueryWrapper<News> totalWrapper = new LambdaQueryWrapper<>();
        Long total = newsMapper.selectCount(totalWrapper);
        stats.put("totalNews", total);

        LambdaQueryWrapper<News> publishedWrapper = new LambdaQueryWrapper<>();
        publishedWrapper.eq(News::getStatus, StatusEnum.NEWS_PUBLISHED);
        Long published = newsMapper.selectCount(publishedWrapper);
        stats.put("onlineCount", published);

        LambdaQueryWrapper<News> carouselWrapper = new LambdaQueryWrapper<>();
        carouselWrapper.eq(News::getIsCarousel, StatusEnum.YES);
        Long carousel = newsMapper.selectCount(carouselWrapper);
        stats.put("carouselCount", carousel);

        LambdaQueryWrapper<News> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(News::getCreateTime, LocalDateTime.now().withHour(0).withMinute(0).withSecond(0));
        Long todayNew = newsMapper.selectCount(todayWrapper);
        stats.put("todayNewNews", todayNew);

        return stats;
    }
}