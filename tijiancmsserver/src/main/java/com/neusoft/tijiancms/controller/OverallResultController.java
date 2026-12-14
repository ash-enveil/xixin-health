package com.neusoft.tijiancms.controller;

import com.neusoft.tijiancms.po.OverallResult;
import com.neusoft.tijiancms.service.OverallResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 总检结果控制器（表现层/控制层）
 *
 * 职责：接收管理端前端"总检结论"页面的增删改查请求，
 *       提供完整的 4 个接口（查/增/改/删），是典型的单表 CRUD 控制器。
 *
 * 涉及的技术点：
 * 1. REST 风格路由命名：listByOrderId 查询、save 新增、update 修改、remove 删除；
 * 2. 所有接口统一 POST + @RequestBody（传 JSON 对象）。
 */
@RestController
@RequestMapping("/overallResult")
public class OverallResultController {

    /** 注入总检结果业务层对象 */
    @Autowired
    private OverallResultService overallResultService;

    /**
     * 查询总检结果
     * 【前端调用页面】总检结论页：打开页面时以 JSON POST {orderId} 调用，
     * 回显该订单已有的全部总检结论（列表）。
     *
     * @param overallResult 只取其 orderId 作为查询条件
     * @return 该订单的总检结论列表
     */
    @PostMapping("/listByOrderId")
    public List<OverallResult> listByOrderId(@RequestBody OverallResult overallResult) {
        // 调用业务层按 orderId 查询该订单的全部总检结论，返回列表供页面回显
        return overallResultService.listByOrderId(overallResult);
    }

    /**
     * 添加总检结果
     * 【前端调用页面】总检结论页：医生在表单中填好"标题/内容"点"新增"，
     * 前端提交 {title, content, orderId}，插入一条结论记录。
     *
     * @param overallResult 含 title、content、orderId
     * @return 受影响行数（1=成功）
     */
    @PostMapping("/save")
    public int save(@RequestBody OverallResult overallResult) {
        // 调用业务层插入一条总检结论（自增主键 orId 回填到入参对象），返回受影响行数（1=成功）
        return overallResultService.save(overallResult);
    }

    /**
     * 修改总检结果
     * 【前端调用页面】总检结论页：医生编辑某条结论后点"修改"，
     * 前端提交 {orId, title, content}，按主键更新。
     *
     * @param overallResult 取 orId（定位）及新 title、content
     * @return 受影响行数（1=成功，0=记录不存在）
     */
    @PostMapping("/update")
    public int update(@RequestBody OverallResult overallResult) {
        // 调用业务层按主键 orId 更新该条结论的标题/内容，返回受影响行数（0 表示记录不存在）
        return overallResultService.update(overallResult);
    }

    /**
     * 删除总检结果
     * 【前端调用页面】总检结论页：医生点某条结论的"删除"按钮，
     * 前端提交 {orId}，按主键物理删除。
     *
     * @param overallResult 取 orId（定位记录）
     * @return 受影响行数（1=成功，0=记录不存在）
     */
    @PostMapping("/remove")
    public int remove(@RequestBody OverallResult overallResult) {
        // 调用业务层按主键 orId 物理删除该条结论，返回受影响行数（0 表示记录不存在）
        return overallResultService.remove(overallResult);
    }
}
