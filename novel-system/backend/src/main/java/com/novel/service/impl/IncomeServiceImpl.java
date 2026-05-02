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
import com.novel.utils.DistributedLockUtil;
import com.novel.utils.RedisCacheUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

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

    @Autowired(required = false)
    private DistributedLockUtil distributedLockUtil;

    @Autowired(required = false)
    private RedisCacheUtil redisCacheUtil;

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
        return authorIncomeMapper.sumTotalIncome(authorId);
    }

    @Override
    public BigDecimal getMonthIncome(Long authorId) {
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        return authorIncomeMapper.sumMonthIncome(authorId, monthStart);
    }

    @Override
    public BigDecimal getPendingAmount(Long authorId) {
        return authorIncomeMapper.sumPendingAmount(authorId);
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
        // 可用余额 = 总收入 - 已提现金额 - 待结算金额
        BigDecimal totalIncome = getTotalIncome(authorId);
        BigDecimal withdrawn = getWithdrawnAmount(authorId);
        BigDecimal pending = getPendingAmount(authorId);
        return totalIncome.subtract(withdrawn).subtract(pending).max(BigDecimal.ZERO);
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
        applyWithdrawalWithIdempotency(userId, amount, bankName, bankAccount, realName, null);
    }

    @Override
    @Transactional
    public void applyWithdrawalWithIdempotency(Long userId, BigDecimal amount, String bankName, String bankAccount, String realName, String requestId) {
        String lockKey = "lock:withdrawal:" + userId;
        String lockValue = null;
        
        // 使用分布式锁防止并发提现
        if (distributedLockUtil != null) {
            lockValue = distributedLockUtil.tryLock(lockKey, 3, 10, TimeUnit.SECONDS);
            if (lockValue == null) {
                log.warn("[提现] 提现请求处理中，请勿重复提交 - userId={}", userId);
                throw new BizException(429, "提现请求处理中，请勿重复提交");
            }
        }
        
        try {
            // 幂等性检查：如果提供了requestId，检查是否已处理过
            if (requestId != null && redisCacheUtil != null && redisCacheUtil.isAvailable()) {
                String idempotentKey = "idempotent:withdrawal:" + requestId;
                if (redisCacheUtil.hasKey(idempotentKey)) {
                    log.warn("[提现] 重复请求，已处理过 - userId={}, requestId={}", userId, requestId);
                    throw new BizException(429, "请勿重复提交提现申请");
                }
                // 标记请求已处理，缓存24小时
                redisCacheUtil.set(idempotentKey, "1", 24, TimeUnit.HOURS);
            }
            
            doApplyWithdrawal(userId, amount, bankName, bankAccount, realName);
        } finally {
            if (distributedLockUtil != null && lockValue != null) {
                distributedLockUtil.unlock(lockKey, lockValue);
            }
        }
    }
    
    /**
     * 执行提现申请核心逻辑
     */
    private void doApplyWithdrawal(Long userId, BigDecimal amount, String bankName, String bankAccount, String realName) {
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
        // 放宽银行卡号校验：16-25位数字
        if (!bankAccount.matches("\\d{16,25}")) {
            log.warn("[提现] 银行账号格式错误 - userId={}, bankAccount={}", userId, bankAccount);
            throw new BizException(400, "银行账号格式不正确（16-25位数字）");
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
            // 记录作者提现扣减记录
            AuthorIncome deduction = new AuthorIncome();
            deduction.setAuthorId(withdrawal.getUserId());
            deduction.setNovelId(null);
            deduction.setOrderId(withdrawal.getId());
            deduction.setAmount(withdrawal.getAmount().negate());
            deduction.setType("WITHDRAWAL_DEDUCTION");
            deduction.setStatus(1);
            deduction.setCreateTime(LocalDateTime.now());
            authorIncomeMapper.insert(deduction);

            // 记录平台支出记录
            PlatformExpense expense = new PlatformExpense();
            expense.setOrderId(withdrawal.getId());
            expense.setOrderType("WITHDRAWAL");
            expense.setUserId(withdrawal.getUserId());
            expense.setAmount(withdrawal.getAmount());
            expense.setExpenseType("WITHDRAWAL");
            expense.setDescription("用户提现支出 - 提现单号：" + withdrawal.getId());
            expense.setCreateTime(LocalDateTime.now());
            platformExpenseMapper.insert(expense);
            log.info("[提现] 记录平台支出 - expenseId={}, withdrawalId={}, amount={}", 
                    expense.getId(), withdrawal.getId(), withdrawal.getAmount());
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
