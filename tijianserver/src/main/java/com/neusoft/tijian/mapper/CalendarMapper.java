package com.neusoft.tijian.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * =====================================================================
 * Mapper 接口（数据访问层 DAO）—— 预约日历统计
 * ---------------------------------------------------------------------
 * 【职责】：统计某家医院在"某年某月"每一天已被预约的订单数，供前端渲染
 *          预约日历（每天显示剩余名额，约满的日子不可点击）。
 * 【对应数据表】：orders（按 order_date 的年、月、日做分组统计）
 * 【被谁调用】：CalendarServiceImpl —— CalendarController 的日历查询接口
 * 【技术点】：
 *   - @Param("xxx")：方法有多个参数时必须用该注解起名，XML 里才能用 #{hpId}/#{year}/#{month} 引用，
 *     否则 MyBatis 只能用 param1/param2 或 arg0/arg1 引用，可读性差
 *   - 返回 List<Map<String,Object>>：SQL 里 SELECT 的别名列 day/num 装进 Map 的 key 里，
 *     属于"没有专门实体类的统计结果"的轻量返回方式；Service 再把 Map 转成 CalendarResponseDto
 * ===================================================================== */
public interface CalendarMapper {

    /**
     * 按月统计每天已预约订单数 —— 对应 XML 中的 GROUP BY 统计 SQL
     * SQL 作用：SELECT DAY(ORDERDATE) AS day, COUNT(*) AS num FROM ORDERS
     *          WHERE HPID=? AND YEAR(ORDERDATE)=? AND MONTH(ORDERDATE)=?
     *          GROUP BY DAY(ORDERDATE)
     *          利用 MySQL 的 DAY/YEAR/MONTH 函数从日期字段中拆出年月日做分组计数
     * @param hpId  医院编号：只统计该医院的订单
     * @param year  年份（如 2026）
     * @param month 月份（1~12）
     * @return 每个元素形如 {day=5, num=2}：表示 5 号已有 2 单；某天没有订单则该天不出现在结果里（由 Service 补 0）
     */
    List<Map<String, Object>> selectAppointmentNumByMonth(@Param("hpId") Integer hpId,
                                                          @Param("year") Integer year,
                                                          @Param("month") Integer month);
}
