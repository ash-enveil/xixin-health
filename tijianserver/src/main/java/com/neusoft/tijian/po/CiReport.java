package com.neusoft.tijian.po;

import java.util.List;

/**
 * =====================================================================
 * 实体类（PO）—— 体检科室/项目组报告表
 * ---------------------------------------------------------------------
 * 【职责】：与数据库 cir_report 表对应，一个 CiReport 对象代表某次体检中
 *          一个"科室大类"的报告（如：血常规、尿常规、心电图、肝功能）。
 *          它是"报告两级结构"的父级：一个 CiReport 下挂多个明细指标 CiDetailedReport。
 * 【对应数据表】：cir_report（检查报告主表，按科室/项目分组）
 * 【参与的业务】：
 *   - 报告列表页：用户体检完成后，按 orderId 查询所有 CiReport 分组展示
 *   - 报告详情：点开某个分组后展示其下的明细指标值
 * 【技术点】：
 *   - ciDetailedReportList 是典型的"一对多关系封装"：通过 MyBatis 的连表查询或
 *     嵌套查询，把该分组下的所有明细行一次性装配进来，前端一次请求即可渲染整个分组报告
 * ===================================================================== */
public class CiReport {

    /** 对应 cir_report 表的 cir_id 字段：报告分组唯一编号（主键） */
    private Integer cirId;

    /** 对应 cir_report 表的 ci_id 字段：检查项目大类编号（检查项 id），如血常规的编号 */
    private Integer ciId;

    /** 对应 cir_report 表的 ci_name 字段：检查项目大类名称（冗余存储），如"血常规""尿常规""心电图"，页面分组标题直接用它 */
    private String ciName;

    /** 对应 cir_report 表的 order_id 字段：所属订单编号（关联 orders 表），一次体检(一个订单)产生多份分组报告 */
    private Long orderId;

    /** 【非数据库字段】该分组下的明细指标列表：通过连表查询填充，
     *  每个元素是一个 CiDetailedReport（具体指标如"白细胞计数""血红蛋白"的数值与参考范围） */
    private List<CiDetailedReport> ciDetailedReportList;

    /** 获取报告分组编号 */
    public Integer getCirId() {
        return cirId;
    }

    /** 设置报告分组编号 */
    public void setCirId(Integer cirId) {
        this.cirId = cirId;
    }

    /** 获取检查项目大类编号 */
    public Integer getCiId() {
        return ciId;
    }

    /** 设置检查项目大类编号 */
    public void setCiId(Integer ciId) {
        this.ciId = ciId;
    }

    /** 获取检查项目大类名称 */
    public String getCiName() {
        return ciName;
    }

    /** 设置检查项目大类名称 */
    public void setCiName(String ciName) {
        this.ciName = ciName;
    }

    /** 获取所属订单编号 */
    public Long getOrderId() {
        return orderId;
    }

    /** 设置所属订单编号 */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /** 获取该分组下的明细指标列表 */
    public List<CiDetailedReport> getCiDetailedReportList() {
        return ciDetailedReportList;
    }

    /** 设置该分组下的明细指标列表（MyBatis 装配一对多结果时调用） */
    public void setCiDetailedReportList(List<CiDetailedReport> ciDetailedReportList) {
        this.ciDetailedReportList = ciDetailedReportList;
    }
}
