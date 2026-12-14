package com.neusoft.tijiancms.controller;

import com.neusoft.tijiancms.dto.OrdersPageRequestDto;
import com.neusoft.tijiancms.dto.OrdersPageResponseDto;
import com.neusoft.tijiancms.po.Orders;
import com.neusoft.tijiancms.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 体检订单控制器（表现层/控制层）
 *
 * 职责：接收管理端前端"订单管理"相关页面的请求，是医生日常工作
 *       的主入口：查订单 → 看详情/生成报告 → 录入报告 → 归档。
 *
 * 涉及的技术点：
 * 1. @RestController + @RequestMapping("/orders")：JSON 风格 REST 控制器，
 *    所有接口以 /orders 为前缀；
 * 2. @RequestBody：把前端 axios 提交的 JSON 体反序列化为 DTO/PO 对象；
 * 3. 返回值自动序列化为 JSON（Jackson），前端拿到结构化数据渲染表格；
 * 4. 三个接口都只用 POST：统一请求方式，参数放请求体而非 URL，
 *    避免参数出现在地址栏（相对安全、也便于传复杂对象）。
 */
@RestController
@RequestMapping("/orders")
public class OrdersController {

    /** 注入订单业务层对象（Controller → Service → Mapper 三层调用链的入口） */
    @Autowired
    private OrdersService ordersService;

    /**
     * 分页查询体检预约订单
     * 【前端调用页面】订单查询页（tijiancmsfront 的订单列表页）：
     * ① 页面加载/点"查询"按钮：把筛选条件（手机号、姓名模糊查询、性别、
     *    套餐下拉框、日期区间、状态）+ 分页参数打包为 JSON POST 过来；
     * ② 切换页码时也会带新的 pageNum 重新调用。
     * 业务步骤：
     * 1. @RequestBody 反序列化为 OrdersPageRequestDto；
     * 2. Service 层兜底分页参数并计算 offset；
     * 3. Mapper 执行动态 SQL（手机号/姓名 LIKE 模糊查询）+ LIMIT 分页；
     * 4. 返回 list（当前页数据，含用户/医院/套餐信息）+ total（总条数）。
     *
     * @param ordersPageRequestDto 查询条件与分页参数（全部可选）
     * @return 分页结果（list + total）
     */
    @PostMapping("/listOrders")
    public OrdersPageResponseDto listOrders(@RequestBody OrdersPageRequestDto ordersPageRequestDto) {
        // 调用业务层执行分页查询：Service 兜底分页参数、计算 offset，Mapper 执行动态条件 SQL + LIMIT 分页
        return ordersService.listOrders(ordersPageRequestDto);
    }

    /**
     * 查询预约订单详情
     * 【前端调用页面】订单详情页：点击列表某行"详情/报告"进入时，
     * 以 JSON POST {orderId} 调用本接口，回显订单完整信息。
     *
     * @param orders 只取其 orderId 字段
     * @return 订单详情（连表带出用户、医院、套餐信息）
     */
    @PostMapping("/getOrdersById")
    public Orders getOrdersById(@RequestBody Orders orders) {
        // 调用业务层按 orderId 连表查询订单详情（带出用户/医院/套餐信息），返回给前端渲染详情页
        return ordersService.getOrdersById(orders);
    }

    /**
     * 修改订单状态(体检报告归档)
     * 【前端调用页面】报告录入/报告详情页：医生录完检查值点"归档"按钮时，
     * 以 JSON POST {orderId, state=2} 调用本接口，把订单从"1=待体检"
     * 置为"2=已完成"，表示这次体检的业务流程结束。
     *
     * @param orders 取 orderId（定位订单）和 state（目标状态）
     * @return 受影响行数（1=成功，0=失败）
     */
    @PostMapping("/updateOrdersState")
    public int updateOrdersState(@RequestBody Orders orders) {
        // 调用业务层更新订单状态（1=待体检 → 2=已完成，即报告归档），返回受影响行数供前端判断成败
        return ordersService.updateOrdersState(orders);
    }
}
