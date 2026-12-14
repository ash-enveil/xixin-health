package com.neusoft.tijian.service.impl;

import com.neusoft.tijian.mapper.HospitalMapper;
import com.neusoft.tijian.po.Hospital;
import com.neusoft.tijian.service.HospitalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * =====================================================================
 * 业务层实现类 —— 医院模块
 * ---------------------------------------------------------------------
 * 【职责】：实现 HospitalService 接口：医院列表查询、医院详情查询。
 * 【技术点】：
 *   - @Service：注册为 Spring 业务层 Bean（单例），启动时扫描创建
 *   - @Autowired：把 HospitalMapper 的 MyBatis 代理对象注入进来（依赖注入）
 * 【调用链路】：HospitalController -> 本类 -> HospitalMapper（SQL 在 HospitalMapper.xml）
 * ===================================================================== */
@Service
public class HospitalServiceImpl implements HospitalService {

    /** 医院表 Mapper：MyBatis 动态代理对象，负责执行医院相关 SQL */
    @Autowired
    private HospitalMapper hospitalMapper;

    /**
     * 查询医院列表
     * 业务步骤：
     *   1) 接收查询条件（state：1=只查营业中的医院；null=查全部）
     *   2) 调用 Mapper 的动态 SQL 查询（<if test="state != null"> 拼条件）
     *   3) 返回医院集合给 Controller 转 JSON
     * @param hospital 查询条件对象
     * @return 医院集合（医院列表页数据源）
     */
    @Override
    public List<Hospital> listHospital(Hospital hospital) {
        // 调用 Mapper 执行带动态条件的查询 SQL（state 有值就按状态过滤，null 查全部），返回医院集合
        return hospitalMapper.selectHospitalByState(hospital);
    }

    /**
     * 按医院编号查询医院详情
     * 业务步骤：从入参取出 hpId -> 调用 Mapper 按主键查询
     * @param hospital 仅使用其中的 hpId 属性
     * @return 医院对象（详情页数据源）；不存在返回 null
     */
    @Override
    public Hospital getHospitalById(Hospital hospital) {
        // 从入参对象中取出 hpId，调用 Mapper 按主键查询单个医院（不存在返回 null）
        return hospitalMapper.selectHospitalById(hospital.getHpId());
    }
}
