package com.neusoft.tijian.service.impl;

import com.neusoft.tijian.mapper.UsersMapper;
import com.neusoft.tijian.po.Users;
import com.neusoft.tijian.service.UsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * =====================================================================
 * 业务层实现类 —— 用户模块
 * ---------------------------------------------------------------------
 * 【职责】：实现 UsersService 接口定义的用户业务（登录校验、查询、注册）。
 * 【技术点】：
 *   - @Service：把本类标记为业务层组件，Spring 启动时自动扫描并创建单例对象放入容器；
 *     另外它会被 Spring 注册为事务切面的目标类（本项目未显式开启注解事务，属可扩展点）
 *   - @Autowired：按类型(byType)自动注入依赖 —— 这里把 MyBatis 动态生成的
 *     UsersMapper 代理对象注入进来，体现了 Spring 的"依赖注入(DI)"，
 *     业务层不自己 new 依赖对象，降低耦合
 * 【调用链路】：UsersController -> 本类 -> UsersMapper（SQL 在 UsersMapper.xml）
 * ===================================================================== */
@Service
public class UsersServiceImpl implements UsersService {

    /** 用户表 Mapper：由 MyBatis 动态代理生成实现对象，@Autowired 自动注入 */
    @Autowired
    private UsersMapper usersMapper;

    /**
     * 用户登录校验
     * 业务步骤：
     *   1) 接收 Controller 传来的用户对象（含前端提交的账号 userId、密码 password）
     *   2) 直接调用 Mapper 的登录查询 SQL（WHERE USERID=? AND PASSWORD=?）
     *   3) 命中返回完整用户对象，未命中返回 null，由 Controller 决定给前端返回什么
     * @param users 含账号和密码
     * @return 登录成功返回用户对象；失败返回 null
     */
    @Override
    public Users getUsersByUserIdByPass(Users users) {
        // 调用 Mapper 执行登录查询 SQL（WHERE USERID=? AND PASSWORD=?），命中返回用户对象，未命中返回 null
        return usersMapper.selectUsersByUserIdByPass(users);
    }

    /**
     * 按用户编号查询用户
     * 业务步骤：从入参中取出 userId -> 调用 Mapper 按主键查询
     * @param users 仅使用其中的 userId 属性
     * @return 用户对象；不存在返回 null
     */
    @Override
    public Users getUsersById(Users users) {
        // 从入参对象中取出 userId，调用 Mapper 按主键查询用户（不存在返回 null）
        return usersMapper.selectUsersById(users.getUserId());
    }

    /**
     * 注册新用户
     * 业务步骤：
     *   1) 接收注册页提交的完整用户信息（账号、密码、姓名、性别、身份证、生日、类型）
     *   2) 调用 Mapper 执行 INSERT
     *   3) 返回受影响行数给 Controller（1=成功）
     * 注：课程项目未做"账号已存在"的服务端校验封装，重复注册依赖数据库主键报错兜底
     * @param users 注册信息
     * @return 受影响行数
     */
    @Override
    public int saveUsers(Users users) {
        // 调用 Mapper 执行 INSERT SQL，把注册信息写入 users 表并返回受影响行数
        return usersMapper.insertUsers(users);
    }
}
