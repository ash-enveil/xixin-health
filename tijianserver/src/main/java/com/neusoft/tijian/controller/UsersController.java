package com.neusoft.tijian.controller;

import com.neusoft.tijian.po.Users;
import com.neusoft.tijian.service.UsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * =====================================================================
 * 控制层（Controller）—— 用户模块接口
 * ---------------------------------------------------------------------
 * 【职责】：接收手机 H5 前端(tijianfront)发来的用户相关 HTTP 请求（登录/注册/查用户），
 *          把请求参数封装成 Users 对象交给业务层处理，再把结果转成 JSON 返回。
 * 【对外接口】（请求路径 = 类路径 /users + 方法路径）：
 *   - POST /users/getUsersByUserIdByPass  用户登录
 *   - POST /users/getUsersById            查询账号是否已注册
 *   - POST /users/saveUsers               用户注册
 * 【对应数据表】：users（经业务层/持久层间接操作）
 * 【技术点】：
 *   - @RestController = @Controller + @ResponseBody：本类所有方法的返回值
 *     都会被 Jackson 自动序列化为 JSON 写入响应体（而不是跳转 JSP 页面），
 *     这是"前后端分离"架构下最常用的注解
 *   - @RequestMapping("/users")：给本类所有接口统一加一级路径前缀
 *   - @PostMapping + @RequestBody：前端用 POST 提交 JSON 请求体，
 *     @RequestBody 把 JSON 字段按属性名映射到入参对象（靠 setter 反序列化）
 *   - @Autowired：把业务层的 UsersService Bean 注入进来（依赖注入）
 * ===================================================================== */
@RestController
@RequestMapping("/users")
public class UsersController {

    /** 用户业务层对象：Controller 只做"接参数、调业务、返结果"，不写具体业务逻辑 */
    @Autowired
    private UsersService usersService;

    /**
     * 用户登录
     * 前端调用处：H5 登录页点击"登录"按钮
     * 功能：校验账号+密码是否正确
     * @param users 请求体 JSON 中携带 userId（账号）和 password（密码）
     * @return 登录成功：完整用户对象（前端保存后实现登录态）；失败：null（前端提示账号或密码错误）
     */
    @PostMapping("/getUsersByUserIdByPass")
    public Users getUsersByUserIdByPass(@RequestBody Users users) {
        // 调用业务层，按账号+密码去数据库校验并返回登录用户（查不到返回 null，前端据此提示"账号或密码错误"）
        return usersService.getUsersByUserIdByPass(users);
    }

    /**
     * 查询注册用户(用户名是否已被注册)
     * 前端调用处：H5 注册页"手机号"输入框失焦或注册时
     * 功能：判断账号是否已存在，避免重复注册
     * @param users 请求体 JSON 中携带 userId（待检查的账号）
     * @return 非 null=账号已被注册（前端提示换号）；null=可以注册
     */
    @PostMapping("/getUsersById")
    public Users getUsersById(@RequestBody Users users) {
        // 调用业务层按账号查询用户：返回非 null 表示该账号已被注册，前端阻止重复注册
        return usersService.getUsersById(users);
    }

    /**
     * 用户注册
     * 前端调用处：H5 注册页点击"注册"按钮
     * 功能：把注册表单信息写入 users 表
     * @param users 请求体 JSON 携带完整注册信息：userId、password、realName、sex、identityCard、birthday、userType
     * @return 受影响行数（1=注册成功；0=插入失败）
     */
    @PostMapping("/saveUsers")
    public int saveUsers(@RequestBody Users users) {
        // 调用业务层把注册信息插入 users 表，把受影响行数（1=成功 0=失败）返回给前端
        return usersService.saveUsers(users);
    }
}
