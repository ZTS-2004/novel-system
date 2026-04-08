package com.novel.controller;

import com.novel.common.Result;
import com.novel.entity.Rating;
import com.novel.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/novels/{novelId}/rating")
public class RatingController {

    @Autowired
    private RatingService ratingService;

    @PostMapping
    public Result<Void> rate(
            @PathVariable Long novelId,
            @RequestBody RateRequest request,
            @RequestAttribute("userId") Long userId) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        ratingService.rate(userId, novelId, request.getScore());
        return Result.success(null);
    }

    @GetMapping
    public Result<Integer> getUserRating(
            @PathVariable Long novelId,
            @RequestAttribute(value = "userId", required = false) Long userId) {
        if (userId == null) {
            return Result.success(0);
        }
        Rating rating = ratingService.getUserRating(userId, novelId);
        return Result.success(rating != null ? rating.getScore() : 0);
    }

    public static class RateRequest {
        @jakarta.validation.constraints.NotNull(message = "评分不能为空")
        @jakarta.validation.constraints.Min(value = 1, message = "评分最小为1分")
        @jakarta.validation.constraints.Max(value = 5, message = "评分最大为5分")
        private Integer score;

        public Integer getScore() {
            return score;
        }

        public void setScore(Integer score) {
            this.score = score;
        }
    }
}
