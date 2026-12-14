package com.neusoft.tijiancms.controller;

import com.neusoft.tijiancms.po.CiReport;
import com.neusoft.tijiancms.po.Orders;
import com.neusoft.tijiancms.service.CiReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 检查报告控制器（表现层/控制层）
 *
 * 职责：接收管理端前端"体检报告"相关页面的请求：
 *       查看报告（含指标明细）、按订单生成空白报告模板。
 *
 * 涉及的技术点：
 * 1. @RestController：返回值自动转 JSON（前后端分离）；
 * 2. 返回 List<CiReport>：嵌套结构（报告里套明细数组）由 Jackson
 *    自动序列化，前端 el-table 可直接按层级渲染。
 */
@RestController
@RequestMapping("/ciReport")
public class CiReportController {

    /** 注入报告业务层对象（生成模板的业务编排都在 Service 里） */
    @Autowired
    private CiReportService ciReportService;

    /**
     * 查询体检报告列表(带明细)
     * 【前端调用页面】报告查看/录入页：进入页面时以 JSON POST {orderId}
     * 调用本接口，返回该订单全部报告（每条报告内嵌 ciDetailedReportList
     * 明细数组），前端渲染成"项目→指标"两级表格。
     *
     * @param ciReport 只取其 orderId 作为查询条件
     * @return 报告列表（含明细指标集合）
     */
    @PostMapping("/listCiReport")
    public List<CiReport> listCiReport(@RequestBody CiReport ciReport) {
        // 调用业务层按 orderId 查询报告列表：Mapper 用 resultMap 的 <collection> 把明细折叠进每条报告的集合
        return ciReportService.listCiReport(ciReport);
    }

    /**
     * 按订单套餐生成体检报告模板
     * 【前端调用页面】报告录入页：医生打开一个"待体检"订单且尚无报告时，
     * 点"生成报告"按钮，以 JSON POST {orderId} 调用本接口。
     * 业务步骤（在 Service 的 @Transactional 事务中完成）：
     * 1. 校验该订单是否已有报告，有则直接返回 0（防重复生成）；
     * 2. 查订单取套餐ID → 查套餐包含的检查项目 → 逐项目插 CIREPORT 记录；
     * 3. 每个项目再查指标模板，复制成 CIDETAILEDREPORT 明细（检查值留空）；
     * 4. 返回生成的明细条数。
     *
     * @param orders 只取其 orderId
     * @return 新生成的报告明细条数；模板已存在或订单不存在返回 0
     */
    @PostMapping("/createReportTemplate")
    public int createReportTemplate(@RequestBody Orders orders) {
        return ciReportService.createReportTemplate(orders);
    }
}
