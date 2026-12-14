package com.neusoft.tijiancms.mapper;

import com.neusoft.tijiancms.po.Setmeal;

import java.util.List;

/**
 * 体检套餐数据访问层接口（Mapper/DAO 层）
 *
 * 职责：查询全部体检套餐（只读），供订单查询页的"套餐下拉框"使用。
 *       SQL 写在 resources/mapper/SetmealMapper.xml。
 */
public interface SetmealMapper {

    /**
     * 查询全部体检套餐（不分页，套餐数量少，直接全量返回）
     * SQL：selectSetmeal —— SELECT SMID, NAME, TYPE, PRICE FROM SETMEAL ORDER BY SMID
     * 前端页面：订单查询页加载时调用 /setmeal/listSetmeal 填充下拉框选项
     *
     * @return 全部套餐集合
     */
    List<Setmeal> selectSetmeal();
}
