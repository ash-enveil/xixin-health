package com.neusoft.tijian.dto;

/**
 * =====================================================================
 * DTO（Data Transfer Object，数据传输对象）—— 查询体检日历的请求参数
 * ---------------------------------------------------------------------
 * 【职责】：封装前端查询"某医院某年某月预约日历"时上传的 3 个参数。
 * 【为什么需要 DTO】：PO(Orders/Hospital) 是按数据库表设计的对象，
 *   而这个请求既不是完整的 Orders 也不是 Hospital，硬塞进 PO 会让字段含义混乱；
 *   单独定义 DTO 承载"接口专属参数"，是分层开发中的常见规范，也让 @RequestBody
 *   反序列化的目标类更清晰。
 * 【对应数据表】：不直接对应某张表；hpId 来自 hospital 表、year/month 由前端日历组件提供
 * 【前端调用场景】：H5 前端进入"预约日历"页时，把医院编号 hpId + 当前年月打包成 JSON
 *   POST 给 CalendarController 的查询接口，后端转成本类接收
 * 【技术点】：Spring MVC 的 @RequestBody 会把请求体 JSON 的同名字段自动映射到这些属性（靠 setter）
 * ===================================================================== */
public class CalendarRequestDto {

    /** 医院编号：对应 hospital 表 hp_id，指明查询哪家医院的预约名额 */
    private Integer hpId;

    /** 查询的年份（如 2026）：前端日历切换月份/年份时传入 */
    private Integer year;

    /** 查询的月份（1~12）：与 year 组合定位某个月，后端据此统计该月每天的已约人数 */
    private Integer month;

    /** 获取医院编号 */
    public Integer getHpId() {
        return hpId;
    }

    /** 设置医院编号 */
    public void setHpId(Integer hpId) {
        this.hpId = hpId;
    }

    /** 获取查询年份 */
    public Integer getYear() {
        return year;
    }

    /** 设置查询年份 */
    public void setYear(Integer year) {
        this.year = year;
    }

    /** 获取查询月份 */
    public Integer getMonth() {
        return month;
    }

    /** 设置查询月份 */
    public void setMonth(Integer month) {
        this.month = month;
    }
}
