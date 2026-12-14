package com.neusoft.tijiancms.service;

import com.neusoft.tijiancms.po.CiReport;
import com.neusoft.tijiancms.po.Orders;

import java.util.List;

/**
 * 检查报告业务逻辑层接口（Service 层）
 *
 * 职责：声明体检报告相关的业务方法：
 * 1. 查询某订单的报告列表（含明细指标）；
 * 2. 按订单套餐"生成报告模板"——本系统最核心的业务之一：
 *    把套餐里的检查项目和指标模板复制成空白报告，供医生录入检查值。
 */
public interface CiReportService {

    /**
     * 查询指定订单的体检报告列表（每条报告内嵌明细指标集合）
     *
     * @param ciReport 只取其 orderId 作为查询条件
     * @return 报告集合（含 ciDetailedReportList 明细）
     */
    List<CiReport> listCiReport(CiReport ciReport);

    /**
     * 按订单的体检套餐生成空白报告模板（项目级 + 指标级两层记录）
     *
     * @param orders 只取其 orderId 作为业务参数
     * @return 新插入的报告明细记录条数；模板已存在或订单不存在时返回 0
     */
    int createReportTemplate(Orders orders);
}
