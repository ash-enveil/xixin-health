package com.neusoft.tijiancms.controller;

import com.neusoft.tijiancms.po.Setmeal;
import com.neusoft.tijiancms.service.SetmealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 体检套餐控制器（表现层/控制层）
 *
 * 职责：接收管理端前端"套餐下拉框"的数据请求。
 * 本控制器方法无入参（全量查询，不需要前端传条件）。
 *
 * 涉及的技术点：@RestController + @PostMapping 组合，
 * 返回 List<Setmeal> 自动序列化为 JSON 数组。
 */
@RestController
@RequestMapping("/setmeal")
public class SetmealController {

    /** 注入套餐业务层对象 */
    @Autowired
    private SetmealService setmealService;

    /**
     * 查询全部体检套餐(套餐类型下拉框)
     * 【前端调用页面】订单查询页：页面加载时调用本接口，
     * 用返回的套餐集合(smId/name/price)填充"套餐"下拉框选项。
     *
     * @return 全部体检套餐集合
     */
    @PostMapping("/listSetmeal")
    public List<Setmeal> listSetmeal() {
        // 调用业务层查询全部套餐，返回的集合由 Jackson 自动序列化为 JSON 数组，前端填充下拉框
        return setmealService.listSetmeal();
    }
}
