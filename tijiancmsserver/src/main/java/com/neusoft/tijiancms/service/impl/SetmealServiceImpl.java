package com.neusoft.tijiancms.service.impl;

import com.neusoft.tijiancms.mapper.SetmealMapper;
import com.neusoft.tijiancms.po.Setmeal;
import com.neusoft.tijiancms.service.SetmealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 体检套餐业务逻辑层实现类
 *
 * 涉及的技术点：@Service 组件注册 + @Autowired 依赖注入（同其他 Service）。
 * 套餐查询是单表全量查询，业务简单，直接透传给 Mapper。
 */
@Service
public class SetmealServiceImpl implements SetmealService {

    /** 注入套餐 Mapper，负责执行查询 */
    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 查询全部体检套餐实现：直接透传给 Mapper。
     * 调用场景：订单查询页加载时填充"套餐"下拉框选项。
     *
     * @return 全部套餐集合
     */
    @Override
    public List<Setmeal> listSetmeal() {
        // 透传给 Mapper 执行全量查询 SQL（SELECT SMID,NAME,TYPE,PRICE FROM SETMEAL），返回套餐集合
        return setmealMapper.selectSetmeal();
    }
}
