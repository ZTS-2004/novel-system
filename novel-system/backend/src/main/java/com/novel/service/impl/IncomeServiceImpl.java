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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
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
        addIncomeDetailed(authorId, novelId, orderId, amount, BigDecimal.ZERO, null, null, null, type, "RECHARGE");
    }

    @Override
    @Transactional
    public void addIncomeDetailed(Long authorId, Long novelId, Long orderId, BigDecimal amount, BigDecimal platformAmount,
                                  Long userId, String novelTitle, Long chapterId, String type, String source) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("[收益] 收益金额无效，跳过 - authorId={}, amount={}", authorId, amount);
            return;
        }

        AuthorIncome income = new AuthorIncome();
        income.setAuthorId(authorId);
        income.setNovelId(novelId);
        income.setOrderId(orderId);
        income.setAmount(amount);
        income.setPlatformAmount(platformAmount != null ? platformAmount : BigDecimal.ZERO);
        income.setType(type);
        income.setStatus(1);
        income.setUserId(userId);
        income.setNovelTitle(novelTitle);
        income.setChapterId(chapterId);
        income.setSource(source);
        income.setSettleStatus(0);
        income.setCreateTime(LocalDateTime.now());
        authorIncomeMapper.insert(income);
        log.debug("[收益] 收益记录创建成功 - incomeId={}", income.getId());

        User author = userMapper.selectById(authorId);
        if (author != null) {
            BigDecimal currentBalance = author.getBalance() != null ? author.getBalance() : BigDecimal.ZERO;
            BigDecimal newBalance = currentBalance.add(amount);
            log.debug("[收益] 作者余额更新 - authorId={}, oldBalance={}, newBalance={}", authorId, currentBalance, newBalance);
            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getId, authorId).set(User::getBalance, newBalance);
            userMapper.update(null, updateWrapper);
            log.info("[收益] 收益添加成功 - authorId={}, amount={}, newBalance={}", authorId, amount, newBalance);
        } else {
            log.warn("[收益] 作者不存在 - authorId={}", authorId);
        }
    }

    @Override
    public BigDecimal getTotalIncome(Long authorId) {
        LambdaQueryWrapper<AuthorIncome> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorIncome::getAuthorId, authorId);
        wrapper.eq(AuthorIncome::getStatus, 1);
        wrapper.ne(AuthorIncome::getType, "WITHDRAWAL_DEDUCTION");
        return authorIncomeMapper.selectList(wrapper).stream()
                .map(AuthorIncome::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal getMonthIncome(Long authorId) {
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LambdaQueryWrapper<AuthorIncome> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorIncome::getAuthorId, authorId);
        wrapper.eq(AuthorIncome::getStatus, 1);
        wrapper.ge(AuthorIncome::getCreateTime, monthStart);
        wrapper.ne(AuthorIncome::getType, "WITHDRAWAL_DEDUCTION");
        return authorIncomeMapper.selectList(wrapper).stream()
                .map(AuthorIncome::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal getPendingAmount(Long authorId) {
        LambdaQueryWrapper<AuthorIncome> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorIncome::getAuthorId, authorId);
        wrapper.eq(AuthorIncome::getSettleStatus, 0);
        wrapper.ne(AuthorIncome::getType, "WITHDRAWAL_DEDUCTION");
        return authorIncomeMapper.selectList(wrapper).stream()
                .map(AuthorIncome::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal getWithdrawnAmount(Long authorId) {
        LambdaQueryWrapper<Withdrawal> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Withdrawal::getUserId, authorId);
        wrapper.eq(Withdrawal::getStatus, WithdrawalStatusEnum.APPROVED.getCode());
        return withdrawalMapper.selectList(wrapper).stream()
                .map(Withdrawal::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal getAvailableIncome(Long authorId) {
        BigDecimal totalIncome = getTotalIncome(authorId);
        BigDecimal withdrawn = getWithdrawnAmount(authorId);
        return totalIncome.subtract(withdrawn).max(BigDecimal.ZERO);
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
        log.info("[提现] 申请提现请求 - userId={}, amount={}, bankName={}, realName={}", userId, amount, bankName, realName);

        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LambdaQueryWrapper<Withdrawal> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.eq(Withdrawal::getUserId, userId)
                .ge(Withdrawal::getCreateTime, todayStart);
        long todayCount = withdrawalMapper.selectCount(todayWrapper);
        if (todayCount >= 3) {
            log.warn("[提现] 今日提现次数已达上限 - userId={}, todayCount={}", userId, todayCount);
            throw new BizException(400, "每日最多提现3次，请明日再试");
        }

        BigDecimal todayTotal = withdrawalMapper.selectList(todayWrapper).stream()
                .map(Withdrawal::getAmount)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (todayTotal.add(amount).compareTo(new BigDecimal("5000")) > 0) {
            log.warn("[提现] 今日累计提现超额 - userId={}, todayTotal={}, amount={}", userId, todayTotal, amount);
            throw new BizException(400, "每日累计提现不得超过5000元");
        }

        BigDecimal available = getAvailableIncome(userId);
        log.debug("[提现] 可用余额查询 - userId={}, available={}", userId, available);

        if (available.compareTo(amount) < 0) {
            log.warn("[提现] 可提现余额不足 - userId={}, available={}, requested={}", userId, available, amount);
            throw new BizException(4001, "可提现余额不足");
        }
        if (amount.compareTo(new BigDecimal("100")) < 0) {
            log.warn("[提现] 提现金额低于最低限制 - userId={}, amount={}", userId, amount);
            throw new BizException(400, "最低提现金额为100元");
        }
        if (bankAccount == null || bankAccount.trim().isEmpty()) {
            log.warn("[提现] 银行账号为空 - userId={}", userId);
            throw new BizException(400, "银行账号不能为空");
        }
        if (!bankAccount.matches("\\d{16,19}")) {
            log.warn("[提现] 银行账号格式错误 - userId={}, bankAccount={}", userId, bankAccount);
            throw new BizException(400, "银行账号格式不正确");
        }
        if (realName == null || realName.trim().isEmpty()) {
            log.warn("[提现] 真实姓名为空 - userId={}", userId);
            throw new BizException(400, "真实姓名不能为空");
        }
        if (realName.length() > 50) {
            log.warn("[提现] 姓名过长 - userId={}, realName={}", userId, realName);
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
        log.info("[提现] 提现申请成功 - userId={}, withdrawalId={}, amount={}", userId, withdrawal.getId(), amount);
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
            User author = userMapper.selectById(withdrawal.getUserId());
            if (author == null) {
                throw new BizException(404, "作者不存在");
            }
            BigDecimal currentBalance = author.getBalance() != null ? author.getBalance() : BigDecimal.ZERO;
            if (currentBalance.compareTo(withdrawal.getAmount()) < 0) {
                throw new BizException(400, "作者余额不足，无法扣减");
            }
            BigDecimal newBalance = currentBalance.subtract(withdrawal.getAmount());
            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getId, withdrawal.getUserId())
                    .set(User::getBalance, newBalance);
            int updated = userMapper.update(null, updateWrapper);
            if (updated <= 0) {
                throw new BizException(500, "扣减作者余额失败");
            }
            log.info("[提现] 扣减作者余额 - userId={}, oldBalance={}, amount={}, newBalance={}",
                    withdrawal.getUserId(), currentBalance, withdrawal.getAmount(), newBalance);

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

    @Override
    public Map<String, Object> getWithdrawalStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<Withdrawal> allWrapper = new LambdaQueryWrapper<>();
        allWrapper.eq(Withdrawal::getUserId, userId);
        List<Withdrawal> allWithdrawals = withdrawalMapper.selectList(allWrapper);
        
        stats.put("totalCount", allWithdrawals.size());
        
        BigDecimal totalAmount = allWithdrawals.stream()
                .map(Withdrawal::getAmount)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalAmount", totalAmount);
        
        long pendingCount = allWithdrawals.stream()
                .filter(w -> w.getStatus() == WithdrawalStatusEnum.PENDING.getCode())
                .count();
        stats.put("pendingCount", pendingCount);
        
        long completedCount = allWithdrawals.stream()
                .filter(w -> w.getStatus() == WithdrawalStatusEnum.APPROVED.getCode())
                .count();
        stats.put("completedCount", completedCount);
        
        return stats;
    }
}
