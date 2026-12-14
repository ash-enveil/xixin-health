package com.neusoft.tijian.mapper;

import com.neusoft.tijian.po.CiReport;

import java.util.List;

/**
 * =====================================================================
 * Mapper 接口（数据访问层 DAO）—— 体检报告（科室分组+明细指标）查询
 * ---------------------------------------------------------------------
 * 【职责】：按订单号查询一次体检的完整报告： cir_report（分组）连
 *          cidetailed_report（明细），装配成"分组对象里套明细 List"的两级结构。
 * 【对应数据表】：cir_report（主）、cidetailed_report（明细，LEFT JOIN 关联）
 * 【被谁调用】：CiReportServiceImpl —— CiReportController 的报告查询接口
 * 【技术点】：
 *   - MyBatis 的 <collection> 一对多映射：连表查询出的多行结果，按 cir_id 分组，
 *     同一分组的多行明细被收进 CiReport.ciDetailedReportList，
 *     避免前端收到重复的分组标题行（相当于把关系型"行数据"还原成面向对象的"树形结构"）
 *     MyBatis 缓存已经创建的主对象，逐条读行；如果当前行`<id>`对应的列值和缓存里已存在的一样，
 *     **不再新建主对象，只把明细追加进 collection 集合**；没有`<id>`时会对比全部字段
 * ===================================================================== */
public interface CiReportMapper {

    /**
     * 按订单号查询报告（分组+明细两级结构）—— 对应 XML 中的连表查询 SQL
     * SQL 作用：CIREPORT r LEFT JOIN CIDETAILEDREPORT d ON r.CIRID=d.CIID
     *          WHERE r.ORDERID=? ORDER BY r.CIRID, d.CIDRID
     *          一次查出该订单下所有分组报告及每组的明细指标行
     * @param orderId 订单编号：一次体检对应一个订单，报告都挂在订单下
     * @return 分组报告列表；每组内部已嵌套明细指标列表；无报告返回空集合（订单还没体检完）
     */
    List<CiReport> selectCiReportByOrderId(Long orderId);
}
