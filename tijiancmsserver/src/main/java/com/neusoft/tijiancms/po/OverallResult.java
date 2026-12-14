package com.neusoft.tijiancms.po;

/**
 * 总检结果实体类（PO）
 *
 * 职责：与数据库 OVERALLRESULT 表一一对应。"总检"是体检流程的最后一环：
 *       各科室明细检查完成后，由总检医生综合所有明细结果给出总结论
 *       （如"未见明显异常"、"建议复查血脂"），本表存的就是这些结论。
 *       一个订单可以有多条总检结论（对应页面上的可增删改的结论列表）。
 *
 * 涉及的技术点：
 * 1. OVERALLRESULT 通过 ORDERID 外键关联 ORDERS，属于典型的一对多从表；
 * 2. 管理端"总检结论"页面对本表做完整的增删改查（CRUD），
 *    由 OverallResultController 提供四个 POST 接口。
 */
public class OverallResult {

    /** 总检结论ID（对应 OVERALLRESULT 表 ORID 字段，主键，自增），增删改时前端回传它定位记录 */
    private Integer orId;
    /** 结论标题（对应 TITLE 字段），如"血脂偏高"、"总体健康" */
    private String title;
    /** 结论详细内容（对应 CONTENT 字段），总检医生给出的说明与建议文本 */
    private String content;
    /** 所属订单ID（对应 ORDERID 字段，引用 ORDERS.ORDERID），标识该结论属于哪次体检 */
    private Long orderId;

    /**
     * 获取总检结论ID
     * @return 结论ID（主键）
     */
    public Integer getOrId() {
        return orId;
    }

    /**
     * 设置总检结论ID
     * @param orId 结论ID（主键）
     */
    public void setOrId(Integer orId) {
        this.orId = orId;
    }

    /**
     * 获取结论标题
     * @return 结论标题
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置结论标题
     * @param title 结论标题
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取结论详细内容
     * @return 结论内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置结论详细内容
     * @param content 结论内容
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 获取所属订单ID
     * @return 订单ID
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * 设置所属订单ID
     * @param orderId 订单ID
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
}
