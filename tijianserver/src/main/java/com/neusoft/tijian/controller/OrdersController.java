package com.neusoft.tijian.controller;

import com.neusoft.tijian.po.Orders;
import com.neusoft.tijian.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * =====================================================================
 * 控制层（Controller）—— 体检预约订单模块接口（系统核心）
 * ---------------------------------------------------------------------
 * 【职责】：接收 H5 前端发来的订单相关 HTTP 请求：下单前查重、提交订单、
 *          查询订单列表/详情、取消预约，并把结果转成 JSON 返回。
 * 【对外接口】：
 *   - POST /orders/getOrdersByUserId   查询用户未完成(待体检)订单数
 *   - POST /orders/saveOrders          提交体检预约（下单）
 *   - POST /orders/listOrdersByUserId  查询用户订单列表（按状态）
 *   - POST /orders/removeOrders        取消预约（退订）
 *   - POST /orders/getOrdersById       查询订单详情
 * 【对应数据表】：orders（连 hospital/setmeal/users 做关联查询）
 * 【技术点】：@RestController（返回 JSON）、@PostMapping + @RequestBody（接收 JSON 请求体）、
 *           @Autowired（注入业务层 Bean）；下单返回值是新订单号（由自增主键回填得到）
 * ===================================================================== */
@RestController
@RequestMapping("/orders")
public class OrdersController {

    /** 订单业务层对象：下单、查单、退订等核心业务都在业务层实现 */
    @Autowired
    private OrdersService ordersService;

    /**
     * 查询用户是否有未归档(未完成)的体检预约
     * 前端调用处：H5 下单页提交订单"之前"，先调本接口判断是否已有待体检订单（防重复预约）
     * 功能：统计该用户 state=1（已预约待体检）的订单数量
     * @param orders 请求体 JSON 中携带 userId（用户编号）
     * @return 待体检订单数量（>0 时前端可提示"您已有未完成的预约"）
     */
    @PostMapping("/getOrdersByUserId")
    public int getOrdersByUserId(@RequestBody Orders orders) {
        // 调用业务层统计该用户待体检(state=1)的订单数量，前端据此判断是否重复预约
        return ordersService.getOrdersByUserId(orders);
    }

    /**
     * 保存体检预约订单(返回自动生成的预约编号)
     * 前端调用处：H5 确认订单页点击"提交预约/支付"按钮
     * 功能：把预约信息写入 orders 表，订单状态由业务层初始化为 1（待体检）
     * @param orders 请求体 JSON 携带 orderDate（预约日期）、userId、hpId（医院）、smId（套餐）
     * @return 新订单编号（数据库自增主键回填得到），前端用它做下单成功后的跳转/提示
     */
    @PostMapping("/saveOrders")
    public int saveOrders(@RequestBody Orders orders) {
        // 调用业务层把预约信息插入 orders 表，返回由数据库自增主键回填的新订单编号
        return ordersService.saveOrders(orders);
    }

    /**
     * 查询用户的预约订单列表
     * 前端调用处：H5 "我的订单"页加载、切换状态 Tab（待体检/已检完）时
     * 功能：按用户编号+订单状态查询订单（每个订单内含医院、套餐、用户关联信息，一次请求即可渲染完整卡片）
     * @param orders 请求体 JSON 携带 userId（必填）和 state（1=未归档待体检/2=已归档已检完）
     * @return 订单对象 JSON 数组，按预约日期倒序排列
     */
    @PostMapping("/listOrdersByUserId")
    public List<Orders> listOrdersByUserId(@RequestBody Orders orders) {
        // 调用业务层按用户编号+状态查询订单列表（内含医院/套餐关联信息），序列化为 JSON 数组返回
        return ordersService.listOrdersByUserId(orders);
    }

    /**
     * 取消预约
     * 前端调用处：H5 订单详情/订单列表点击"取消预约"按钮
     * 功能：按订单编号删除订单记录（物理删除）
     * @param orders 请求体 JSON 中携带 orderId（订单编号）
     * @return 受影响行数（1=取消成功）
     */
    @PostMapping("/removeOrders")
    public int removeOrders(@RequestBody Orders orders) {
        // 调用业务层按订单编号删除订单记录，把受影响行数（1=取消成功）返回给前端
        return ordersService.removeOrders(orders);
    }

    /**
     * 查询预约订单详情
     * 前端调用处：H5 点击某个订单进入详情页；查看报告前回显订单信息时
     * 功能：按订单编号查询单个订单（含关联的医院/套餐/用户信息）
     * @param orders 请求体 JSON 中携带 orderId（订单编号）
     * @return 订单对象 JSON；不存在时为 null
     */
    @PostMapping("/getOrdersById")
    public Orders getOrdersById(@RequestBody Orders orders) {
        // 调用业务层按订单编号查询单个订单详情（含关联的医院/套餐/用户信息），序列化为 JSON 返回
        return ordersService.getOrdersById(orders);
    }
}
