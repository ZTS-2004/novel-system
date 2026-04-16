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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PurchaseServiceImpl implements PurchaseService {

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
        log.info("[购买] 用户购买请求 - userId={}, novelId={}, chapterId={}, purchaseType={}",
                userId, dto.getNovelId(), dto.getChapterId(), dto.getPurchaseType());

        User user = userMapper.selectById(userId);
        if (user == null) {
            log.error("[购买] 用户不存在 - userId={}", userId);
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        Novel novel = novelMapper.selectById(dto.getNovelId());
        if (novel == null) {
            log.error("[购买] 小说不存在 - userId={}, novelId={}", userId, dto.getNovelId());
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }

        if (novel.getStatus() != StatusEnum.NOVEL_ONLINE) {
            log.warn("[购买] 小说已下线 - userId={}, novelId={}, status={}", userId, dto.getNovelId(), novel.getStatus());
            throw new BizException(ErrorCode.NOVEL_OFFLINE);
        }

        Integer purchaseType = dto.getPurchaseType();
        BigDecimal price;
        Long chapterId = null;

        if (purchaseType != null && purchaseType == 2 && dto.getChapterId() != null) {
            chapterId = dto.getChapterId();
            Chapter chapter = chapterMapper.selectById(chapterId);
            if (chapter == null) {
                log.error("[购买] 章节不存在 - userId={}, chapterId={}", userId, chapterId);
                throw new BizException(ErrorCode.CHAPTER_NOT_FOUND);
            }
            if (!chapter.getNovelId().equals(dto.getNovelId())) {
                log.error("[购买] 章节不属于该小说 - chapterId={}, novelId={}", chapterId, dto.getNovelId());
                throw new BizException(ErrorCode.CHAPTER_NOT_BELONG);
            }
            if (chapter.getStatus() == null || chapter.getStatus() != 1) {
                log.warn("[购买] 章节未审核通过 - chapterId={}, status={}", chapterId, chapter.getStatus());
                throw new BizException(ErrorCode.CHAPTER_NOT_APPROVED);
            }

            int freeChaptersCount = pricingService != null ? pricingService.getFreeChaptersCount() : 3;
            if (chapter.getChapterOrder() != null && chapter.getChapterOrder() <= freeChaptersCount) {
                log.warn("[购买] 章节为免费章节 - chapterId={}, chapterOrder={}", chapterId, chapter.getChapterOrder());
                throw new BizException(ErrorCode.CHAPTER_FREE);
            }
            if (hasPurchasedChapter(userId, dto.getNovelId(), chapterId)) {
                log.warn("[购买] 用户已购买过该章节 - userId={}, chapterId={}", userId, chapterId);
                throw new BizException(ErrorCode.ALREADY_PURCHASED);
            }

            price = pricingService.calculateChapterPrice(novel, chapter);
            log.debug("[购买] 计算单章价格 - chapterId={}, price={}", chapterId, price);
        } else {
            if (hasPurchased(userId, dto.getNovelId())) {
                log.warn("[购买] 用户已购买过该小说 - userId={}, novelId={}", userId, dto.getNovelId());
                throw new BizException(ErrorCode.ALREADY_PURCHASED);
            }

            price = pricingService.calculateWholeBookDiscountPrice(novel, userId);
            log.debug("[购买] 计算整本价格 - novelId={}, price={}", dto.getNovelId(), price);
        }

        BigDecimal rechargeBalance = user.getRechargeBalance() != null ? user.getRechargeBalance() : BigDecimal.ZERO;
        BigDecimal giftBalance = user.getGiftBalance() != null ? user.getGiftBalance() : BigDecimal.ZERO;
        BigDecimal totalBalance = rechargeBalance.add(giftBalance);
        log.debug("[购买] 用户余额查询 - userId={}, rechargeBalance={}, giftBalance={}, totalBalance={}",
                userId, rechargeBalance, giftBalance, totalBalance);

        if (totalBalance.compareTo(price) < 0) {
            log.warn("[购买] 余额不足 - userId={}, totalBalance={}, price={}", userId, totalBalance, price);
            throw new BizException(ErrorCode.INSUFFICIENT_BALANCE);
        }

        BigDecimal rechargeDeduction = rechargeBalance.compareTo(price) >= 0 ? price : rechargeBalance;
        BigDecimal giftDeduction = price.subtract(rechargeDeduction);
        log.debug("[购买] 扣款计算 - userId={}, rechargeDeduction={}, giftDeduction={}", userId, rechargeDeduction, giftDeduction);

        BigDecimal newRechargeBalance = rechargeBalance.subtract(rechargeDeduction);
        BigDecimal newGiftBalance = giftBalance.subtract(giftDeduction);

        deductBalanceWithLock(userId, rechargeBalance, giftBalance, newRechargeBalance, newGiftBalance);
        log.info("[购买] 余额扣减成功 - userId={}, newRechargeBalance={}, newGiftBalance={}", userId, newRechargeBalance, newGiftBalance);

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
        log.info("[购买] 购买记录创建成功 - userId={}, orderNo={}, novelId={}, chapterId={}, price={}",
                userId, orderNo, dto.getNovelId(), chapterId, price);

        if (notificationService != null && novel.getAuthorId() != null && incomeService != null) {
            BigDecimal authorIncome = rechargeDeduction.multiply(new BigDecimal("0.7"));
            log.debug("[购买] 作者收益计算 - authorId={}, income={}", novel.getAuthorId(), authorIncome);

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

        log.info("[购买] 购买流程完成 - userId={}, novelId={}, chapterId={}, price={}", userId, dto.getNovelId(), chapterId, price);
        if (chapterId != null) {
        }
    }

    private void checkAndTriggerAutoUnlock(Long userId, Novel novel) {
        log.debug("[自动解锁] 检查是否满足全本解锁条件 - userId={}, novelId={}", userId, novel.getId());
        BigDecimal wholeBookPrice = novel.getPrice() != null ? novel.getPrice() : BigDecimal.ZERO;
        if (wholeBookPrice.compareTo(BigDecimal.ZERO) <= 0) {
            log.debug("[自动解锁] 小说无定价，跳过检查 - novelId={}", novel.getId());
            return;
        }

        BigDecimal cumulativePaid = calculateCumulativePaidAmount(userId, novel.getId());
        log.debug("[自动解锁] 累计付费金额 - userId={}, novelId={}, cumulativePaid={}, wholeBookPrice={}",
                userId, novel.getId(), cumulativePaid, wholeBookPrice);
        if (cumulativePaid.compareTo(wholeBookPrice) >= 0) {
            if (!hasPurchased(userId, novel.getId())) {
                log.info("[自动解锁] 满足条件，触发全本解锁 - userId={}, novelId={}", userId, novel.getId());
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
        log.info("[自动解锁] 全本解锁记录创建 - userId={}, novelId={}, orderNo={}", userId, novel.getId(), orderNo);

        if (notificationService != null) {
            notificationService.sendNotification(
                    userId,
                    "SYSTEM",
                    "全本自动解锁",
                    "恭喜！您已累计付费满" + novel.getPrice() + "书币，已自动解锁《" + novel.getTitle() + "》全本所有章节，后续新增章节可免费阅读",
                    novel.getId(),
                    "NOVEL"
            );
            log.debug("[自动解锁] 发送解锁通知 - userId={}", userId);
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
