package com.neusoft.tijian.service.impl;

import com.neusoft.tijian.mapper.CiReportMapper;
import com.neusoft.tijian.po.CiReport;
import com.neusoft.tijian.service.CiReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * =====================================================================
 * 业务层实现类 —— 体检报告模块
 * ---------------------------------------------------------------------
 * 【职责】：实现 CiReportService 接口：按订单号查询"分组报告+明细指标"两级结构。
 * 【技术点】：@Service + @Autowired；明细装配由 MyBatis XML 中的 <collection>
 *            一对多映射自动完成，本类无需手写循环组装 —— 体现了把复杂装配
 *            交给持久层框架、让业务层保持轻薄的思路
 * 【调用链路】：CiReportController -> 本类 -> CiReportMapper（SQL 在 CiReportMapper.xml）
 * ===================================================================== */
@Service
public class CiReportServiceImpl implements CiReportService {

    /** 报告表 Mapper：负责执行连表查询并把结果装配成两级结构 */
    @Autowired
    private CiReportMapper ciReportMapper;

    /**
     * 按订单号查询体检报告
     * 业务步骤：
     *   1) 从入参取出 orderId（一次体检对应一个订单）
     *   2) 调用 Mapper 的连表查询 SQL，返回分组报告列表（每组内嵌明细 List）
     *   3) Controller 转 JSON，前端按分组渲染报告详情
     * @param ciReport 仅使用其中的 orderId 属性
     * @return 分组报告列表；订单未出报告时返回空集合
     */
    @Override
    public List<CiReport> listCiReport(CiReport ciReport) {
        // 从入参取出 orderId，调用 Mapper 连表查询，由 <collection> 自动装配"分组+明细"两级结构
        return ciReportMapper.selectCiReportByOrderId(ciReport.getOrderId());
    }
}
