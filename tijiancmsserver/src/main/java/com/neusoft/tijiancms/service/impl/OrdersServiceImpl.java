package com.neusoft.tijiancms.service.impl;

import com.neusoft.tijiancms.dto.OrdersPageRequestDto;
import com.neusoft.tijiancms.dto.OrdersPageResponseDto;
import com.neusoft.tijiancms.mapper.OrdersMapper;
import com.neusoft.tijiancms.po.Orders;
import com.neusoft.tijiancms.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 订单业务逻辑层实现类
 *
 * 涉及的技术点：
 * 1. @Service + @Autowired：组件扫描注册 Bean + 依赖自动注入；
 * 2. 手写物理分页：LIMIT offset, pageSize（未使用 PageHelper 插件），
 *    分页公式 offset = (pageNum - 1) * pageSize 在本层计算，
 *    Mapper 只负责执行 SQL——体现"业务逻辑在 Service 层"的分层原则。
 */
@Service
public class OrdersServiceImpl implements OrdersService {

    /** 注入订单 Mapper，负责真正执行数据库操作 */
    @Autowired
    private OrdersMapper ordersMapper;

    /**
     * 分页查询订单列表实现。
     * 业务步骤：
     * 1. 参数兜底：页码为 null 或小于 1 时重置为 1，防止 LIMIT 出现负数偏移；
     * 2. 参数兜底：每页条数为 null 或小于 1 时重置为 10；
     * 3. 计算分页起始行 offset = (pageNum - 1) * pageSize，
     *    例如第 3 页、每页 10 条 → offset=20，SQL 为 LIMIT 20,10；
     * 4. 分别执行两条 SQL：查当前页数据 list + 查总数 total，
     *    两者使用完全相同的动态查询条件；
     * 5. 封装进 OrdersPageResponseDto 返回给 Controller。
     *
     * @param ordersPageRequestDto 查询条件与分页参数（手机号/姓名为模糊查询）
     * @return 分页结果（list + total）
     */
    @Override
    public OrdersPageResponseDto listOrders(OrdersPageRequestDto ordersPageRequestDto) {
        // 参数兜底①：页码为 null 或小于 1 时重置，防止 LIMIT 计算出负数偏移导致 SQL 报错
        if (ordersPageRequestDto.getPageNum() == null || ordersPageRequestDto.getPageNum() < 1) {
            // 把页码重置为默认第 1 页
            ordersPageRequestDto.setPageNum(1);
        }
        // 参数兜底②：每页条数为 null 或小于 1 时重置为默认 10 条
        if (ordersPageRequestDto.getPageSize() == null || ordersPageRequestDto.getPageSize() < 1) {
            // 把每页条数重置为 10
            ordersPageRequestDto.setPageSize(10);
        }
        // 计算物理分页起始行：offset = (页码-1) × 每页条数，如第 3 页每页 10 条 → offset=20（SQL 为 LIMIT 20,10）
        int offset = (ordersPageRequestDto.getPageNum() - 1) * ordersPageRequestDto.getPageSize();

        // 创建响应 DTO，用来封装"当前页数据 list + 总条数 total"两个分页要素
        OrdersPageResponseDto responseDto = new OrdersPageResponseDto();
        // 查当前页数据：执行连表 + 动态条件 + LIMIT 分页的 SQL，结果装入 list 字段
        responseDto.setList(ordersMapper.selectOrders(ordersPageRequestDto, offset));
        // 查总条数：执行相同动态条件的 COUNT(*) SQL，装入 total 字段（前端据此计算总页数）
        responseDto.setTotal(ordersMapper.selectOrdersCount(ordersPageRequestDto));
        // 返回封装好的分页结果，由 Controller 序列化为 JSON 给前端
        return responseDto;
    }

    /**
     * 查询订单详情实现：从入参对象中取出 orderId 传给 Mapper 连表查询。
     * 调用场景：订单详情页回显，以及生成报告模板前获取订单的套餐ID。
     *
     * @param orders 只取其 orderId 字段
     * @return 订单详情（含用户/医院/套餐）；订单不存在返回 null
     */
    @Override
    public Orders getOrdersById(Orders orders) {
        return ordersMapper.selectOrdersById(orders.getOrderId());
    }

    /**
     * 修改订单状态实现：直接透传给 Mapper 执行 UPDATE。
     * 业务场景：医生完成报告录入后点"归档"，把订单状态改为 2=已完成。
     *
     * @param orders 取 orderId（定位）和 state（目标状态）
     * @return 受影响行数（1=成功，0=订单不存在）
     */
    @Override
    public int updateOrdersState(Orders orders) {
        return ordersMapper.updateOrdersState(orders);
    }
}
