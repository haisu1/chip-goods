package com.campus.goodsmarket.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.goodsmarket.common.UserContext;
import com.campus.goodsmarket.entity.Goods;
import com.campus.goodsmarket.entity.Order;
import com.campus.goodsmarket.entity.User;
import com.campus.goodsmarket.mapper.GoodsMapper;
import com.campus.goodsmarket.mapper.OrderMapper;
import com.campus.goodsmarket.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final GoodsMapper goodsMapper;

    public OrderServiceImpl(GoodsMapper goodsMapper) {
        this.goodsMapper = goodsMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(Long goodsId) {
        User currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }
        if (goods.getStatus() != 1) {
            throw new RuntimeException("商品已下架或已售出");
        }
        if (goods.getAuditStatus() != 1) {
            throw new RuntimeException("商品未通过审核");
        }
        if (goods.getSellerId().equals(currentUser.getId())) {
            throw new RuntimeException("不能购买自己的商品");
        }
        goods.setStatus(2);
        int updateCount = goodsMapper.updateById(goods);
        if (updateCount == 0) {
            throw new RuntimeException("商品已被他人购买，请刷新后重试");
        }
        Order order = new Order();
        order.setOrderNo("O" + DateUtil.format(LocalDateTime.now(), "yyyyMMddHHmmss") + System.currentTimeMillis() % 1000);
        order.setGoodsId(goodsId);
        order.setBuyerId(currentUser.getId());
        order.setSellerId(goods.getSellerId());
        order.setPrice(goods.getPrice());
        order.setStatus(0);
        save(order);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不正确");
        }
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        return updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态不正确");
        }
        order.setStatus(2);
        order.setCompleteTime(LocalDateTime.now());
        return updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId, String cancelReason) {
        Order order = getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单已支付，无法取消");
        }
        order.setStatus(3);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(cancelReason);
        Goods goods = goodsMapper.selectById(order.getGoodsId());
        if (goods != null) {
            goods.setStatus(1);
            goodsMapper.updateById(goods);
        }
        return updateById(order);
    }

    @Override
    public IPage<Order> getBuyerOrders(Integer pageNum, Integer pageSize, Integer status) {
        Long userId = UserContext.getCurrentUserId();
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getBuyerId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return baseMapper.selectOrderPageWithRelations(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public IPage<Order> getSellerOrders(Integer pageNum, Integer pageSize, Integer status) {
        Long userId = UserContext.getCurrentUserId();
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getSellerId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return baseMapper.selectOrderPageWithRelations(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public IPage<Order> getAllOrders(Integer pageNum, Integer pageSize, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return baseMapper.selectOrderPageWithRelations(new Page<>(pageNum, pageSize), wrapper);
    }
}
