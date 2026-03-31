package com.novel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.dto.PurchaseDTO;
import com.novel.entity.Purchase;
import com.novel.vo.NovelVO;

import java.util.List;

public interface PurchaseService {
    void purchase(Long userId, PurchaseDTO dto);
    Boolean hasPurchased(Long userId, Long novelId);
    Boolean hasPurchasedChapter(Long userId, Long novelId, Long chapterId);
    Boolean hasPurchasedNovel(Long userId, Long novelId);
    List<NovelVO> getPurchasedNovels(Long userId);
    Page<Purchase> getPurchaseHistory(Long userId, int page, int size);
    List<Long> getPurchasedChapterIds(Long userId, Long novelId);
}