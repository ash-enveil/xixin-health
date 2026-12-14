package com.neusoft.tijiancms.service;

import com.neusoft.tijiancms.dto.OrdersPageRequestDto;
import com.neusoft.tijiancms.dto.OrdersPageResponseDto;
import com.neusoft.tijiancms.po.Orders;

/**
 * 订单业务逻辑层接口（Service 层）
 *
 * 职责：声明订单管理相关的业务方法，是医生端订单管理页面的后端支撑：
 * 订单分页查询 → 订单详情 → 报告归档（改状态），贯穿整个体检报告工作流。
 */
public interface OrdersService {

    /**
     * 分页查询订单列表（支持手机号/姓名/性别/套餐/日期区间/状态等可选条件）
     *
     * @param ordersPageRequestDto 查询条件 + 分页参数
     * @return 分页结果：当前页订单集合 + 符合条件的总条数
     */
    OrdersPageResponseDto listOrders(OrdersPageRequestDto ordersPageRequestDto);

    /**
     * 按订单ID查询订单详情（含用户、医院、套餐关联信息）
     *
     * @param orders 只取其 orderId 作为查询条件
     * @return 订单详情对象；不存在时返回 null
     */
    Orders getOrdersById(Orders orders);

    /**
     * 修改订单状态（体检报告归档：1=待体检 → 2=已完成）
     *
     * @param orders 取 orderId（定位订单）和 state（目标状态）
     * @return 受影响行数（1=成功）
     */
    int updateOrdersState(Orders orders);
}
