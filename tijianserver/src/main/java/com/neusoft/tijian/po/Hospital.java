package com.neusoft.tijian.po;

/**
 * =====================================================================
 * 实体类（PO）—— 医院表
 * ---------------------------------------------------------------------
 * 【职责】：与数据库 hospital 表一一对应，一个 Hospital 对象代表一家可预约
 *          体检的医院/体检中心，在"医院列表页、医院详情页、下单"等业务中承载数据。
 * 【对应数据表】：hospital（医院信息表）
 * 【参与的业务】：
 *   - 医院列表：HospitalController 提供接口查询所有 state=1（营业中）的医院
 *   - 医院详情：前端点击某家医院后按 hpId 查询单个对象展示
 *   - 预约日历/下单：订单需要关联医院 hpId，并受 deadline、businessHours 等字段约束
 * 【技术点】：JavaBean 规范（私有属性+getter/setter），由 MyBatis 反射填充数据
 * ===================================================================== */
public class Hospital {

    /** 对应 hospital 表的 hp_id 字段：医院唯一编号（主键），前端点进详情、下单时都靠它定位医院 */
    private Integer hpId;

    /** 对应 hospital 表的 name 字段：医院名称，如"熙心健康体检中心（朝阳店）"，列表页直接展示 */
    private String name;

    /** 对应 hospital 表的 picture 字段：医院封面图片的 URL 路径，前端 img 标签加载用于列表/详情展示 */
    private String picture;

    /** 对应 hospital 表的 telephone 字段：医院联系电话，用户有问题时可拨打 */
    private String telephone;

    /** 对应 hospital 表的 address 字段：医院详细地址，用户按地址前往体检 */
    private String address;

    /** 对应 hospital 表的 business_hours 字段：营业时间说明（字符串，如"周一至周五 8:00-17:00"），纯展示用 */
    private String businessHours;

    /** 对应 hospital 表的 deadline 字段：采血截止时间说明（如"上午10:30"），下单前提示用户 */
    private String deadline;

    /** 对应 hospital 表的 rule 字段：该医院"每日可预约名额"（每日放号上限），
     *  预约日历据此计算每天剩余名额（剩余 = rule - 该日已约订单数）；若为空则默认按 200 处理 */
    private Integer rule;

    /** 对应 hospital 表的 state 字段：医院状态，约定 1=开启(营业中，可预约)、0=关闭(休息中，列表不展示) */
    private Integer state;

    /** 获取医院编号 */
    public Integer getHpId() {
        return hpId;
    }

    /** 设置医院编号 */
    public void setHpId(Integer hpId) {
        this.hpId = hpId;
    }

    /** 获取医院名称 */
    public String getName() {
        return name;
    }

    /** 设置医院名称 */
    public void setName(String name) {
        this.name = name;
    }

    /** 获取医院图片地址 */
    public String getPicture() {
        return picture;
    }

    /** 设置医院图片地址 */
    public void setPicture(String picture) {
        this.picture = picture;
    }

    /** 获取联系电话 */
    public String getTelephone() {
        return telephone;
    }

    /** 设置联系电话 */
    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    /** 获取医院地址 */
    public String getAddress() {
        return address;
    }

    /** 设置医院地址 */
    public void setAddress(String address) {
        this.address = address;
    }

    /** 获取营业时间 */
    public String getBusinessHours() {
        return businessHours;
    }

    /** 设置营业时间 */
    public void setBusinessHours(String businessHours) {
        this.businessHours = businessHours;
    }

    /** 获取预约截止说明 */
    public String getDeadline() {
        return deadline;
    }

    /** 设置预约截止说明 */
    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    /** 获取退订规则 */
    public Integer getRule() {
        return rule;
    }

    /** 设置退订规则 */
    public void setRule(Integer rule) {
        this.rule = rule;
    }

    /** 获取医院状态 */
    public Integer getState() {
        return state;
    }

    /** 设置医院状态 */
    public void setState(Integer state) {
        this.state = state;
    }
}
