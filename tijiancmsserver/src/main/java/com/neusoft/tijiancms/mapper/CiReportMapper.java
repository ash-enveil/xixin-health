package com.neusoft.tijiancms.mapper;

import com.neusoft.tijiancms.po.CiReport;

import java.util.List;

/**
 * 检查报告数据访问层接口（Mapper/DAO 层）
 *
 * 职责：定义对 CIREPORT 表（体检报告主表）的操作：
 *       按订单查报告（带明细集合）、插入报告记录。
 *       SQL 写在 resources/mapper/CiReportMapper.xml。
 *
 * 涉及的技术点：
 * 1. 查询用 resultMap + <collection> 一次性把明细"折叠"进
 *    CiReport.ciDetailedReportList（一对多联表映射）；
 * 2. 插入用 useGeneratedKeys 回填数据库自增主键到 cirId，
 *    后续插入明细时要用该值作为关联字段（见 CiReportServiceImpl）。
 */
public interface CiReportMapper {

    /**
     * 按订单ID查询该订单的全部检查报告（LEFT JOIN 明细表带出每条指标的检查值）
     * SQL：selectCiReportByOrderId —— WHERE r.ORDERID = #{orderId}
     * 前端页面：体检报告查看/录入页 调用 /ciReport/listCiReport 时使用
     *
     * @param orderId 订单ID
     * @return 报告列表，每个元素已内嵌 ciDetailedReportList 明细集合
     */
    List<CiReport> selectCiReportByOrderId(Long orderId);

    /**
     * 插入一条检查报告记录（生成报告模板时调用，每个检查项目插一条）
     * SQL：insertCiReport —— INSERT INTO CIREPORT (CIID, CINAME, ORDERID) ...
     * useGeneratedKeys=true：插入后自动把自增主键回填到入参对象的 cirId 属性
     *
     * @param ciReport 含 ciId、ciName、orderId
     * @return 受影响行数（1=成功）
     */
    int insertCiReport(CiReport ciReport);
}
