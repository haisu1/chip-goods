package com.campus.goodsmarket.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.campus.goodsmarket.entity.Goods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {

    @Select("SELECT g.*, u.real_name as seller_name, c.name as category_name " +
            "FROM goods g LEFT JOIN t_user u ON g.seller_id = u.id " +
            "LEFT JOIN category c ON g.category_id = c.id " +
            "${ew.customSqlSegment}")
    List<Goods> selectGoodsWithRelations(@Param(Constants.WRAPPER) Wrapper<Goods> wrapper);

    @Select("SELECT g.*, u.real_name as seller_name, c.name as category_name " +
            "FROM goods g LEFT JOIN t_user u ON g.seller_id = u.id " +
            "LEFT JOIN category c ON g.category_id = c.id " +
            "${ew.customSqlSegment}")
    IPage<Goods> selectGoodsPageWithRelations(IPage<Goods> page, @Param(Constants.WRAPPER) Wrapper<Goods> wrapper);

    @Select("SELECT DISTINCT g.* FROM goods g " +
            "INNER JOIN browse_history bh ON g.category_id = (SELECT category_id FROM goods WHERE id = bh.goods_id ORDER BY bh.create_time DESC LIMIT 1) " +
            "WHERE g.id NOT IN (SELECT goods_id FROM browse_history WHERE user_id = #{userId}) " +
            "AND g.status = 1 AND g.audit_status = 1 " +
            "ORDER BY g.view_count DESC LIMIT #{limit}")
    List<Goods> selectRecommendGoods(@Param("userId") Long userId, @Param("limit") Integer limit);
}
