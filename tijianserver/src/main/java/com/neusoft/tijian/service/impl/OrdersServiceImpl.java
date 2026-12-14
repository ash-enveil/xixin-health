package com.neusoft.tijian.service.impl;

import com.neusoft.tijian.mapper.OrdersMapper;
import com.neusoft.tijian.po.Orders;
import com.neusoft.tijian.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * =====================================================================
 * 业务层实现类 —— 体检预约订单模块（系统核心业务）
 * ---------------------------------------------------------------------
 * 【职责】：实现 OrdersService 接口：下单（含状态初始化、主键回填）、
 *          查订单列表、退订、按编号查详情、统计待体检订单数。
 * 【技术点】：
 *   - @Service + @Autowired：注册为 Spring Bean 并注入 OrdersMapper 代理对象
 *   - 主键回填：依赖 OrdersMapper.xml 中 insert 的 useGeneratedKeys 配置，
 *     插入后 MyBatis 自动把数据库自增的 ORDERID 写回 orders.orderId，
 *     这样新订单号无需再次查询数据库即可获得 —— 下单接口返回值就是它
 * 【调用链路】：OrdersController -> 本类 -> OrdersMapper（SQL 在 OrdersMapper.xml）
 * ===================================================================== */
@Service
public class OrdersServiceImpl implements OrdersService {

    /** 订单表 Mapper：MyBatis 动态代理对象，负责执行订单相关 SQL */
    @Autowired
    private OrdersMapper ordersMapper;

    /**
     * 查询某用户"待体检"（state=1）的订单数量
     * 业务步骤：从入参取出 userId -> 调用 Mapper 的 COUNT 统计 SQL
     * @param orders 仅使用其中的 userId 属性
     * @return 待体检订单数量（Controller 用它做"重复预约"校验）
     */
    @Override
    public int getOrdersByUserId(Orders orders) {
        // 从入参取出 userId，调用 Mapper 执行 COUNT 统计 SQL，返回待体检(state=1)订单数量
        return ordersMapper.selectUnarchivedCountByUserId(orders.getUserId());
    }

    /**
     * 保存体检预约订单（下单核心方法）
     * 业务步骤：
     *   1) 接收前端提交的订单信息（预约日期、用户编号、医院编号、套餐编号）
     *   2) 把订单状态初始化为 1（1=已预约待体检，新订单的默认状态）
     *   3) 调用 Mapper 执行 INSERT（useGeneratedKeys 会把自增 ORDERID 回填到 orders.orderId）
     *   4) 返回新订单编号给 Controller，前端下单成功后可用它跳转订单详情/报告页
     * @param orders 待保存的订单对象
     * @return 数据库自动生成的预约编号（订单 ID）
     */
    @Override
    public int saveOrders(Orders orders) {
        // 把订单状态初始化为 1（1=已预约待体检，新订单的默认状态）
        orders.setState(1);
        // 调用 Mapper 执行 INSERT，useGeneratedKeys 会把数据库自增的 ORDERID 回填到 orders.orderId
        ordersMapper.insertOrders(orders);
        // 返回数据库自动生成的预约编号
        return orders.getOrderId().intValue();
    }

    /**
     * 查询某用户指定状态的订单列表
     * 业务步骤：把含 userId/state 的对象直接交给 Mapper 执行三表连表查询，
     *          查询结果中每个订单已装配好 hospital/setmeal/users 关联对象
     * @param orders 使用其中的 userId（必填）与 state（状态过滤）
     * @return 订单集合（"我的订单"页面按状态 Tab 展示）
     */
    @Override
    public List<Orders> listOrdersByUserId(Orders orders) {
        // 调用 Mapper 执行三表连表查询（orders 连 hospital/setmeal/users），结果已装配好关联对象
        return ordersMapper.selectOrdersByUserIdAndState(orders);
    }

    /**
     * 退订订单
     * 业务步骤：从入参取出 orderId -> 调用 Mapper 执行 DELETE（物理删除该订单）
     * @param orders 仅使用其中的 orderId 属性
     * @return 受影响行数（1=退订成功）
     */
    @Override
    public int removeOrders(Orders orders) {
        // 从入参取出 orderId，调用 Mapper 执行 DELETE SQL 物理删除该订单，返回受影响行数
        return ordersMapper.deleteOrders(orders.getOrderId());
    }

    /**
     * 按订单号查询订单详情
     * 业务步骤：从入参取出 orderId -> 调用 Mapper 按主键连表查询
     * @param orders 仅使用其中的 orderId 属性
     * @return 订单对象（含医院/套餐/用户）；不存在返回 null
     */
    @Override
    public Orders getOrdersById(Orders orders) {
        // 从入参取出 orderId，调用 Mapper 按主键连表查询单个订单（不存在返回 null）
        return ordersMapper.selectOrdersById(orders.getOrderId());
    }
}
