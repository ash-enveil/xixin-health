package com.neusoft.tijian.service.impl;

import com.neusoft.tijian.mapper.SetmealMapper;
import com.neusoft.tijian.po.Setmeal;
import com.neusoft.tijian.service.SetmealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * =====================================================================
 * 业务层实现类 —— 体检套餐模块
 * ---------------------------------------------------------------------
 * 【职责】：实现 SetmealService 接口：按类型查套餐列表、按编号查套餐详情。
 * 【技术点】：@Service（注册为 Spring Bean）+ @Autowired（注入 Mapper 代理对象），
 *           模式与其他 ServiceImpl 完全一致，便于对比学习分层结构
 * 【调用链路】：SetmealController -> 本类 -> SetmealMapper（SQL 在 SetmealMapper.xml）
 * ===================================================================== */
@Service
public class SetmealServiceImpl implements SetmealService {

    /** 套餐表 Mapper：MyBatis 动态代理对象，负责执行套餐相关 SQL */
    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 按套餐类型查询套餐列表
     * 业务步骤：
     *   1) 接收查询条件（type：1=男士套餐/0=女士套餐；null=全部）
     *   2) 调用 Mapper 的动态 SQL 查询
     *   3) 返回套餐集合给 Controller 转 JSON
     * @param setmeal 查询条件对象
     * @return 套餐集合（套餐页对应 Tab 的数据源）
     */
    @Override
    public List<Setmeal> listSetmealByType(Setmeal setmeal) {
        // 调用 Mapper 执行带动态条件的查询 SQL（type 有值按类型过滤，null 查全部），返回套餐集合
        return setmealMapper.selectSetmealByType(setmeal);
    }

    /**
     * 按套餐编号查询套餐详情
     * 业务步骤：从入参取出 smId -> 调用 Mapper 按主键查询
     * @param setmeal 仅使用其中的 smId 属性
     * @return 套餐对象（下单页展示名称与价格）；不存在返回 null
     */
    @Override
    public Setmeal getSetmealById(Setmeal setmeal) {
        // 从入参对象中取出 smId，调用 Mapper 按主键查询单个套餐（不存在返回 null）
        return setmealMapper.selectSetmealById(setmeal.getSmId());
    }
}
