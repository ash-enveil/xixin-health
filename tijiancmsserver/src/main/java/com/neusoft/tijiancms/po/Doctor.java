package com.neusoft.tijiancms.po;

/**
 * 医生实体类（PO）
 *
 * 职责：与数据库 DOCTOR 表一一对应，封装管理端登录账号（医生）的信息。
 *       本类最核心的用途是"医生登录"：DoctorController 接收前端提交的
 *       工号+密码 JSON，反序列化成本类对象后传给 Mapper 去数据库比对。
 *
 * 涉及的技术点：
 * 1. 登录时该类同时充当"请求参数"和"查询结果"两种角色——
 *    前端只填 docCode/password 两个字段，查出后其余字段被赋值；
 * 2. Spring MVC 的 @RequestBody 依赖 Jackson + setter 完成反序列化。
 */
public class Doctor {

    /** 医生ID（对应 DOCTOR 表 DOCID 字段，主键，自增），登录成功后返回给前端用于后续业务关联 */
    private Integer docId;
    /** 医生工号（对应 DOCTOR 表 DOCCODE 字段），登录账号，如 "D001" */
    private String docCode;
    /** 医生真实姓名（对应 DOCTOR 表 REALNAME 字段），登录成功后前端显示"欢迎 XXX" */
    private String realName;
    /** 登录密码（对应 DOCTOR 表 PASSWORD 字段），明文存储（教学项目简化处理，实际项目应加密存储，这是评审时可以主动指出的改进点） */
    private String password;
    /** 性别（对应 DOCTOR 表 SEX 字段）：1=男，2=女 */
    private Integer sex;
    /** 所属科室编号（对应 DOCTOR 表 DEPTNO 字段），用于区分医生所在科室（如检验科、内科等） */
    private Integer deptNo;

    /**
     * 获取医生ID
     * @return 医生ID（主键）
     */
    public Integer getDocId() {
        return docId;
    }

    /**
     * 设置医生ID
     * @param docId 医生ID（主键）
     */
    public void setDocId(Integer docId) {
        this.docId = docId;
    }

    /**
     * 获取医生工号
     * @return 工号（登录账号）
     */
    public String getDocCode() {
        return docCode;
    }

    /**
     * 设置医生工号
     * @param docCode 工号（登录账号）
     */
    public void setDocCode(String docCode) {
        this.docCode = docCode;
    }

    /**
     * 获取医生真实姓名
     * @return 真实姓名
     */
    public String getRealName() {
        return realName;
    }

    /**
     * 设置医生真实姓名
     * @param realName 真实姓名
     */
    public void setRealName(String realName) {
        this.realName = realName;
    }

    /**
     * 获取登录密码
     * @return 密码
     */
    public String getPassword() {
        return password;
    }

    /**
     * 设置登录密码
     * @param password 密码
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * 获取性别
     * @return 性别（1=男，2=女）
     */
    public Integer getSex() {
        return sex;
    }

    /**
     * 设置性别
     * @param sex 性别（1=男，2=女）
     */
    public void setSex(Integer sex) {
        this.sex = sex;
    }

    /**
     * 获取所属科室编号
     * @return 科室编号
     */
    public Integer getDeptNo() {
        return deptNo;
    }

    /**
     * 设置所属科室编号
     * @param deptNo 科室编号
     */
    public void setDeptNo(Integer deptNo) {
        this.deptNo = deptNo;
    }
}
