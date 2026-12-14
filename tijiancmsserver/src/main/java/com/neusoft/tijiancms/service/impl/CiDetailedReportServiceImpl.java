package com.neusoft.tijiancms.service.impl;

import com.neusoft.tijiancms.mapper.CiDetailedReportMapper;
import com.neusoft.tijiancms.po.CiDetailedReport;
import com.neusoft.tijiancms.service.CiDetailedReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 检查报告明细业务逻辑层实现类
 *
 * 涉及的技术点：
 * @Transactional 声明式事务：批量保存时逐条 UPDATE，
 * 若中途某条失败（如主键不存在、字段超长），整个方法回滚，
 * 避免出现"保存了一半"的脏数据——保证操作的原子性。
 */
@Service
public class CiDetailedReportServiceImpl implements CiDetailedReportService {

    /** 注入报告明细 Mapper，负责逐条执行 UPDATE */
    @Autowired
    private CiDetailedReportMapper ciDetailedReportMapper;

    /**
     * 批量保存检查报告明细(检查值/是否异常), 事务处理
     * 业务步骤：
     * 1. 遍历前端提交的明细列表；
     * 2. 对每条明细按主键 cidrId 执行 UPDATE（只更新 value、isError 两个字段）；
     * 3. 累加成功条数并返回；过程中任何异常都会触发整体回滚。
     *
     * @param list 明细列表（每条含 cidrId、value、isError）
     * @return 成功更新的记录总条数
     */
    @Override
    @Transactional
    public int updateCiDetailedReport(List<CiDetailedReport> list) {
        // 计数器：累加每条明细的更新结果，最终返回成功更新的总条数
        int count = 0;
        // 遍历前端提交的明细列表，逐条处理
        for (CiDetailedReport ciDetailedReport : list) {
            // 按主键 cidrId 更新该条明细的检查值(value)和异常标记(isError)，累加受影响行数
            count += ciDetailedReportMapper.updateCiDetailedReport(ciDetailedReport);
        }
        // 返回成功更新的总条数；方法标注 @Transactional，中途任何异常都会整体回滚
        return count;
    }
}
