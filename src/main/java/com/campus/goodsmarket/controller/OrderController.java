package com.campus.goodsmarket.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.goodsmarket.common.Result;
import com.campus.goodsmarket.entity.Order;
import com.campus.goodsmarket.service.OrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

@Api(tags = "订单管理")
@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @ApiOperation("创建订单")
    @PostMapping("/create")
    public Result<Order> create(@RequestParam Long goodsId) {
        Order order = orderService.createOrder(goodsId);
        return Result.success(order);
    }

    @ApiOperation("支付订单")
    @PostMapping("/pay/{id}")
    public Result<Void> pay(@PathVariable Long id) {
        orderService.payOrder(id);
        return Result.success();
    }

    @ApiOperation("确认收货")
    @PostMapping("/complete/{id}")
    public Result<Void> complete(@PathVariable Long id) {
        orderService.completeOrder(id);
        return Result.success();
    }

    @ApiOperation("取消订单")
    @PostMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id, @RequestParam(required = false) String cancelReason) {
        orderService.cancelOrder(id, cancelReason);
        return Result.success();
    }

    @ApiOperation("我买到的")
    @GetMapping("/buyer")
    public Result<IPage<Order>> buyerOrders(@RequestParam(defaultValue = "1") Integer pageNum,
                                            @RequestParam(defaultValue = "10") Integer pageSize,
                                            @RequestParam(required = false) Integer status) {
        IPage<Order> page = orderService.getBuyerOrders(pageNum, pageSize, status);
        return Result.success(page);
    }

    @ApiOperation("我卖出的")
    @GetMapping("/seller")
    public Result<IPage<Order>> sellerOrders(@RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize,
                                             @RequestParam(required = false) Integer status) {
        IPage<Order> page = orderService.getSellerOrders(pageNum, pageSize, status);
        return Result.success(page);
    }
}
