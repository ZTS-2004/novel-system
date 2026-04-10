package com.novel.controller;

import com.novel.common.Result;
import com.novel.exception.BizException;
import com.novel.service.PricingAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/pricing-analytics")
public class PricingAnalyticsController {

    @Autowired
    private PricingAnalyticsService pricingAnalyticsService;

    private void checkAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new BizException(403, "无权限访问管理后台");
        }
    }

    @GetMapping("/novel/{novelId}")
    public Result<Map<String, Object>> getNovelStats(
            @PathVariable Long novelId,
            @RequestParam(defaultValue = "30") int days,
            @RequestAttribute("role") String role) {
        checkAdmin(role);
        Map<String, Object> stats = pricingAnalyticsService.getNovelPricingStats(novelId, days);
        return Result.success(stats);
    }

    @GetMapping("/platform")
    public Result<Map<String, Object>> getPlatformStats(
            @RequestParam(defaultValue = "30") int days,
            @RequestAttribute("role") String role) {
        checkAdmin(role);
        Map<String, Object> stats = pricingAnalyticsService.getPlatformPricingStats(days);
        return Result.success(stats);
    }

    @GetMapping("/top-novels")
    public Result<List<Map<String, Object>>> getTopNovels(
            @RequestParam(defaultValue = "30") int days,
            @RequestParam(defaultValue = "10") int limit,
            @RequestAttribute("role") String role) {
        checkAdmin(role);
        List<Map<String, Object>> topNovels = pricingAnalyticsService.getTopSellingNovels(days, limit);
        return Result.success(topNovels);
    }

    @GetMapping("/elasticity/{novelId}")
    public Result<Map<String, Object>> getPriceElasticity(
            @PathVariable Long novelId,
            @RequestAttribute("role") String role) {
        checkAdmin(role);
        Map<String, Object> data = pricingAnalyticsService.getPriceElasticityData(novelId);
        return Result.success(data);
    }

    @GetMapping("/ab-test/status")
    public Result<Map<String, Object>> getABTestStatus(
            @RequestParam String testCode,
            @RequestAttribute("role") String role) {
        checkAdmin(role);
        boolean shouldRun = pricingAnalyticsService.shouldRunABTest(testCode);
        Map<String, Object> status = new java.util.HashMap<>();
        status.put("testCode", testCode);
        status.put("shouldRun", shouldRun);
        return Result.success(status);
    }

    @GetMapping("/ab-test/group")
    public Result<String> getUserTestGroup(
            @RequestParam String testCode,
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("role") String role) {
        checkAdmin(role);
        String group = pricingAnalyticsService.getUserTestGroup(testCode, userId);
        return Result.success(group);
    }

    @GetMapping("/ab-test/results")
    public Result<Map<String, Object>> getABTestResults(
            @RequestParam String testCode,
            @RequestAttribute("role") String role) {
        checkAdmin(role);
        Map<String, Object> results = pricingAnalyticsService.getTestResults(testCode);
        return Result.success(results);
    }
}
