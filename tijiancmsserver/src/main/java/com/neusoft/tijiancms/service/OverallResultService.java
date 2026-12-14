package com.neusoft.tijiancms.service;

import com.neusoft.tijiancms.po.OverallResult;

import java.util.List;

/**
 * 总检结果业务逻辑层接口（Service 层）
 *
 * 职责：声明总检结论的增删改查业务方法，
 * 对应管理端"总检结论"页面的查、增、改、删四个操作。
 */
public interface OverallResultService {

    /**
     * 查询指定订单的全部总检结论
     *
     * @param overallResult 只取其 orderId 作为查询条件
     * @return 总检结论列表
     */
    List<OverallResult> listByOrderId(OverallResult overallResult);

    /**
     * 新增一条总检结论
     *
     * @param overallResult 含 title（标题）、content（内容）、orderId（所属订单）
     * @return 受影响行数（1=成功）
     */
    int save(OverallResult overallResult);

    /**
     * 修改一条总检结论
     *
     * @param overallResult 取 orId（定位记录）及新的 title、content
     * @return 受影响行数（1=成功，0=记录不存在）
     */
    int update(OverallResult overallResult);

    /**
     * 删除一条总检结论
     *
     * @param overallResult 取 orId（定位记录）
     * @return 受影响行数（1=成功，0=记录不存在）
     */
    int remove(OverallResult overallResult);
}
