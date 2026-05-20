package com.campus.goodsmarket.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.campus.goodsmarket.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Select("SELECT o.*, g.title as goods_title, g.images as goods_images, " +
            "buyer.real_name as buyer_name, seller.real_name as seller_name " +
            "FROM `t_order` o LEFT JOIN goods g ON o.goods_id = g.id " +
            "LEFT JOIN t_user buyer ON o.buyer_id = buyer.id " +
            "LEFT JOIN t_user seller ON o.seller_id = seller.id " +
            "${ew.customSqlSegment}")
    IPage<Order> selectOrderPageWithRelations(IPage<Order> page, @Param(Constants.WRAPPER) Wrapper<Order> wrapper);
}
