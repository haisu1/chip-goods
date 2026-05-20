package com.campus.goodsmarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.goodsmarket.entity.BrowseHistory;

public interface BrowseHistoryService extends IService<BrowseHistory> {

    void addHistory(Long goodsId);
}
