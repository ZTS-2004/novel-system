package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.entity.AuthorIncome;
import com.novel.entity.User;
import com.novel.entity.Withdrawal;
import com.novel.exception.BizException;
import com.novel.mapper.AuthorIncomeMapper;
import com.novel.mapper.UserMapper;
import com.novel.mapper.WithdrawalMapper;
import com.novel.service.NotificationService;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class IncomeServiceImplTest {

    @Mock
    private AuthorIncomeMapper authorIncomeMapper;

    @Mock
    private WithdrawalMapper withdrawalMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private IncomeServiceImpl incomeService;

    private User testAuthor;
    private AuthorIncome testIncome;
    private static final Long TEST_AUTHOR_ID = 1L;

    @BeforeAll
    static void initMybatisPlusCache() {
        MybatisPlusTestHelper.initCache();
    }

    @BeforeEach
    void setUp() {
        testAuthor = new User();
        testAuthor.setId(TEST_AUTHOR_ID);
        testAuthor.setUsername("author1");
        testAuthor.setBalance(new BigDecimal("200"));

        testIncome = new AuthorIncome();
        testIncome.setId(1L);
        testIncome.setAuthorId(TEST_AUTHOR_ID);
        testIncome.setNovelId(10L);
        testIncome.setAmount(new BigDecimal("100"));
        testIncome.setType("NOVEL_PURCHASE");
        testIncome.setStatus(1);
        testIncome.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("添加收入 - 成功")
    void testAddIncomeSuccess() {
        when(authorIncomeMapper.insert(any(AuthorIncome.class))).thenReturn(1);
        when(userMapper.selectById(TEST_AUTHOR_ID)).thenReturn(testAuthor);
        when(userMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        assertDoesNotThrow(() -> incomeService.addIncome(TEST_AUTHOR_ID, 10L, 1L, new BigDecimal("50"), "NOVEL_PURCHASE"));

        verify(authorIncomeMapper).insert(any(AuthorIncome.class));
        verify(userMapper).update(any(), any(LambdaUpdateWrapper.class));
    }

    @Test
    @DisplayName("添加收入 - 金额为null不操作")
    void testAddIncomeAmountNull() {
        incomeService.addIncome(TEST_AUTHOR_ID, 10L, 1L, null, "NOVEL_PURCHASE");

        verify(authorIncomeMapper, never()).insert(any(AuthorIncome.class));
    }

    @Test
    @DisplayName("添加收入 - 金额为零不操作")
    void testAddIncomeAmountZero() {
        incomeService.addIncome(TEST_AUTHOR_ID, 10L, 1L, BigDecimal.ZERO, "NOVEL_PURCHASE");

        verify(authorIncomeMapper, never()).insert(any(AuthorIncome.class));
    }

    @Test
    @DisplayName("添加收入 - 金额为负数不操作")
    void testAddIncomeAmountNegative() {
        incomeService.addIncome(TEST_AUTHOR_ID, 10L, 1L, new BigDecimal("-10"), "NOVEL_PURCHASE");

        verify(authorIncomeMapper, never()).insert(any(AuthorIncome.class));
    }

    @Test
    @DisplayName("添加收入 - 用户不存在仍插入收入记录")
    void testAddIncomeUserNotFound() {
        when(authorIncomeMapper.insert(any(AuthorIncome.class))).thenReturn(1);
        when(userMapper.selectById(TEST_AUTHOR_ID)).thenReturn(null);

        incomeService.addIncome(TEST_AUTHOR_ID, 10L, 1L, new BigDecimal("50"), "NOVEL_PURCHASE");

        verify(authorIncomeMapper).insert(any(AuthorIncome.class));
        verify(userMapper, never()).update(any(), any(LambdaUpdateWrapper.class));
    }

    @Test
    @DisplayName("获取总收入 - 成功")
    void testGetTotalIncomeSuccess() {
        when(authorIncomeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testIncome));

        BigDecimal total = incomeService.getTotalIncome(TEST_AUTHOR_ID);

        assertEquals(new BigDecimal("100"), total);
    }

    @Test
    @DisplayName("获取总收入 - 无收入记录")
    void testGetTotalIncomeNoRecords() {
        when(authorIncomeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        BigDecimal total = incomeService.getTotalIncome(TEST_AUTHOR_ID);

        assertEquals(BigDecimal.ZERO, total);
    }

    @Test
    @DisplayName("获取可提现收入 - 成功")
    void testGetAvailableIncomeSuccess() {
        AuthorIncome deduction = new AuthorIncome();
        deduction.setAmount(new BigDecimal("-20"));
        deduction.setType("WITHDRAWAL_DEDUCTION");

        when(authorIncomeMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(testIncome))
                .thenReturn(Arrays.asList(deduction));

        BigDecimal available = incomeService.getAvailableIncome(TEST_AUTHOR_ID);

        assertNotNull(available);
    }

    @Test
    @DisplayName("申请提现 - 成功")
    void testApplyWithdrawalSuccess() {
        when(authorIncomeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testIncome));
        when(withdrawalMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(withdrawalMapper.insert(any(Withdrawal.class))).thenReturn(1);

        assertDoesNotThrow(() -> incomeService.applyWithdrawal(
                TEST_AUTHOR_ID, new BigDecimal("100"), "工商银行", "6222021234567890123", "张三"));

        verify(withdrawalMapper).insert(any(Withdrawal.class));
    }

    @Test
    @DisplayName("申请提现 - 余额不足")
    void testApplyWithdrawalInsufficientBalance() {
        when(authorIncomeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(withdrawalMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        BizException exception = assertThrows(BizException.class, () ->
                incomeService.applyWithdrawal(TEST_AUTHOR_ID, new BigDecimal("30"), "工商银行", "6222021234567890123", "张三"));

        assertEquals(4001, exception.getCode());
    }

    @Test
    @DisplayName("申请提现 - 金额低于最低限额")
    void testApplyWithdrawalBelowMinimum() {
        when(authorIncomeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testIncome));
        when(withdrawalMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        BizException exception = assertThrows(BizException.class, () ->
                incomeService.applyWithdrawal(TEST_AUTHOR_ID, new BigDecimal("5"), "工商银行", "6222021234567890123", "张三"));

        assertEquals(400, exception.getCode());
        assertTrue(exception.getMessage().contains("10"));
    }

    @Test
    @DisplayName("申请提现 - 银行账号为空")
    void testApplyWithdrawalBankAccountEmpty() {
        when(authorIncomeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testIncome));
        when(withdrawalMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        BizException exception = assertThrows(BizException.class, () ->
                incomeService.applyWithdrawal(TEST_AUTHOR_ID, new BigDecimal("100"), "工商银行", "", "张三"));

        assertEquals(400, exception.getCode());
        assertTrue(exception.getMessage().contains("银行账号"));
    }

    @Test
    @DisplayName("申请提现 - 银行账号格式不正确")
    void testApplyWithdrawalBankAccountInvalid() {
        when(authorIncomeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testIncome));
        when(withdrawalMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        BizException exception = assertThrows(BizException.class, () ->
                incomeService.applyWithdrawal(TEST_AUTHOR_ID, new BigDecimal("100"), "工商银行", "123", "张三"));

        assertEquals(400, exception.getCode());
        assertTrue(exception.getMessage().contains("银行账号格式"));
    }

    @Test
    @DisplayName("申请提现 - 真实姓名为空")
    void testApplyWithdrawalRealNameEmpty() {
        when(authorIncomeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testIncome));
        when(withdrawalMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        BizException exception = assertThrows(BizException.class, () ->
                incomeService.applyWithdrawal(TEST_AUTHOR_ID, new BigDecimal("100"), "工商银行", "6222021234567890123", ""));

        assertEquals(400, exception.getCode());
        assertTrue(exception.getMessage().contains("真实姓名"));
    }

    @Test
    @DisplayName("获取收入列表 - 成功")
    void testGetIncomeListSuccess() {
        Page<AuthorIncome> mockPage = new Page<>(1, 10);
        when(authorIncomeMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);

        Page<AuthorIncome> result = incomeService.getIncomeList(TEST_AUTHOR_ID, 1, 10);

        assertNotNull(result);
    }

    @Test
    @DisplayName("审批提现 - 通过")
    void testApproveWithdrawalApproved() {
        Withdrawal withdrawal = new Withdrawal();
        withdrawal.setId(1L);
        withdrawal.setUserId(TEST_AUTHOR_ID);
        withdrawal.setAmount(new BigDecimal("30"));
        withdrawal.setStatus(0);
        withdrawal.setCreateTime(LocalDateTime.now());

        when(withdrawalMapper.selectById(1L)).thenReturn(withdrawal);
        when(withdrawalMapper.updateById(any(Withdrawal.class))).thenReturn(1);
        when(authorIncomeMapper.insert(any(AuthorIncome.class))).thenReturn(1);
        when(userMapper.selectById(TEST_AUTHOR_ID)).thenReturn(testAuthor);
        when(userMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        assertDoesNotThrow(() -> incomeService.approveWithdrawal(1L, 2L, true, null));

        verify(withdrawalMapper).updateById(any(Withdrawal.class));
        verify(authorIncomeMapper).insert(any(AuthorIncome.class));
    }

    @Test
    @DisplayName("审批提现 - 拒绝")
    void testApproveWithdrawalRejected() {
        Withdrawal withdrawal = new Withdrawal();
        withdrawal.setId(1L);
        withdrawal.setUserId(TEST_AUTHOR_ID);
        withdrawal.setAmount(new BigDecimal("30"));
        withdrawal.setStatus(0);
        withdrawal.setCreateTime(LocalDateTime.now());

        when(withdrawalMapper.selectById(1L)).thenReturn(withdrawal);
        when(withdrawalMapper.updateById(any(Withdrawal.class))).thenReturn(1);
        when(userMapper.selectById(TEST_AUTHOR_ID)).thenReturn(testAuthor);

        assertDoesNotThrow(() -> incomeService.approveWithdrawal(1L, 2L, false, "信息不完整"));

        verify(withdrawalMapper).updateById(any(Withdrawal.class));
    }

    @Test
    @DisplayName("审批提现 - 提现申请不存在")
    void testApproveWithdrawalNotFound() {
        when(withdrawalMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> incomeService.approveWithdrawal(999L, 2L, true, null));
        assertEquals(404, exception.getCode());
    }

    @Test
    @DisplayName("审批提现 - 申请已处理")
    void testApproveWithdrawalAlreadyProcessed() {
        Withdrawal withdrawal = new Withdrawal();
        withdrawal.setId(1L);
        withdrawal.setStatus(1);

        when(withdrawalMapper.selectById(1L)).thenReturn(withdrawal);

        BizException exception = assertThrows(BizException.class, () -> incomeService.approveWithdrawal(1L, 2L, true, null));
        assertEquals(400, exception.getCode());
        assertTrue(exception.getMessage().contains("已处理"));
    }
}
