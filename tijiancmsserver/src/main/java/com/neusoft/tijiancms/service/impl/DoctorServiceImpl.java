package com.neusoft.tijiancms.service.impl;

import com.neusoft.tijiancms.mapper.DoctorMapper;
import com.neusoft.tijiancms.po.Doctor;
import com.neusoft.tijiancms.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 医生业务逻辑层实现类
 *
 * 涉及的技术点：
 * 1. @Service：标记为业务层组件，Spring 启动时扫描并注册为单例 Bean；
 * 2. @Autowired：按类型自动注入 DoctorMapper 代理对象（依赖注入 DI，
 *    对象之间的依赖交给 Spring 容器管理，避免手动 new）；
 * 3. 面向接口编程：实现 DoctorService 接口，Controller 依赖接口而非实现类，
 *    便于替换实现（多态的应用）。
 */
@Service
public class DoctorServiceImpl implements DoctorService {

    /** 注入医生 Mapper（MyBatis 动态代理生成的实现），由 Spring 容器完成装配 */
    @Autowired
    private DoctorMapper doctorMapper;

    /**
     * 医生登录实现：本方法业务简单，直接透传给 Mapper 完成数据库查询。
     * 业务步骤：Controller 接收登录 JSON → 调用本方法 → Mapper 执行
     * WHERE DOCCODE=? AND PASSWORD=? 查询 → 有记录返回医生对象，无记录返回 null。
     *
     * @param doctor 登录表单数据（docCode、password）
     * @return 登录成功返回医生对象，失败返回 null
     */
    @Override
    public Doctor getDoctorByCodeByPass(Doctor doctor) {
        // 透传给 Mapper：执行 WHERE DOCCODE=? AND PASSWORD=? 查询，MyBatis 返回医生对象或 null
        return doctorMapper.selectDoctorByCodeByPass(doctor);
    }
}
