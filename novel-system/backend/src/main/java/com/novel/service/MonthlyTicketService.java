package com.novel.service;

import com.novel.dto.VoteMonthlyTicketDTO;
import com.novel.dto.GrantMonthlyTicketDTO;
import com.novel.vo.MonthlyTicketVO;
import com.novel.vo.UserTicketVO;
import java.util.List;

public interface MonthlyTicketService {

    MonthlyTicketVO getNovelTicketInfo(Long novelId, Long userId);

    void vote(Long userId, VoteMonthlyTicketDTO dto);

    int getUserRemainingTickets(Long userId);

    UserTicketVO getUserTicketInfo(Long userId);

    void grantTicket(GrantMonthlyTicketDTO dto);

    List<MonthlyTicketVO> getMonthlyTicketRank(String yearMonth, int limit);

    void settleMonthlyTickets(String yearMonth);
}
