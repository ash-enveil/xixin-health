package com.neusoft.tijian.service;

import com.neusoft.tijian.po.Setmeal;

import java.util.List;

/**
 * =====================================================================
 * 业务层接口 —— 体检套餐模块
 * ---------------------------------------------------------------------
 * 【职责】：定义体检套餐相关的业务方法（按类型查套餐列表、按编号查套餐详情）。
 * 【调用关系】：SetmealController -> 本接口 -> SetmealServiceImpl -> SetmealMapper
 * ===================================================================== */
public interface SetmealService {

    /**
     * 按套餐类型查询套餐列表
     * @param setmeal 查询条件（type=1/2/3/4 查对应分类，null 查全部）
     * @return 套餐集合（套餐页 Tab 内容）
     */
    List<Setmeal> listSetmealByType(Setmeal setmeal);

    /**
     * 按套餐编号查询套餐详情
     * @param setmeal 仅使用其中的 smId 属性
     * @return 套餐对象；不存在返回 null
     */
    Setmeal getSetmealById(Setmeal setmeal);
}
