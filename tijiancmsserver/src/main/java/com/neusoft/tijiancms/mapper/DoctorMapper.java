package com.neusoft.tijiancms.mapper;

import com.neusoft.tijiancms.po.Doctor;

/**
 * 医生数据访问层接口（Mapper/DAO 层）
 *
 * 职责：定义对 DOCTOR 表的数据库操作，当前只有"登录校验查询"。
 *       SQL 写在 resources/mapper/DoctorMapper.xml，通过 namespace 绑定本接口。
 *
 * 涉及的技术点：
 * 1. MyBatis 动态代理：接口无需实现类，@MapperScan 扫描后自动生成代理对象；
 * 2. 登录 SQL 用 #{} 预编译占位符传递工号和密码，防止 SQL 注入
 *    （假如用 ${} 字符串拼接，输入 ' OR '1'='1 就能绕过密码校验——
 *    这是评审时演示"为什么必须用 #{}"的经典案例）。
 */
public interface DoctorMapper {

    /**
     * 按工号+密码查询医生（登录校验）
     * SQL：selectDoctorByCodeByPass —— WHERE DOCCODE = #{docCode} AND PASSWORD = #{password}
     * 前端页面：登录页(tijiancmsfront 的 Login 页)提交表单后由 DoctorController 调用
     *
     * @param doctor 只取其 docCode 和 password 字段作为查询条件
     * @return 匹配的医生对象（登录成功）；工号或密码错误时返回 null（登录失败）
     */
    Doctor selectDoctorByCodeByPass(Doctor doctor);
}
