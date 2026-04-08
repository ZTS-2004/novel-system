package com.novel.controller;

import com.novel.common.Result;
import com.novel.dto.VoteMonthlyTicketDTO;
import com.novel.dto.GrantMonthlyTicketDTO;
import com.novel.service.MonthlyTicketService;
import com.novel.vo.MonthlyTicketVO;
import com.novel.vo.UserTicketVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/monthly-tickets")
public class MonthlyTicketController {

    @Autowired
    private MonthlyTicketService monthlyTicketService;

    @GetMapping("/novels/{novelId}")
    public Result<MonthlyTicketVO> getNovelTicketInfo(
            @PathVariable Long novelId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(monthlyTicketService.getNovelTicketInfo(novelId, userId));
    }

    @PostMapping("/vote")
    public Result<Void> vote(
            @Valid @RequestBody VoteMonthlyTicketDTO dto,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        monthlyTicketService.vote(userId, dto);
        return Result.success();
    }

    @GetMapping("/remaining")
    public Result<Integer> getRemainingTickets(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(monthlyTicketService.getUserRemainingTickets(userId));
    }

    @GetMapping("/my")
    public Result<UserTicketVO> getMyTicketInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(monthlyTicketService.getUserTicketInfo(userId));
    }

    @PostMapping("/grant")
    public Result<Void> grantTicket(
            @Valid @RequestBody GrantMonthlyTicketDTO dto,
            HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            return com.novel.common.Result.error(403, "无权限操作，仅管理员可发放月票");
        }
        monthlyTicketService.grantTicket(dto);
        return Result.success();
    }

    @GetMapping("/rank")
    public Result<List<MonthlyTicketVO>> getMonthlyTicketRank(
            @RequestParam(required = false) String yearMonth,
            @RequestParam(defaultValue = "10") int limit) {
        return Result.success(monthlyTicketService.getMonthlyTicketRank(yearMonth, limit));
    }

    @PostMapping("/settle")
    public Result<Void> settleMonthlyTickets(
            @RequestParam(required = false) String yearMonth,
            HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            return com.novel.common.Result.error(403, "无权限操作，仅管理员可执行月票结算");
        }
        monthlyTicketService.settleMonthlyTickets(yearMonth);
        return Result.success();
    }
}
