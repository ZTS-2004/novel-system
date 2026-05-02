package com.novel.service;

import com.novel.common.PageResult;
import com.novel.vo.OrderVO;

public interface OrderService {
    PageResult<OrderVO> getUserOrders(Long userId, Integer orderType, int page, int size);
    OrderVO getOrderDetail(Long userId, String orderNo);
}