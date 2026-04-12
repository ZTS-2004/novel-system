package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.common.PageResult;
import com.novel.entity.Novel;
import com.novel.entity.Purchase;
import com.novel.entity.Recharge;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.mapper.RechargeMapper;
import com.novel.vo.OrderVO;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceImplTest {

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
    private static final Long TEST_USER_ID = 1L;

    @BeforeAll
    static void initMybatisPlusCache() {
        MybatisPlusTestHelper.initCache();
    }

    @BeforeEach
    void setUp() {
        testRecharge = new Recharge();
        testRecharge.setId(1L);
        testRecharge.setUserId(TEST_USER_ID);
        testRecharge.setOrderNo("RCH20260412001");
        testRecharge.setAmount(new BigDecimal("100"));
        testRecharge.setBonus(new BigDecimal("10"));
        testRecharge.setStatus(1);
        testRecharge.setCreateTime(LocalDateTime.now());

        testNovel = new Novel();
        testNovel.setId(10L);
        testNovel.setTitle("斗破苍穹");
        testNovel.setAuthorId(99L);

        testPurchase = new Purchase();
        testPurchase.setId(2L);
        testPurchase.setUserId(TEST_USER_ID);
        testPurchase.setNovelId(10L);
        testPurchase.setAmount(new BigDecimal("50"));
        testPurchase.setStatus(1);
        testPurchase.setCancelReason(null);
        testPurchase.setCreateTime(LocalDateTime.now());
        testPurchase.setUpdateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("获取用户订单列表 - 全部订单")
    void testGetUserOrdersAll() {
        when(rechargeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testRecharge));
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testPurchase));
        when(novelMapper.selectBatchIds(anyList())).thenReturn(Arrays.asList(testNovel));

        PageResult<OrderVO> result = orderService.getUserOrders(TEST_USER_ID, null, 1, 10);

        assertNotNull(result);
        assertEquals(2, result.getRecords().size());
        assertEquals(2, result.getTotal());
    }

    @Test
    @DisplayName("获取用户订单列表 - 仅充值订单(status=1)")
    void testGetUserOrdersRechargeOnly() {
        when(rechargeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testRecharge));

        PageResult<OrderVO> result = orderService.getUserOrders(TEST_USER_ID, 1, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals(1, result.getRecords().get(0).getOrderType());
        assertEquals("RCH20260412001", result.getRecords().get(0).getOrderNo());
    }

    @Test
    @DisplayName("获取用户订单列表 - 仅购买订单(status=2)")
    void testGetUserOrdersPurchaseOnly() {
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testPurchase));
        when(novelMapper.selectBatchIds(anyList())).thenReturn(Arrays.asList(testNovel));

        PageResult<OrderVO> result = orderService.getUserOrders(TEST_USER_ID, 2, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals(2, result.getRecords().get(0).getOrderType());
    }

    @Test
    @DisplayName("获取用户订单列表 - 空列表")
    void testGetUserOrdersEmpty() {
        when(rechargeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        PageResult<OrderVO> result = orderService.getUserOrders(TEST_USER_ID, null, 1, 10);

        assertNotNull(result);
        assertTrue(result.getRecords().isEmpty());
        assertEquals(0, result.getTotal());
    }

    @Test
    @DisplayName("获取用户订单列表 - 分页查询第二页为空")
    void testGetUserOrdersSecondPageEmpty() {
        when(rechargeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testRecharge));
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        PageResult<OrderVO> result = orderService.getUserOrders(TEST_USER_ID, 1, 2, 10);

        assertNotNull(result);
        assertTrue(result.getRecords().isEmpty());
    }

    @Test
    @DisplayName("获取订单详情 - 充值订单")
    void testGetOrderDetailRecharge() {
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);

        OrderVO result = orderService.getOrderDetail(TEST_USER_ID, "RCH20260412001");

        assertNotNull(result);
        assertEquals(1, result.getOrderType());
        assertEquals("RCH20260412001", result.getOrderNo());
        assertEquals(new BigDecimal("100"), result.getAmount());
        assertEquals("已完成", result.getStatusText());
    }

    @Test
    @DisplayName("获取订单详情 - 购买订单")
    void testGetOrderDetailPurchase() {
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testPurchase));
        when(novelMapper.selectById(10L)).thenReturn(testNovel);

        OrderVO result = orderService.getOrderDetail(TEST_USER_ID, "P2");

        assertNotNull(result);
        assertEquals(2, result.getOrderType());
        assertEquals("斗破苍穹", result.getNovelTitle());
    }

    @Test
    @DisplayName("获取订单详情 - 订单不存在")
    void testGetOrderDetailNotFound() {
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        OrderVO result = orderService.getOrderDetail(TEST_USER_ID, "NOTEXIST");

        assertNull(result);
    }

    @Test
    @DisplayName("充值状态文本 - 待支付")
    void testRechargeStatusTextPending() {
        testRecharge.setStatus(0);
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);

        OrderVO result = orderService.getOrderDetail(TEST_USER_ID, "RCH20260412001");

        assertNotNull(result);
        assertEquals("待支付", result.getStatusText());
    }

    @Test
    @DisplayName("充值状态文本 - 已取消")
    void testRechargeStatusTextCancelled() {
        testRecharge.setStatus(2);
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testRecharge);

        OrderVO result = orderService.getOrderDetail(TEST_USER_ID, "RCH20260412001");

        assertNotNull(result);
        assertEquals("已取消", result.getStatusText());
    }

    @Test
    @DisplayName("购买状态文本 - 待付款")
    void testPurchaseStatusTextPending() {
        testPurchase.setStatus(0);
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testPurchase));
        when(novelMapper.selectById(10L)).thenReturn(testNovel);

        OrderVO result = orderService.getOrderDetail(TEST_USER_ID, "P2");

        assertNotNull(result);
        assertEquals("待付款", result.getStatusText());
    }

    @Test
    @DisplayName("购买订单 - 小说信息为空时标题为null")
    void testPurchaseOrderNovelNull() {
        when(rechargeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testPurchase));
        when(novelMapper.selectById(10L)).thenReturn(null);

        OrderVO result = orderService.getOrderDetail(TEST_USER_ID, "P2");

        assertNotNull(result);
        assertNull(result.getNovelTitle());
    }

    @Test
    @DisplayName("获取用户订单列表 - status为其他值时查询全部")
    void testGetUserOrdersUnknownStatus() {
        when(rechargeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testRecharge));
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testPurchase));
        when(novelMapper.selectBatchIds(anyList())).thenReturn(Arrays.asList(testNovel));

        PageResult<OrderVO> result = orderService.getUserOrders(TEST_USER_ID, 99, 1, 10);

        assertNotNull(result);
        assertEquals(2, result.getRecords().size());
    }
}
