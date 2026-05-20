package com.campus.goodsmarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.goodsmarket.common.UserContext;
import com.campus.goodsmarket.entity.Goods;
import com.campus.goodsmarket.entity.User;
import com.campus.goodsmarket.mapper.GoodsMapper;
import com.campus.goodsmarket.service.GoodsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

    @Override
    public IPage<Goods> pageWithRelations(Integer pageNum, Integer pageSize, String keyword, Long categoryId, Integer status) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Goods::getTitle, keyword).or().like(Goods::getDescription, keyword);
        }
        if (categoryId != null) {
            wrapper.eq(Goods::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Goods::getStatus, status);
        }
        wrapper.eq(Goods::getAuditStatus, 1);
        wrapper.orderByDesc(Goods::getCreateTime);
        return baseMapper.selectGoodsPageWithRelations(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public IPage<Goods> getMyGoods(Integer pageNum, Integer pageSize) {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            return new Page<>(pageNum, pageSize);
        }
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getSellerId, userId);
        wrapper.orderByDesc(Goods::getCreateTime);
        return baseMapper.selectGoodsPageWithRelations(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public Goods getDetail(Long id) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getId, id);
        List<Goods> list = baseMapper.selectGoodsWithRelations(wrapper);
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean publish(Goods goods) {
        User currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }
        goods.setSellerId(currentUser.getId());
        goods.setStatus(1);
        goods.setAuditStatus(1);
        goods.setViewCount(0);
        goods.setVersion(0);
        return save(goods);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementViewCount(Long id) {
        Goods goods = getById(id);
        if (goods != null) {
            goods.setViewCount(goods.getViewCount() + 1);
            updateById(goods);
        }
    }

    @Override
    public List<Goods> getRecommendGoods(Long userId, Integer limit) {
        return baseMapper.selectRecommendGoods(userId, limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean audit(Long id, Integer auditStatus, String auditReason) {
        Goods goods = getById(id);
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }
        goods.setAuditStatus(auditStatus);
        goods.setAuditReason(auditReason);
        if (auditStatus == 2) {
            goods.setStatus(0);
        }
        return updateById(goods);
    }
}
