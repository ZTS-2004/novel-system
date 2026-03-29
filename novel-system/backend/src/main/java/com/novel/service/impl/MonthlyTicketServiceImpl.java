package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.novel.common.enums.ErrorCode;
import com.novel.dto.VoteMonthlyTicketDTO;
import com.novel.dto.GrantMonthlyTicketDTO;
import com.novel.entity.MonthlyTicket;
import com.novel.entity.Novel;
import com.novel.entity.User;
import com.novel.entity.UserMonthlyTicket;
import com.novel.entity.AuthorMonthlySettlement;
import com.novel.exception.BizException;
import com.novel.mapper.MonthlyTicketMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.UserMapper;
import com.novel.mapper.UserMonthlyTicketMapper;
import com.novel.mapper.AuthorMonthlySettlementMapper;
import com.novel.service.MonthlyTicketService;
import com.novel.vo.MonthlyTicketVO;
import com.novel.vo.UserTicketVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class MonthlyTicketServiceImpl implements MonthlyTicketService {

    private static final int MAX_TICKETS_PER_MONTH = 5;
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final BigDecimal TICKET_PRICE = new BigDecimal("1.00");

    @Autowired
    private MonthlyTicketMapper monthlyTicketMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserMonthlyTicketMapper userMonthlyTicketMapper;

    @Autowired
    private AuthorMonthlySettlementMapper settlementMapper;

    @Override
    public MonthlyTicketVO getNovelTicketInfo(Long novelId, Long userId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }

        String currentMonth = LocalDate.now().format(MONTH_FORMATTER);

        int userRemainingTickets = 0;
        boolean hasVotedThisMonth = false;
        if (userId != null) {
            userRemainingTickets = getUserRemainingTickets(userId);
            LambdaQueryWrapper<MonthlyTicket> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MonthlyTicket::getUserId, userId)
                    .eq(MonthlyTicket::getNovelId, novelId)
                    .eq(MonthlyTicket::getTicketMonth, currentMonth);
            hasVotedThisMonth = monthlyTicketMapper.exists(wrapper);
        }

        return MonthlyTicketVO.builder()
                .novelId(novelId)
                .totalTickets(novel.getMonthlyTicketCount() != null ? novel.getMonthlyTicketCount() : 0)
                .hasVotedThisMonth(hasVotedThisMonth)
                .userRemainingTickets(userRemainingTickets)
                .build();
    }

    @Override
    @Transactional
    public void vote(Long userId, VoteMonthlyTicketDTO dto) {
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        Novel novel = novelMapper.selectById(dto.getNovelId());
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }

        String currentMonth = LocalDate.now().format(MONTH_FORMATTER);
        int ticketCount = dto.getTicketCount() != null ? dto.getTicketCount() : 1;

        ensureUserTicketRecord(userId, currentMonth);

        int remainingTickets = getUserRemainingTickets(userId);
        if (ticketCount > remainingTickets) {
            throw new BizException(1001, "本月剩余月票不足，最多可投 " + remainingTickets + " 票");
        }

        LambdaQueryWrapper<MonthlyTicket> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MonthlyTicket::getUserId, userId)
                .eq(MonthlyTicket::getNovelId, dto.getNovelId())
                .eq(MonthlyTicket::getTicketMonth, currentMonth);

        MonthlyTicket existingTicket = monthlyTicketMapper.selectOne(wrapper);

        if (existingTicket != null) {
            int newCount = existingTicket.getTicketCount() + ticketCount;
            if (newCount > MAX_TICKETS_PER_MONTH) {
                throw new BizException(1001, "本月对该小说投票数不能超过 " + MAX_TICKETS_PER_MONTH + " 票");
            }
            existingTicket.setTicketCount(newCount);
            monthlyTicketMapper.updateById(existingTicket);
        } else {
            MonthlyTicket ticket = new MonthlyTicket();
            ticket.setUserId(userId);
            ticket.setNovelId(dto.getNovelId());
            ticket.setTicketMonth(currentMonth);
            ticket.setTicketCount(ticketCount);
            ticket.setCreateTime(LocalDateTime.now());
            monthlyTicketMapper.insert(ticket);
        }

        Novel updateNovel = new Novel();
        updateNovel.setId(dto.getNovelId());
        updateNovel.setMonthlyTicketCount(novel.getMonthlyTicketCount() != null ? novel.getMonthlyTicketCount() + ticketCount : ticketCount);
        novelMapper.updateById(updateNovel);

        deductUserTicketBalance(userId, ticketCount);
    }

    @Override
    public int getUserRemainingTickets(Long userId) {
        if (userId == null) {
            return 0;
        }
        String currentMonth = LocalDate.now().format(MONTH_FORMATTER);
        LambdaQueryWrapper<UserMonthlyTicket> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserMonthlyTicket::getUserId, userId)
                .eq(UserMonthlyTicket::getYearMonth, currentMonth);
        UserMonthlyTicket userTicket = userMonthlyTicketMapper.selectOne(wrapper);
        if (userTicket == null || userTicket.getBalance() == null) {
            return MAX_TICKETS_PER_MONTH;
        }
        return userTicket.getBalance();
    }

    @Override
    public UserTicketVO getUserTicketInfo(Long userId) {
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        String currentMonth = LocalDate.now().format(MONTH_FORMATTER);
        LambdaQueryWrapper<UserMonthlyTicket> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserMonthlyTicket::getUserId, userId)
                .eq(UserMonthlyTicket::getYearMonth, currentMonth);
        UserMonthlyTicket userTicket = userMonthlyTicketMapper.selectOne(wrapper);

        int balance = userTicket != null && userTicket.getBalance() != null ? userTicket.getBalance() : 0;
        int totalTickets = balance;

        LambdaQueryWrapper<MonthlyTicket> voteWrapper = new LambdaQueryWrapper<>();
        voteWrapper.eq(MonthlyTicket::getUserId, userId)
                .eq(MonthlyTicket::getTicketMonth, currentMonth);
        var tickets = monthlyTicketMapper.selectList(voteWrapper);
        int usedTickets = tickets.stream().mapToInt(MonthlyTicket::getTicketCount).sum();

        return UserTicketVO.builder()
                .totalTickets(totalTickets + usedTickets)
                .remainingTickets(balance)
                .usedTickets(usedTickets)
                .build();
    }

    @Override
    @Transactional
    public void grantTicket(GrantMonthlyTicketDTO dto) {
        if (dto.getUserId() == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        User user = userMapper.selectById(dto.getUserId());
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        String yearMonth = dto.getYearMonth();
        if (yearMonth == null || yearMonth.isEmpty()) {
            yearMonth = LocalDate.now().format(MONTH_FORMATTER);
        }
        int grantCount = dto.getGrantCount() != null ? dto.getGrantCount() : MAX_TICKETS_PER_MONTH;

        LambdaQueryWrapper<UserMonthlyTicket> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserMonthlyTicket::getUserId, dto.getUserId())
                .eq(UserMonthlyTicket::getYearMonth, yearMonth);
        UserMonthlyTicket userTicket = userMonthlyTicketMapper.selectOne(wrapper);

        if (userTicket != null) {
            userTicket.setBalance(userTicket.getBalance() + grantCount);
            userMonthlyTicketMapper.updateById(userTicket);
        } else {
            userTicket = new UserMonthlyTicket();
            userTicket.setUserId(dto.getUserId());
            userTicket.setYearMonth(yearMonth);
            userTicket.setBalance(grantCount);
            userTicket.setCreateTime(LocalDateTime.now());
            userTicket.setUpdateTime(LocalDateTime.now());
            userMonthlyTicketMapper.insert(userTicket);
        }
    }

    @Override
    public List<MonthlyTicketVO> getMonthlyTicketRank(String yearMonth, int limit) {
        if (yearMonth == null || yearMonth.isEmpty()) {
            yearMonth = LocalDate.now().format(MONTH_FORMATTER);
        }
        if (limit <= 0) {
            limit = 10;
        }

        List<MonthlyTicket> tickets = monthlyTicketMapper.selectMonthlyTicketGroupByNovelId(yearMonth, limit);
        List<MonthlyTicketVO> result = new ArrayList<>();

        for (MonthlyTicket ticket : tickets) {
            Novel novel = novelMapper.selectById(ticket.getNovelId());
            if (novel != null) {
                result.add(MonthlyTicketVO.builder()
                        .novelId(novel.getId())
                        .totalTickets(novel.getMonthlyTicketCount() != null ? novel.getMonthlyTicketCount() : 0)
                        .hasVotedThisMonth(false)
                        .userRemainingTickets(0)
                        .build());
            }
        }
        return result;
    }

    @Override
    @Transactional
    public void settleMonthlyTickets(String yearMonth) {
        if (yearMonth == null || yearMonth.isEmpty()) {
            LocalDate lastMonth = LocalDate.now().minusMonths(1);
            yearMonth = lastMonth.format(MONTH_FORMATTER);
        }

        List<MonthlyTicket> tickets = monthlyTicketMapper.selectMonthlyTicketGroupByNovelIdNoLimit(yearMonth);

        for (MonthlyTicket ticket : tickets) {
            Novel novel = novelMapper.selectById(ticket.getNovelId());
            if (novel == null || novel.getAuthorId() == null) {
                continue;
            }

            int ticketCount = ticket.getTicketCount();
            BigDecimal amount = TICKET_PRICE.multiply(new BigDecimal(ticketCount));

            LambdaQueryWrapper<AuthorMonthlySettlement> settlementWrapper = new LambdaQueryWrapper<>();
            settlementWrapper.eq(AuthorMonthlySettlement::getNovelId, ticket.getNovelId())
                    .eq(AuthorMonthlySettlement::getYearMonth, yearMonth);
            AuthorMonthlySettlement settlement = settlementMapper.selectOne(settlementWrapper);

            if (settlement != null) {
                settlement.setTicketCount(ticketCount);
                settlement.setSettlementAmount(amount);
                settlement.setStatus(1);
                settlement.setSettleTime(LocalDateTime.now());
                settlementMapper.updateById(settlement);
            } else {
                settlement = new AuthorMonthlySettlement();
                settlement.setNovelId(ticket.getNovelId());
                settlement.setAuthorId(novel.getAuthorId());
                settlement.setYearMonth(yearMonth);
                settlement.setTicketCount(ticketCount);
                settlement.setSettlementAmount(amount);
                settlement.setStatus(1);
                settlement.setSettleTime(LocalDateTime.now());
                settlement.setCreateTime(LocalDateTime.now());
                settlement.setUpdateTime(LocalDateTime.now());
                settlementMapper.insert(settlement);
            }
        }
    }

    private void deductUserTicketBalance(Long userId, int count) {
        String currentMonth = LocalDate.now().format(MONTH_FORMATTER);
        LambdaUpdateWrapper<UserMonthlyTicket> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserMonthlyTicket::getUserId, userId)
                .eq(UserMonthlyTicket::getYearMonth, currentMonth)
                .setSql("balance = balance - " + count);
        userMonthlyTicketMapper.update(null, wrapper);
    }

    private void ensureUserTicketRecord(Long userId, String yearMonth) {
        LambdaQueryWrapper<UserMonthlyTicket> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserMonthlyTicket::getUserId, userId)
                .eq(UserMonthlyTicket::getYearMonth, yearMonth);
        UserMonthlyTicket userTicket = userMonthlyTicketMapper.selectOne(wrapper);

        if (userTicket == null) {
            userTicket = new UserMonthlyTicket();
            userTicket.setUserId(userId);
            userTicket.setYearMonth(yearMonth);
            userTicket.setBalance(MAX_TICKETS_PER_MONTH);
            userTicket.setCreateTime(LocalDateTime.now());
            userTicket.setUpdateTime(LocalDateTime.now());
            userMonthlyTicketMapper.insert(userTicket);
        }
    }
}
