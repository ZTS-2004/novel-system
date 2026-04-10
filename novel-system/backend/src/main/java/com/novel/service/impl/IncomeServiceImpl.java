package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.enums.WithdrawalStatusEnum;
import com.novel.entity.AuthorIncome;
import com.novel.entity.User;
import com.novel.entity.Withdrawal;
import com.novel.exception.BizException;
import com.novel.mapper.AuthorIncomeMapper;
import com.novel.mapper.UserMapper;
import com.novel.mapper.WithdrawalMapper;
import com.novel.service.IncomeService;
import com.novel.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class IncomeServiceImpl implements IncomeService {

    @Autowired
    private AuthorIncomeMapper authorIncomeMapper;

    @Autowired
    private WithdrawalMapper withdrawalMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired(required = false)
    private NotificationService notificationService;

    @Override
    public void addIncome(Long authorId, Long novelId, Long orderId, BigDecimal amount, String type) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        AuthorIncome income = new AuthorIncome();
        income.setAuthorId(authorId);
        income.setNovelId(novelId);
        income.setOrderId(orderId);
        income.setAmount(amount);
        income.setType(type);
        income.setStatus(1);
        income.setCreateTime(LocalDateTime.now());
        authorIncomeMapper.insert(income);
        User author = userMapper.selectById(authorId);
        if (author != null) {
            BigDecimal currentBalance = author.getBalance() != null ? author.getBalance() : BigDecimal.ZERO;
            BigDecimal newBalance = currentBalance.add(amount);
            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getId, authorId).set(User::getBalance, newBalance);
            userMapper.update(null, updateWrapper);
        }
    }

    @Override
    public BigDecimal getTotalIncome(Long authorId) {
        LambdaQueryWrapper<AuthorIncome> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorIncome::getAuthorId, authorId);
        return authorIncomeMapper.selectList(wrapper).stream()
                .map(AuthorIncome::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal getAvailableIncome(Long authorId) {
        BigDecimal totalIncome = getTotalIncome(authorId);
        LambdaQueryWrapper<AuthorIncome> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorIncome::getAuthorId, authorId);
        wrapper.eq(AuthorIncome::getType, "WITHDRAWAL_DEDUCTION");
        BigDecimal deducted = authorIncomeMapper.selectList(wrapper).stream()
                .map(AuthorIncome::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return totalIncome.add(deducted).max(BigDecimal.ZERO);
    }

    @Override
    public Page<AuthorIncome> getIncomeList(Long authorId, int page, int size) {
        Page<AuthorIncome> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AuthorIncome> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorIncome::getAuthorId, authorId)
                .orderByDesc(AuthorIncome::getCreateTime);
        return authorIncomeMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Transactional
    public void applyWithdrawal(Long userId, BigDecimal amount, String bankName, String bankAccount, String realName) {
        BigDecimal available = getAvailableIncome(userId);
        if (available.compareTo(amount) < 0) {
            throw new BizException(4001, "可提现余额不足");
        }
        if (amount.compareTo(new BigDecimal("10")) < 0) {
            throw new BizException(400, "最低提现金额为10元");
        }
        if (bankAccount == null || bankAccount.trim().isEmpty()) {
            throw new BizException(400, "银行账号不能为空");
        }
        if (!bankAccount.matches("\\d{16,19}")) {
            throw new BizException(400, "银行账号格式不正确");
        }
        if (realName == null || realName.trim().isEmpty()) {
            throw new BizException(400, "真实姓名不能为空");
        }
        if (realName.length() > 50) {
            throw new BizException(400, "姓名过长");
        }
        Withdrawal withdrawal = new Withdrawal();
        withdrawal.setUserId(userId);
        withdrawal.setAmount(amount);
        withdrawal.setBankName(bankName);
        withdrawal.setBankAccount(bankAccount);
        withdrawal.setRealName(realName);
        withdrawal.setStatus(WithdrawalStatusEnum.PENDING.getCode());
        withdrawal.setCreateTime(LocalDateTime.now());
        withdrawal.setUpdateTime(LocalDateTime.now());
        withdrawalMapper.insert(withdrawal);
    }

    @Override
    public Page<Withdrawal> getWithdrawalList(Long userId, int page, int size) {
        Page<Withdrawal> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Withdrawal> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Withdrawal::getUserId, userId)
                .orderByDesc(Withdrawal::getCreateTime);
        return withdrawalMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public Page<Withdrawal> getPendingWithdrawals(int page, int size) {
        Page<Withdrawal> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Withdrawal> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Withdrawal::getStatus, WithdrawalStatusEnum.PENDING.getCode())
                .orderByAsc(Withdrawal::getCreateTime);
        return withdrawalMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public Page<Withdrawal> getWithdrawalHistory(Long userId, int page, int size) {
        Page<Withdrawal> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Withdrawal> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Withdrawal::getUserId, userId)
                .orderByDesc(Withdrawal::getCreateTime);
        return withdrawalMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Transactional
    public void approveWithdrawal(Long id, Long adminId, boolean approved, String reason) {
        Withdrawal withdrawal = withdrawalMapper.selectById(id);
        if (withdrawal == null) {
            throw new BizException(404, "提现申请不存在");
        }
        if (withdrawal.getStatus() != WithdrawalStatusEnum.PENDING.getCode()) {
            throw new BizException(400, "该申请已处理");
        }
        withdrawal.setAdminId(adminId);
        withdrawal.setUpdateTime(LocalDateTime.now());
        if (approved) {
            withdrawal.setStatus(WithdrawalStatusEnum.APPROVED.getCode());
            withdrawal.setReason(null);
            AuthorIncome deduction = new AuthorIncome();
            deduction.setAuthorId(withdrawal.getUserId());
            deduction.setNovelId(null);
            deduction.setOrderId(withdrawal.getId());
            deduction.setAmount(withdrawal.getAmount().negate());
            deduction.setType("WITHDRAWAL_DEDUCTION");
            deduction.setStatus(1);
            deduction.setCreateTime(LocalDateTime.now());
            authorIncomeMapper.insert(deduction);
        } else {
            withdrawal.setStatus(WithdrawalStatusEnum.REJECTED.getCode());
            withdrawal.setReason(reason);
        }
        withdrawalMapper.updateById(withdrawal);

        if (notificationService != null) {
            User user = userMapper.selectById(withdrawal.getUserId());
            if (user != null) {
                String title = approved ? "提现申请通过" : "提现申请被拒绝";
                String content = approved
                        ? "您的提现申请已通过，金额：" + withdrawal.getAmount() + "元"
                        : "您的提现申请被拒绝。拒绝理由：" + reason;
                notificationService.sendNotification(
                    withdrawal.getUserId(),
                    "WITHDRAWAL",
                    title,
                    content,
                    withdrawal.getId(),
                    "WITHDRAWAL"
                );
            }
        }
    }
}
