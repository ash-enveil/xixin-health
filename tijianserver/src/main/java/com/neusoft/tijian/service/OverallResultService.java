package com.neusoft.tijian.service;

import com.neusoft.tijian.po.OverallResult;

import java.util.List;

/**
 * =====================================================================
 * 业务层接口 —— 总检结论模块
 * ---------------------------------------------------------------------
 * 【职责】：定义总检结论查询业务：按订单号查出医生给出的体检总结与建议。
 * 【调用关系】：OverallResultController -> 本接口 -> OverallResultServiceImpl -> OverallResultMapper
 * ===================================================================== */
public interface OverallResultService {

    /**
     * 按订单号查询总检结论
     * @param overallResult 仅使用其中的 orderId 属性
     * @return 结论列表（通常 1 条）；未出结论返回空集合
     */
    List<OverallResult> listOverallResultByOrderId(OverallResult overallResult);
}
