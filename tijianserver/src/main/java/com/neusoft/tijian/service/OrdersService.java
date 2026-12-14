package com.neusoft.tijian.service;

import com.neusoft.tijian.po.Orders;

import java.util.List;

/**
 * =====================================================================
 * 业务层接口 —— 体检预约订单模块
 * ---------------------------------------------------------------------
 * 【职责】：定义订单核心业务的契约：下单前校验（是否重复预约）、
 *          保存订单、按用户查订单列表、退订、按订单号查详情。
 * 【调用关系】：OrdersController -> 本接口 -> OrdersServiceImpl -> OrdersMapper
 * ===================================================================== */
public interface OrdersService {

    /**
     * 查询某用户"待体检"（state=1）的订单数量 —— 用于下单前去重校验
     * @param orders 仅使用其中的 userId 属性
     * @return 待体检订单数量
     */
    int getOrdersByUserId(Orders orders);

    /**
     * 保存体检预约订单（下单）
     * @param orders 携带预约日期、用户、医院、套餐、状态
     * @return 受影响行数（1=下单成功）
     */
    int saveOrders(Orders orders);

    /**
     * 查询某用户指定状态的订单列表（含医院/套餐/用户关联信息）
     * @param orders 使用其中的 userId（必填）与 state（状态过滤）
     * @return 订单集合（"我的订单"页面数据源）
     */
    List<Orders> listOrdersByUserId(Orders orders);

    /**
     * 退订订单（删除订单记录）
     * @param orders 仅使用其中的 orderId 属性
     * @return 受影响行数（1=退订成功）
     */
    int removeOrders(Orders orders);

    /**
     * 按订单号查询订单详情
     * @param orders 仅使用其中的 orderId 属性
     * @return 订单对象（含关联医院/套餐/用户）；不存在返回 null
     */
    Orders getOrdersById(Orders orders);
}
