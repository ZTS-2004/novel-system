package com.novel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.enums.PaymentStatusEnum;
import com.novel.common.enums.StatusEnum;
import com.novel.entity.Novel;
import com.novel.entity.Purchase;
import com.novel.entity.Recharge;
import com.novel.entity.User;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.mapper.RechargeMapper;
import com.novel.service.impl.OrderServiceImpl;
import com.novel.vo.OrderVO;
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
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 订单服务单元测试
 * 覆盖订单查询、订单详情等核心功能
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("订单服务测试")
class OrderServiceTest {

    @Mock
    private RechargeMapper rechargeMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @Mock
    private NovelMapper novelMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Recharge testRecharge;
    private Purchase testPurchase;
    private Novel testNovel;

    @BeforeEach
    void setUp() {
        testRecharge = new Recharge();
        testRecharge.setId(1L);
        testRecharge.setUserId(1L);
        testRecharge.setOrderNo("R1001");
        testRecharge.setAmount(new BigDecimal("100"));
        testRecharge.setBonus(new BigDecimal("10"));
        testRecharge.setStatus(PaymentStatusEnum.PAID.getCode());
        testRecharge.setCreateTime(java.time.LocalDateTime.now());

        testPurchase = new Purchase();
        testPurchase.setId(1L);
        testPurchase.setUserId(1L);
        testPurchase.setNovelId(10L);
        testPurchase.setAmount(new BigDecimal("50"));
        testPurchase.setStatus(StatusEnum.PURCHASE_PAID);
        testPurchase.setCreateTime(java.time.LocalDateTime.now().minusDays(1));
        testPurchase.setUpdateTime(java.time.LocalDateTime.now());

        testNovel = new Novel();
        testNovel.setId(10L);
        testNovel.setTitle("测试小说");
    }

