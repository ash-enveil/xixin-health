package com.neusoft.tijian.controller;

import com.neusoft.tijian.dto.CalendarRequestDto;
import com.neusoft.tijian.dto.CalendarResponseDto;
import com.neusoft.tijian.service.CalendarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * =====================================================================
 * 控制层（Controller）—— 预约日历模块接口     接请求、调 Service、返回 JSON
 * ---------------------------------------------------------------------
 * 【职责】：接收 H5 前端"预约日历"页的查询请求，返回某医院某月每天剩余名额。
 * 【对外接口】：
 *   - POST /calendar/listAppointmentCalendar 查询体检机构某年某月每天可预约名额
 * 【对应数据表】：orders（统计已约数）、hospital（查放号上限），由业务层组合计算
 * 【技术点】：@RestController（返回 JSON）、@PostMapping + @RequestBody（接收 JSON 请求体）、
 *           @Autowired（注入业务层 Bean）；入参/出参使用专门的 DTO 而不是 PO
 * ===================================================================== */
@RestController
@RequestMapping("/calendar")
public class CalendarController {

    /** 日历业务层对象：名额计算逻辑（名额-已约数）在业务层实现 */
    @Autowired
    private CalendarService calendarService;

    /**
     * 查询体检机构某年某月每天可预约名额
     * 前端调用处：H5 预约页的日历组件加载时、切换月份时
     * 功能：返回该月每一天的剩余可预约名额，约满的天前端置灰不可选
     * @param calendarRequestDto 请求体 JSON 携带 hpId（医院编号）、year（年）、month（月）
     * @return JSON 数组，每项形如 {"day":5,"appointmentNum":30}；剩余 0 表示当天已约满
     */
    @PostMapping("/listAppointmentCalendar")
    public List<CalendarResponseDto> listAppointmentCalendar(@RequestBody CalendarRequestDto calendarRequestDto) {
        // 调用业务层计算该月每天剩余名额（每日放号上限-已约订单数），结果序列化为 JSON 数组返回
        return calendarService.listAppointmentCalendar(calendarRequestDto);
    }
}
