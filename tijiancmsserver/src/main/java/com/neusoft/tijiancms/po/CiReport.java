package com.neusoft.tijiancms.po;

import java.util.List;

/**
 * 检查报告实体类（PO）——"体检报告"的一级结构
 *
 * 职责：与数据库 CIREPORT 表一一对应。一份体检报告按"检查项目"分组，
 *       例如一个订单包含 血常规、尿常规、肝功能 三个检查项目，
 *       就会生成 3 条 CIREPORT 记录；每个检查项目下又有若干具体指标，
 *       对应本类内嵌的 List<CiDetailedReport> 明细集合。
 *
 * 涉及的技术点：
 * 1. CIREPORT : CIDETAILEDREPORT = 1 : N（一对多），
 *    在 CiReportMapper.xml 中通过 <collection> 标签 + LEFT JOIN 一次查询带出，
 *    MyBatis 会按主键自动把明细行"折叠"进集合（避免 N+1 次查询）；
 * 2. ciName 虽然冗余存储（CHECKITEM 表里也有），但这是"报表快照"常用做法，
 *    保证检查项目改名后历史报告仍显示当时的名称。
 */
public class CiReport {

    /** 报告ID（对应 CIREPORT 表 CIRID 字段，主键，自增）。注意：明细表 CIDETAILEDREPORT 通过 CIID 字段关联本表主键（历史命名，CIID 实际存的是 CIRID） */
    private Integer cirId;
    /** 检查项目ID（对应 CIREPORT 表 CIID 字段，引用 CHECKITEM.CIID），标识该条报告属于哪个检查项目 */
    private Integer ciId;
    /** 检查项目名称（对应 CIREPORT 表 CINAME 字段），生成报告模板时从 CHECKITEM 复制过来 */
    private String ciName;
    /** 所属订单ID（对应 CIREPORT 表 ORDERID 字段，引用 ORDERS.ORDERID），一份订单对应一组报告 */
    private Long orderId;

    /** 该检查项目下的明细指标列表（非数据库字段，由 <collection> 映射装配），如血常规下的"白细胞计数、红细胞计数..." */
    private List<CiDetailedReport> ciDetailedReportList;

    /**
     * 获取报告ID
     * @return 报告ID（主键）
     */
    public Integer getCirId() {
        return cirId;
    }

    /**
     * 设置报告ID
     * @param cirId 报告ID（主键）
     */
    public void setCirId(Integer cirId) {
        this.cirId = cirId;
    }

    /**
     * 获取检查项目ID
     * @return 检查项目ID
     */
    public Integer getCiId() {
        return ciId;
    }

    /**
     * 设置检查项目ID
     * @param ciId 检查项目ID
     */
    public void setCiId(Integer ciId) {
        this.ciId = ciId;
    }

    /**
     * 获取检查项目名称
     * @return 检查项目名称
     */
    public String getCiName() {
        return ciName;
    }

    /**
     * 设置检查项目名称
     * @param ciName 检查项目名称
     */
    public void setCiName(String ciName) {
        this.ciName = ciName;
    }

    /**
     * 获取所属订单ID
     * @return 订单ID
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * 设置所属订单ID
     * @param orderId 订单ID
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * 获取明细指标列表
     * @return 明细指标集合（每个元素是一条具体指标及其检查值）
     */
    public List<CiDetailedReport> getCiDetailedReportList() {
        return ciDetailedReportList;
    }

    /**
     * 设置明细指标列表
     * @param ciDetailedReportList 明细指标集合
     */
    public void setCiDetailedReportList(List<CiDetailedReport> ciDetailedReportList) {
        this.ciDetailedReportList = ciDetailedReportList;
    }
}
