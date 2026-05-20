package com.campus.goodsmarket.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.goodsmarket.entity.Goods;

import java.util.List;

public interface GoodsService extends IService<Goods> {

    IPage<Goods> pageWithRelations(Integer pageNum, Integer pageSize, String keyword, Long categoryId, Integer status);

    IPage<Goods> getMyGoods(Integer pageNum, Integer pageSize);

    Goods getDetail(Long id);

    boolean publish(Goods goods);

    void incrementViewCount(Long id);

    List<Goods> getRecommendGoods(Long userId, Integer limit);

    boolean audit(Long id, Integer auditStatus, String auditReason);
}
