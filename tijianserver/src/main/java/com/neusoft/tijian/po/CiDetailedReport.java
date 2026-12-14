package com.neusoft.tijian.po;

/**
 * =====================================================================
 * 实体类（PO）—— 体检明细指标报告表
 * ---------------------------------------------------------------------
 * 【职责】：与数据库 cidetailed_report 表对应，一个 CiDetailedReport 对象代表
 *          报告中的一条具体指标（如"白细胞计数 6.5 ×10^9/L，参考范围 4-10"），
 *          是报告两级结构中的"明细层"，隶属于某个 CiReport（科室分组）。
 * 【对应数据表】：cidetailed_report（检查报告明细表，每行一个指标）
 * 【参与的业务】：
 *   - 报告详情页：随 CiReport 一起查出并展示，超出参考范围的指标会被前端标红/标记异常
 * 【技术点】：
 *   - value 用 String 存储：因为有些指标结果是文字（如"阴性/阳性"），不全是数字
 *   - normalValue 与 normalValueString 同理：数值型参考范围用 Double 存，
 *     文字型结果（如阴性）用 String 存，两个字段互补
 * ===================================================================== */
public class CiDetailedReport {

    /** 对应 cidetailed_report 表的 cidr_id 字段：明细指标记录唯一编号（主键） */
    private Integer cidrId;

    /** 对应 cidetailed_report 表的 name 字段：指标名称，如"白细胞计数""血红蛋白浓度"，报告页每行显示 */
    private String name;

    /** 对应 cidetailed_report 表的 unit 字段：指标单位，如"×10^9/L""g/L""mmol/L"，与数值一起展示 */
    private String unit;

    /** 对应 cidetailed_report 表的 min_range 字段：参考范围下限（数值型指标使用），实测值低于它即偏低 */
    private Double minRange;

    /** 对应 cidetailed_report 表的 max_range 字段：参考范围上限（数值型指标使用），实测值高于它即偏高 */
    private Double maxRange;

    /** 对应 cidetailed_report 表的 normal_value 字段：正常参考值（数值型备用字段），部分指标只有一个标准值时使用 */
    private String normalValue;

    /** 对应 cidetailed_report 表的 normal_value_string 字段：文字型参考结果（如"阴性""无"），用于非数值型指标 */
    private String normalValueString;

    /** 对应 cidetailed_report 表的 type 字段：指标类型，约定 1=数值型（按 min/max 范围判断）、2=文字型（直接对比 normalValueString） */
    private Integer type;

    /** 对应 cidetailed_report 表的 value 字段：本次体检的实测结果值（数值或文字，用 String 兼容两种情况） */
    private String value;

    /** 对应 cidetailed_report 表的 is_error 字段：是否异常标记，约定 0=正常、1=异常（超出参考范围，前端标红提示） */
    private Integer isError;

    /** 对应 cidetailed_report 表的 ci_id 字段：所属检查项目大类编号，与 cir_report 表的 ci_id 对应 */
    private Integer ciId;

    /** 对应 cidetailed_report 表的 order_id 字段：所属订单编号（关联 orders 表），按订单可查全部明细 */
    private Long orderId;

    /** 获取明细编号 */
    public Integer getCidrId() {
        return cidrId;
    }

    /** 设置明细编号 */
    public void setCidrId(Integer cidrId) {
        this.cidrId = cidrId;
    }

    /** 获取指标名称 */
    public String getName() {
        return name;
    }

    /** 设置指标名称 */
    public void setName(String name) {
        this.name = name;
    }

    /** 获取指标单位 */
    public String getUnit() {
        return unit;
    }

    /** 设置指标单位 */
    public void setUnit(String unit) {
        this.unit = unit;
    }

    /** 获取参考范围下限 */
    public Double getMinRange() {
        return minRange;
    }

    /** 设置参考范围下限 */
    public void setMinRange(Double minRange) {
        this.minRange = minRange;
    }

    /** 获取参考范围上限 */
    public Double getMaxRange() {
        return maxRange;
    }

    /** 设置参考范围上限 */
    public void setMaxRange(Double maxRange) {
        this.maxRange = maxRange;
    }

    /** 获取正常参考值（数值型） */
    public String getNormalValue() {
        return normalValue;
    }

    /** 设置正常参考值（数值型） */
    public void setNormalValue(String normalValue) {
        this.normalValue = normalValue;
    }

    /** 获取正常参考结果（文字型，如"阴性"） */
    public String getNormalValueString() {
        return normalValueString;
    }

    /** 设置正常参考结果（文字型） */
    public void setNormalValueString(String normalValueString) {
        this.normalValueString = normalValueString;
    }

    /** 获取指标类型（1=数值型 2=文字型） */
    public Integer getType() {
        return type;
    }

    /** 设置指标类型 */
    public void setType(Integer type) {
        this.type = type;
    }

    /** 获取实测结果值 */
    public String getValue() {
        return value;
    }

    /** 设置实测结果值 */
    public void setValue(String value) {
        this.value = value;
    }

    /** 获取是否异常（1=正常 2=异常） */
    public Integer getIsError() {
        return isError;
    }

    /** 设置是否异常 */
    public void setIsError(Integer isError) {
        this.isError = isError;
    }

    /** 获取所属检查项目大类编号 */
    public Integer getCiId() {
        return ciId;
    }

    /** 设置所属检查项目大类编号 */
    public void setCiId(Integer ciId) {
        this.ciId = ciId;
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
