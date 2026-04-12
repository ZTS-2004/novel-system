package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.common.enums.ErrorCode;
import com.novel.dto.RechargeDTO;
import com.novel.entity.Recharge;
import com.novel.exception.BizException;
import com.novel.exception.GlobalExceptionHandler;
import com.novel.service.WalletService;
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
import java.util.HashMap;
import java.util.Map;

import com.novel.vo.RechargeOrderVO;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class WalletControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private WalletService walletService;

    @InjectMocks
    private WalletController walletController;

    private static final Long TEST_USER_ID = 1L;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(walletController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("充值 - 成功")
    void testRechargeSuccess() throws Exception {
        RechargeDTO dto = new RechargeDTO();
        dto.setAmount(new BigDecimal("100"));

        RechargeOrderVO orderVO = new RechargeOrderVO();
        orderVO.setOrderNo("ORDER001");
        orderVO.setAmount(new BigDecimal("100"));
        when(walletService.createRechargeOrder(eq(TEST_USER_ID), any(RechargeDTO.class))).thenReturn(orderVO);

        mockMvc.perform(post("/users/me/wallet/recharge")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(201));
    }

    @Test
    @DisplayName("充值 - 金额为null校验失败")
    void testRechargeAmountNull() throws Exception {
        RechargeDTO dto = new RechargeDTO();

        mockMvc.perform(post("/users/me/wallet/recharge")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("充值 - 金额无效抛异常")
    void testRechargeInvalidAmount() throws Exception {
        RechargeDTO dto = new RechargeDTO();
        dto.setAmount(new BigDecimal("-10"));

        when(walletService.createRechargeOrder(eq(TEST_USER_ID), any(RechargeDTO.class)))
                .thenThrow(new BizException(ErrorCode.INVALID_AMOUNT));

        mockMvc.perform(post("/users/me/wallet/recharge")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.INVALID_AMOUNT.getCode()));
    }

    @Test
    @DisplayName("确认充值 - 成功")
    void testConfirmRechargeSuccess() throws Exception {
        when(walletService.confirmRecharge(TEST_USER_ID, "ORDER001")).thenReturn(new BigDecimal("100"));

        mockMvc.perform(post("/users/me/wallet/recharge/ORDER001/confirm")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("确认充值 - 订单不存在")
    void testConfirmRechargeNotFound() throws Exception {
        when(walletService.confirmRecharge(TEST_USER_ID, "NOTEXIST"))
                .thenThrow(new BizException(ErrorCode.NOT_FOUND));

        mockMvc.perform(post("/users/me/wallet/recharge/NOTEXIST/confirm")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ErrorCode.NOT_FOUND.getCode()));
    }

    @Test
    @DisplayName("获取余额 - 成功")
    void testGetBalanceSuccess() throws Exception {
        when(walletService.getBalance(TEST_USER_ID)).thenReturn(new BigDecimal("150"));

        mockMvc.perform(get("/users/me/wallet/balance")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(150));
    }

    @Test
    @DisplayName("获取余额 - 用户不存在")
    void testGetBalanceUserNotFound() throws Exception {
        when(walletService.getBalance(999L)).thenThrow(new BizException(ErrorCode.USER_NOT_FOUND));

        mockMvc.perform(get("/users/me/wallet/balance")
                        .requestAttr("userId", 999L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.USER_NOT_FOUND.getCode()));
    }

    @Test
    @DisplayName("获取余额详情 - 成功")
    void testGetBalanceDetailSuccess() throws Exception {
        Map<String, BigDecimal> detail = new HashMap<>();
        detail.put("rechargeBalance", new BigDecimal("100"));
        detail.put("giftBalance", new BigDecimal("50"));
        detail.put("totalBalance", new BigDecimal("150"));

        when(walletService.getBalanceDetail(TEST_USER_ID)).thenReturn(detail);

        mockMvc.perform(get("/users/me/wallet/balance/detail")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.rechargeBalance").value(100))
                .andExpect(jsonPath("$.data.giftBalance").value(50))
                .andExpect(jsonPath("$.data.totalBalance").value(150));
    }

    @Test
    @DisplayName("获取充值记录 - 成功")
    void testGetRechargeListSuccess() throws Exception {
        Page<Recharge> mockPage = new Page<>(1, 10);
        when(walletService.getRechargeList(TEST_USER_ID, 1, 10)).thenReturn(mockPage);

        mockMvc.perform(get("/users/me/wallet/recharges")
                        .requestAttr("userId", TEST_USER_ID)
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
