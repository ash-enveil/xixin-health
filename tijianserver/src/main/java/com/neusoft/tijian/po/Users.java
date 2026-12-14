package com.neusoft.tijian.po;

import java.util.Date;

/**
 * =====================================================================
 * 实体类（PO，Persistent Object 持久化对象）—— 用户表
 * ---------------------------------------------------------------------
 * 【职责】：与数据库 users 表一一对应，一个 Users 对象代表一条用户记录，
 *          在各层之间（Mapper -> Service -> Controller）携带用户数据。
 * 【对应数据表】：users（用户信息表）
 * 【参与的业务】：
 *   - 注册：前端提交手机号+密码+姓名等信息，本类封装后由 UsersMapper 插入数据库
 *   - 登录：前端提交手机号+密码，本类作为查询条件去数据库校验
 *   - 下单：预约体检时需要用户编号(userId)关联订单
 * 【技术点】：
 *   - 标准的 JavaBean 规范：私有属性 + 公有的 getter/setter，
 *     MyBatis 通过反射调用 setter 给属性赋值，Spring MVC 通过 getter 把对象转成 JSON 返回前端
 *   - 包名 po 与 application.yml 中 mybatis.type-aliases-package 对应，
 *     所以在 Mapper XML 里可以直接写别名（如 parameterType="Users"）
 * ===================================================================== */
public class Users {

    /** 对应 users 表的 user_id 字段：用户唯一标识（11位手机号，主键），也是登录账号 */
    private String userId;

    /** 对应 users 表的 password 字段：登录密码（课程项目为明文存储，实际生产必须加密如 MD5+盐 或 BCrypt） */
    private String password;

    /** 对应 users 表的 real_name 字段：用户真实姓名，体检预约时会打印在订单和报告上 */
    private String realName;

    /** 对应 users 表的 sex 字段：性别，约定 1=男、0=女（有些体检项目男女套餐不同） */
    private Integer sex;

    /** 对应 users 表的 identity_card 字段：身份证号，体检实名制必需（体检报告与身份证绑定） */
    private String identityCard;

    /** 对应 users 表的 birthday 字段：出生日期，java.util.Date 类型；
     *  application.yml 配置了 jackson.date-format=yyyy-MM-dd，返回前端时格式化为"年-月-日" */
    private Date birthday;

    /** 对应 users 表的 user_type 字段：用户类型，约定 1=普通用户（用户端登录用），用于区分管理端医生账号 */
    private Integer userType;

    /** 获取用户编号 */
    public String getUserId() {
        return userId;
    }

    /** 设置用户编号，MyBatis 查询结果映射和 Spring MVC 接收前端参数时都会调用 */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /** 获取密码 */
    public String getPassword() {
        return password;
    }

    /** 设置密码 */
    public void setPassword(String password) {
        this.password = password;
    }

    /** 获取真实姓名 */
    public String getRealName() {
        return realName;
    }

    /** 设置真实姓名 */
    public void setRealName(String realName) {
        this.realName = realName;
    }

    /** 获取性别 */
    public Integer getSex() {
        return sex;
    }

    /** 设置性别 */
    public void setSex(Integer sex) {
        this.sex = sex;
    }

    /** 获取身份证号 */
    public String getIdentityCard() {
        return identityCard;
    }

    /** 设置身份证号 */
    public void setIdentityCard(String identityCard) {
        this.identityCard = identityCard;
    }

    /** 获取出生日期 */
    public Date getBirthday() {
        return birthday;
    }

    /** 设置出生日期 */
    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

    /** 获取用户类型 */
    public Integer getUserType() {
        return userType;
    }

    /** 设置用户类型 */
    public void setUserType(Integer userType) {
        this.userType = userType;
    }
}
