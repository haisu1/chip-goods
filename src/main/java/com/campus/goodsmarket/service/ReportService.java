package com.campus.goodsmarket.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.goodsmarket.entity.Report;

public interface ReportService extends IService<Report> {

    boolean submitReport(Long goodsId, String reason, String description);

    IPage<Report> getReportPage(Integer pageNum, Integer pageSize, Integer status);

    boolean handleReport(Long id, Integer status, String handleResult);
}
