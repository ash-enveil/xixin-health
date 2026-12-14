package com.neusoft.tijian.mapper;

import com.neusoft.tijian.po.Hospital;

import java.util.List;

/**
 * =====================================================================
 * Mapper 接口（数据访问层 DAO）—— 医院表操作
 * ---------------------------------------------------------------------
 * 【职责】：定义对 hospital 表的查询方法，具体 SQL 写在 HospitalMapper.xml 中。
 * 【对应数据表】：hospital
 * 【被谁调用】：HospitalServiceImpl —— 医院列表页、医院详情页、下单页回显医院信息
 * 【技术点】：
 *   - 动态 SQL：XML 中用 <if test="state != null"> 实现按需拼接条件，
 *     传了 state 就按状态过滤，state 为 null 则查全部 —— 一个方法适配多种查询场景
 *   - MyBatis 驼峰映射：数据库列 HPID/NAME 等大写列名与属性 hpId/name 的映射
 *     由 XML 显式书写 SELECT 列名列表保证（同名列按别名/名字自动匹配）
 * ===================================================================== */
public interface HospitalMapper {

    /**
     * 按状态查询医院列表 —— 对应 XML 中带 <where>/<if> 动态条件的查询 SQL
     * SQL 作用：SELECT ... FROM HOSPITAL [WHERE STATE=?] ORDER BY HPID，
     *          state=null 查所有医院，state=1 只查营业中的医院
     * @param hospital 仅使用其中的 state 属性作为过滤条件
     * @return 医院对象集合（列表页数据源），无匹配返回空集合
     * 前端调用链路：H5 首页/医院列表页加载 -> HospitalController.listHospital -> 本方法
     */
    List<Hospital> selectHospitalByState(Hospital hospital);

    /**
     * 按医院编号查询单个医院 —— 对应 XML 中的主键查询 SQL
     * SQL 作用：SELECT ... FROM HOSPITAL WHERE HPID=?
     * @param hpId 医院编号（主键）
     * @return 医院对象；不存在返回 null
     * 使用场景：医院详情页展示、预约页回显医院信息
     */
    Hospital selectHospitalById(Integer hpId);
}
