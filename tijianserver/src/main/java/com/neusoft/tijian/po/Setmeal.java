package com.neusoft.tijian.po;

/**
 * =====================================================================
 * 实体类（PO）—— 体检套餐表
 * ---------------------------------------------------------------------
 * 【职责】：与数据库 setmeal 表一一对应，一个 Setmeal 对象代表一个体检套餐
 *          （如"入职体检套餐""老年关爱套餐"），用于套餐列表展示与下单计价。
 * 【对应数据表】：setmeal（体检套餐表）
 * 【参与的业务】：
 *   - 套餐列表：SetmealController 按套餐类型(type)分组查询返回前端展示
 *   - 下单：用户选定套餐后，订单(Orders)记录套餐编号 smId 与价格 price
 * 【技术点】：JavaBean 规范；price 用 Double 演示，实际支付系统建议用 BigDecimal 避免浮点误差
 * ===================================================================== */
public class Setmeal {

    /** 对应 setmeal 表的 sm_id 字段：套餐唯一编号（主键），下单时写入订单表作为外键关联 */
    private Integer smId;

    /** 对应 setmeal 表的 name 字段：套餐名称，如"男士-基础套餐"，列表页直接展示 */
    private String name;

    /** 对应 setmeal 表的 type 字段：套餐类型，约定 1=男士套餐、0=女士套餐（前端按性别分 Tab 展示） */
    private Integer type;

    /** 对应 setmeal 表的 price 字段：套餐价格（单位：元），下单时作为订单金额写入 orders 表 */
    private Double price;

    /** 获取套餐编号 */
    public Integer getSmId() {
        return smId;
    }

    /** 设置套餐编号 */
    public void setSmId(Integer smId) {
        this.smId = smId;
    }

    /** 获取套餐名称 */
    public String getName() {
        return name;
    }

    /** 设置套餐名称 */
    public void setName(String name) {
        this.name = name;
    }

    /** 获取套餐类型 */
    public Integer getType() {
        return type;
    }

    /** 设置套餐类型 */
    public void setType(Integer type) {
        this.type = type;
    }

    /** 获取套餐价格 */
    public Double getPrice() {
        return price;
    }

    /** 设置套餐价格 */
    public void setPrice(Double price) {
        this.price = price;
    }
}
