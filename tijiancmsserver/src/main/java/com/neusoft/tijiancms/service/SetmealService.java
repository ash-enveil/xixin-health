package com.neusoft.tijiancms.service;

import com.neusoft.tijiancms.po.Setmeal;

import java.util.List;

/**
 * 体检套餐业务逻辑层接口（Service 层）
 *
 * 职责：声明套餐查询业务方法，为订单查询页的"套餐下拉框"提供数据。
 */
public interface SetmealService {

    /**
     * 查询全部体检套餐
     *
     * @return 套餐集合（smId/name/type/price）
     */
    List<Setmeal> listSetmeal();
}
