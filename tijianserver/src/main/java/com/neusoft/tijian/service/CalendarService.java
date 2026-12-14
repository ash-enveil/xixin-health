package com.neusoft.tijian.service;

import com.neusoft.tijian.dto.CalendarRequestDto;
import com.neusoft.tijian.dto.CalendarResponseDto;

import java.util.List;

/**
 * =====================================================================
 * 业务层接口 —— 预约日历模块
 * ---------------------------------------------------------------------
 * 【职责】：定义预约日历查询业务：输入"医院+年+月"，输出该月每一天的
 *          剩余可预约名额，供前端日历渲染。
 * 【调用关系】：CalendarController -> 本接口 -> CalendarServiceImpl -> CalendarMapper
 * ===================================================================== */
public interface CalendarService {

    /**
     * 查询某医院某月每天的剩余预约名额
     * @param calendarRequestDto 包含 hpId（医院编号）、year（年）、month（月）
     * @return 每天一条 {day=几号, appointmentNum=剩余名额} 的列表（约满的日子名额为 0）
     */
    List<CalendarResponseDto> listAppointmentCalendar(CalendarRequestDto calendarRequestDto);
}
