package com.neusoft.tijiancms.po;

/**
 * 体检套餐实体类（PO）
 *
 * 职责：与数据库 SETMEAL 表一一对应，封装"体检套餐"信息（如 入职体检、
 *       全身健康检查、中老年体检等）。套餐是一组检查项目的集合，
 *       用户下单选择套餐，套餐再通过 SETMEALDETAILED 中间表关联多个检查项目。
 *
 * 涉及的技术点：
 * 1. 管理端订单查询页的"套餐下拉框"数据就来自本类（SetmealController.listSetmeal）；
 * 2. 套餐 → 检查项目 是多对多关系，通过中间表 SETMEALDETAILED 维联。
 */
public class Setmeal {

    /** 套餐ID（对应 SETMEAL 表 SMID 字段，主键，自增），订单表通过 SMID 外键关联到本表 */
    private Integer smId;
    /** 套餐名称（对应 SETMEAL 表 NAME 字段），如"入职体检" */
    private String name;
    /** 套餐类型（对应 SETMEAL 表 TYPE 字段），用于前端分类展示，如：1=常规体检、2=入职体检、3=专项体检（具体枚举以数据库字典为准） */
    private Integer type;
    /** 套餐价格（对应 SETMEAL 表 PRICE 字段），单位元，Double 类型（教学项目简化，实际计费系统常用 BigDecimal 避免浮点误差） */
    private Double price;

    /**
     * 获取套餐ID
     * @return 套餐ID（主键）
     */
    public Integer getSmId() {
        return smId;
    }

    /**
     * 设置套餐ID
     * @param smId 套餐ID（主键）
     */
    public void setSmId(Integer smId) {
        this.smId = smId;
    }

    /**
     * 获取套餐名称
     * @return 套餐名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置套餐名称
     * @param name 套餐名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取套餐类型
     * @return 套餐类型枚举值
     */
    public Integer getType() {
        return type;
    }

    /**
     * 设置套餐类型
     * @param type 套餐类型枚举值
     */
    public void setType(Integer type) {
        this.type = type;
    }

    /**
     * 获取套餐价格
     * @return 价格（元）
     */
    public Double getPrice() {
        return price;
    }

    /**
     * 设置套餐价格
     * @param price 价格（元）
     */
    public void setPrice(Double price) {
        this.price = price;
    }
}
