package com.neusoft.tijiancms.mapper;

import com.neusoft.tijiancms.po.OverallResult;

import java.util.List;

/**
 * 总检结果数据访问层接口（Mapper/DAO 层）
 *
 * 职责：定义对 OVERALLRESULT 表（总检结论表）的完整 CRUD 操作。
 *       SQL 写在 resources/mapper/OverallResultMapper.xml。
 *
 * 涉及的技术点：
 * 1. 插入用 useGeneratedKeys 回填自增主键 orId，前端"新增"后能立即拿到新记录ID；
 * 2. 删除是物理删除（DELETE），教学项目简化处理。
 */
public interface OverallResultMapper {

    /**
     * 按订单ID查询全部总检结论
     * SQL：selectOverallResultByOrderId —— WHERE ORDERID = #{orderId} ORDER BY ORID
     * 前端页面：总检结论页进入时调用 /overallResult/listByOrderId 回显已有结论
     *
     * @param orderId 订单ID
     * @return 该订单的总检结论列表
     */
    List<OverallResult> selectOverallResultByOrderId(Long orderId);

    /**
     * 新增一条总检结论
     * SQL：insertOverallResult —— INSERT INTO OVERALLRESULT (TITLE, CONTENT, ORDERID) ...
     * useGeneratedKeys=true：自增主键回填到入参对象的 orId 属性
     *
     * @param overallResult 含 title、content、orderId
     * @return 受影响行数（1=成功）
     */
    int insertOverallResult(OverallResult overallResult);

    /**
     * 修改一条总检结论（按主键更新标题和内容）
     * SQL：updateOverallResult —— UPDATE OVERALLRESULT SET TITLE=..., CONTENT=... WHERE ORID=...
     *
     * @param overallResult 取 orId（定位）、title、content
     * @return 受影响行数（1=成功，0=记录不存在）
     */
    int updateOverallResult(OverallResult overallResult);

    /**
     * 删除一条总检结论（物理删除）
     * SQL：deleteOverallResult —— DELETE FROM OVERALLRESULT WHERE ORID = #{orId}
     *
     * @param overallResult 取 orId（定位记录）
     * @return 受影响行数（1=成功，0=记录不存在）
     */
    int deleteOverallResult(OverallResult overallResult);
}
