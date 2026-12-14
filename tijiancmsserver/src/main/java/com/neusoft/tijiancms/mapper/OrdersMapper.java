package com.neusoft.tijiancms.mapper;

import com.neusoft.tijiancms.dto.OrdersPageRequestDto;
import com.neusoft.tijiancms.po.Orders;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单数据访问层接口（Mapper/DAO 层）
 *
 * 职责：定义对 ORDERS 表的全部数据库操作（增删改查的"查"与"改"）。
 *       SQL 语句写在 resources/mapper/OrdersMapper.xml 中，
 *       通过 namespace="com.neusoft.tijiancms.mapper.OrdersMapper" 与本接口绑定。
 *
 * 涉及的技术点：
 * 1. 本接口不需要写实现类：MyBatis 启动时用 JDK 动态代理自动生成实现，
 *    由主启动类的 @MapperScan("...mapper") 扫描并注册进 Spring 容器；
 * 2. @Param 注解给参数起别名，供 XML 中 #{xxx} 取值（多参数时必须写）；
 * 3. XML 中使用 #{} 占位符（预编译 PreparedStatement 参数），
 *    值以参数形式传入，从根本上防止 SQL 注入（评审重点）；
 * 4. 分页采用 LIMIT #{offset}, #{pageSize} 手写实现。
 */
public interface OrdersMapper {

    /**
     * 分页查询订单列表（连表带出用户姓名/性别、医院名称、套餐名称/价格）
     * SQL：selectOrders（XML 中复用 joinColumns/joinTables/queryCondition 三个 <sql> 片段）
     * 动态条件：手机号模糊、姓名模糊、性别、套餐、预约日期区间、订单状态，全部可选
     *
     * @param dto    查询条件与分页参数（pageSize 从中获取）
     * @param offset LIMIT 起始行号 = (pageNum-1)*pageSize，由 Service 层计算
     * @return 当前页订单集合（含 <association> 装配的关联对象）
     */
    List<Orders> selectOrders(@Param("dto") OrdersPageRequestDto dto, @Param("offset") int offset);

    /**
     * 统计符合查询条件的订单总条数（与 selectOrders 使用同一套动态条件）
     * SQL：selectOrdersCount —— SELECT COUNT(*)，供前端分页组件计算总页数
     *
     * @param dto 查询条件
     * @return 总条数
     */
    Long selectOrdersCount(@Param("dto") OrdersPageRequestDto dto);

    /**
     * 按订单ID查询单条订单详情（同样连表带出用户/医院/套餐信息）
     * SQL：selectOrdersById —— WHERE o.ORDERID = #{orderId}
     *
     * @param orderId 订单ID（主键）
     * @return 订单对象；不存在时返回 null
     */
    Orders selectOrdersById(Long orderId);

    /**
     * 修改订单状态（报告归档时把状态从 1=待体检 改为 2=已完成）
     * SQL：updateOrdersState —— UPDATE ORDERS SET STATE = #{state} WHERE ORDERID = #{orderId}
     *
     * @param orders 只取其 orderId 和 state 两个字段
     * @return 受影响行数（1=成功，0=订单不存在）
     */
    int updateOrdersState(Orders orders);
}
