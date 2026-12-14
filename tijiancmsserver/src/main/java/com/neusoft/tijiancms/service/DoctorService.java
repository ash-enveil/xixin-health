package com.neusoft.tijiancms.service;

import com.neusoft.tijiancms.po.Doctor;

/**
 * 医生业务逻辑层接口（Service 层）
 *
 * 职责：声明医生相关业务方法，供 Controller 调用，屏蔽具体的数据访问细节。
 * 分层意义：Controller 只管"接收请求/返回响应"，业务规则与数据组织
 * 集中在 Service，数据访问下沉到 Mapper——典型的三层架构
 * （Controller → Service → Mapper），职责单一、便于维护和评审讲解。
 */
public interface DoctorService {

    /**
     * 医生登录：按工号+密码查询医生账号
     *
     * @param doctor 前端提交的登录表单（含 docCode、password）
     * @return 匹配的医生对象（登录成功，前端据此展示欢迎信息）；
     *         工号或密码错误时返回 null（前端提示登录失败）
     */
    Doctor getDoctorByCodeByPass(Doctor doctor);
}
