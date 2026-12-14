package com.neusoft.tijiancms.po;

import java.util.Date;

/**
 * 体检预约订单实体类（PO）
 *
 * 职责：与数据库 ORDERS 表一一对应，封装"用户预约体检"生成的订单信息。
 *       这是本管理系统的核心业务表：医生在管理端查询订单 → 查看详情 →
 *       生成报告模板 → 录入检查值 → 归档，整个流程都围绕 ORDERS 展开。
 *
 * 涉及的技术点：
 * 1. 订单与用户(Users)、医院(Hospital)、套餐(Setmeal) 是多对一关系，
 *    本类直接"内嵌"这三个关联对象，由 OrdersMapper.xml 中
 *    <association> 一对一映射完成装配（对应 SQL 的 LEFT JOIN 查询）；
 * 2. state 状态字段用 Integer 表达多种业务状态，是典型的"状态机"设计；
 * 3. 序列化时 Date 类型统一按 application.yml 配置的 yyyy-MM-dd 输出。
 */
public class Orders {

    /** 订单ID（对应 ORDERS 表 ORDERID 字段，主键，自增），列表默认按该字段倒序排列（最新的在前） */
    private Long orderId;
    /** 预约体检的日期（对应 ORDERS 表 ORDERDATE 字段），即用户计划去医院体检的日期 */
    private Date orderDate;
    /** 下单用户ID（对应 ORDERS 表 USERID 字段，外键 → USERS.USERID，本系统里即用户手机号） */
    private String userId;
    /** 体检医院ID（对应 ORDERS 表 HPID 字段，外键 → HOSPITAL.HPID） */
    private Integer hpId;
    /** 体检套餐ID（对应 ORDERS 表 SMID 字段，外键 → SETMEAL.SMID），套餐决定了报告模板里包含哪些检查项目 */
    private Integer smId;
    /** 订单状态（对应 ORDERS 表 STATE 字段）：1=待体检（用户已预约、还没来体检）；2=体检完成/报告已归档（医生录入完检查值并归档） */
    private Integer state;

    /** 订单关联的用户对象（非数据库字段，由 LEFT JOIN USERS + MyBatis <association> 装配），用于列表页显示用户姓名、性别 */
    private Users users;
    /** 订单关联的医院对象（非数据库字段，由 LEFT JOIN HOSPITAL + <association> 装配），用于显示医院名称 */
    private Hospital hospital;
    /** 订单关联的体检套餐对象（非数据库字段，由 LEFT JOIN SETMEAL + <association> 装配），用于显示套餐名称、价格 */
    private Setmeal setmeal;

    /**
     * 获取订单ID
     * @return 订单ID（主键）
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * 设置订单ID
     * @param orderId 订单ID（主键）
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * 获取预约体检日期
     * @return 预约日期
     */
    public Date getOrderDate() {
        return orderDate;
    }

    /**
     * 设置预约体检日期
     * @param orderDate 预约日期
     */
    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }

    /**
     * 获取下单用户ID
     * @return 用户ID（手机号）
     */
    public String getUserId() {
        return userId;
    }

    /**
     * 设置下单用户ID
     * @param userId 用户ID（手机号）
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /**
     * 获取体检医院ID
     * @return 医院ID
     */
    public Integer getHpId() {
        return hpId;
    }

    /**
     * 设置体检医院ID
     * @param hpId 医院ID
     */
    public void setHpId(Integer hpId) {
        this.hpId = hpId;
    }

    /**
     * 获取体检套餐ID
     * @return 套餐ID
     */
    public Integer getSmId() {
        return smId;
    }

    /**
     * 设置体检套餐ID
     * @param smId 套餐ID
     */
    public void setSmId(Integer smId) {
        this.smId = smId;
    }

    /**
     * 获取订单状态
     * @return 订单状态（1=待体检，2=已完成）
     */
    public Integer getState() {
        return state;
    }

    /**
     * 设置订单状态
     * @param state 订单状态（1=待体检，2=已完成）
     */
    public void setState(Integer state) {
        this.state = state;
    }

    /**
     * 获取关联的医院对象
     * @return 医院对象（含医院名称等）
     */
    public Hospital getHospital() {
        return hospital;
    }

    /**
     * 设置关联的医院对象
     * @param hospital 医院对象
     */
    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
    }

    /**
     * 获取关联的体检套餐对象
     * @return 套餐对象（含套餐名称、价格等）
     */
    public Setmeal getSetmeal() {
        return setmeal;
    }

    /**
     * 设置关联的体检套餐对象
     * @param setmeal 套餐对象
     */
    public void setSetmeal(Setmeal setmeal) {
        this.setmeal = setmeal;
    }

    /**
     * 获取关联的用户对象
     * @return 用户对象（含姓名、性别等）
     */
    public Users getUsers() {
        return users;
    }

    /**
     * 设置关联的用户对象
     * @param users 用户对象
     */
    public void setUsers(Users users) {
        this.users = users;
    }
}
