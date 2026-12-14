package com.neusoft.tijian.service;

import com.neusoft.tijian.po.CiReport;

import java.util.List;

/**
 * =====================================================================
 * 业务层接口 —— 体检报告模块
 * ---------------------------------------------------------------------
 * 【职责】：定义体检报告查询业务：按订单号查出"科室分组报告+明细指标"两级结构。
 * 【调用关系】：CiReportController -> 本接口 -> CiReportServiceImpl -> CiReportMapper
 * ===================================================================== */
public interface CiReportService {

    /**
     * 按订单号查询体检报告
     * @param ciReport 仅使用其中的 orderId 属性
     * @return 分组报告列表，每组内嵌明细指标列表；未出报告返回空集合
     */
    List<CiReport> listCiReport(CiReport ciReport);
}
