package com.neusoft.tijian.mapper;

import com.neusoft.tijian.po.Setmeal;

import java.util.List;

/**
 * =====================================================================
 * Mapper 接口（数据访问层 DAO）—— 体检套餐表操作
 * ---------------------------------------------------------------------
 * 【职责】：定义对 setmeal 表的查询方法，具体 SQL 写在 SetmealMapper.xml 中。
 * 【对应数据表】：setmeal
 * 【被谁调用】：SetmealServiceImpl —— 套餐列表页（按类型分组展示）、下单页展示套餐信息
 * 【技术点】：与 HospitalMapper 相同的动态 SQL 模式：<if test="type != null">
 *            决定是否按套餐类型过滤；#{} 预编译占位防注入
 * ===================================================================== */
public interface SetmealMapper {

    /**
     * 按套餐类型查询套餐列表 —— 对应 XML 中带 <where>/<if> 动态条件的查询 SQL
     * SQL 作用：SELECT ... FROM SETMEAL [WHERE TYPE=?] ORDER BY SMID，
     *          type=null 查全部套餐，type=1/2/3/4 查对应分类
     * @param setmeal 仅使用其中的 type 属性作为过滤条件
     * @return 套餐对象集合，无匹配返回空集合
     * 前端调用链路：H5 套餐页切换分类 Tab -> SetmealController.listSetmeal -> 本方法
     */
    List<Setmeal> selectSetmealByType(Setmeal setmeal);

    /**
     * 按套餐编号查询单个套餐 —— 对应 XML 中的主键查询 SQL
     * SQL 作用：SELECT ... FROM SETMEAL WHERE SMID=?
     * @param smId 套餐编号（主键）
     * @return 套餐对象；不存在返回 null
     * 使用场景：下单页回显所选套餐的名称与价格
     */
    Setmeal selectSetmealById(Integer smId);
}
