package com.campus.goodsmarket.controller;

import com.campus.goodsmarket.common.Result;
import com.campus.goodsmarket.service.ReportService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

@Api(tags = "举报管理")
@RestController
@RequestMapping("/api/report")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @ApiOperation("提交举报")
    @PostMapping("/submit")
    public Result<Void> submit(@RequestParam Long goodsId,
                               @RequestParam String reason,
                               @RequestParam(required = false) String description) {
        reportService.submitReport(goodsId, reason, description);
        return Result.success();
    }
}
