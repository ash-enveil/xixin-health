package com.neusoft.tijian.controller;

import com.neusoft.tijian.po.OverallResult;
import com.neusoft.tijian.service.OverallResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * =====================================================================
 * 控制层（Controller）—— 总检结论模块接口
 * ---------------------------------------------------------------------
 * 【职责】：接收 H5 前端报告页的查询请求，返回医生给出的总检结论（体检总结与建议）。
 * 【对外接口】：
 *   - POST /overallResult/listOverallResultByOrderId 查询总检结果
 * 【对应数据表】：overall_result
 * 【技术点】：@RestController（返回 JSON）、@PostMapping + @RequestBody（接收 JSON 请求体）、
 *           @Autowired（注入业务层 Bean）
 * ===================================================================== */
@RestController
@RequestMapping("/overallResult")
public class OverallResultController {

    /** 总检结论业务层对象 */
    @Autowired
    private OverallResultService overallResultService;

    /**
     * 查询总检结果
     * 前端调用处：H5 报告页"总检结论"模块加载时（与明细报告接口配合使用）
     * 功能：按订单号查询本次体检的总检结论（标题+详细建议）
     * @param overallResult 请求体 JSON 中携带 orderId（订单编号）
     * @return 结论 JSON 数组（通常 1 条）；未出结论返回空数组
     */
    @PostMapping("/listOverallResultByOrderId")
    public List<OverallResult> listOverallResultByOrderId(@RequestBody OverallResult overallResult) {
        // 调用业务层按订单号查询总检结论列表，序列化为 JSON 数组返回给报告页展示
        return overallResultService.listOverallResultByOrderId(overallResult);
    }
}
