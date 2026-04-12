package com.novel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.exception.BizException;
import com.novel.exception.GlobalExceptionHandler;
import com.novel.service.OrderService;
import com.novel.vo.OrderVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private static final Long TEST_USER_ID = 1L;
    private OrderVO testOrderVO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(orderController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        testOrderVO = new OrderVO();
        testOrderVO.setOrderNo("RCH20260412001");
        testOrderVO.setOrderType(1);
        testOrderVO.setAmount(new BigDecimal("100"));
        testOrderVO.setStatusText("已完成");
        testOrderVO.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("获取订单列表 - 成功")
    void testGetUserOrdersSuccess() throws Exception {
        PageResult<OrderVO> pageResult = new PageResult<>(Arrays.asList(testOrderVO), 1L, 1, 10);
        when(orderService.getUserOrders(eq(TEST_USER_ID), isNull(), eq(1), eq(10))).thenReturn(pageResult);

        mockMvc.perform(get("/users/me/orders")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records[0].orderNo").value("RCH20260412001"));
    }

    @Test
    @DisplayName("获取订单列表 - 按状态过滤")
    void testGetUserOrdersWithStatus() throws Exception {
        PageResult<OrderVO> pageResult = new PageResult<>(Arrays.asList(testOrderVO), 1L, 1, 10);
        when(orderService.getUserOrders(TEST_USER_ID, 1, 1, 10)).thenReturn(pageResult);

        mockMvc.perform(get("/users/me/orders")
                        .requestAttr("userId", TEST_USER_ID)
                        .param("status", "1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("获取订单列表 - 空列表")
    void testGetUserOrdersEmpty() throws Exception {
        PageResult<OrderVO> pageResult = new PageResult<>(Collections.emptyList(), 0L, 1, 10);
        when(orderService.getUserOrders(TEST_USER_ID, null, 1, 10)).thenReturn(pageResult);

        mockMvc.perform(get("/users/me/orders")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records").isEmpty());
    }

    @Test
    @DisplayName("获取订单详情 - 成功")
    void testGetOrderDetailSuccess() throws Exception {
        when(orderService.getOrderDetail(TEST_USER_ID, "RCH20260412001")).thenReturn(testOrderVO);

        mockMvc.perform(get("/users/me/orders/RCH20260412001")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.orderNo").value("RCH20260412001"))
                .andExpect(jsonPath("$.data.statusText").value("已完成"));
    }

    @Test
    @DisplayName("获取订单详情 - 订单不存在")
    void testGetOrderDetailNotFound() throws Exception {
        when(orderService.getOrderDetail(TEST_USER_ID, "NOTEXIST")).thenReturn(null);

        mockMvc.perform(get("/users/me/orders/NOTEXIST")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("获取订单列表 - 自定义分页参数")
    void testGetUserOrdersCustomPaging() throws Exception {
        PageResult<OrderVO> pageResult = new PageResult<>(Collections.emptyList(), 0L, 2, 5);
        when(orderService.getUserOrders(TEST_USER_ID, null, 2, 5)).thenReturn(pageResult);

        mockMvc.perform(get("/users/me/orders")
                        .requestAttr("userId", TEST_USER_ID)
                        .param("page", "2")
                        .param("size", "5")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
