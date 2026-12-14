package com.neusoft.tijian.dto;

/**
 * =====================================================================
 * DTO（数据传输对象）—— 体检日历的响应数据
 * ---------------------------------------------------------------------
 * 【职责】：向前端返回"某一天的剩余可预约名额"。后端会把某月的每一天都算出一个
 *   本对象，组成 List<CalendarResponseDto> 返回，前端日历据此渲染每天可约/约满状态。
 * 【对应数据表】：不直接对应表；appointmentNum 是"医院每日放号总数 - 该日已有订单数"
 *   的计算结果（订单数来自 orders 表按 order_date 分组统计）。
 * 【技术点】：
 *   - 无参构造器 + 全参构造器：Service 组装数据时可用全参构造一行创建对象；
 *     Jackson 反序列化也依赖无参构造器
 *   - getter/setter：Jackson 序列化成 JSON 时按属性名输出 {"day":5,"appointmentNum":30}
 * ===================================================================== */
public class CalendarResponseDto {

    /** 日期中的"几号"（1~31）：前端日历用它对号入座，显示到某一天的格子上 */
    private Integer day;

    /** 该日剩余可预约名额：若为 0 则前端显示"约满"、不可点击；数值=医院每日名额-已约数量 */
    private Integer appointmentNum;

    /** 无参构造器：JavaBean 规范要求，Jackson 反序列化、MyBatis 实例化时都需要 */
    public CalendarResponseDto() {
    }

    /**
     * 全参构造器：方便 Service 计算出数据后一行代码创建对象
     * @param day             几号（1~31）
     * @param appointmentNum  该日剩余可预约名额
     */
    public CalendarResponseDto(Integer day, Integer appointmentNum) {
        this.day = day;
        this.appointmentNum = appointmentNum;
    }

    /** 获取几号 */
    public Integer getDay() {
        return day;
    }

    /** 设置几号 */
    public void setDay(Integer day) {
        this.day = day;
    }

    /** 获取该日剩余可预约名额 */
    public Integer getAppointmentNum() {
        return appointmentNum;
    }

    /** 设置该日剩余可预约名额 */
    public void setAppointmentNum(Integer appointmentNum) {
        this.appointmentNum = appointmentNum;
    }
}
