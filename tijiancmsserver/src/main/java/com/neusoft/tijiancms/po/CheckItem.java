package com.neusoft.tijiancms.po;

/**
 * 检查项目实体类（PO）——报告模板的"模板源头"
 *
 * 职责：与数据库 CHECKITEM 表一一对应。检查项目是体检的科目单位，
 *       如"血常规"、"尿常规"、"肝功能"。套餐(SETMEAL)通过中间表
 *       SETMEALDETAILED 关联多个检查项目；生成报告模板时，
 *       CiReportServiceImpl 按订单套餐查出本表记录，复制成 CIREPORT 报告。
 *
 * 涉及的技术点：
 * 1. SETMEAL : CHECKITEM = 多对多，中间表 SETMEALDETAILED 维联；
 * 2. 本管理系统只"读"检查项目（用于生成报告模板），不做维护。
 */
public class CheckItem {

    /** 检查项目ID（对应 CHECKITEM 表 CIID 字段，主键，自增） */
    private Integer ciId;
    /** 检查项目名称（对应 CHECKITEM 表 NAME 字段），如"血常规"，会被复制进报告表 CIREPORT.CINAME */
    private String name;

    /**
     * 获取检查项目ID
     * @return 检查项目ID（主键）
     */
    public Integer getCiId() {
        return ciId;
    }

    /**
     * 设置检查项目ID
     * @param ciId 检查项目ID（主键）
     */
    public void setCiId(Integer ciId) {
        this.ciId = ciId;
    }

    /**
     * 获取检查项目名称
     * @return 检查项目名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置检查项目名称
     * @param name 检查项目名称
     */
    public void setName(String name) {
        this.name = name;
    }
}
