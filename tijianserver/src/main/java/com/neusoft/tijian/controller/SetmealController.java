package com.neusoft.tijian.controller;

import com.neusoft.tijian.po.Setmeal;
import com.neusoft.tijian.service.SetmealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * =====================================================================
 * 控制层（Controller）—— 体检套餐模块接口
 * ---------------------------------------------------------------------
 * 【职责】：接收 H5 前端发来的套餐相关 HTTP 请求，调用业务层查询套餐列表/详情，
 *          并把结果转成 JSON 返回。
 * 【对外接口】：
 *   - POST /setmeal/listSetmealByType 按套餐类型查询套餐列表
 *   - POST /setmeal/getSetmealById    查询单个套餐详情
 * 【对应数据表】：setmeal（经业务层/持久层间接操作）
 * 【技术点】：@RestController（返回 JSON）、@PostMapping + @RequestBody（接收 JSON 请求体）、
 *           @Autowired（注入业务层 Bean）
 * ===================================================================== */
@RestController
@RequestMapping("/setmeal")
public class SetmealController {

    /** 套餐业务层对象：负责具体查询逻辑 */
    @Autowired
    private SetmealService setmealService;

    /**
     * 按套餐类型查询体检套餐列表
     * 前端调用处：H5 套餐页加载、切换分类 Tab（男士/女士）时
     * 功能：按套餐类型 type 过滤查询
     * @param setmeal 请求体 JSON 中携带 type（1=男士套餐/0=女士套餐；不传查全部）
     * @return 套餐对象 JSON 数组（名称+价格，卡片式展示）
     */
    @PostMapping("/listSetmealByType")
    public List<Setmeal> listSetmealByType(@RequestBody Setmeal setmeal) {
        // 调用业务层按套餐类型（1=男士/0=女士）查询套餐列表，序列化为 JSON 数组返回给前端
        return setmealService.listSetmealByType(setmeal);
    }

    /**
     * 查询体检套餐详情
     * 前端调用处：H5 点击某套餐进入详情页；下单页回显所选套餐时
     * 功能：按套餐编号查询单个套餐完整信息
     * @param setmeal 请求体 JSON 中携带 smId（套餐编号）
     * @return 套餐对象 JSON；不存在时为 null
     */
    @PostMapping("/getSetmealById")
    public Setmeal getSetmealById(@RequestBody Setmeal setmeal) {
        // 调用业务层按套餐编号查询单个套餐详情，序列化为 JSON 对象返回（不存在时为 null）
        return setmealService.getSetmealById(setmeal);
    }
}