    @Test
    @DisplayName("获取用户订单 - 仅充值订单")
    void getUserOrders_OnlyRecharge() {
        when(rechargeMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            Page<Recharge> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(testRecharge));
            page.setTotal(1);
            return page;
        });

        PageResult<OrderVO> result = orderService.getUserOrders(1L, 1, 1, 20);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getList().size());
        assertEquals(1, result.getList().get(0).getOrderType());
        assertEquals("R1001", result.getList().get(0).getOrderNo());
    }

    @Test
    @DisplayName("获取用户订单 - 仅购买订单")
    void getUserOrders_OnlyPurchase() {
        when(purchaseMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            Page<Purchase> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(testPurchase));
            page.setTotal(1);
            return page;
        });
        when(novelMapper.selectBatchIds(anySet())).thenReturn(Arrays.asList(testNovel));

        PageResult<OrderVO> result = orderService.getUserOrders(1L, 2, 1, 20);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getList().size());
        assertEquals(2, result.getList().get(0).getOrderType());
        assertEquals("测试小说", result.getList().get(0).getNovelTitle());
    }

    @Test
    @DisplayName("获取用户订单 - 混合订单")
    void getUserOrders_Mixed() {
        when(rechargeMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            Page<Recharge> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(testRecharge));
            page.setTotal(1);
            return page;
        });
        when(purchaseMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            Page<Purchase> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(testPurchase));
            page.setTotal(1);
            return page;
        });
        when(novelMapper.selectBatchIds(anySet())).thenReturn(Arrays.asList(testNovel));

        PageResult<OrderVO> result = orderService.getUserOrders(1L, null, 1, 20);

        assertNotNull(result);
        assertEquals(2, result.getTotal());
        assertTrue(result.getList().size() <= 2);
    }

    @Test
    @DisplayName("获取用户订单 - 无订单")
    void getUserOrders_NoOrders() {
        when(rechargeMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            Page<Recharge> page = invocation.getArgument(0);
            page.setRecords(Collections.emptyList());
            page.setTotal(0);
            return page;
        });

        PageResult<OrderVO> result = orderService.getUserOrders(1L, 1, 1, 20);

        assertNotNull(result);
        assertEquals(0, result.getTotal());
        assertTrue(result.getList().isEmpty());
    }

    @Test
    @DisplayName("获取订单详情 - 充值订单")
    void getOrderDetail_RechargeOrder() {
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);

        OrderVO result = orderService.getOrderDetail(1L, "R1001");

        assertNotNull(result);
        assertEquals(1, result.getOrderType());
        assertEquals("R1001", result.getOrderNo());
        assertEquals(new BigDecimal("100"), result.getAmount());
    }

    @Test
    @DisplayName("获取订单详情 - 购买订单")
    void getOrderDetail_PurchaseOrder() {
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(purchaseMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testPurchase);
        when(novelMapper.selectById(10L)).thenReturn(testNovel);

        OrderVO result = orderService.getOrderDetail(1L, "P1");

        assertNotNull(result);
        assertEquals(2, result.getOrderType());
        assertEquals("P1", result.getOrderNo());
        assertEquals("测试小说", result.getNovelTitle());
    }

    @Test
    @DisplayName("获取订单详情 - 订单不存在")
    void getOrderDetail_OrderNotFound() {
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(purchaseMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        OrderVO result = orderService.getOrderDetail(1L, "R9999");

        assertNull(result);
    }

    @Test
    @DisplayName("获取用户订单 - 分页边界值")
    void getUserOrders_PaginationBoundary() {
        when(rechargeMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            Page<Recharge> page = invocation.getArgument(0);
            page.setRecords(Collections.emptyList());
            page.setTotal(0);
            return page;
        });

        PageResult<OrderVO> result = orderService.getUserOrders(1L, 1, 1000, 20);

        assertNotNull(result);
        assertEquals(0, result.getTotal());
    }

    @Test
    @DisplayName("获取用户订单 - 购买订单无小说信息")
    void getUserOrders_PurchaseWithoutNovel() {
        when(purchaseMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            Page<Purchase> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(testPurchase));
            page.setTotal(1);
            return page;
        });
        when(novelMapper.selectBatchIds(anySet())).thenReturn(Collections.emptyList());

        PageResult<OrderVO> result = orderService.getUserOrders(1L, 2, 1, 20);

        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertNull(result.getList().get(0).getNovelTitle());
    }

    @Test
    @DisplayName("充值状态文本转换")
    void rechargeStatusText() {
        Recharge pendingRecharge = new Recharge();
        pendingRecharge.setId(2L);
        pendingRecharge.setUserId(1L);
        pendingRecharge.setOrderNo("R1002");
        pendingRecharge.setAmount(new BigDecimal("50"));
        pendingRecharge.setStatus(0);
        pendingRecharge.setCreateTime(java.time.LocalDateTime.now());

        Recharge cancelledRecharge = new Recharge();
        cancelledRecharge.setId(3L);
        cancelledRecharge.setUserId(1L);
        cancelledRecharge.setOrderNo("R1003");
        cancelledRecharge.setAmount(new BigDecimal("30"));
        cancelledRecharge.setStatus(2);
        cancelledRecharge.setCreateTime(java.time.LocalDateTime.now());

        when(rechargeMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            Page<Recharge> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(pendingRecharge, cancelledRecharge));
            page.setTotal(2);
            return page;
        });

        PageResult<OrderVO> result = orderService.getUserOrders(1L, 1, 1, 20);

        assertNotNull(result);
        assertEquals(2, result.getList().size());
        assertEquals("待支付", result.getList().get(0).getStatusText());
        assertEquals("已取消", result.getList().get(1).getStatusText());
    }

    @Test
    @DisplayName("购买状态文本转换")
    void purchaseStatusText() {
        Purchase pendingPurchase = new Purchase();
        pendingPurchase.setId(2L);
        pendingPurchase.setUserId(1L);
        pendingPurchase.setNovelId(10L);
        pendingPurchase.setAmount(new BigDecimal("50"));
        pendingPurchase.setStatus(0);
        pendingPurchase.setCreateTime(java.time.LocalDateTime.now());

        Purchase cancelledPurchase = new Purchase();
        cancelledPurchase.setId(3L);
        cancelledPurchase.setUserId(1L);
        cancelledPurchase.setNovelId(10L);
        cancelledPurchase.setAmount(new BigDecimal("30"));
        cancelledPurchase.setStatus(2);
        cancelledPurchase.setCancelReason("用户取消");
        cancelledPurchase.setCreateTime(java.time.LocalDateTime.now());

        when(purchaseMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            Page<Purchase> page = invocation.getArgument(0);
            page.setRecords(Arrays.asList(pendingPurchase, cancelledPurchase));
            page.setTotal(2);
            return page;
        });
        when(novelMapper.selectBatchIds(anySet())).thenReturn(Arrays.asList(testNovel));

        PageResult<OrderVO> result = orderService.getUserOrders(1L, 2, 1, 20);

        assertNotNull(result);
        assertEquals(2, result.getList().size());
        assertEquals("待付款", result.getList().get(0).getStatusText());
        assertEquals("已取消", result.getList().get(1).getStatusText());
        assertEquals("用户取消", result.getList().get(1).getCancelReason());
    }
}
