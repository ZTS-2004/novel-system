package com.novel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.PaymentChannelEnum;
import com.novel.common.enums.PaymentStatusEnum;
import com.novel.dto.PaymentCallbackDTO;
import com.novel.dto.RechargeDTO;
import com.novel.entity.Recharge;
import com.novel.entity.RechargePackage;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.RechargeMapper;
import com.novel.mapper.RechargePackageMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.impl.WalletServiceImpl;
import com.novel.utils.DistributedLockUtil;
import com.novel.vo.RechargeOrderVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 钱包服务单元测试
 * 覆盖充值订单创建、支付回调、订单查询、取消等核心功能
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("钱包服务测试")
class WalletServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private RechargeMapper rechargeMapper;

    @Mock
    private RechargePackageMapper rechargePackageMapper;

    @Mock
    private DistributedLockUtil distributedLockUtil;

    @Spy
    @InjectMocks
    private WalletServiceImpl walletService;

    private User testUser;
    private RechargeDTO rechargeDTO;
    private Recharge testRecharge;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRechargeBalance(new BigDecimal("100"));
        testUser.setGiftBalance(new BigDecimal("50"));
        testUser.setBalance(new BigDecimal("150"));

        rechargeDTO = new RechargeDTO();
        rechargeDTO.setAmount(new BigDecimal("100"));
        rechargeDTO.setPaymentChannel(PaymentChannelEnum.BALANCE.getCode());

        testRecharge = new Recharge();
        testRecharge.setId(1L);
        testRecharge.setUserId(1L);
        testRecharge.setOrderNo("RC12345678901234567890");
        testRecharge.setAmount(new BigDecimal("100"));
        testRecharge.setBonus(new BigDecimal("10"));
        testRecharge.setActualAmount(new BigDecimal("110"));
        testRecharge.setStatus(PaymentStatusEnum.PENDING.getCode());
        testRecharge.setPaymentChannel(PaymentChannelEnum.BALANCE.getCode());
        testRecharge.setCreateTime(LocalDateTime.now());
        testRecharge.setExpireTime(LocalDateTime.now().plusMinutes(30));
    }

    @Test
    @DisplayName("创建充值订单 - 余额支付成功")
    void createRechargeOrder_BalancePaymentSuccess() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(rechargeMapper.insert(any(Recharge.class))).thenReturn(1);
        when(rechargePackageMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        doNothing().when(walletService).doRechargeWithRetry(anyLong(), any(BigDecimal.class), any(BigDecimal.class));

        RechargeOrderVO result = walletService.createRechargeOrder(1L, rechargeDTO);

        assertNotNull(result);
        assertEquals(PaymentStatusEnum.PAID.getCode(), result.getStatus());
        assertEquals(new BigDecimal("100"), result.getAmount());
        verify(rechargeMapper).insert(any(Recharge.class));
    }

    @Test
    @DisplayName("创建充值订单 - 金额为空")
    void createRechargeOrder_NullAmount() {
        rechargeDTO.setAmount(null);

        assertThrows(BizException.class, () -> walletService.createRechargeOrder(1L, rechargeDTO));
    }

    @Test
    @DisplayName("创建充值订单 - 金额为负数")
    void createRechargeOrder_NegativeAmount() {
        rechargeDTO.setAmount(new BigDecimal("-100"));

        assertThrows(BizException.class, () -> walletService.createRechargeOrder(1L, rechargeDTO));
    }

    @Test
    @DisplayName("创建充值订单 - 用户不存在")
    void createRechargeOrder_UserNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> walletService.createRechargeOrder(999L, rechargeDTO));
    }

    @Test
    @DisplayName("创建充值订单 - 不支持的支付通道")
    void createRechargeOrder_UnsupportedPaymentChannel() {
        rechargeDTO.setPaymentChannel("UNSUPPORTED");

        assertThrows(BizException.class, () -> walletService.createRechargeOrder(1L, rechargeDTO));
    }

    @Test
    @DisplayName("创建充值订单 - 使用套餐")
    void createRechargeOrder_WithPackage() {
        rechargeDTO.setPackageId(1L);
        rechargeDTO.setAmount(new BigDecimal("50"));

        RechargePackage pkg = new RechargePackage();
        pkg.setId(1L);
        pkg.setPrice(new BigDecimal("50"));
        pkg.setBonusCoins(20);
        pkg.setStatus(1);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(rechargePackageMapper.selectById(1L)).thenReturn(pkg);
        when(rechargePackageMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(rechargeMapper.insert(any(Recharge.class))).thenReturn(1);
        doNothing().when(walletService).doRechargeWithRetry(anyLong(), any(BigDecimal.class), any(BigDecimal.class));

        RechargeOrderVO result = walletService.createRechargeOrder(1L, rechargeDTO);

        assertNotNull(result);
        assertEquals(new BigDecimal("50"), result.getAmount());
    }

    @Test
    @DisplayName("创建充值订单 - 默认支付通道")
    void createRechargeOrder_DefaultPaymentChannel() {
        rechargeDTO.setPaymentChannel(null);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(rechargeMapper.insert(any(Recharge.class))).thenReturn(1);
        when(rechargePackageMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        doNothing().when(walletService).doRechargeWithRetry(anyLong(), any(BigDecimal.class), any(BigDecimal.class));

        RechargeOrderVO result = walletService.createRechargeOrder(1L, rechargeDTO);

        assertNotNull(result);
        verify(rechargeMapper).insert(argThat(recharge ->
                PaymentChannelEnum.BALANCE.getCode().equals(recharge.getPaymentChannel())
        ));
    }

    @Test
    @DisplayName("查询支付状态 - 订单存在")
    void queryPaymentStatus_OrderExists() {
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);

        RechargeOrderVO result = walletService.queryPaymentStatus(1L, "RC12345678901234567890");

        assertNotNull(result);
        assertEquals("RC12345678901234567890", result.getOrderNo());
    }

    @Test
    @DisplayName("查询支付状态 - 订单不存在")
    void queryPaymentStatus_OrderNotFound() {
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThrows(BizException.class, () -> walletService.queryPaymentStatus(1L, "RC99999999999999999999"));
    }

    @Test
    @DisplayName("查询支付状态 - 订单已过期")
    void queryPaymentStatus_ExpiredOrder() {
        testRecharge.setExpireTime(LocalDateTime.now().minusMinutes(10));
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);
        when(rechargeMapper.updateById(any(Recharge.class))).thenReturn(1);

        RechargeOrderVO result = walletService.queryPaymentStatus(1L, "RC12345678901234567890");

        assertNotNull(result);
        assertEquals(PaymentStatusEnum.EXPIRED.getCode(), result.getStatus());
    }

    @Test
    @DisplayName("取消充值订单 - 成功")
    void cancelRechargeOrder_Success() {
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);
        when(rechargeMapper.updateById(any(Recharge.class))).thenReturn(1);

        boolean result = walletService.cancelRechargeOrder(1L, "RC12345678901234567890");

        assertTrue(result);
        verify(rechargeMapper).updateById(argThat(recharge ->
                recharge.getStatus() == PaymentStatusEnum.CANCELLED.getCode()
        ));
    }

    @Test
    @DisplayName("取消充值订单 - 订单不存在")
    void cancelRechargeOrder_OrderNotFound() {
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThrows(BizException.class, () -> walletService.cancelRechargeOrder(1L, "RC99999999999999999999"));
    }

    @Test
    @DisplayName("取消充值订单 - 非待支付状态")
    void cancelRechargeOrder_NotPendingStatus() {
        testRecharge.setStatus(PaymentStatusEnum.PAID.getCode());
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);

        assertThrows(BizException.class, () -> walletService.cancelRechargeOrder(1L, "RC12345678901234567890"));
    }

    @Test
    @DisplayName("取消过期订单 - 成功")
    void cancelExpiredOrder_Success() {
        testRecharge.setExpireTime(LocalDateTime.now().minusMinutes(10));
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);
        when(rechargeMapper.updateById(any(Recharge.class))).thenReturn(1);

        boolean result = walletService.cancelExpiredOrder("RC12345678901234567890");

        assertTrue(result);
        verify(rechargeMapper).updateById(argThat(recharge ->
                recharge.getStatus() == PaymentStatusEnum.EXPIRED.getCode()
        ));
    }

    @Test
    @DisplayName("取消过期订单 - 未过期")
    void cancelExpiredOrder_NotExpired() {
        testRecharge.setExpireTime(LocalDateTime.now().plusMinutes(10));
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);

        boolean result = walletService.cancelExpiredOrder("RC12345678901234567890");

        assertFalse(result);
    }

    @Test
    @DisplayName("支付回调 - 成功场景")
    void processPaymentCallback_Success() {
        PaymentCallbackDTO callbackDTO = new PaymentCallbackDTO();
        callbackDTO.setOrderNo("RC12345678901234567890");
        callbackDTO.setPaymentStatus(PaymentStatusEnum.PAID.getCode());
        callbackDTO.setThirdPartyOrderNo("THIRD123");
        callbackDTO.setPaymentMethod("ALIPAY");

        // 设置订单为PAYING状态，以便可以流转到PAID
        testRecharge.setStatus(PaymentStatusEnum.PAYING.getCode());
        
        when(distributedLockUtil.tryLock(anyString(), anyLong(), anyLong(), any())).thenReturn("lock123");
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(rechargePackageMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        doNothing().when(walletService).doRechargeWithRetry(anyLong(), any(BigDecimal.class), any(BigDecimal.class));
        when(rechargeMapper.updateById(any(Recharge.class))).thenReturn(1);

        RechargeOrderVO result = walletService.processPaymentCallback(callbackDTO);

        assertNotNull(result);
        assertEquals(PaymentStatusEnum.PAID.getCode(), result.getStatus());
        verify(distributedLockUtil).unlock(anyString(), anyString());
    }

    @Test
    @DisplayName("支付回调 - 订单不存在")
    void processPaymentCallback_OrderNotFound() {
        PaymentCallbackDTO callbackDTO = new PaymentCallbackDTO();
        callbackDTO.setOrderNo("RC12345678901234567890");
        callbackDTO.setPaymentStatus(PaymentStatusEnum.PAID.getCode());

        when(distributedLockUtil.tryLock(anyString(), anyLong(), anyLong(), any())).thenReturn("lock123");
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThrows(BizException.class, () -> walletService.processPaymentCallback(callbackDTO));
    }

    @Test
    @DisplayName("支付回调 - 重复支付")
    void processPaymentCallback_AlreadyPaid() {
        PaymentCallbackDTO callbackDTO = new PaymentCallbackDTO();
        callbackDTO.setOrderNo("RC12345678901234567890");
        callbackDTO.setPaymentStatus(PaymentStatusEnum.PAID.getCode());

        testRecharge.setStatus(PaymentStatusEnum.PAID.getCode());

        when(distributedLockUtil.tryLock(anyString(), anyLong(), anyLong(), any())).thenReturn("lock123");
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);

        RechargeOrderVO result = walletService.processPaymentCallback(callbackDTO);

        assertNotNull(result);
        assertEquals(PaymentStatusEnum.PAID.getCode(), result.getStatus());
    }

    @Test
    @DisplayName("支付回调 - 状态流转不合法")
    void processPaymentCallback_InvalidStatusTransition() {
        PaymentCallbackDTO callbackDTO = new PaymentCallbackDTO();
        callbackDTO.setOrderNo("RC12345678901234567890");
        callbackDTO.setPaymentStatus(PaymentStatusEnum.PAID.getCode());

        // 已取消的订单不能流转到已支付
        testRecharge.setStatus(PaymentStatusEnum.CANCELLED.getCode());

        when(distributedLockUtil.tryLock(anyString(), anyLong(), anyLong(), any())).thenReturn("lock123");
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);

        assertThrows(BizException.class, () -> walletService.processPaymentCallback(callbackDTO));
    }

    @Test
    @DisplayName("支付回调 - 获取锁失败")
    void processPaymentCallback_LockFailed() {
        PaymentCallbackDTO callbackDTO = new PaymentCallbackDTO();
        callbackDTO.setOrderNo("RC12345678901234567890");
        callbackDTO.setPaymentStatus(PaymentStatusEnum.PAID.getCode());

        when(distributedLockUtil.tryLock(anyString(), anyLong(), anyLong(), any())).thenReturn(null);

        assertThrows(BizException.class, () -> walletService.processPaymentCallback(callbackDTO));
    }

    @Test
    @DisplayName("计算奖励 - 50元")
    void calculateBonus_50Yuan() {
        rechargeDTO.setAmount(new BigDecimal("50"));
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(rechargeMapper.insert(any(Recharge.class))).thenReturn(1);
        when(rechargePackageMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        doNothing().when(walletService).doRechargeWithRetry(anyLong(), any(BigDecimal.class), any(BigDecimal.class));

        RechargeOrderVO result = walletService.createRechargeOrder(1L, rechargeDTO);

        assertNotNull(result);
        assertEquals(new BigDecimal("3"), result.getBonus());
    }

    @Test
    @DisplayName("计算奖励 - 100元")
    void calculateBonus_100Yuan() {
        rechargeDTO.setAmount(new BigDecimal("100"));
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(rechargeMapper.insert(any(Recharge.class))).thenReturn(1);
        when(rechargePackageMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        doNothing().when(walletService).doRechargeWithRetry(anyLong(), any(BigDecimal.class), any(BigDecimal.class));

        RechargeOrderVO result = walletService.createRechargeOrder(1L, rechargeDTO);

        assertNotNull(result);
        assertEquals(new BigDecimal("10"), result.getBonus());
    }

    @Test
    @DisplayName("计算奖励 - 200元")
    void calculateBonus_200Yuan() {
        rechargeDTO.setAmount(new BigDecimal("200"));
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(rechargeMapper.insert(any(Recharge.class))).thenReturn(1);
        when(rechargePackageMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        doNothing().when(walletService).doRechargeWithRetry(anyLong(), any(BigDecimal.class), any(BigDecimal.class));

        RechargeOrderVO result = walletService.createRechargeOrder(1L, rechargeDTO);

        assertNotNull(result);
        assertEquals(new BigDecimal("30"), result.getBonus());
    }
}
