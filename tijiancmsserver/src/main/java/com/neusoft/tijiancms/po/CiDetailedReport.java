package com.neusoft.tijiancms.po;

/**
 * 检查报告明细实体类（PO）——体检报告的二级结构（具体指标）
 *
 * 职责：与数据库 CIDETAILEDREPORT 表一一对应。一条记录 = 报告里的一个具体指标，
 *       例如"血常规"报告下的"白细胞计数：参考范围 4.0-10.0 ×10^9/L，检查值 6.2，无异常"。
 *       医生在管理端录入检查值时，前端把整个明细列表提交回来批量更新本表。
 *
 * 涉及的技术点：
 * 1. 表结构是"检查项目模板(CHECKITEMDETAILED) → 报告明细(CIDETAILEDREPORT)"的快照复制：
 *    生成报告模板时把参考范围等静态信息拷贝过来，再让医生填 value/isError；
 * 2. value 用 String 承接数值型和文本型两种指标（由 type 区分），避免类型不兼容；
 * 3. MyBatis XML 中该表字段 VALUE 是 MySQL 关键字，SQL 里用反引号 `VALUE` 转义。
 */
public class CiDetailedReport {

    /** 报告明细ID（对应 CIDETAILEDREPORT 表 CIDRID 字段，主键，自增），医生录入页面按它逐条更新 */
    private Integer cidrId;
    /** 指标名称（对应 NAME 字段），如"白细胞计数"，从模板表 CHECKITEMDETAILED 复制 */
    private String name;
    /** 计量单位（对应 UNIT 字段），如 "×10^9/L"、"g/L" */
    private String unit;
    /** 参考范围下限（对应 MINRANGE 字段），数值型指标使用；超出范围即视为异常 */
    private Double minRange;
    /** 参考范围上限（对应 MAXRANGE 字段），数值型指标使用 */
    private Double maxRange;
    /** 参考值-数值型（对应 NORMALVALUE 字段），当指标是数字时存标准参考值 */
    private String normalValue;
    /** 参考值-文本型（对应 NORMALVALUESTRING 字段），当指标结果不是数字（如"阴性/阳性"）时存文字描述 */
    private String normalValueString;
    /** 指标类型（对应 TYPE 字段），用于区分录入方式：1=数值型（有 min/max 范围）、2=文本型（如阴性/阳性），以数据库字典为准 */
    private Integer type;
    /** 检查值（对应 VALUE 字段），医生录入的实际检测结果——报告的核心业务数据 */
    private String value;
    /** 是否异常标记（对应 ISERROR 字段）：0=正常，1=异常（检查值超出参考范围或医生人工判定） */
    private Integer isError;
    /** 所属报告ID（对应 CIID 字段），注意历史命名：实际存的是 CIREPORT 表主键 CIRID */
    private Integer ciId;
    /** 所属订单ID（对应 ORDERID 字段，引用 ORDERS.ORDERID），冗余存储方便按订单直接查询 */
    private Long orderId;

    /**
     * 获取报告明细ID
     * @return 明细ID（主键）
     */
    public Integer getCidrId() {
        return cidrId;
    }

    /**
     * 设置报告明细ID
     * @param cidrId 明细ID（主键）
     */
    public void setCidrId(Integer cidrId) {
        this.cidrId = cidrId;
    }

    /**
     * 获取指标名称
     * @return 指标名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置指标名称
     * @param name 指标名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取计量单位
     * @return 计量单位
     */
    public String getUnit() {
        return unit;
    }

    /**
     * 设置计量单位
     * @param unit 计量单位
     */
    public void setUnit(String unit) {
        this.unit = unit;
    }

    /**
     * 获取参考范围上限
     * @return 上限值
     */
    public Double getMaxRange() {
        return maxRange;
    }

    /**
     * 设置参考范围上限
     * @param maxRange 上限值
     */
    public void setMaxRange(Double maxRange) {
        this.maxRange = maxRange;
    }

    /**
     * 获取参考范围下限
     * @return 下限值
     */
    public Double getMinRange() {
        return minRange;
    }

    /**
     * 设置参考范围下限
     * @param minRange 下限值
     */
    public void setMinRange(Double minRange) {
        this.minRange = minRange;
    }

    /**
     * 获取数值型参考值
     * @return 参考值
     */
    public String getNormalValue() {
        return normalValue;
    }

    /**
     * 设置数值型参考值
     * @param normalValue 参考值
     */
    public void setNormalValue(String normalValue) {
        this.normalValue = normalValue;
    }

    /**
     * 获取文本型参考值
     * @return 参考值文字描述
     */
    public String getNormalValueString() {
        return normalValueString;
    }

    /**
     * 设置文本型参考值
     * @param normalValueString 参考值文字描述
     */
    public void setNormalValueString(String normalValueString) {
        this.normalValueString = normalValueString;
    }

    /**
     * 获取指标类型
     * @return 类型（1=数值型，2=文本型）
     */
    public Integer getType() {
        return type;
    }

    /**
     * 设置指标类型
     * @param type 类型（1=数值型，2=文本型）
     */
    public void setType(Integer type) {
        this.type = type;
    }

    /**
     * 获取检查值
     * @return 医生录入的检测结果
     */
    public String getValue() {
        return value;
    }

    /**
     * 设置检查值
     * @param value 医生录入的检测结果
     */
    public void setValue(String value) {
        this.value = value;
    }

    /**
     * 获取是否异常标记
     * @return 0=正常，1=异常
     */
    public Integer getIsError() {
        return isError;
    }

    /**
     * 设置是否异常标记
     * @param isError 0=正常，1=异常
     */
    public void setIsError(Integer isError) {
        this.isError = isError;
    }

    /**
     * 获取所属报告ID
     * @return 报告ID（CIREPORT 主键）
     */
    public Integer getCiId() {
        return ciId;
    }

    /**
     * 设置所属报告ID
     * @param ciId 报告ID（CIREPORT 主键）
     */
    public void setCiId(Integer ciId) {
        this.ciId = ciId;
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
