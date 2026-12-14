package com.neusoft.tijian.mapper;

import com.neusoft.tijian.po.Orders;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * =====================================================================
 * Mapper 接口（数据访问层 DAO）—— 体检预约订单表操作
 * ---------------------------------------------------------------------
 * 【职责】：定义对 orders 表的增删查方法，具体 SQL 写在 OrdersMapper.xml 中，
 *          是本系统最核心的 Mapper（下单、查订单、退订、统计预约人数都靠它）。
 * 【对应数据表】：orders（同时 LEFT JOIN hospital / setmeal / users 三张表做关联查询）
 * 【被谁调用】：OrdersServiceImpl（下单、订单列表、退订）、CalendarServiceImpl（统计某月每天已约人数）
 * 【技术点】：
 *   - XML 中的 <resultMap> + <association>：把一条连表查询的"宽结果行"
 *     拆装到 Orders 及其内部的 Hospital/Setmeal/Users 三个关联对象里（对象关联映射）
 *   - useGeneratedKeys + keyProperty：插入订单后把数据库自增的 ORDERID 回填到
 *     orders.orderId，后续（如跳转报告页）可直接使用新订单号
 *   - @Param：多参数时给参数起名字，供 XML 中 #{参数名} 引用（本文件引入了该注解）
 * ===================================================================== */
public interface OrdersMapper {

    /**
     * 统计某用户"未完成"的订单数量 —— 对应 XML 中的 COUNT 统计 SQL
     * SQL 作用：SELECT COUNT(*) FROM ORDERS WHERE USERID=? AND STATE=1
     *          （STATE=1 表示"已预约待体检"，即未归档/未检完的订单）
     * @param userId 用户编号
     * @return 数量；业务上可用于限制同一用户重复预约、或显示"待体检 N 单"角标
     */
    int selectUnarchivedCountByUserId(String userId);

    /**
     * 插入一条体检预约订单 —— 对应 XML 中的下单 INSERT SQL
     * SQL 作用：INSERT INTO ORDERS (ORDERDATE, USERID, HPID, SMID, STATE) VALUES (#{...}, ...)
     *          useGeneratedKeys=true：插入成功后把数据库自增主键回填到 orders.orderId
     * @param orders 携带预约日期、用户、医院、套餐、状态的对象
     * @return 受影响行数（1=下单成功）
     * 前端调用链路：H5 确认订单页提交 -> OrdersController.addOrders -> 本方法
     */
    int insertOrders(Orders orders);

    /**
     * 查询某用户指定状态的订单列表（含医院/套餐/用户关联信息）—— 对应 XML 中的三表连表查询 SQL
     * SQL 作用：连 HOSPITAL、SETMEAL、USERS 三表 LEFT JOIN，按 USERID + STATE 过滤，
     *          按预约日期、订单号倒序排列（最近的订单排前面）；
     *          结果用 resultMap=OrdersResultMap 装配进关联对象
     * @param orders 仅使用其中的 userId(用户编号) 和 state(订单状态) 属性
     * @return 订单对象集合；"我的订单"页面按状态 Tab 调用（state=1 未归档待体检 / 2 已归档已检完）
     */
    List<Orders> selectOrdersByUserIdAndState(Orders orders);

    /**
     * 按订单号查询单个订单（含关联信息）—— 对应 XML 中的单条连表查询 SQL
     * SQL 作用：同上的三表 LEFT JOIN，条件换成 WHERE o.ORDERID=?
     * @param orderId 订单编号（主键）
     * @return 订单对象（含医院/套餐/用户）；不存在返回 null
     * 使用场景：订单详情页、退订前确认、按订单查报告时的信息回显
     */
    Orders selectOrdersById(Long orderId);

    /**
     * 删除订单 —— 对应 XML 中的 DELETE SQL
     * SQL 作用：DELETE FROM ORDERS WHERE ORDERID=?
     * @param orderId 订单编号
     * @return 受影响行数（1=删除成功）
     * 注：本项目中"退订"业务直接物理删除该订单记录，同时会级联删除/忽略相关报告数据（课程演示简化处理）
     */
    int deleteOrders(Long orderId);
}
