package com.neusoft.tijiancms.controller;

import com.neusoft.tijiancms.po.Doctor;
import com.neusoft.tijiancms.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 医生控制器（表现层/控制层）
 *
 * 职责：接收管理端前端（tijiancmsfront，Vue3 + ElementPlus）发来的
 *       登录请求，调用 Service 完成校验并返回结果。
 *
 * 涉及的技术点：
 * 1. @RestController = @Controller + @ResponseBody：
 *    类中每个方法的返回值都自动序列化为 JSON 写入响应体（而不是跳转 JSP 页面），
 *    这是"前后端分离架构"的典型写法；
 * 2. @RequestMapping("/doctor")：类级路由前缀，本类所有接口都以 /doctor 开头；
 * 3. @PostMapping + @RequestBody：只接受 POST 请求，JSON 请求体反序列化为入参对象；
 * 4. 全局跨域由 WebMvcConfig 统一放行（前端 8080 端口 → 后端 8083 端口跨端口访问）。
 */
@RestController
@RequestMapping("/doctor")
public class DoctorController {

    /** 注入医生业务层对象，Controller 只做"转发"，不写业务逻辑和 SQL */
    @Autowired
    private DoctorService doctorService;

    /**
     * 医生登录
     * 【前端调用页面】管理端登录页（tijiancmsfront 的 Login.vue）：
     * 点击"登录"按钮，把 {docCode, password} 以 JSON POST 到本接口。
     * 业务步骤：
     * 1. @RequestBody 把请求体 JSON 反序列化为 Doctor 对象（只填了工号、密码）；
     * 2. 调用 Service → Mapper 执行 WHERE DOCCODE=? AND PASSWORD=? 查询；
     * 3. 查到 → 返回医生完整信息(JSON)，前端存工号姓名并跳转主页；
     *    查不到 → 返回 null(JSON 里是 null)，前端提示"账号或密码错误"。
     *
     * @param doctor 登录表单（docCode 工号、password 密码）
     * @return 登录成功返回医生对象；失败返回 null
     */
    @PostMapping("/getDoctorByCodeByPass")
    public Doctor getDoctorByCodeByPass(@RequestBody Doctor doctor) {
        // 调用业务层执行登录校验：按工号+密码查库，查到返回医生对象（JSON），查不到返回 null
        return doctorService.getDoctorByCodeByPass(doctor);
    }
}
