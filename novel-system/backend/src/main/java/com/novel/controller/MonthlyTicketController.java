package com.novel.controller;

import com.novel.common.Result;
import com.novel.dto.VoteMonthlyTicketDTO;
import com.novel.service.MonthlyTicketService;
import com.novel.vo.MonthlyTicketVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
}
