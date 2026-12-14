package com.neusoft.tijian.mapper;

import com.neusoft.tijian.po.Users;

/**
 * =====================================================================
 * Mapper 接口（数据访问层 DAO）—— 用户表操作
 * ---------------------------------------------------------------------
 * 【职责】：定义对 users 表的所有数据库操作方法，具体 SQL 写在同名的
 *          UsersMapper.xml 中（application.yml 的 mapper-locations 会加载它）。
 * 【对应数据表】：users
 * 【被谁调用】：UsersServiceImpl（业务层），登录、注册、获取用户信息时使用
 * 【技术点】：
 *   - MyBatis 的动态代理机制：不需要写实现类，MyBatis 会根据接口全限定名
 *     （com.neusoft.tijian.mapper.UsersMapper）与 XML 的 namespace 对应，
 *     接口方法名对应 XML 中 <select>/<insert> 的 id，运行时自动生成实现对象注入 Spring 容器
 *   - 方法参数(Users 对象)的属性会通过 #{属性名} 填入 SQL 的占位符 ——
 *     #{} 是"预编译"写法（PreparedStatement 的 ?），能防止 SQL 注入攻击
 * ===================================================================== */
public interface UsersMapper {

    /**
     * 按用户编号+密码查询用户 —— 对应 XML 中的登录校验 SQL
     * SQL 作用：SELECT ... FROM USERS WHERE USERID=? AND PASSWORD=?，
     *          两条件同时命中说明账号密码正确，返回用户对象；查不到返回 null（密码错误）
     * @param users 仅使用其中的 userId(账号) 和 password(密码) 两个属性
     * @return 登录成功返回完整用户信息（含姓名、身份证等），失败返回 null
     * 前端调用链路：H5 登录页提交表单 -> UsersController.login -> UsersService -> 本方法
     */
    Users selectUsersByUserIdByPass(Users users);

    /**
     * 按用户编号查询用户 —— 对应 XML 中的单条查询 SQL
     * SQL 作用：SELECT ... FROM USERS WHERE USERID=?
     * @param userId 用户编号（登录账号）
     * @return 用户对象；不存在返回 null
     * 使用场景：注册时判断账号是否已被占用、获取个人信息等
     */
    Users selectUsersById(String userId);

    /**
     * 插入一条用户记录 —— 对应 XML 中的注册 SQL
     * SQL 作用：INSERT INTO USERS (...) VALUES (#{userId}, #{password}, ...)，
     *          #{xxx} 从传入的 Users 对象取属性值预编译填入
     * @param users 注册页提交的完整用户信息
     * @return 受影响的行数（1=注册成功，0=失败）
     * 前端调用链路：H5 注册页提交 -> UsersController.register -> UsersService -> 本方法
     */
    int insertUsers(Users users);
}
