package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.service.OrderService;
import com.novel.vo.OrderVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users/me/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public Result<PageResult<OrderVO>> getUserOrders(
            @RequestParam(required = false) Integer orderType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(orderService.getUserOrders(userId, orderType, page, size));
    }

    @GetMapping("/{orderNo}")
    public Result<OrderVO> getOrderDetail(
            @PathVariable String orderNo,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(orderService.getOrderDetail(userId, orderNo));
    }
}