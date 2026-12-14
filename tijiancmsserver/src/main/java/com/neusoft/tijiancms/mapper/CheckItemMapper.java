package com.neusoft.tijiancms.mapper;

import com.neusoft.tijiancms.po.CheckItem;

import java.util.List;

/**
 * 检查项目数据访问层接口（Mapper/DAO 层）
 *
 * 职责：查询套餐包含的检查项目（只读），用于生成报告模板。
 *       SQL 写在 resources/mapper/CheckItemMapper.xml。
 */
public interface CheckItemMapper {

    /**
     * 查询指定套餐包含的全部检查项目（INNER JOIN 中间表 SETMEALDETAILED）
     * SQL：selectCheckItemsBySmId —— 多对多关系：SETMEAL → SETMEALDETAILED → CHECKITEM
     * 调用场景：CiReportServiceImpl.createReportTemplate 按订单套餐取项目列表
     *
     * @param smId 套餐ID
     * @return 该套餐下的检查项目集合（含 ciId、name）
     */
    List<CheckItem> selectCheckItemsBySmId(Integer smId);
}
