package com.neusoft.tijiancms.mapper;

import com.neusoft.tijiancms.po.CiDetailedReport;

/**
 * 检查报告明细数据访问层接口（Mapper/DAO 层）
 *
 * 职责：定义对 CIDETAILEDREPORT 表（报告明细/指标行）的操作：
 *       生成模板时插入指标行、医生录入检查值后批量更新。
 *       SQL 写在 resources/mapper/CiDetailedReportMapper.xml。
 *
 * 涉及的技术点：
 * 1. VALUE 是 MySQL 关键字，XML 中用反引号 `VALUE` 转义；
 * 2. "批量保存"并未用 <foreach> 拼一条大 SQL，而是 Service 层循环逐条调用，
 *    放在同一个 @Transactional 事务里保证要么全部成功要么全部回滚。
 */
public interface CiDetailedReportMapper {

    /**
     * 插入一条报告明细（生成报告模板时把指标模板复制过来，检查值留空待录入）
     * SQL：insertCiDetailedReport —— INSERT INTO CIDETAILEDREPORT (NAME, UNIT, MINRANGE, ...)
     *
     * @param ciDetailedReport 模板字段 + ciId(所属报告CIRID) + orderId
     * @return 受影响行数（1=成功）
     */
    int insertCiDetailedReport(CiDetailedReport ciDetailedReport);

    /**
     * 更新一条报告明细的检查值与异常标记（医生录入/修改检查结果）
     * SQL：updateCiDetailedReport —— UPDATE CIDETAILEDREPORT SET `VALUE`=..., ISERROR=... WHERE CIDRID=...
     * 前端页面：报告录入页点"保存"后，由 /ciDetailedReport/updateCiDetailedReport 批量触发
     *
     * @param ciDetailedReport 取 cidrId（定位记录）、value（检查值）、isError（是否异常）
     * @return 受影响行数（1=成功，0=记录不存在）
     */
    int updateCiDetailedReport(CiDetailedReport ciDetailedReport);
}
