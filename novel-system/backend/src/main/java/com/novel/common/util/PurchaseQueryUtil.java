package com.novel.common.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.entity.Purchase;
import com.novel.mapper.PurchaseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 统一的购买查询工具类
 * 集中管理用户购买记录查询逻辑，消除各Service中的重复代码
 */
@Component
public class PurchaseQueryUtil {

    @Autowired
    private PurchaseMapper purchaseMapper;

    /**
     * 检查用户是否已购买整本小说
     * 
     * @param userId 用户ID
     * @param novelId 小说ID
     * @return 是否已购买
     */
    public boolean hasPurchasedNovel(Long userId, Long novelId) {
        if (userId == null || novelId == null) {
            return false;
        }
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.isNull(Purchase::getChapterId);
        return purchaseMapper.selectCount(wrapper) > 0;
    }

    /**
     * 检查用户是否已购买指定章节
     * 
     * @param userId 用户ID
     * @param novelId 小说ID
     * @param chapterId 章节ID
     * @return 是否已购买
     */
    public boolean hasPurchasedChapter(Long userId, Long novelId, Long chapterId) {
        if (userId == null || novelId == null || chapterId == null) {
            return false;
        }
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.eq(Purchase::getChapterId, chapterId);
        return purchaseMapper.selectCount(wrapper) > 0;
    }

    /**
     * 获取用户已购买的章节ID列表
     * 
     * @param userId 用户ID
     * @param novelId 小说ID
     * @return 已购买章节ID集合
     */
    public Set<Long> getPurchasedChapterIds(Long userId, Long novelId) {
        if (userId == null || novelId == null) {
            return Set.of();
        }
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.isNotNull(Purchase::getChapterId);
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);
        return purchases.stream()
                .map(Purchase::getChapterId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
    }
}
