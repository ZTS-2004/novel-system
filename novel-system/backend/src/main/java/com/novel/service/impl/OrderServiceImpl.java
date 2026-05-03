package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.entity.Novel;
import com.novel.entity.Purchase;
import com.novel.entity.Recharge;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.mapper.RechargeMapper;
import com.novel.service.OrderService;
import com.novel.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private RechargeMapper rechargeMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Override
    public PageResult<OrderVO> getUserOrders(Long userId, Integer orderType, int page, int size) {
        boolean queryRecharge = (orderType == null || orderType == 0 || orderType == 1);
        boolean queryPurchase = (orderType == null || orderType == 0 || orderType == 2);

        if (queryRecharge && !queryPurchase) {
            Page<Recharge> rechargePage = new Page<>(page, size);
            LambdaQueryWrapper<Recharge> rechargeWrapper = new LambdaQueryWrapper<>();
            rechargeWrapper.eq(Recharge::getUserId, userId);
            rechargeWrapper.orderByDesc(Recharge::getCreateTime);
            rechargeMapper.selectPage(rechargePage, rechargeWrapper);

            List<OrderVO> voList = rechargePage.getRecords().stream()
                    .map(this::toOrderVO)
                    .collect(Collectors.toList());
            return PageResult.of(voList, rechargePage.getTotal(), page, size);
        }

        if (queryPurchase && !queryRecharge) {
            Page<Purchase> purchasePage = new Page<>(page, size);
            LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
            purchaseWrapper.eq(Purchase::getUserId, userId);
            purchaseWrapper.orderByDesc(Purchase::getCreateTime);
            purchaseMapper.selectPage(purchasePage, purchaseWrapper);

            Set<Long> novelIds = purchasePage.getRecords().stream()
                    .map(Purchase::getNovelId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            final Map<Long, Novel> finalNovelMap;
            if (!novelIds.isEmpty()) {
                List<Novel> novels = novelMapper.selectBatchIds(novelIds);
                finalNovelMap = novels.stream().collect(Collectors.toMap(Novel::getId, n -> n));
            } else {
                finalNovelMap = Collections.emptyMap();
            }

            List<OrderVO> voList = purchasePage.getRecords().stream()
                    .map(p -> toOrderVO(p, finalNovelMap))
                    .collect(Collectors.toList());
            return PageResult.of(voList, purchasePage.getTotal(), page, size);
        }

        // 混合查询：分别查询后合并排序分页
        List<OrderVO> allOrders = new ArrayList<>();

        if (queryRecharge) {
            Page<Recharge> rechargePage = new Page<>(1, 100);
            LambdaQueryWrapper<Recharge> rechargeWrapper = new LambdaQueryWrapper<>();
            rechargeWrapper.eq(Recharge::getUserId, userId);
            rechargeWrapper.orderByDesc(Recharge::getCreateTime);
            rechargeMapper.selectPage(rechargePage, rechargeWrapper);
            rechargePage.getRecords().forEach(r -> allOrders.add(toOrderVO(r)));
        }

        if (queryPurchase) {
            Page<Purchase> purchasePage = new Page<>(1, 100);
            LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
            purchaseWrapper.eq(Purchase::getUserId, userId);
            purchaseWrapper.orderByDesc(Purchase::getCreateTime);
            purchaseMapper.selectPage(purchasePage, purchaseWrapper);

            Set<Long> novelIds = purchasePage.getRecords().stream()
                    .map(Purchase::getNovelId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            final Map<Long, Novel> purchaseNovelMap = buildNovelMap(novelIds);

            purchasePage.getRecords().forEach(p -> allOrders.add(toOrderVO(p, purchaseNovelMap)));
        }

        allOrders.sort(Comparator.comparing(OrderVO::getCreateTime).reversed());

        int total = allOrders.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        List<OrderVO> pageData = start < total ? allOrders.subList(start, end) : Collections.emptyList();

        return new PageResult<>(pageData, total, page, size);
    }

    @Override
    public OrderVO getOrderDetail(Long userId, String orderNo) {
        LambdaQueryWrapper<Recharge> rechargeWrapper = new LambdaQueryWrapper<>();
        rechargeWrapper.eq(Recharge::getUserId, userId).eq(Recharge::getOrderNo, orderNo);
        Recharge recharge = rechargeMapper.selectOne(rechargeWrapper);
        if (recharge != null) {
            return toOrderVO(recharge);
        }

        if (orderNo.startsWith("P")) {
            Long purchaseId = Long.parseLong(orderNo.substring(1));
            LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
            purchaseWrapper.eq(Purchase::getUserId, userId).eq(Purchase::getId, purchaseId);
            Purchase purchase = purchaseMapper.selectOne(purchaseWrapper);
            if (purchase != null) {
                Novel novel = novelMapper.selectById(purchase.getNovelId());
                return toOrderVO(purchase, novel);
            }
        }
        return null;
    }

    private Map<Long, Novel> buildNovelMap(Set<Long> novelIds) {
        if (novelIds == null || novelIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Novel> novels = novelMapper.selectBatchIds(novelIds);
        return novels.stream().collect(Collectors.toMap(Novel::getId, n -> n));
    }

    private OrderVO toOrderVO(Recharge r) {
        return OrderVO.builder()
                .id(r.getId())
                .orderNo(r.getOrderNo())
                .orderType(1)
                .amount(r.getAmount())
                .bonus(r.getBonus())
                .status(r.getStatus())
                .statusText(getRechargeStatusText(r.getStatus()))
                .createTime(r.getCreateTime())
                .updateTime(r.getCreateTime())
                .build();
    }

    private OrderVO toOrderVO(Purchase p, Map<Long, Novel> novelMap) {
        Novel novel = novelMap.get(p.getNovelId());
        return OrderVO.builder()
                .id(p.getId())
                .orderNo("P" + p.getId())
                .orderType(2)
                .novelId(p.getNovelId())
                .novelTitle(novel != null ? novel.getTitle() : null)
                .amount(p.getAmount())
                .status(p.getStatus())
                .statusText(getPurchaseStatusText(p.getStatus()))
                .cancelReason(p.getCancelReason())
                .createTime(p.getCreateTime())
                .updateTime(p.getUpdateTime())
                .build();
    }

    private OrderVO toOrderVO(Purchase p, Novel novel) {
        return OrderVO.builder()
                .id(p.getId())
                .orderNo("P" + p.getId())
                .orderType(2)
                .novelId(p.getNovelId())
                .novelTitle(novel != null ? novel.getTitle() : null)
                .amount(p.getAmount())
                .status(p.getStatus())
                .statusText(getPurchaseStatusText(p.getStatus()))
                .cancelReason(p.getCancelReason())
                .createTime(p.getCreateTime())
                .updateTime(p.getUpdateTime())
                .build();
    }

    private String getRechargeStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待支付";
            case 1: return "已完成";
            case 2: return "已取消";
            default: return "未知";
        }
    }

    private String getPurchaseStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待付款";
            case 1: return "已完成";
            case 2: return "已取消";
            default: return "未知";
        }
    }
}
