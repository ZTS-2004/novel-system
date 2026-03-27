package com.novel.service;

import com.novel.entity.Rating;

public interface RatingService {
    void rate(Long userId, Long novelId, Integer score);
    Rating getUserRating(Long userId, Long novelId);
    void updateNovelRating(Long novelId);
}
