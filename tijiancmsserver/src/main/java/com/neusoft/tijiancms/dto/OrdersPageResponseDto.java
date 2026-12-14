package com.neusoft.tijiancms.dto;

import com.neusoft.tijiancms.po.Orders;

import java.util.List;

/**
 * 体检预约订单分页查询——响应结果 DTO
 *
 * 职责：封装分页查询结果返回给前端。标准分页接口的两要素：
 *       list=当前页数据集合，total=符合条件的总记录数。
 *       前端 ElementPlus 的分页组件(el-pagination)靠 total 计算总页数，
 *       靠 list 渲染表格。
 *
 * 涉及的技术点：
 * 1. Spring MVC 把返回对象自动序列化为 JSON（依赖 Jackson），
 *    无需手动拼 JSON 字符串；
 * 2. 本项目采用"手写 LIMIT 分页"而非 PageHelper 插件：
 *    Service 层计算 offset=(pageNum-1)*pageSize，两条 SQL 分别查
 *    当前页数据和 COUNT 总数（见 OrdersServiceImpl / OrdersMapper.xml），
 *    评审时可以说明这是分页的最底层原理。
 */
public class OrdersPageResponseDto {

    /** 当前页的订单数据集合（每条 Orders 已含关联的用户、医院、套餐信息） */
    private List<Orders> list;
    /** 符合查询条件的订单总条数（不分页时的总数，用于前端计算页码） */
    private Long total;

    /**
     * 获取当前页数据集合
     * @return 订单集合
     */
    public List<Orders> getList() {
        return list;
    }

    /**
     * 设置当前页数据集合
     * @param list 订单集合
     */
    public void setList(List<Orders> list) {
        this.list = list;
    }

    /**
     * 获取总记录数
     * @return 总条数
     */
    public Long getTotal() {
        return total;
    }

    /**
     * 设置总记录数
     * @param total 总条数
     */
    public void setTotal(Long total) {
        this.total = total;
    }
}
