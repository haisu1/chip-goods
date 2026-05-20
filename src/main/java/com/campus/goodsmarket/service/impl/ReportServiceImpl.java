package com.campus.goodsmarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.goodsmarket.common.UserContext;
import com.campus.goodsmarket.entity.Report;
import com.campus.goodsmarket.entity.User;
import com.campus.goodsmarket.mapper.ReportMapper;
import com.campus.goodsmarket.service.ReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitReport(Long goodsId, String reason, String description) {
        User currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }
        Report report = new Report();
        report.setReporterId(currentUser.getId());
        report.setGoodsId(goodsId);
        report.setReason(reason);
        report.setDescription(description);
        report.setStatus(0);
        return save(report);
    }

    @Override
    public IPage<Report> getReportPage(Integer pageNum, Integer pageSize, Integer status) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Report::getStatus, status);
        }
        wrapper.orderByDesc(Report::getCreateTime);
        return baseMapper.selectReportPageWithRelations(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleReport(Long id, Integer status, String handleResult) {
        Report report = getById(id);
        if (report == null) {
            throw new RuntimeException("举报不存在");
        }
        report.setStatus(status);
        report.setHandleResult(handleResult);
        return updateById(report);
    }
}
