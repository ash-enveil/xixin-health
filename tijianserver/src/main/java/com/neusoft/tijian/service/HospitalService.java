package com.neusoft.tijian.service;

import com.neusoft.tijian.po.Hospital;

import java.util.List;

/**
 * =====================================================================
 * 业务层接口 —— 医院模块
 * ---------------------------------------------------------------------
 * 【职责】：定义医院相关的业务方法（医院列表查询、医院详情查询）。
 * 【调用关系】：HospitalController -> 本接口 -> HospitalServiceImpl -> HospitalMapper
 * ===================================================================== */
public interface HospitalService {

    /**
     * 查询医院列表
     * @param hospital 查询条件（state=1 表示只查营业中的医院，null 查全部）
     * @return 医院集合（列表页数据源）
     */
    List<Hospital> listHospital(Hospital hospital);

    /**
     * 按医院编号查询医院详情
     * @param hospital 仅使用其中的 hpId 属性
     * @return 医院对象；不存在返回 null
     */
    Hospital getHospitalById(Hospital hospital);
}
