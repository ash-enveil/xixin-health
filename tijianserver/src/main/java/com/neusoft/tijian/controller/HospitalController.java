package com.neusoft.tijian.controller;

import com.neusoft.tijian.po.Hospital;
import com.neusoft.tijian.service.HospitalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * =====================================================================
 * 控制层（Controller）—— 医院模块接口
 * ---------------------------------------------------------------------
 * 【职责】：接收 H5 前端发来的医院相关 HTTP 请求，调用业务层查询医院列表/详情，
 *          并把结果转成 JSON 返回。
 * 【对外接口】：
 *   - POST /hospital/listHospital    查询体检机构列表（可按状态过滤）
 *   - POST /hospital/getHospitalById 查询单家体检机构详情
 * 【对应数据表】：hospital（经业务层/持久层间接操作）
 * 【技术点】：@RestController（返回 JSON）、@PostMapping + @RequestBody（接收 JSON 请求体）、
 *           @Autowired（注入业务层 Bean）、List<Hospital> 由 Jackson 序列化为 JSON 数组
 * ===================================================================== */
@RestController
@RequestMapping("/hospital")
public class HospitalController {

    /** 医院业务层对象：负责具体查询逻辑，Controller 不直接访问数据库 */
    @Autowired
    private HospitalService hospitalService;

    /**
     * 查询体检机构列表(按状态)
     * 前端调用处：H5 首页"附近体检机构"模块、医院列表页加载时
     * 功能：按医院状态查询列表（state=1 只查营业中的机构）
     * @param hospital 请求体 JSON 中携带 state（1=营业中；不传则查全部）
     * @return 医院对象 JSON 数组（列表页逐卡片渲染：图片、名称、地址、电话等）
     */
    @PostMapping("/listHospital")
    public List<Hospital> listHospital(@RequestBody Hospital hospital) {
        // 调用业务层按状态查询医院列表，返回的 List 由 Jackson 序列化成 JSON 数组给前端渲染
        return hospitalService.listHospital(hospital);
    }

    /**
     * 查询体检机构详情
     * 前端调用处：H5 列表页点击某家医院进入详情页时；预约页回显机构信息时
     * 功能：按医院编号查询单个机构的完整信息
     * @param hospital 请求体 JSON 中携带 hpId（医院编号）
     * @return 医院对象 JSON；不存在时为 null
     */
    @PostMapping("/getHospitalById")
    public Hospital getHospitalById(@RequestBody Hospital hospital) {
        // 调用业务层按医院编号查询单个医院详情，序列化为 JSON 对象返回（不存在时为 null）
        return hospitalService.getHospitalById(hospital);
    }
}
