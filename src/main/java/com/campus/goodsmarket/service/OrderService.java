package com.campus.goodsmarket.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.goodsmarket.entity.Order;

public interface OrderService extends IService<Order> {

    Order createOrder(Long goodsId);

    boolean payOrder(Long orderId);

    boolean completeOrder(Long orderId);

    boolean cancelOrder(Long orderId, String cancelReason);

    IPage<Order> getBuyerOrders(Integer pageNum, Integer pageSize, Integer status);

    IPage<Order> getSellerOrders(Integer pageNum, Integer pageSize, Integer status);

    IPage<Order> getAllOrders(Integer pageNum, Integer pageSize, Integer status);
}
