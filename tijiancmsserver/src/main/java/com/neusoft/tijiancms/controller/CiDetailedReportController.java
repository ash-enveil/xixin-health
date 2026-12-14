package com.neusoft.tijiancms.controller;

import com.neusoft.tijiancms.po.CiDetailedReport;
import com.neusoft.tijiancms.service.CiDetailedReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 检查报告明细控制器（表现层/控制层）
 *
 * 职责：接收管理端前端"报告录入"页面提交的明细批量保存请求。
 *
 * 涉及的技术点：
 * 1. @RequestBody List<CiDetailedReport>：直接反序列化"JSON 数组"为
 *    对象列表——演示 Spring MVC 支持集合类型参数；
 * 2. 批量更新的事务控制在 Service 层（@Transactional）。
 */
@RestController
@RequestMapping("/ciDetailedReport")
public class CiDetailedReportController {

    /** 注入报告明细业务层对象 */
    @Autowired
    private CiDetailedReportService ciDetailedReportService;

    /**
     * 批量保存检查报告明细
     * 【前端调用页面】报告录入页：医生逐项填写检查值、勾选异常标记后
     * 点"保存"，前端把整份明细数组 JSON POST 过来，逐条按 cidrId 更新。
     * 业务步骤：
     * 1. @RequestBody 把 JSON 数组反序列化为 List<CiDetailedReport>；
     * 2. Service 在事务中循环逐条 UPDATE（value、isError 两个字段）；
     * 3. 返回成功更新的总条数。
     *
     * @param list 明细列表（每条含 cidrId、value、isError）
     * @return 成功更新的记录总条数
     */
    @PostMapping("/updateCiDetailedReport")
    public int updateCiDetailedReport(@RequestBody List<CiDetailedReport> list) {
        // 调用业务层在事务中逐条更新明细的检查值/异常标记，返回成功更新的总条数
        return ciDetailedReportService.updateCiDetailedReport(list);
    }
}
