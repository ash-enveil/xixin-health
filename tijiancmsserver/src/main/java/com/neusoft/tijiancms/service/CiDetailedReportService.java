package com.neusoft.tijiancms.service;

import com.neusoft.tijiancms.po.CiDetailedReport;

import java.util.List;

/**
 * 检查报告明细业务逻辑层接口（Service 层）
 *
 * 职责：声明报告明细（具体指标）的业务方法。
 * 医生在报告录入页填写各指标的"检查值/是否异常"后，
 * 前端把整份明细列表一次性提交到后端批量保存。
 */
public interface CiDetailedReportService {

    /**
     * 批量保存报告明细（更新每条指标的检查值与异常标记）
     *
     * @param list 前端提交的明细列表（每条含 cidrId、value、isError）
     * @return 成功更新的记录总条数
     */
    int updateCiDetailedReport(List<CiDetailedReport> list);
}
