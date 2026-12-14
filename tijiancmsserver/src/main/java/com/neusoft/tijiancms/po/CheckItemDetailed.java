package com.neusoft.tijiancms.po;

/**
 * 检查项目明细实体类（PO）——指标的"模板"表
 *
 * 职责：与数据库 CHECKITEMDETAILED 表一一对应。一条记录 = 某个检查项目下
 *       的一项指标"模板"（名称、单位、参考范围等静态定义）。
 *       医生点击"生成报告模板"时，CiReportServiceImpl 会把这些模板字段
 *       逐条复制到报告明细表 CIDETAILEDREPORT，医生再在报告上填检查值。
 *
 * 涉及的技术点：
 * 1. CHECKITEM : CHECKITEMDETAILED = 1 : N（一个项目含多个指标）；
 * 2. "模板复制生成报告"的设计使得模板后续修改不影响已生成的历史报告。
 */
public class CheckItemDetailed {

    /** 指标模板ID（对应 CHECKITEMDETAILED 表 CDID 字段，主键，自增）。注意：复制到报告明细表后，该 ID 不随行复制，报告明细有自己的主键 CIDRID */
    private Integer cdId;
    /** 指标名称（对应 NAME 字段），如"白细胞计数" */
    private String name;
    /** 计量单位（对应 UNIT 字段），如 "×10^9/L" */
    private String unit;
    /** 参考范围下限（对应 MINRANGE 字段），数值型指标使用 */
    private Double minRange;
    /** 参考范围上限（对应 MAXRANGE 字段），数值型指标使用 */
    private Double maxRange;
    /** 参考值-数值型（对应 NORMALVALUE 字段），数值型指标的标准参考值 */
    private String normalValue;
    /** 参考值-文本型（对应 NORMALVALUESTRING 字段），文本型指标（如阴性/阳性）的参考描述 */
    private String normalValueString;
    /** 指标类型（对应 TYPE 字段）：1=数值型、2=文本型（以数据库字典为准），决定报告录入控件形态 */
    private Integer type;
    /** 所属检查项目ID（对应 CIID 字段，引用 CHECKITEM.CIID） */
    private Integer ciId;
    /** 备注说明（对应 REMARKS 字段），指标的补充说明文字 */
    private String remarks;

    /**
     * 获取指标模板ID
     * @return 模板ID（主键）
     */
    public Integer getCdId() {
        return cdId;
    }

    /**
     * 设置指标模板ID
     * @param cdId 模板ID（主键）
     */
    public void setCdId(Integer cdId) {
        this.cdId = cdId;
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
     * 获取所属检查项目ID
     * @return 检查项目ID
     */
    public Integer getCiId() {
        return ciId;
    }

    /**
     * 设置所属检查项目ID
     * @param ciId 检查项目ID
     */
    public void setCiId(Integer ciId) {
        this.ciId = ciId;
    }

    /**
     * 获取备注说明
     * @return 备注文字
     */
    public String getRemarks() {
        return remarks;
    }

    /**
     * 设置备注说明
     * @param remarks 备注文字
     */
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
