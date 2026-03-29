package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.MonthlyTicket;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MonthlyTicketMapper extends BaseMapper<MonthlyTicket> {

    @Select("SELECT novel_id, SUM(ticket_count) as ticket_count FROM monthly_ticket WHERE ticket_month = #{yearMonth} GROUP BY novel_id ORDER BY ticket_count DESC LIMIT #{limit}")
    List<MonthlyTicket> selectMonthlyTicketGroupByNovelId(@Param("yearMonth") String yearMonth, @Param("limit") int limit);

    @Select("SELECT novel_id, SUM(ticket_count) as ticket_count FROM monthly_ticket WHERE ticket_month = #{yearMonth} GROUP BY novel_id ORDER BY ticket_count DESC")
    List<MonthlyTicket> selectMonthlyTicketGroupByNovelIdNoLimit(@Param("yearMonth") String yearMonth);
}
