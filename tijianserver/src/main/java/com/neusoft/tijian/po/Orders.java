package com.neusoft.tijian.po;

import java.util.Date;

/**
 * =====================================================================
 * 实体类（PO）—— 体检预约订单表
 * ---------------------------------------------------------------------
 * 【职责】：与数据库 orders 表一一对应，一个 Orders 对象代表用户的一次体检
 *          预约记录，是整个系统的核心业务对象（下单、查订单、查看报告都围绕它）。
 * 【对应数据表】：orders（体检预约订单表）
 * 【参与的业务】：
 *   - 下单：用户选医院+选套餐+选日期后提交，本类封装后由 OrdersMapper 插入
 *   - 订单列表/详情：按 userId 查询用户的历史订单
 *   - 查报告：报告(cirReport/ciDetailedReport/overallResult)都通过 order_id 与订单关联
 * 【技术点】：
 *   - orderId 用 Long（数据库 bigint），因为订单号是长整型且增长很快
 *   - 除了 orders 表本身的 6 个字段外，额外组合了 Hospital、Setmeal、Users 三个关联对象，
 *     属于"一对多/外键关联的展示对象"：查询订单时把关联的医院、套餐、用户信息一并查出，
 *     这样前端一个订单卡片就能展示全部内容，不用再发多次请求 —— 这是典型的"关联查询封装"
 * 【注】：这 3 个关联对象在 orders 表中没有对应字段，是查询时通过连表/二次查询填充的
 * ===================================================================== */
public class Orders {

    /** 对应 orders 表的 order_id 字段：订单唯一编号（主键，bigint 自增），查报告、退订都要用它定位订单 */
    private Long orderId;

    /** 对应 orders 表的 order_date 字段：用户预约的"到院体检日期"（不是下单日期），下单时前端从日历组件选择 */
    private Date orderDate;

    /** 对应 orders 表的 user_id 字段：下单用户的编号（关联 users 表 user_id），用于"我的订单"按用户过滤 */
    private String userId;

    /** 对应 orders 表的 hp_id 字段：预约的医院编号（关联 hospital 表 hp_id），决定用户去哪家医院体检 */
    private Integer hpId;

    /** 对应 orders 表的 sm_id 字段：购买的套餐编号（关联 setmeal 表 sm_id），决定体检项目与价格 */
    private Integer smId;

    /** 对应 orders 表的 state 字段：订单状态，约定 1=未归档(已预约待体检)、2=已归档(已检完出报告) */
    private Integer state;

    /** 【非数据库字段】关联的医院对象：查询订单时由连表查询填充，用于页面直接显示医院名称、地址、电话等 */
    private Hospital hospital;

    /** 【非数据库字段】关联的套餐对象：查询订单时填充，用于页面显示套餐名称、价格 */
    private Setmeal setmeal;

    /** 【非数据库字段】关联的用户对象：查询订单时填充，用于页面显示体检人姓名、身份证等 */
    private Users users;

    /** 获取订单编号 */
    public Long getOrderId() {
        return orderId;
    }

    /** 设置订单编号 */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /** 获取预约体检日期 */
    public Date getOrderDate() {
        return orderDate;
    }

    /** 设置预约体检日期（Jackson 按 yyyy-MM-dd 格式输出给前端） */
    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }

    /** 获取下单用户编号 */
    public String getUserId() {
        return userId;
    }

    /** 设置下单用户编号 */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /** 获取医院编号 */
    public Integer getHpId() {
        return hpId;
    }

    /** 设置医院编号 */
    public void setHpId(Integer hpId) {
        this.hpId = hpId;
    }

    /** 获取套餐编号 */
    public Integer getSmId() {
        return smId;
    }

    /** 设置套餐编号 */
    public void setSmId(Integer smId) {
        this.smId = smId;
    }

    /** 获取订单状态 */
    public Integer getState() {
        return state;
    }

    /** 设置订单状态 */
    public void setState(Integer state) {
        this.state = state;
    }

    /** 获取关联的医院信息（查询时填充） */
    public Hospital getHospital() {
        return hospital;
    }

    /** 设置关联的医院信息 */
    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
    }

    /** 获取关联的套餐信息（查询时填充） */
    public Setmeal getSetmeal() {
        return setmeal;
    }

    /** 设置关联的套餐信息 */
    public void setSetmeal(Setmeal setmeal) {
        this.setmeal = setmeal;
    }

    /** 获取关联的用户信息（查询时填充） */
    public Users getUsers() {
        return users;
    }

    /** 设置关联的用户信息 */
    public void setUsers(Users users) {
        this.users = users;
    }
}
