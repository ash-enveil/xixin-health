package com.neusoft.tijiancms.mapper;

import com.neusoft.tijiancms.po.CheckItemDetailed;

import java.util.List;

/**
 * 检查项目明细（指标模板）数据访问层接口（Mapper/DAO 层）
 *
 * 职责：查询某个检查项目下的全部指标模板（只读），
 *       供"生成报告模板"时复制到 CIDETAILEDREPORT 表。
 *       SQL 写在 resources/mapper/CheckItemDetailedMapper.xml。
 */
public interface CheckItemDetailedMapper {

    /**
     * 查询指定检查项目下的全部指标模板
     * SQL：selectCheckItemDetailedByCiId —— WHERE CIID = #{ciId} ORDER BY CDID
     * 调用场景：CiReportServiceImpl.createReportTemplate 中逐项目取明细
     *
     * @param ciId 检查项目ID
     * @return 指标模板集合（名称/单位/参考范围/类型等）
     */
    List<CheckItemDetailed> selectCheckItemDetailedByCiId(Integer ciId);
}
