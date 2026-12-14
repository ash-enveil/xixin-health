package com.neusoft.tijiancms.service.impl;

import com.neusoft.tijiancms.mapper.CiDetailedReportMapper;
import com.neusoft.tijiancms.mapper.CiReportMapper;
import com.neusoft.tijiancms.mapper.CheckItemDetailedMapper;
import com.neusoft.tijiancms.mapper.CheckItemMapper;
import com.neusoft.tijiancms.mapper.OrdersMapper;
import com.neusoft.tijiancms.po.CheckItem;
import com.neusoft.tijiancms.po.CheckItemDetailed;
import com.neusoft.tijiancms.po.CiDetailedReport;
import com.neusoft.tijiancms.po.CiReport;
import com.neusoft.tijiancms.po.Orders;
import com.neusoft.tijiancms.service.CiReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 检查报告业务逻辑层实现类——本系统业务最复杂的类
 *
 * 涉及的技术点：
 * 1. 一次业务操作跨 5 个 Mapper（报告/报告明细/检查项目/指标模板/订单），
 *    体现了 Service 层"编排多个数据访问"的职责；
 * 2. @Transactional 声明式事务：createReportTemplate 要插入大量报告主表和
 *    明细表记录，任何一步失败都要整体回滚，避免生成"半份残缺报告"
 *    （Spring 的事务管理基于 AOP 动态代理实现）。
 */
@Service
public class CiReportServiceImpl implements CiReportService {

    /** 报告主表 Mapper：查报告列表、插入报告记录 */
    @Autowired
    private CiReportMapper ciReportMapper;

    /** 报告明细 Mapper：插入指标明细行 */
    @Autowired
    private CiDetailedReportMapper ciDetailedReportMapper;

    /** 检查项目 Mapper：按套餐查出项目列表 */
    @Autowired
    private CheckItemMapper checkItemMapper;

    /** 指标模板 Mapper：按项目查出指标明细模板 */
    @Autowired
    private CheckItemDetailedMapper checkItemDetailedMapper;

    /** 订单 Mapper：按订单ID查订单详情（取套餐ID） */
    @Autowired
    private OrdersMapper ordersMapper;

    /**
     * 查询报告列表实现：从入参取出 orderId，直接透传给 Mapper。
     * Mapper 层用 resultMap + <collection> 一次联表查询把明细折叠进集合。
     *
     * @param ciReport 只取其 orderId
     * @return 报告列表（每条含明细集合）
     */
    @Override
    public List<CiReport> listCiReport(CiReport ciReport) {
        return ciReportMapper.selectCiReportByOrderId(ciReport.getOrderId());
    }

    /**
     * 按订单的体检套餐生成体检报告模板:
     * 每个检查项目生成一条CIREPORT记录, 每条检查项目明细生成一条CIDETAILEDREPORT记录(检查值为空,待医生录入)
     * 如果该订单已经存在报告模板, 返回0
     */
    @Override
    @Transactional
    public int createReportTemplate(Orders orders) {
        // 从入参中取出订单ID，作为本次生成报告模板的业务主键
        Long orderId = orders.getOrderId();

        // 已存在报告模板则不再生成
        List<CiReport> existList = ciReportMapper.selectCiReportByOrderId(orderId);
        if (existList != null && !existList.isEmpty()) {
            return 0;
        }

        // 连表查询订单完整信息（需要其中的套餐ID smId 来定位要生成报告的检查项目）
        Orders fullOrders = ordersMapper.selectOrdersById(orderId);
        // 订单不存在（非法 orderId）时直接返回 0，终止生成
        if (fullOrders == null) {
            return 0;
        }

        // 该订单套餐包含的检查项目
        List<CheckItem> checkItems = checkItemMapper.selectCheckItemsBySmId(fullOrders.getSmId());
        // 计数器：累加每条插入成功的明细行数，作为方法返回值
        int count = 0;
        // 第1步：遍历套餐下的每个检查项目，逐个创建"报告主表"记录
        for (CheckItem checkItem : checkItems) {
            // 组装报告对象：项目ID+项目名称+订单ID（名称是复制来的快照）
            CiReport ciReport = new CiReport();
            // 设置检查项目ID，记录该报告来源于哪个检查项目
            ciReport.setCiId(checkItem.getCiId());
            // 复制项目名称作为"快照"（项目将来改名也不影响已生成的报告）
            ciReport.setCiName(checkItem.getName());
            // 设置所属订单ID，报告挂在该订单下
            ciReport.setOrderId(orderId);
            // 插入后 MyBatis 自动回填自增主键 cirId，供下面明细关联使用
            ciReportMapper.insertCiReport(ciReport);

            // 第2步：查出该检查项目下的指标明细模板，逐条复制为报告明细
            List<CheckItemDetailed> detaileds = checkItemDetailedMapper.selectCheckItemDetailedByCiId(checkItem.getCiId());
            for (CheckItemDetailed detailed : detaileds) {
                // 模板 → 报告明细：复制静态字段（名称/单位/参考范围/类型），
                // 动态字段置空：value="" 等待医生录入检查值，isError=0 表示默认无异常
                CiDetailedReport ciDetailedReport = new CiDetailedReport();
                ciDetailedReport.setName(detailed.getName());
                ciDetailedReport.setUnit(detailed.getUnit());
                ciDetailedReport.setMinRange(detailed.getMinRange());
                ciDetailedReport.setMaxRange(detailed.getMaxRange());
                ciDetailedReport.setNormalValue(detailed.getNormalValue());
                ciDetailedReport.setNormalValueString(detailed.getNormalValueString());
                ciDetailedReport.setType(detailed.getType());
                ciDetailedReport.setValue("");
                ciDetailedReport.setIsError(0);
                // ciId 存的是刚插入报告的主键 cirId（历史命名），建立"明细→报告"关联
                ciDetailedReport.setCiId(ciReport.getCirId());
                ciDetailedReport.setOrderId(orderId);
                // 第3步：插入明细并累加计数，最终返回生成的明细总条数
                count += ciDetailedReportMapper.insertCiDetailedReport(ciDetailedReport);
            }
        }
        // 返回生成的报告明细总条数（大于 0 表示模板生成成功）
        return count;
    }
}
