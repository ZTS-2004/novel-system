package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.service.SubscriptionService;
import com.novel.vo.SubscriptionVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class SubscriptionController {

    @Autowired
    private SubscriptionService subscriptionService;

    @PostMapping("/novels/{novelId}/subscribe")
    public Result<Map<String, Object>> subscribe(
            @PathVariable Long novelId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            throw new com.novel.exception.BizException(401, "请先登录");
        }
        return Result.success(subscriptionService.subscribe(userId, novelId));
    }

    @DeleteMapping("/novels/{novelId}/subscribe")
    public Result<Map<String, Object>> unsubscribe(
            @PathVariable Long novelId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            throw new com.novel.exception.BizException(401, "请先登录");
        }
        return Result.success(subscriptionService.unsubscribe(userId, novelId));
    }

    @GetMapping("/novels/{novelId}/subscribe/status")
    public Result<Map<String, Object>> getStatus(
            @PathVariable Long novelId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(subscriptionService.getStatus(userId, novelId));
    }

    @GetMapping("/users/me/subscriptions")
    public Result<PageResult<SubscriptionVO>> getUserSubscriptions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(subscriptionService.getUserSubscriptions(userId, page, size));
    }
}
