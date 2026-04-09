package com.novel.controller;

import com.novel.common.Result;
import com.novel.service.PricingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pricing")
public class PricingController {

    @Autowired
    private PricingService pricingService;

    @GetMapping("/purchase-info")
    public Result<Map<String, Object>> getPurchaseInfo(
            @RequestAttribute("userId") Long userId,
            @RequestParam Long novelId,
            @RequestParam(required = false) Long chapterId) {
        Map<String, Object> info = pricingService.getPurchaseInfo(userId, novelId, chapterId);
        return Result.success(info);
    }

    @GetMapping("/chapter-price")
    public Result<BigDecimal> getChapterPrice(
            @RequestParam Long novelId,
            @RequestParam Long chapterId) {
        com.novel.entity.Novel novel = new com.novel.entity.Novel();
        novel.setId(novelId);
        com.novel.entity.Chapter chapter = new com.novel.entity.Chapter();
        chapter.setId(chapterId);
        BigDecimal price = pricingService.calculateChapterPrice(novel, chapter);
        return Result.success(price);
    }

    @GetMapping("/whole-book-price")
    public Result<Map<String, Object>> getWholeBookPrice(
            @RequestAttribute("userId") Long userId,
            @RequestParam Long novelId) {
        Map<String, Object> priceInfo = new java.util.HashMap<>();
        
        com.novel.entity.Novel novel = new com.novel.entity.Novel();
        novel.setId(novelId);
        
        BigDecimal originalPrice = pricingService.calculateWholeBookPrice(novel);
        BigDecimal discountPrice = pricingService.calculateWholeBookDiscountPrice(novel, userId);
        BigDecimal upgradePrice = pricingService.getUpgradePrice(userId, novelId);
        
        priceInfo.put("originalPrice", originalPrice);
        priceInfo.put("discountPrice", discountPrice);
        priceInfo.put("upgradePrice", upgradePrice);
        
        return Result.success(priceInfo);
    }

    @GetMapping("/chapter-preview")
    public Result<String> getChapterPreview(@RequestParam Long chapterId) {
        com.novel.entity.Chapter chapter = new com.novel.entity.Chapter();
        chapter.setId(chapterId);
        String preview = pricingService.getChapterPreviewContent(chapter, 500);
        return Result.success(preview);
    }

    @GetMapping("/recharge-packages")
    public Result<List<Map<String, Object>>> getRechargePackages(
            @RequestParam(required = false) BigDecimal targetAmount) {
        List<Map<String, Object>> packages = pricingService.getRecommendedRechargePackages(targetAmount);
        return Result.success(packages);
    }
}
