package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Result;
import com.novel.dto.PurchaseDTO;
import com.novel.entity.Purchase;
import com.novel.service.PurchaseService;
import com.novel.vo.NovelVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users/me/purchases")
public class PurchaseController {

    @Autowired
    private PurchaseService purchaseService;

    @PostMapping
    public Result<Void> purchase(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody PurchaseDTO dto) {
        purchaseService.purchase(userId, dto);
        return Result.created(null);
    }

    @GetMapping
    public Result<List<NovelVO>> getPurchasedNovels(@RequestAttribute("userId") Long userId) {
        return Result.success(purchaseService.getPurchasedNovels(userId));
    }

    @GetMapping("/history")
    public Result<Page<Purchase>> getPurchaseHistory(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Purchase> pageResult = purchaseService.getPurchaseHistory(userId, page, size);
        return Result.success(pageResult);
    }

    @GetMapping("/chapters/{novelId}")
    public Result<List<Long>> getPurchasedChapterIds(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long novelId) {
        return Result.success(purchaseService.getPurchasedChapterIds(userId, novelId));
    }
}
