package com.campus.goodsmarket.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.goodsmarket.common.Result;
import com.campus.goodsmarket.entity.Goods;
import com.campus.goodsmarket.entity.Order;
import com.campus.goodsmarket.entity.Report;
import com.campus.goodsmarket.service.GoodsService;
import com.campus.goodsmarket.service.OrderService;
import com.campus.goodsmarket.service.ReportService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Api(tags = "后台管理")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final GoodsService goodsService;
    private final OrderService orderService;
    private final ReportService reportService;

    public AdminController(GoodsService goodsService, OrderService orderService, ReportService reportService) {
        this.goodsService = goodsService;
        this.orderService = orderService;
        this.reportService = reportService;
    }

    @ApiOperation("统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalGoods", goodsService.count());
        stats.put("totalOrders", orderService.count());
        stats.put("pendingAudit", goodsService.count(new LambdaQueryWrapper<Goods>().eq(Goods::getAuditStatus, 0)));
        stats.put("pendingReport", reportService.count(new LambdaQueryWrapper<Report>().eq(Report::getStatus, 0)));
        return Result.success(stats);
    }

    @ApiOperation("商品审核列表")
    @GetMapping("/goods/list")
    public Result<IPage<Goods>> goodsList(@RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize,
                                          @RequestParam(required = false) Integer auditStatus) {
        IPage<Goods> page = goodsService.pageWithRelations(pageNum, pageSize, null, null, null);
        return Result.success(page);
    }

    @ApiOperation("审核商品")
    @PostMapping("/goods/audit/{id}")
    public Result<Void> auditGoods(@PathVariable Long id,
                                   @RequestParam Integer auditStatus,
                                   @RequestParam(required = false) String auditReason) {
        goodsService.audit(id, auditStatus, auditReason);
        return Result.success();
    }

    @ApiOperation("举报列表")
    @GetMapping("/reports")
    public Result<IPage<Report>> reportList(@RequestParam(defaultValue = "1") Integer pageNum,
                                            @RequestParam(defaultValue = "10") Integer pageSize,
                                            @RequestParam(required = false) Integer status) {
        IPage<Report> page = reportService.getReportPage(pageNum, pageSize, status);
        return Result.success(page);
    }

    @ApiOperation("处理举报")
    @PostMapping("/report/handle/{id}")
    public Result<Void> handleReport(@PathVariable Long id,
                                     @RequestParam Integer status,
                                     @RequestParam String handleResult) {
        reportService.handleReport(id, status, handleResult);
        return Result.success();
    }

    @ApiOperation("订单列表")
    @GetMapping("/orders")
    public Result<IPage<Order>> orderList(@RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize,
                                          @RequestParam(required = false) Integer status) {
        IPage<Order> page = orderService.getAllOrders(pageNum, pageSize, status);
        return Result.success(page);
    }
}
