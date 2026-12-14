package com.neusoft.tijiancms.po;

/**
 * 用户实体类（PO，Persistent Object 持久化对象）
 *
 * 职责：与数据库 USERS 表一一对应，封装"体检用户"的基本信息。
 * 说明：本系统是医生端（CMS 管理端）后台，用户通常由客户端系统注册，
 *       管理端主要"查询/展示"用户信息，配合订单完成体检报告归档。
 *
 * 涉及的技术点：
 * 1. PO 类命名规范：属性名与数据库字段名（去掉下划线、驼峰化）保持一致，
 *    便于 MyBatis 的 resultMap / 驼峰映射直接对应；
 * 2. 每个属性都提供 public 的 getter/setter，符合 JavaBean 规范，
 *    Spring MVC 接收 JSON 时（@RequestBody）就是靠 setter 反序列化赋值；
 * 3. 该类作为 Orders 订单的关联对象（一个订单属于某一个用户），
 *    在 OrdersMapper.xml 中通过 <association> 标签完成"一对一"映射。
 */
public class Users {

    /** 用户ID（对应 USERS 表 USERID 字段）。本系统中用户ID即注册时的手机号，因此后端支持"按手机号查询"本质上就是按 USERID 模糊查询 */
    private String userId;
    /** 登录密码（对应 USERS 表 PASSWORD 字段），管理端一般不向前台回显该字段 */
    private String password;
    /** 用户真实姓名（对应 USERS 表 REALNAME 字段），订单查询时支持按姓名模糊查询 */
    private String realName;
    /** 性别（对应 USERS 表 SEX 字段），枚举值：1=男，2=女 */
    private Integer sex;
    /** 身份证号（对应 USERS 表 IDENTITYCARD 字段），体检实名制预约的关键信息 */
    private String identityCard;
    /** 出生日期（对应 USERS 表 BIRTHDAY 字段），java.util.Date 类型，由 application.yml 中 spring.jackson.date-format 统一序列化为 yyyy-MM-dd */
    private java.util.Date birthday;
    /** 用户类型（对应 USERS 表 USERTYPE 字段），枚举值：1=普通用户（客户端），2=管理员/医生（管理端） */
    private Integer userType;

    /**
     * 获取用户ID
     * @return 用户ID（手机号）
     */
    public String getUserId() {
        return userId;
    }

    /**
     * 设置用户ID（由 Spring MVC 反序列化 JSON 或 MyBatis 查询结果映射时调用）
     * @param userId 用户ID（手机号）
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /**
     * 获取登录密码
     * @return 密码字符串
     */
    public String getPassword() {
        return password;
    }

    /**
     * 设置登录密码
     * @param password 密码字符串
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * 获取用户真实姓名
     * @return 真实姓名
     */
    public String getRealName() {
        return realName;
    }

    /**
     * 设置用户真实姓名
     * @param realName 真实姓名
     */
    public void setRealName(String realName) {
        this.realName = realName;
    }

    /**
     * 获取性别
     * @return 性别（1=男，2=女）
     */
    public Integer getSex() {
        return sex;
    }

    /**
     * 设置性别
     * @param sex 性别（1=男，2=女）
     */
    public void setSex(Integer sex) {
        this.sex = sex;
    }

    /**
     * 获取身份证号
     * @return 身份证号
     */
    public String getIdentityCard() {
        return identityCard;
    }

    /**
     * 设置身份证号
     * @param identityCard 身份证号
     */
    public void setIdentityCard(String identityCard) {
        this.identityCard = identityCard;
    }

    /**
     * 获取出生日期
     * @return 出生日期
     */
    public java.util.Date getBirthday() {
        return birthday;
    }

    /**
     * 设置出生日期
     * @param birthday 出生日期
     */
    public void setBirthday(java.util.Date birthday) {
        this.birthday = birthday;
    }

    /**
     * 获取用户类型
     * @return 用户类型（1=普通用户，2=管理员/医生）
     */
    public Integer getUserType() {
        return userType;
    }

    /**
     * 设置用户类型
     * @param userType 用户类型（1=普通用户，2=管理员/医生）
     */
    public void setUserType(Integer userType) {
        this.userType = userType;
    }
}
