package com.neusoft.tijiancms.po;

/**
 * 医院实体类（PO）
 *
 * 职责：与数据库 HOSPITAL 表一一对应，封装体检机构/医院的基本信息。
 *       在本管理系统中，医院信息主要作为订单的关联数据出现
 *       （OrdersMapper.xml 查订单时 LEFT JOIN HOSPITAL 带出医院名称）。
 *
 * 涉及的技术点：
 * 1. 订单(ORDERS) → 医院(HOSPITAL) 是多对一关系，通过 HPID 外键关联；
 * 2. 本管理端只"读"医院信息，医院数据的维护在客户端/运营端完成。
 */
public class Hospital {

    /** 医院ID（对应 HOSPITAL 表 HPID 字段，主键，自增） */
    private Integer hpId;
    /** 医院名称（对应 HOSPITAL 表 NAME 字段），订单列表页显示用 */
    private String name;
    /** 医院图片（对应 HOSPITAL 表 PICTURE 字段），存储图片的 URL 或文件名，客户端展示用 */
    private String picture;
    /** 联系电话（对应 HOSPITAL 表 TELEPHONE 字段） */
    private String telephone;
    /** 医院地址（对应 HOSPITAL 表 ADDRESS 字段） */
    private String address;
    /** 营业时间（对应 HOSPITAL 表 BUSINESSHOURS 字段），如 "08:00-17:00"，提示用户体检时间段 */
    private String businessHours;
    /** 预约截止时间（对应 HOSPITAL 表 DEADLINE 字段），如提前1天，表示最晚可预约的时间规则 */
    private String deadline;
    /** 挂号/退约规则（对应 HOSPITAL 表 RULE 字段），如：1=提前1天、2=提前2天（以数据库字典为准） */
    private Integer rule;
    /** 医院状态（对应 HOSPITAL 表 STATE 字段）：1=营业中/可用，0=停用（以数据库字典为准） */
    private Integer state;

    /**
     * 获取医院ID
     * @return 医院ID（主键）
     */
    public Integer getHpId() {
        return hpId;
    }

    /**
     * 设置医院ID
     * @param hpId 医院ID（主键）
     */
    public void setHpId(Integer hpId) {
        this.hpId = hpId;
    }

    /**
     * 获取医院名称
     * @return 医院名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置医院名称
     * @param name 医院名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取医院图片
     * @return 图片 URL/文件名
     */
    public String getPicture() {
        return picture;
    }

    /**
     * 设置医院图片
     * @param picture 图片 URL/文件名
     */
    public void setPicture(String picture) {
        this.picture = picture;
    }

    /**
     * 获取联系电话
     * @return 联系电话
     */
    public String getTelephone() {
        return telephone;
    }

    /**
     * 设置联系电话
     * @param telephone 联系电话
     */
    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    /**
     * 获取医院地址
     * @return 医院地址
     */
    public String getAddress() {
        return address;
    }

    /**
     * 设置医院地址
     * @param address 医院地址
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * 获取营业时间
     * @return 营业时间字符串
     */
    public String getBusinessHours() {
        return businessHours;
    }

    /**
     * 设置营业时间
     * @param businessHours 营业时间字符串
     */
    public void setBusinessHours(String businessHours) {
        this.businessHours = businessHours;
    }

    /**
     * 获取预约截止时间
     * @return 预约截止时间
     */
    public String getDeadline() {
        return deadline;
    }

    /**
     * 设置预约截止时间
     * @param deadline 预约截止时间
     */
    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    /**
     * 获取挂号/退约规则
     * @return 规则枚举值
     */
    public Integer getRule() {
        return rule;
    }

    /**
     * 设置挂号/退约规则
     * @param rule 规则枚举值
     */
    public void setRule(Integer rule) {
        this.rule = rule;
    }

    /**
     * 获取医院状态
     * @return 状态（1=可用，0=停用）
     */
    public Integer getState() {
        return state;
    }

    /**
     * 设置医院状态
     * @param state 状态（1=可用，0=停用）
     */
    public void setState(Integer state) {
        this.state = state;
    }
}
