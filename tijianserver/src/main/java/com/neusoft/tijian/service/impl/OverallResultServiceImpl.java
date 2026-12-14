package com.neusoft.tijian.service.impl;

import com.neusoft.tijian.mapper.OverallResultMapper;
import com.neusoft.tijian.po.OverallResult;
import com.neusoft.tijian.service.OverallResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * =====================================================================
 * 业务层实现类 —— 总检结论模块
 * ---------------------------------------------------------------------
 * 【职责】：实现 OverallResultService 接口：按订单号查询医生给出的总检结论。
 * 【技术点】：@Service + @Autowired，标准三层结构的最简样板
 * 【调用链路】：OverallResultController -> 本类 -> OverallResultMapper（SQL 在 XML）
 * ===================================================================== */
@Service
public class OverallResultServiceImpl implements OverallResultService {

    /** 总检结论表 Mapper：负责执行结论查询 SQL */
    @Autowired
    private OverallResultMapper overallResultMapper;

    /**
     * 按订单号查询总检结论
     * 业务步骤：从入参取出 orderId -> 调用 Mapper 单表查询
     * @param overallResult 仅使用其中的 orderId 属性
     * @return 结论列表（通常 1 条：本次体检的总检结论）；未出结论返回空集合
     */
    @Override
    public List<OverallResult> listOverallResultByOrderId(OverallResult overallResult) {
        // 从入参取出 orderId，调用 Mapper 单表查询该订单的总检结论列表
        return overallResultMapper.selectOverallResultByOrderId(overallResult.getOrderId());
    }
}
