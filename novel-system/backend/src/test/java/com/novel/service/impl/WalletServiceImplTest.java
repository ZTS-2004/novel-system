package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.enums.ErrorCode;
import com.novel.dto.RechargeDTO;
import com.novel.entity.Recharge;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.RechargeMapper;
import com.novel.mapper.UserMapper;
import com.novel.util.MybatisPlusTestHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WalletServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private RechargeMapper rechargeMapper;

    @InjectMocks
    private WalletServiceImpl walletService;

    private User testUser;
    private static final Long TEST_USER_ID = 1L;

    @BeforeAll
    static void initMybatisPlusCache() {
        MybatisPlusTestHelper.initCache();
    }

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(TEST_USER_ID);
        testUser.setUsername("testuser");
        testUser.setRechargeBalance(new BigDecimal("100"));
        testUser.setGiftBalance(new BigDecimal("50"));
    }

    @Test
    @DisplayName("充值 - 成功")
    void testRechargeSuccess() {
        RechargeDTO dto = new RechargeDTO();
        dto.setAmount(new BigDecimal("100"));

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(rechargeMapper.insert(any(Recharge.class))).thenReturn(1);
        when(userMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        BigDecimal result = walletService.recharge(TEST_USER_ID, dto);

        assertNotNull(result);
        assertEquals(new BigDecimal("110"), result);
        verify(rechargeMapper).insert(any(Recharge.class));
    }

    @Test
    @DisplayName("充值 - 金额为null")
    void testRechargeAmountNull() {
        RechargeDTO dto = new RechargeDTO();
        dto.setAmount(null);

        BizException exception = assertThrows(BizException.class, () -> walletService.recharge(TEST_USER_ID, dto));
        assertEquals(ErrorCode.INVALID_AMOUNT.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("充值 - 金额为零")
    void testRechargeAmountZero() {
        RechargeDTO dto = new RechargeDTO();
        dto.setAmount(BigDecimal.ZERO);

        BizException exception = assertThrows(BizException.class, () -> walletService.recharge(TEST_USER_ID, dto));
        assertEquals(ErrorCode.INVALID_AMOUNT.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("充值 - 金额为负数")
    void testRechargeAmountNegative() {
        RechargeDTO dto = new RechargeDTO();
        dto.setAmount(new BigDecimal("-10"));

        BizException exception = assertThrows(BizException.class, () -> walletService.recharge(TEST_USER_ID, dto));
        assertEquals(ErrorCode.INVALID_AMOUNT.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("充值 - 用户不存在")
    void testRechargeUserNotFound() {
        RechargeDTO dto = new RechargeDTO();
        dto.setAmount(new BigDecimal("100"));

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> walletService.recharge(TEST_USER_ID, dto));
        assertEquals(ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("充值 - 余额更新失败重试耗尽")
    void testRechargeBalanceUpdateFailed() {
        RechargeDTO dto = new RechargeDTO();
        dto.setAmount(new BigDecimal("100"));

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(rechargeMapper.insert(any(Recharge.class))).thenReturn(1);
        when(userMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(0);

        BizException exception = assertThrows(BizException.class, () -> walletService.recharge(TEST_USER_ID, dto));
        assertEquals(ErrorCode.RECHARGE_FAILED.getCode(), exception.getCode());
        verify(rechargeMapper, times(2)).updateById(any(Recharge.class));
    }

    @Test
    @DisplayName("充值赠送金额 - 50元送3元")
    void testRechargeBonus50() {
        RechargeDTO dto = new RechargeDTO();
        dto.setAmount(new BigDecimal("50"));

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(rechargeMapper.insert(any(Recharge.class))).thenReturn(1);
        when(userMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        BigDecimal result = walletService.recharge(TEST_USER_ID, dto);

        assertEquals(new BigDecimal("53"), result);
    }

    @Test
    @DisplayName("充值赠送金额 - 200元送30元")
    void testRechargeBonus200() {
        RechargeDTO dto = new RechargeDTO();
        dto.setAmount(new BigDecimal("200"));

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(rechargeMapper.insert(any(Recharge.class))).thenReturn(1);
        when(userMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        BigDecimal result = walletService.recharge(TEST_USER_ID, dto);

        assertEquals(new BigDecimal("230"), result);
    }

    @Test
    @DisplayName("充值赠送金额 - 500元送100元")
    void testRechargeBonus500() {
        RechargeDTO dto = new RechargeDTO();
        dto.setAmount(new BigDecimal("500"));

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(rechargeMapper.insert(any(Recharge.class))).thenReturn(1);
        when(userMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        BigDecimal result = walletService.recharge(TEST_USER_ID, dto);

        assertEquals(new BigDecimal("600"), result);
    }

    @Test
    @DisplayName("充值赠送金额 - 30元无赠送")
    void testRechargeNoBonus() {
        RechargeDTO dto = new RechargeDTO();
        dto.setAmount(new BigDecimal("30"));

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(rechargeMapper.insert(any(Recharge.class))).thenReturn(1);
        when(userMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        BigDecimal result = walletService.recharge(TEST_USER_ID, dto);

        assertEquals(new BigDecimal("30"), result);
    }

    @Test
    @DisplayName("确认充值 - 成功")
    void testConfirmRechargeSuccess() {
        Recharge recharge = new Recharge();
        recharge.setId(1L);
        recharge.setOrderNo("TEST001");
        recharge.setUserId(TEST_USER_ID);
        recharge.setAmount(new BigDecimal("100"));
        recharge.setBonus(new BigDecimal("10"));
        recharge.setStatus(0);

        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(recharge);
        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(userMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);
        when(rechargeMapper.updateById(any(Recharge.class))).thenReturn(1);

        BigDecimal result = walletService.confirmRecharge(TEST_USER_ID, "TEST001");

        assertEquals(new BigDecimal("110"), result);
    }

    @Test
    @DisplayName("确认充值 - 订单不存在")
    void testConfirmRechargeNotFound() {
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> walletService.confirmRecharge(TEST_USER_ID, "NOTEXIST"));
        assertEquals(ErrorCode.NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("确认充值 - 订单已完成返回余额")
    void testConfirmRechargeAlreadyDone() {
        Recharge recharge = new Recharge();
        recharge.setId(1L);
        recharge.setOrderNo("TEST001");
        recharge.setUserId(TEST_USER_ID);
        recharge.setAmount(new BigDecimal("100"));
        recharge.setBonus(new BigDecimal("10"));
        recharge.setStatus(1);

        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(recharge);
        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);

        BigDecimal result = walletService.confirmRecharge(TEST_USER_ID, "TEST001");

        assertEquals(new BigDecimal("150"), result);
    }

    @Test
    @DisplayName("确认充值 - 订单已取消")
    void testConfirmRechargeCancelled() {
        Recharge recharge = new Recharge();
        recharge.setId(1L);
        recharge.setOrderNo("TEST001");
        recharge.setUserId(TEST_USER_ID);
        recharge.setAmount(new BigDecimal("100"));
        recharge.setBonus(new BigDecimal("10"));
        recharge.setStatus(2);

        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(recharge);

        BizException exception = assertThrows(BizException.class, () -> walletService.confirmRecharge(TEST_USER_ID, "TEST001"));
        assertEquals(ErrorCode.CONFLICT.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("获取余额 - 成功")
    void testGetBalanceSuccess() {
        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);

        BigDecimal balance = walletService.getBalance(TEST_USER_ID);

        assertEquals(new BigDecimal("150"), balance);
    }

    @Test
    @DisplayName("获取余额 - 用户不存在")
    void testGetBalanceUserNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> walletService.getBalance(999L));
        assertEquals(ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("获取余额详情 - 成功")
    void testGetBalanceDetailSuccess() {
        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);

        Map<String, BigDecimal> detail = walletService.getBalanceDetail(TEST_USER_ID);

        assertNotNull(detail);
        assertEquals(new BigDecimal("100"), detail.get("rechargeBalance"));
        assertEquals(new BigDecimal("50"), detail.get("giftBalance"));
        assertEquals(new BigDecimal("150"), detail.get("totalBalance"));
    }

    @Test
    @DisplayName("获取余额详情 - 用户余额为null时默认0")
    void testGetBalanceDetailNullBalance() {
        testUser.setRechargeBalance(null);
        testUser.setGiftBalance(null);

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);

        Map<String, BigDecimal> detail = walletService.getBalanceDetail(TEST_USER_ID);

        assertNotNull(detail);
        assertEquals(BigDecimal.ZERO, detail.get("rechargeBalance"));
        assertEquals(BigDecimal.ZERO, detail.get("giftBalance"));
        assertEquals(BigDecimal.ZERO, detail.get("totalBalance"));
    }

    @Test
    @DisplayName("获取充值记录列表 - 成功")
    void testGetRechargeListSuccess() {
        Page<Recharge> mockPage = new Page<>(1, 10);
        when(rechargeMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);

        Page<Recharge> result = walletService.getRechargeList(TEST_USER_ID, 1, 10);

        assertNotNull(result);
    }
}
