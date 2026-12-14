package com.neusoft.tijian.controller;

import com.neusoft.tijian.po.CiReport;
import com.neusoft.tijian.service.CiReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * =====================================================================
 * 控制层（Controller）—— 体检报告模块接口
 * ---------------------------------------------------------------------
 * 【职责】：接收 H5 前端"我的报告"页的查询请求，返回"科室分组+明细指标"
 *          两级结构的体检报告数据。
 * 【对外接口】：
 *   - POST /ciReport/listCiReport 查询体检报告列表(带明细)
 * 【对应数据表】：cir_report（分组）、cidetailed_report（明细），由 MyBatis 连表装配
 * 【技术点】：@RestController（返回 JSON）、@PostMapping + @RequestBody（接收 JSON 请求体）、
 *           @Autowired（注入业务层 Bean）；返回结构依赖 MyBatis <collection> 一对多映射
 * ===================================================================== */
@RestController
@RequestMapping("/ciReport")
public class CiReportController {

    /** 报告业务层对象：负责调用持久层查询并组装报告数据 */
    @Autowired
    private CiReportService ciReportService;

    /**
     * 查询体检报告列表(带明细)
     * 前端调用处：H5 "我的体检报告"页加载时（订单 state=2(1表示已预约待检查 2表示检查完出报告) 已检完后才调）
     * 功能：按订单号查询全部分组报告，每组内嵌该组的明细指标（数值、单位、参考范围、是否异常）
     * @param ciReport 请求体 JSON 中携带 orderId（订单编号）
     * @return 分组报告 JSON 数组，每组含 ciDetailedReportList 明细列表；未出报告返回空数组
     */
    @PostMapping("/listCiReport")
    public List<CiReport> listCiReport(@RequestBody CiReport ciReport) {
        // 调用业务层按订单号查询报告（分组+明细两级结构），序列化为嵌套 JSON 数组返回给前端渲染
        return ciReportService.listCiReport(ciReport);
    }
}
