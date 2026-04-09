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
    public PageResult<OrderVO> getUserOrders(Long userId, Integer status, int page, int size) {
        List<OrderVO> allOrders = new ArrayList<>();

        boolean queryRecharge = (status == null);
        boolean queryPurchase = (status == null);

        if (status != null) {
            switch (status) {
                case 1:
                    queryRecharge = true;
                    queryPurchase = false;
                    break;
                case 2:
                    queryRecharge = false;
                    queryPurchase = true;
                    break;
                default:
                    queryRecharge = false;
                    queryPurchase = false;
                    break;
            }
        }

        if (queryRecharge) {
            LambdaQueryWrapper<Recharge> rechargeWrapper = new LambdaQueryWrapper<>();
            rechargeWrapper.eq(Recharge::getUserId, userId);
            rechargeWrapper.orderByDesc(Recharge::getCreateTime);
            List<Recharge> recharges = rechargeMapper.selectList(rechargeWrapper);
            for (Recharge r : recharges) {
                allOrders.add(toOrderVO(r));
            }
        }

        if (queryPurchase) {
            LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
            purchaseWrapper.eq(Purchase::getUserId, userId);
            purchaseWrapper.orderByDesc(Purchase::getCreateTime);
            List<Purchase> purchases = purchaseMapper.selectList(purchaseWrapper);

            Set<Long> novelIds = purchases.stream()
                    .map(Purchase::getNovelId)
                    .filter(id -> id != null)
                    .collect(Collectors.toSet());

            Map<Long, Novel> novelMap = new HashMap<>();
            if (!novelIds.isEmpty()) {
                List<Novel> novels = novelMapper.selectBatchIds(novelIds);
                novelMap = novels.stream()
                        .collect(Collectors.toMap(Novel::getId, n -> n));
            }

            for (Purchase p : purchases) {
                allOrders.add(toOrderVO(p, novelMap));
            }
        }

        allOrders.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));

        int total = allOrders.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        List<OrderVO> pageData = start < total ? allOrders.subList(start, end) : new ArrayList<>();

        return PageResult.<OrderVO>builder()
                .records(pageData)
                .total(total)
                .page(page)
                .size(size)
                .build();
    }

    @Override
    public OrderVO getOrderDetail(Long userId, String orderNo) {
        LambdaQueryWrapper<Recharge> rechargeWrapper = new LambdaQueryWrapper<>();
        rechargeWrapper.eq(Recharge::getUserId, userId).eq(Recharge::getOrderNo, orderNo);
        Recharge recharge = rechargeMapper.selectOne(rechargeWrapper);
        if (recharge != null) {
            return toOrderVO(recharge);
        }

        LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
        purchaseWrapper.eq(Purchase::getUserId, userId);
        List<Purchase> purchases = purchaseMapper.selectList(purchaseWrapper);
        for (Purchase p : purchases) {
            if (p.getId().toString().equals(orderNo) || ("P" + p.getId()).equals(orderNo)) {
                Novel novel = novelMapper.selectById(p.getNovelId());
                return toOrderVO(p, novel);
            }
        }
        return null;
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
