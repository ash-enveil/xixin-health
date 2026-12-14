package com.neusoft.tijiancms.dto;

/**
 * 体检预约订单分页查询——请求参数 DTO（Data Transfer Object 数据传输对象）
 *
 * 职责：承接管理端前端"订单查询页"提交的 JSON 查询条件。
 *       前端把页面上所有筛选条件打包成一个 JSON POST 到 /orders/listOrders，
 *       Spring MVC 通过 @RequestBody + Jackson 把它反序列化成本类对象。
 *
 * 为什么单独建 DTO 而不用 PO(Orders)？
 * 1. 查询条件里包含"用户手机号/姓名/性别"等属于 Users 表的字段，
 *    订单表 Orders 本身没有这些字段，用 PO 接参语义混乱；
 * 2. 还包含 pageNum/pageSize 分页参数、beginDate/endDate 日期区间字符串，
 *    这些都不是订单表的列，DTO 可以自由扩展而不污染实体类；
 * 3. DTO 与 PO 分离是分层架构的常见实践（视图层模型 ≠ 持久化模型）。
 *
 * 【查询条件逻辑说明——评审重点】
 * 所有条件都是"可选"的：前端不传或传 null/空串，SQL 里就不拼该条件，
 * 由 OrdersMapper.xml 的 <if> 动态 SQL 实现；其中手机号(phoneNum)和
 * 姓名(realName)是模糊查询（LIKE '%xx%'），其余为精确匹配或范围匹配。
 */
public class OrdersPageRequestDto {

    /** 当前页码（第几页，从 1 开始），默认第 1 页；Service 层会兜底：null 或 <1 时重置为 1 */
    private Integer pageNum = 1;
    /** 每页条数，默认 10 条；Service 层会兜底：null 或 <1 时重置为 10 */
    private Integer pageSize = 10;
    /** 用户手机号（模糊查询条件）。注意：用户ID(userId)即手机号，SQL 中按 o.USERID LIKE '%xx%' 实现"按手机号查询" */
    private String phoneNum;
    /** 用户真实姓名（模糊查询条件），SQL 中按 u.REALNAME LIKE '%xx%' 实现"按姓名查询" */
    private String realName;
    /** 用户性别（精确匹配）：1=男，2=女；不传则不筛选 */
    private Integer sex;
    /** 体检套餐ID（精确匹配），对应套餐下拉框选中的 SMID */
    private Integer smId;
    /** 预约日期区间-起始日（格式 yyyy-MM-dd），SQL 中 o.ORDERDATE >= beginDate，含边界 */
    private String beginDate;
    /** 预约日期区间-截止日（格式 yyyy-MM-dd），SQL 中 o.ORDERDATE <= endDate，含边界 */
    private String endDate;
    /** 订单状态（精确匹配）：1=待体检，2=已完成；不传则查全部状态 */
    private Integer state;

    /**
     * 获取当前页码
     * @return 页码（从 1 开始）
     */
    public Integer getPageNum() {
        return pageNum;
    }

    /**
     * 设置当前页码
     * @param pageNum 页码（从 1 开始）
     */
    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    /**
     * 获取每页条数
     * @return 每页条数
     */
    public Integer getPageSize() {
        return pageSize;
    }

    /**
     * 设置每页条数
     * @param pageSize 每页条数
     */
    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    /**
     * 获取手机号查询条件（模糊匹配）
     * @return 手机号片段，可为 null
     */
    public String getPhoneNum() {
        return phoneNum;
    }

    /**
     * 设置手机号查询条件（模糊匹配）
     * @param phoneNum 手机号片段
     */
    public void setPhoneNum(String phoneNum) {
        this.phoneNum = phoneNum;
    }

    /**
     * 获取姓名查询条件（模糊匹配）
     * @return 姓名片段，可为 null
     */
    public String getRealName() {
        return realName;
    }

    /**
     * 设置姓名查询条件（模糊匹配）
     * @param realName 姓名片段
     */
    public void setRealName(String realName) {
        this.realName = realName;
    }

    /**
     * 获取性别筛选条件
     * @return 性别（1=男，2=女），可为 null 表示不限
     */
    public Integer getSex() {
        return sex;
    }

    /**
     * 设置性别筛选条件
     * @param sex 性别（1=男，2=女）
     */
    public void setSex(Integer sex) {
        this.sex = sex;
    }

    /**
     * 获取套餐筛选条件
     * @return 套餐ID，可为 null 表示不限
     */
    public Integer getSmId() {
        return smId;
    }

    /**
     * 设置套餐筛选条件
     * @param smId 套餐ID
     */
    public void setSmId(Integer smId) {
        this.smId = smId;
    }

    /**
     * 获取预约日期区间起始日
     * @return 起始日期字符串（yyyy-MM-dd）
     */
    public String getBeginDate() {
        return beginDate;
    }

    /**
     * 设置预约日期区间起始日
     * @param beginDate 起始日期字符串（yyyy-MM-dd）
     */
    public void setBeginDate(String beginDate) {
        this.beginDate = beginDate;
    }

    /**
     * 获取预约日期区间截止日
     * @return 截止日期字符串（yyyy-MM-dd）
     */
    public String getEndDate() {
        return endDate;
    }

    /**
     * 设置预约日期区间截止日
     * @param endDate 截止日期字符串（yyyy-MM-dd）
     */
    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    /**
     * 获取订单状态筛选条件
     * @return 订单状态（1=待体检，2=已完成），可为 null 表示不限
     */
    public Integer getState() {
        return state;
    }

    /**
     * 设置订单状态筛选条件
     * @param state 订单状态（1=待体检，2=已完成）
     */
    public void setState(Integer state) {
        this.state = state;
    }
}
