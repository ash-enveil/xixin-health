package com.neusoft.tijian.service;

import com.neusoft.tijian.po.Users;

/**
 * =====================================================================
 * 业务层接口 —— 用户模块
 * ---------------------------------------------------------------------
 * 【职责】：定义用户相关的业务方法（登录校验、查询用户、注册）。
 * 【为什么要"接口+实现类"两层】：Controller 依赖接口而不依赖具体实现，
 *   便于以后替换实现（如增加缓存、改造为分布式）而不影响调用方，
 *   同时也是 Spring 事务、AOP 切面的常见切点 —— 这叫"面向接口编程"。
 * 【调用关系】：UsersController -> 本接口 -> UsersServiceImpl -> UsersMapper
 * ===================================================================== */
public interface UsersService {

    /**
     * 用户登录校验
     * @param users 携带 userId（账号）和 password（密码）
     * @return 登录成功返回完整用户对象；账号或密码错误返回 null
     */
    Users getUsersByUserIdByPass(Users users);

    /**
     * 按用户编号查询用户信息
     * @param users 仅使用其中的 userId 属性
     * @return 用户对象；不存在返回 null
     */
    Users getUsersById(Users users);

    /**
     * 注册新用户
     * @param users 注册页提交的完整用户信息
     * @return 受影响行数（1=注册成功）
     */
    int saveUsers(Users users);
}
