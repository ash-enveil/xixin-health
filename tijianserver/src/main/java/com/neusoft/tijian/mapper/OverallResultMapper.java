package com.neusoft.tijian.mapper;

import com.neusoft.tijian.po.OverallResult;

import java.util.List;

/**
 * =====================================================================
 * Mapper 接口（数据访问层 DAO）—— 总检结论表操作
 * ---------------------------------------------------------------------
 * 【职责】：按订单号查询体检的"总检结论"（医生对本次体检的总结与建议）。
 * 【对应数据表】：overall_result
 * 【被谁调用】：OverallResultServiceImpl —— OverallResultController 的结论查询接口
 * 【技术点】：简单单表查询；resultType 直接指向 PO 类，MyBatis 按列名与属性名
 *            自动映射（ORID->orId 等通过 XML 显式列名保证匹配）
 * ===================================================================== */
public interface OverallResultMapper {

    /**
     * 按订单号查询总检结论列表 —— 对应 XML 中的单表查询 SQL
     * SQL 作用：SELECT ORID, TITLE, CONTENT, ORDERID FROM OVERALLRESULT
     *          WHERE ORDERID=? ORDER BY ORID
     * @param orderId 订单编号
     * @return 结论列表（通常 1 条，即该订单的总检结论）；无数据返回空集合（还没出结论）
     * 前端调用链路：H5 报告页"总检结论"模块 -> OverallResultController -> 本方法
     */
    List<OverallResult> selectOverallResultByOrderId(Long orderId);
}
