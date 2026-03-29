package com.novel.service;

import com.novel.dto.VoteMonthlyTicketDTO;
import com.novel.vo.MonthlyTicketVO;

public interface MonthlyTicketService {

    MonthlyTicketVO getNovelTicketInfo(Long novelId, Long userId);

    void vote(Long userId, VoteMonthlyTicketDTO dto);

    int getUserRemainingTickets(Long userId);
}
