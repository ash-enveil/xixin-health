package com.neusoft.tijian.service.impl;

import com.neusoft.tijian.dto.CalendarRequestDto;
import com.neusoft.tijian.dto.CalendarResponseDto;
import com.neusoft.tijian.mapper.CalendarMapper;
import com.neusoft.tijian.mapper.HospitalMapper;
import com.neusoft.tijian.po.Hospital;
import com.neusoft.tijian.service.CalendarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =====================================================================
 * 业务层实现类 —— 预约日历模块（名额计算核心）
 * ---------------------------------------------------------------------
 * 【职责】：实现 CalendarService 接口：计算某医院某月"每天剩余可预约名额"，
 *          让前端日历知道哪些天可约、哪些天约满。
 * 【核心算法】：某天剩余名额 = 医院每日放号上限(rule，空则默认200) - 该日已约订单数
 * 【技术点】：
 *   - @Service + @Autowired：本类注入了两个 Mapper（CalendarMapper 统计订单数、
 *     HospitalMapper 查放号上限），体现一个业务可组合多个数据访问源
 *   - java.time.YearMonth（JDK8 新日期 API）：of(year, month).lengthOfMonth()
     可准确得到某年某月的天数，自动处理闰年/大小月
 *   - HashMap 桩数据加速：把"日 -> 已约数"先放进 Map，循环 1~月末时用
 *     getOrDefault(day, 0) 取值，没有订单的日期补 0，避免两层循环
 * 【调用链路】：CalendarController -> 本类 -> CalendarMapper / HospitalMapper
 * ===================================================================== */
@Service
public class CalendarServiceImpl implements CalendarService {

    /** 日历统计 Mapper：负责按月统计每天已约订单数 */
    @Autowired
    private CalendarMapper calendarMapper;

    /** 医院表 Mapper：负责查询医院的每日可预约名额上限 */
    @Autowired
    private HospitalMapper hospitalMapper;

    /**
     * 查询某医院某月每天的剩余可预约名额
     * 业务步骤：
     *   1) 查医院信息，取得每日可预约名额 rule（查不到医院或名额为空则按默认 200 算）
     *   2) 调用 CalendarMapper 按"医院+年+月"分组统计每天已约订单数，转成 day->num 的 Map
     *   3) 用 YearMonth 算出该月总天数，从 1 号循环到月末：
     *      每天生成一个 CalendarResponseDto(day, 名额 - 已约数)，无订单的天已约数按 0 处理
     *   4) 返回整月数据列表，Controller 直接转 JSON 给前端渲染日历
     * @param calendarRequestDto 含 hpId（医院编号）、year（年）、month（月）
     * @return 每天的剩余名额列表；剩余为 0 的天前端显示"约满"不可点击
     */
    @Override
    public List<CalendarResponseDto> listAppointmentCalendar(CalendarRequestDto calendarRequestDto) {
        // 按医院编号查询医院信息（用于取得每日可预约名额上限）
        Hospital hospital = hospitalMapper.selectHospitalById(calendarRequestDto.getHpId());
        // 三目运算取名额：医院不存在或 rule 字段为空时按默认值 200 计算，防止空指针
        int rule = (hospital == null || hospital.getRule() == null) ? 200 : hospital.getRule();

        // 调用 Mapper 按"医院+年+月"分组统计该月每天已预约的订单数
        List<Map<String, Object>> counts = calendarMapper.selectAppointmentNumByMonth(
                calendarRequestDto.getHpId(), calendarRequestDto.getYear(), calendarRequestDto.getMonth());
        // 创建 HashMap：key=几号，value=该日已约订单数，作为循环取值的"桩数据"
        Map<Integer, Integer> countMap = new HashMap<>();
        // 遍历统计结果，把每行 {day=几号, num=已约数} 转存进 countMap
        for (Map<String, Object> count : counts) {
            // 取出"几号"并转成 int（SQL 返回的是 Number 类型，需要手动转）
            int day = ((Number) count.get("day")).intValue();
            // 取出该日已约订单数并转成 int
            int num = ((Number) count.get("num")).intValue();
            // 存入 Map：某天有订单则记录其数量
            countMap.put(day, num);
        }

        // 用 YearMonth 算出该月总天数（自动处理大小月/闰年），用于循环 1 号到月末
        int days = YearMonth.of(calendarRequestDto.getYear(), calendarRequestDto.getMonth()).lengthOfMonth();
        // 创建结果集合：整月每天一条数据
        List<CalendarResponseDto> result = new ArrayList<>();
        // 从 1 号循环到月末，逐天计算剩余名额
        for (int day = 1; day <= days; day++) {
            // 剩余名额 = 每日上限 rule - 该日已约数（没有订单的天用 getOrDefault 补 0），构造 DTO 加入结果
            result.add(new CalendarResponseDto(day, rule - countMap.getOrDefault(day, 0)));
        }
        // 返回整月每天的剩余名额列表，由 Controller 转 JSON 给前端渲染日历
        return result;
    }
}
