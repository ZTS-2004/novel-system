package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.enums.StatusEnum;
import com.novel.dto.PurchaseDTO;
import com.novel.entity.Novel;
import com.novel.entity.Purchase;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.IncomeService;
import com.novel.service.NotificationService;
import com.novel.service.PurchaseService;
import com.novel.vo.NovelVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PurchaseServiceImpl implements PurchaseService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired(required = false)
    private NotificationService notificationService;

    @Autowired(required = false)
    private IncomeService incomeService;

    @Override
    @Transactional
    public void purchase(Long userId, PurchaseDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }

        Novel novel = novelMapper.selectById(dto.getNovelId());
        if (novel == null) {
            throw new BizException(4005, "小说不存在");
        }

        if (novel.getStatus() != StatusEnum.NOVEL_APPROVED) {
            throw new BizException(4008, "小说已下架");
        }

        if (hasPurchased(userId, dto.getNovelId())) {
            throw new BizException(4002, "已购买过该小说");
        }

        if (user.getBalance().compareTo(novel.getPrice()) < 0) {
            throw new BizException(4001, "余额不足");
        }

        BigDecimal newBalance = user.getBalance().subtract(novel.getPrice());
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, userId)
                .eq(User::getBalance, user.getBalance())
                .set(User::getBalance, newBalance);
        int updated = userMapper.update(null, updateWrapper);
        if (updated == 0) {
            throw new BizException(500, "余额更新失败，请重试");
        }

        Purchase purchase = new Purchase();
        purchase.setUserId(userId);
        purchase.setNovelId(dto.getNovelId());
        purchase.setAmount(novel.getPrice());
        purchase.setStatus(StatusEnum.PURCHASE_PAID);
        purchase.setCreateTime(LocalDateTime.now());
        purchaseMapper.insert(purchase);

        if (notificationService != null && novel.getAuthorId() != null && incomeService != null) {
            BigDecimal authorIncome = novel.getPrice().multiply(new BigDecimal("0.7"));
            
            incomeService.addIncome(
                novel.getAuthorId(),
                novel.getId(),
                purchase.getId(),
                authorIncome,
                "PURCHASE"
            );
            
            notificationService.sendNotification(
                    novel.getAuthorId(),
                    "INCOME",
                    "收益到账",
                    "您的小说《" + novel.getTitle() + "》获得新订单，收益+" + authorIncome + "元",
                    novel.getId(),
                    "NOVEL"
            );
        }
    }

    @Override
    public Boolean hasPurchased(Long userId, Long novelId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        return purchaseMapper.selectCount(wrapper) > 0;
    }

    @Override
    public List<NovelVO> getPurchasedNovels(Long userId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.orderByDesc(Purchase::getCreateTime);
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);
        
        if (purchases.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> novelIds = purchases.stream()
                .map(Purchase::getNovelId)
                .collect(Collectors.toList());
        
        List<Novel> novels = novelMapper.selectBatchIds(novelIds);
        
        return novels.stream()
                .filter(novel -> novel != null)
                .map(this::toNovelVO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<Purchase> getPurchaseHistory(Long userId, int page, int size) {
        Page<Purchase> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId)
                .orderByDesc(Purchase::getCreateTime);
        return purchaseMapper.selectPage(pageParam, wrapper);
    }

    private NovelVO toNovelVO(Novel novel) {
        if (novel == null) {
            return null;
        }
        
        return NovelVO.builder()
                .id(novel.getId())
                .title(novel.getTitle())
                .cover(novel.getCover())
                .category(novel.getCategory())
                .intro(novel.getIntro())
                .authorId(novel.getAuthorId())
                .authorName(novel.getAuthorName() != null ? novel.getAuthorName() : "")
                .price(novel.getPrice())
                .status(novel.getStatus())
                .readCount(novel.getReadCount())
                .createTime(novel.getCreateTime())
                .updateTime(novel.getUpdateTime())
                .build();
    }
}
