package com.novel.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.StatusEnum;
import com.novel.dto.PurchaseDTO;
import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.Purchase;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.IncomeService;
import com.novel.service.NotificationService;
import com.novel.service.PricingService;
import com.novel.service.PurchaseService;
import com.novel.utils.DistributedLockUtil;
import com.novel.vo.NovelVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class PurchaseServiceImpl implements PurchaseService {

    private static final BigDecimal CHAPTER_PRICE_RATE = new BigDecimal("0.1");
    private static final BigDecimal CHAPTER_PRICE_MIN = new BigDecimal("10");
    private static final BigDecimal CHAPTER_PRICE_MAX = new BigDecimal("50");

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired(required = false)
    private NotificationService notificationService;

    @Autowired(required = false)
    private IncomeService incomeService;

    @Autowired(required = false)
    private PricingService pricingService;

    @Autowired(required = false)
    private DistributedLockUtil distributedLockUtil;

    @Override
    @Transactional
    public void purchase(Long userId, PurchaseDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        Novel novel = novelMapper.selectById(dto.getNovelId());
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }

        if (novel.getStatus() != StatusEnum.NOVEL_ONLINE) {
            throw new BizException(ErrorCode.NOVEL_OFFLINE);
        }

        Integer purchaseType = dto.getPurchaseType();
        BigDecimal price;
        Long chapterId = null;

        if (purchaseType != null && purchaseType == 2 && dto.getChapterId() != null) {
            chapterId = dto.getChapterId();
            Chapter chapter = chapterMapper.selectById(chapterId);
            if (chapter == null) {
                throw new BizException(ErrorCode.CHAPTER_NOT_FOUND);
            }
            if (!chapter.getNovelId().equals(dto.getNovelId())) {
                throw new BizException(ErrorCode.CHAPTER_NOT_BELONG);
            }
            if (chapter.getStatus() == null || chapter.getStatus() != 1) {
                throw new BizException(ErrorCode.CHAPTER_NOT_APPROVED);
            }
            
            int freeChaptersCount = pricingService != null ? pricingService.getFreeChaptersCount() : 3;
            if (chapter.getChapterOrder() != null && chapter.getChapterOrder() <= freeChaptersCount) {
                throw new BizException(ErrorCode.CHAPTER_FREE);
            }
            if (hasPurchasedChapter(userId, dto.getNovelId(), chapterId)) {
                throw new BizException(ErrorCode.ALREADY_PURCHASED);
            }
            
            price = pricingService != null ?
                    pricingService.calculateChapterPrice(novel, chapter) :
                    calculateFallbackChapterPrice(novel);
        } else {
            if (hasPurchased(userId, dto.getNovelId())) {
                throw new BizException(ErrorCode.ALREADY_PURCHASED);
            }
            
            if (pricingService != null) {
                price = pricingService.calculateWholeBookDiscountPrice(novel, userId);
            } else {
                BigDecimal wholeBookPrice = novel.getPrice() != null ? novel.getPrice() : BigDecimal.ZERO;
                BigDecimal cumulativePaid = calculateCumulativePaidAmount(userId, dto.getNovelId());
                price = wholeBookPrice.subtract(cumulativePaid);
                if (price.compareTo(BigDecimal.ZERO) < 0) {
                    price = BigDecimal.ZERO;
                }
            }
        }

        BigDecimal rechargeBalance = user.getRechargeBalance() != null ? user.getRechargeBalance() : BigDecimal.ZERO;
        BigDecimal giftBalance = user.getGiftBalance() != null ? user.getGiftBalance() : BigDecimal.ZERO;
        BigDecimal totalBalance = rechargeBalance.add(giftBalance);

        if (totalBalance.compareTo(price) < 0) {
            throw new BizException(ErrorCode.INSUFFICIENT_BALANCE);
        }

        BigDecimal rechargeDeduction = rechargeBalance.compareTo(price) >= 0 ? price : rechargeBalance;
        BigDecimal giftDeduction = price.subtract(rechargeDeduction);

        BigDecimal newRechargeBalance = rechargeBalance.subtract(rechargeDeduction);
        BigDecimal newGiftBalance = giftBalance.subtract(giftDeduction);

        deductBalanceWithLock(userId, rechargeBalance, giftBalance, newRechargeBalance, newGiftBalance);

        String orderNo = UUID.randomUUID().toString().replace("-", "").toUpperCase();

        Purchase purchase = new Purchase();
        purchase.setOrderNo(orderNo);
        purchase.setUserId(userId);
        purchase.setNovelId(dto.getNovelId());
        purchase.setChapterId(chapterId);
        purchase.setAmount(price);
        purchase.setRechargeAmount(rechargeDeduction);
        purchase.setGiftAmount(giftDeduction);
        purchase.setStatus(StatusEnum.PURCHASE_PAID);
        purchase.setCreateTime(LocalDateTime.now());
        purchaseMapper.insert(purchase);

        if (notificationService != null && novel.getAuthorId() != null && incomeService != null) {
            BigDecimal authorIncome = rechargeDeduction.multiply(new BigDecimal("0.7"));

            incomeService.addIncome(
                novel.getAuthorId(),
                novel.getId(),
                purchase.getId(),
                authorIncome,
                chapterId != null ? "CHAPTER_PURCHASE" : "NOVEL_PURCHASE"
            );

            String content = chapterId != null ? "单章购买" : "整本购买";
            notificationService.sendNotification(
                    novel.getAuthorId(),
                    "INCOME",
                    "收益到账",
                    "您的小说《" + novel.getTitle() + "》获得新" + content + "，收益+" + authorIncome + "元",
                    novel.getId(),
                    "NOVEL"
            );
        }

        if (chapterId != null) {
        }
    }

    private void checkAndTriggerAutoUnlock(Long userId, Novel novel) {
        BigDecimal wholeBookPrice = novel.getPrice() != null ? novel.getPrice() : BigDecimal.ZERO;
        if (wholeBookPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        BigDecimal cumulativePaid = calculateCumulativePaidAmount(userId, novel.getId());
        if (cumulativePaid.compareTo(wholeBookPrice) >= 0) {
            if (!hasPurchased(userId, novel.getId())) {
                triggerWholeBookUnlock(userId, novel);
            }
        }
    }

    private void triggerWholeBookUnlock(Long userId, Novel novel) {
        String orderNo = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        Purchase unlockPurchase = new Purchase();
        unlockPurchase.setOrderNo(orderNo);
        unlockPurchase.setUserId(userId);
        unlockPurchase.setNovelId(novel.getId());
        unlockPurchase.setChapterId(null);
        unlockPurchase.setAmount(BigDecimal.ZERO);
        unlockPurchase.setRechargeAmount(BigDecimal.ZERO);
        unlockPurchase.setGiftAmount(BigDecimal.ZERO);
        unlockPurchase.setStatus(StatusEnum.PURCHASE_PAID);
        unlockPurchase.setCreateTime(LocalDateTime.now());
        purchaseMapper.insert(unlockPurchase);

        if (notificationService != null) {
            notificationService.sendNotification(
                    userId,
                    "SYSTEM",
                    "全本自动解锁",
                    "恭喜！您已累计付费满" + novel.getPrice() + "书币，已自动解锁《" + novel.getTitle() + "》全本所有章节，后续新增章节可免费阅读",
                    novel.getId(),
                    "NOVEL"
            );
        }
    }

    private void deductBalanceWithLock(Long userId, BigDecimal rechargeBalance, BigDecimal giftBalance,
                                        BigDecimal newRechargeBalance, BigDecimal newGiftBalance) {
        if (distributedLockUtil != null) {
            String lockKey = "lock:balance:" + userId;
            String lockValue = distributedLockUtil.tryLock(lockKey, 3, 10, TimeUnit.SECONDS);
            if (lockValue == null) {
                throw new BizException(ErrorCode.BALANCE_UPDATE_FAILED);
            }
            try {
                User latestUser = userMapper.selectById(userId);
                if (latestUser == null) {
                    throw new BizException(ErrorCode.USER_NOT_FOUND);
                }
                BigDecimal latestRecharge = latestUser.getRechargeBalance() != null ? latestUser.getRechargeBalance() : BigDecimal.ZERO;
                BigDecimal latestGift = latestUser.getGiftBalance() != null ? latestUser.getGiftBalance() : BigDecimal.ZERO;
                if (latestRecharge.compareTo(rechargeBalance) != 0 || latestGift.compareTo(giftBalance) != 0) {
                    throw new BizException(ErrorCode.BALANCE_UPDATE_FAILED);
                }
                LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(User::getId, userId)
                        .set(User::getRechargeBalance, newRechargeBalance)
                        .set(User::getGiftBalance, newGiftBalance);
                int updated = userMapper.update(null, updateWrapper);
                if (updated <= 0) {
                    throw new BizException(ErrorCode.BALANCE_UPDATE_FAILED);
                }
            } finally {
                distributedLockUtil.unlock(lockKey, lockValue);
            }
        } else {
            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getId, userId)
                    .eq(User::getRechargeBalance, rechargeBalance)
                    .eq(User::getGiftBalance, giftBalance)
                    .set(User::getRechargeBalance, newRechargeBalance)
                    .set(User::getGiftBalance, newGiftBalance);
            int updated = userMapper.update(null, updateWrapper);
            if (updated <= 0) {
                throw new BizException(ErrorCode.BALANCE_UPDATE_FAILED);
            }
        }
    }

    private BigDecimal calculateFallbackChapterPrice(Novel novel) {
        BigDecimal basePrice = novel.getPrice().multiply(CHAPTER_PRICE_RATE);
        if (basePrice.compareTo(CHAPTER_PRICE_MIN) < 0) {
            basePrice = CHAPTER_PRICE_MIN;
        }
        if (basePrice.compareTo(CHAPTER_PRICE_MAX) > 0) {
            basePrice = CHAPTER_PRICE_MAX;
        }
        return basePrice.setScale(0, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateCumulativePaidAmount(Long userId, Long novelId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.eq(Purchase::getStatus, StatusEnum.PURCHASE_PAID);
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);
        return purchases.stream()
                .map(p -> {
                    BigDecimal recharge = p.getRechargeAmount() != null ? p.getRechargeAmount() : BigDecimal.ZERO;
                    BigDecimal gift = p.getGiftAmount() != null ? p.getGiftAmount() : BigDecimal.ZERO;
                    return recharge.add(gift);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public Boolean hasPurchased(Long userId, Long novelId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.isNull(Purchase::getChapterId);
        return purchaseMapper.selectCount(wrapper) > 0;
    }

    public Boolean hasPurchasedChapter(Long userId, Long novelId, Long chapterId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.eq(Purchase::getChapterId, chapterId);
        return purchaseMapper.selectCount(wrapper) > 0;
    }

    public Boolean hasPurchasedNovel(Long userId, Long novelId) {
        return hasPurchased(userId, novelId);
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
                .distinct()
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

    @Override
    public List<Long> getPurchasedChapterIds(Long userId, Long novelId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.isNotNull(Purchase::getChapterId);
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);
        return purchases.stream()
                .map(Purchase::getChapterId)
                .filter(chapterId -> chapterId != null)
                .collect(Collectors.toList());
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
