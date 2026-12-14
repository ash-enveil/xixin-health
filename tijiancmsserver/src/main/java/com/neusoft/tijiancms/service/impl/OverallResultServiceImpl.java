package com.neusoft.tijiancms.service.impl;

import com.neusoft.tijiancms.mapper.OverallResultMapper;
import com.neusoft.tijiancms.po.OverallResult;
import com.neusoft.tijiancms.service.OverallResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 总检结果业务逻辑层实现类
 *
 * 涉及的技术点：
 * 业务比较直接（单表 CRUD），本类把"参数提取"（从入参对象中取出
 * orderId/orId）与"数据访问"分层——即使将来加校验、加权限，
 * 也只需改本层而不动 Controller 和 Mapper。
 */
@Service
public class OverallResultServiceImpl implements OverallResultService {

    /** 注入总检结果 Mapper，负责执行数据库 CRUD */
    @Autowired
    private OverallResultMapper overallResultMapper;

    /**
     * 查询总检结论实现：取出 orderId 后透传给 Mapper 查询。
     * 调用场景：总检结论页打开时回显该订单已有的所有结论。
     *
     * @param overallResult 只取其 orderId
     * @return 该订单的总检结论列表
     */
    @Override
    public List<OverallResult> listByOrderId(OverallResult overallResult) {
        // 取出入参中的 orderId，透传给 Mapper 执行按订单查询，返回该订单的全部结论列表
        return overallResultMapper.selectOverallResultByOrderId(overallResult.getOrderId());
    }

    /**
     * 新增总检结论实现：直接透传给 Mapper 执行 INSERT（自增主键回填 orId）。
     *
     * @param overallResult 含 title、content、orderId
     * @return 受影响行数（1=成功）
     */
    @Override
    public int save(OverallResult overallResult) {
        // 透传给 Mapper 执行 INSERT（自增主键 orId 自动回填到入参对象），返回受影响行数
        return overallResultMapper.insertOverallResult(overallResult);
    }

    /**
     * 修改总检结论实现：按主键 orId 更新 title、content。
     *
     * @param overallResult 取 orId 及新 title、content
     * @return 受影响行数（1=成功，0=记录不存在）
     */
    @Override
    public int update(OverallResult overallResult) {
        // 透传给 Mapper 按主键 orId 执行 UPDATE（只更新标题、内容两列），返回受影响行数
        return overallResultMapper.updateOverallResult(overallResult);
    }

    /**
     * 删除总检结论实现：按主键 orId 物理删除。
     *
     * @param overallResult 取 orId
     * @return 受影响行数（1=成功，0=记录不存在）
     */
    @Override
    public int remove(OverallResult overallResult) {
        // 透传给 Mapper 按主键 orId 执行 DELETE 物理删除，返回受影响行数
        return overallResultMapper.deleteOverallResult(overallResult);
    }
}
