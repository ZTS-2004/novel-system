package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.common.enums.ErrorCode;
import com.novel.dto.VoteMonthlyTicketDTO;
import com.novel.entity.MonthlyTicket;
import com.novel.entity.Novel;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.MonthlyTicketMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.MonthlyTicketService;
import com.novel.vo.MonthlyTicketVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class MonthlyTicketServiceImpl implements MonthlyTicketService {

    private static final int MAX_TICKETS_PER_MONTH = 5;
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    @Autowired
    private MonthlyTicketMapper monthlyTicketMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private UserMapper userMapper;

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
    }

    @Override
    public int getUserRemainingTickets(Long userId) {
        if (userId == null) {
            return 0;
        }

        String currentMonth = LocalDate.now().format(MONTH_FORMATTER);

        LambdaQueryWrapper<MonthlyTicket> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MonthlyTicket::getUserId, userId)
                .eq(MonthlyTicket::getTicketMonth, currentMonth);
        var tickets = monthlyTicketMapper.selectList(wrapper);

        int usedTickets = tickets.stream()
                .mapToInt(MonthlyTicket::getTicketCount)
                .sum();

        return MAX_TICKETS_PER_MONTH - usedTickets;
    }
}
