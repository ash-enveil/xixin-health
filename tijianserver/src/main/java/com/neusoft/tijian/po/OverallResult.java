package com.neusoft.tijian.po;

/**
 * =====================================================================
 * 实体类（PO）—— 总检结论表
 * ---------------------------------------------------------------------
 * 【职责】：与数据库 overall_result 表对应，一个 OverallResult 对象代表医生对
 *          一次体检给出的"总检结论"（即体检报告最后的总结与建议，如
 *          "轻度脂肪肝，建议低脂饮食并复查"），是体检报告的最高层汇总。
 * 【对应数据表】：overall_result（总检结论表）
 * 【参与的业务】：
 *   - 查看总检结论：用户体检完成后按 orderId 查询结论，与报告明细一起展示
 * 【技术点】：JavaBean 规范；一条结论对应一个订单（与 orders 是一对一关系，靠 order_id 关联）
 * ===================================================================== */
public class OverallResult {

    /** 对应 overall_result 表的 or_id 字段：总检结论唯一编号（主键） */
    private Integer orId;

    /** 对应 overall_result 表的 title 字段：结论标题，概括主要问题，如"轻度脂肪肝""各项指标基本正常" */
    private String title;

    /** 对应 overall_result 表的 content 字段：结论详细内容/医生建议，报告页大段文字展示 */
    private String content;

    /** 对应 overall_result 表的 order_id 字段：所属订单编号（关联 orders 表），通过订单号查询本次体检的总检结论 */
    private Long orderId;

    /** 获取结论编号 */
    public Integer getOrId() {
        return orId;
    }

    /** 设置结论编号 */
    public void setOrId(Integer orId) {
        this.orId = orId;
    }

    /** 获取结论标题 */
    public String getTitle() {
        return title;
    }

    /** 设置结论标题 */
    public void setTitle(String title) {
        this.title = title;
    }

    /** 获取结论详细内容 */
    public String getContent() {
        return content;
    }

    /** 设置结论详细内容 */
    public void setContent(String content) {
        this.content = content;
    }

    /** 获取所属订单编号 */
    public Long getOrderId() {
        return orderId;
    }

    /** 设置所属订单编号 */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
}
